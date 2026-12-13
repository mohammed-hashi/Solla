package com.example.data

import kotlinx.coroutines.flow.Flow
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

class LegalAidRepository(
    private val db: AppDatabase
) {
    private val userDao = db.userDao()
    private val beneficiaryDao = db.beneficiaryDao()
    private val caseDao = db.caseDao()
    private val documentDao = db.documentDao()
    private val appointmentDao = db.appointmentDao()
    private val activityLogDao = db.activityLogDao()
    private val orgProfileDao = db.orgProfileDao()

    // Observables
    val allUsers: Flow<List<User>> = userDao.getAllUsers()
    val allBeneficiaries: Flow<List<Beneficiary>> = beneficiaryDao.getAllBeneficiaries()
    val allCases: Flow<List<LegalAidCase>> = caseDao.getAllCases()
    val allAppointments: Flow<List<Appointment>> = appointmentDao.getAllAppointments()
    val allDocuments: Flow<List<CaseDocument>> = documentDao.getAllDocuments()
    val allActivityLogs: Flow<List<ActivityLog>> = activityLogDao.getAllLogs()
    val orgProfileFlow: Flow<OrgProfile?> = orgProfileDao.getProfileFlow()

    // Activity logging helper
    suspend fun logAction(username: String, action: String) {
        val log = ActivityLog(username = username, action = action)
        activityLogDao.insertLog(log)
    }

    // User Operations
    suspend fun getUserByUsername(username: String): User? = userDao.getUserByUsername(username)
    suspend fun getUserByPin(pin: String): User? = userDao.getUserByPin(pin)
    suspend fun insertUser(user: User): Long {
        val result = userDao.insertUser(user)
        logAction(user.username, "Created user: ${user.fullName} (${user.role})")
        return result
    }
    suspend fun updateUser(user: User) {
        userDao.updateUser(user)
        logAction("System", "Updated user details: ${user.fullName}")
    }
    suspend fun deleteUser(user: User) {
        userDao.deleteUser(user)
        logAction("System", "Deleted user: ${user.fullName}")
    }

    // Beneficiary Operations
    fun searchBeneficiaries(query: String): Flow<List<Beneficiary>> {
        return beneficiaryDao.searchBeneficiaries("%$query%")
    }
    suspend fun getBeneficiaryById(id: Int): Beneficiary? = beneficiaryDao.getBeneficiaryById(id)
    suspend fun insertBeneficiary(beneficiary: Beneficiary, actor: String): Long {
        val result = beneficiaryDao.insertBeneficiary(beneficiary)
        logAction(actor, "Registered Beneficiary: ${beneficiary.clientName} [${beneficiary.sollaCaseNo}]")
        return result
    }
    suspend fun updateBeneficiary(beneficiary: Beneficiary, actor: String) {
        beneficiaryDao.updateBeneficiary(beneficiary)
        logAction(actor, "Updated Beneficiary: ${beneficiary.clientName} [${beneficiary.sollaCaseNo}]")
    }
    suspend fun deleteBeneficiary(beneficiary: Beneficiary, actor: String) {
        beneficiaryDao.deleteBeneficiary(beneficiary)
        logAction(actor, "Deleted Beneficiary record: ${beneficiary.clientName}")
    }
    suspend fun getBeneficiaryCount(): Int = beneficiaryDao.getCount()

    // Case Operations
    fun searchCases(query: String): Flow<List<LegalAidCase>> {
        return caseDao.searchCases("%$query%")
    }
    suspend fun getCaseById(id: Int): LegalAidCase? = caseDao.getCaseById(id)
    fun getCasesForBeneficiary(beneficiaryId: Int): Flow<List<LegalAidCase>> = caseDao.getCasesForBeneficiary(beneficiaryId)
    suspend fun insertCase(legalCase: LegalAidCase, actor: String): Long {
        val result = caseDao.insertCase(legalCase)
        logAction(actor, "Created Legal Aid Case: ${legalCase.caseNumber} for client ${legalCase.clientName}")
        return result
    }
    suspend fun updateCase(legalCase: LegalAidCase, actor: String) {
        caseDao.updateCase(legalCase)
        logAction(actor, "Updated Case Details: ${legalCase.caseNumber} - status: ${legalCase.status}")
    }
    suspend fun deleteCase(legalCase: LegalAidCase, actor: String) {
        caseDao.deleteCase(legalCase)
        logAction(actor, "Deleted Case Details: ${legalCase.caseNumber}")
    }
    suspend fun getCaseCount(): Int = caseDao.getCount()

    // Document Operations
    fun getDocumentsForCase(caseId: Int): Flow<List<CaseDocument>> = documentDao.getDocumentsForCase(caseId)
    suspend fun insertDocument(document: CaseDocument, actor: String): Long {
        val result = documentDao.insertDocument(document)
        logAction(actor, "Uploaded Document: ${document.fileName} for and stored under type ${document.category}")
        return result
    }
    suspend fun deleteDocument(document: CaseDocument, actor: String) {
        documentDao.deleteDocument(document)
        logAction(actor, "Deleted Document: ${document.fileName}")
    }

    // Appointment Operations
    suspend fun insertAppointment(appointment: Appointment, actor: String): Long {
        val result = appointmentDao.insertAppointment(appointment)
        logAction(actor, "Scheduled Appointment: ${appointment.title} on ${appointment.appointmentDate}")
        return result
    }
    suspend fun deleteAppointment(appointment: Appointment, actor: String) {
        appointmentDao.deleteAppointment(appointment)
        logAction(actor, "Cancelled Appointment: ${appointment.title}")
    }

    // Org Profile Operations
    suspend fun updateOrgProfile(profile: OrgProfile, actor: String) {
        orgProfileDao.insertOrUpdateProfile(profile)
        logAction(actor, "Updated organization settings profile")
    }
    suspend fun getOrgProfile(): OrgProfile? = orgProfileDao.getProfile()

    // Initialization helpers
    suspend fun clearAllLogs() {
        activityLogDao.clearLogs()
    }

    suspend fun seedDatabaseIfEmpty() {
        if (userDao.getUserCount() == 0) {
            // Seed User Accounts
            userDao.insertUser(User(
                username = "admin",
                passwordHash = "admin123", // password-based login
                pin = "1111",              // quick-login PIN
                role = "Administrators",
                fullName = "Zamzam Abdi Farah",
                organization = "SOLLA Secretariat",
                region = "Maroodi-jeex"
            ))

            userDao.insertUser(User(
                username = "lawyer",
                passwordHash = "lawyer123",
                pin = "2222",
                role = "Regions lawyers",
                fullName = "Mustafa Rageh Warsame",
                organization = "SOLLA Legal Aid",
                region = "Maroodi-jeex"
            ))

            userDao.insertUser(User(
                username = "paralegal",
                passwordHash = "para123",
                pin = "3333",
                role = "Paralegals at Regions",
                fullName = "Khadra Omer Elmi",
                organization = "SOLLA Gabiley Office",
                region = "Gabiley"
            ))

            userDao.insertUser(User(
                username = "promoter",
                passwordHash = "promo123",
                pin = "4444",
                role = "Justice promoters at Regions",
                fullName = "Yasin Duale Cige",
                organization = "SOLLA Rural Justice Network",
                region = "Togdheer"
            ))

            userDao.insertUser(User(
                username = "hq",
                passwordHash = "hq123",
                pin = "5555",
                role = "Hq users",
                fullName = "Faisa Elmi Hirse",
                organization = "SOLLA HQ Registrar",
                region = "Maroodi-jeex"
            ))

            // Seed default settings profile
            orgProfileDao.insertOrUpdateProfile(OrgProfile())

            // Seed some default beneficiaries to look beautiful on first launch
            val b1 = Beneficiary(
                sollaCaseNo = "SOLLA-B-2026-0001",
                clientName = "Nasra Bile Dualeh",
                clientAddress = "Xafada 18 May, Hargeisa",
                clientPhone = "0634455889",
                gender = "Female",
                region = "Maroodi-jeex",
                caseType = "Civil",
                courtLevel = "Regional Court",
                receivedMonth = "June",
                status = "Ongoing",
                beneficiaryType = "Women",
                submittedBy = "promoter"
            )

            val b2 = Beneficiary(
                sollaCaseNo = "SOLLA-B-2026-0002",
                clientName = "Barkhad Abdi Farah",
                clientAddress = "State-house IDP Camp, Hargeisa",
                clientPhone = "0634123456",
                gender = "Male",
                region = "Maroodi-jeex",
                caseType = "Criminal",
                courtLevel = "District Court",
                receivedMonth = "June",
                status = "Completed",
                beneficiaryType = "IDP / Refugee",
                submittedBy = "paralegal"
            )

            val b3 = Beneficiary(
                sollaCaseNo = "SOLLA-B-2026-0003",
                clientName = "Ayanle Omer Warsame",
                clientAddress = "Boorama Central",
                clientPhone = "0633456789",
                gender = "Male",
                region = "Awdal",
                caseType = "Civil",
                courtLevel = "Court of Appeal",
                receivedMonth = "May",
                status = "Ongoing",
                beneficiaryType = "Prisoner",
                submittedBy = "admin"
            )

            val bId1 = beneficiaryDao.insertBeneficiary(b1).toInt()
            val bId2 = beneficiaryDao.insertBeneficiary(b2).toInt()
            val bId3 = beneficiaryDao.insertBeneficiary(b3).toInt()

            // Seed some default legal cases
            val c1 = LegalAidCase(
                caseNumber = "SOLLA-C-2026-0001",
                beneficiaryId = bId1,
                clientName = b1.clientName,
                caseCategory = "Gender-Based Violence",
                description = "Domestic dispute and custody dispute filed on behalf of beneficiary.",
                dateOpened = "2026-06-01",
                assignedLawyerName = "Mustafa Rageh Warsame",
                status = "Ongoing",
                hearingDates = "2026-06-15;2026-07-02",
                caseNotes = "Initial counseling session completed. Pleadings drafted.",
                outcome = "Pending"
            )

            val c2 = LegalAidCase(
                caseNumber = "SOLLA-C-2026-0002",
                beneficiaryId = bId2,
                clientName = b2.clientName,
                caseCategory = "Child Protection",
                description = "Minor child reunification case representing IDP parent.",
                dateOpened = "2026-05-12",
                assignedLawyerName = "Mustafa Rageh Warsame",
                status = "Completed",
                hearingDates = "2026-05-20",
                caseNotes = "Court successful ordered reunification. Case closed happy outcome.",
                outcome = "Won",
                dateClosed = "2026-05-25"
            )

            val c3 = LegalAidCase(
                caseNumber = "SOLLA-C-2026-0003",
                beneficiaryId = bId3,
                clientName = b3.clientName,
                caseCategory = "Land Disputes",
                description = "Rural farm boundary dispute between community groups in Awdal region.",
                dateOpened = "2026-05-30",
                assignedLawyerName = "Mustafa Rageh Warsame",
                status = "Ongoing",
                hearingDates = "2026-06-20",
                caseNotes = "Mediation scheduled before local elders & representatives.",
                outcome = "Pending"
            )

            caseDao.insertCase(c1)
            caseDao.insertCase(c2)
            caseDao.insertCase(c3)

            // Seed Appointments
            val apptFormat = SimpleDateFormat("yyyy-MM-dd", Locale.US)
            val todayStr = apptFormat.format(Date())
            appointmentDao.insertAppointment(Appointment(
                caseId = 1,
                clientName = b1.clientName,
                title = "Initial Review Session",
                appointmentDate = todayStr,
                appointmentTime = "14:30",
                type = "Client Meeting",
                notes = "Review court documentation with Nasra."
            ))

            appointmentDao.insertAppointment(Appointment(
                caseId = 3,
                clientName = b3.clientName,
                title = "Hearing in Awdal Regional Court",
                appointmentDate = "2026-06-20",
                appointmentTime = "09:00",
                type = "Court Hearing",
                notes = "Argument on jurisdiction boundaries."
            ))

            // Seed default logs
            activityLogDao.insertLog(ActivityLog(username = "System", action = "Database initialized and seeded with demo accounts & records."))
        }
    }
}
