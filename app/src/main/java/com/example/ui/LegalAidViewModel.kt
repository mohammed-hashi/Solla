package com.example.ui

import android.content.Context
import android.os.Environment
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.example.data.*
import com.example.util.ReportExporter
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch
import java.io.File
import java.text.SimpleDateFormat
import java.util.*

class LegalAidViewModel(private val repository: LegalAidRepository) : ViewModel() {

    // Authentication States
    private val _currentUser = MutableStateFlow<User?>(null)
    val currentUser: StateFlow<User?> = _currentUser.asStateFlow()

    private val _loginError = MutableStateFlow<String?>(null)
    val loginError: StateFlow<String?> = _loginError.asStateFlow()

    // Configuration states
    private val _language = MutableStateFlow("English") // English, Somali
    val language: StateFlow<String> = _language.asStateFlow()

    private val _darkMode = MutableStateFlow(false)
    val darkMode: StateFlow<Boolean> = _darkMode.asStateFlow()

    // Navigation state
    private val _currentScreen = MutableStateFlow("login") // login, pinsignin, dashboard, beneficiaries, cases, documents, appointments, reports, settings, activityLogs, userManagement
    val currentScreen: StateFlow<String> = _currentScreen.asStateFlow()

    // UI state query list
    private val _searchQuery = MutableStateFlow("")
    val searchQuery: StateFlow<String> = _searchQuery.asStateFlow()

    // Active detail selections
    val selectedBeneficiary = MutableStateFlow<Beneficiary?>(null)
    val selectedCase = MutableStateFlow<LegalAidCase?>(null)

    // Form Dialog open states
    val isAddBeneficiaryOpen = MutableStateFlow(false)
    val isAddCaseOpen = MutableStateFlow(false)
    val isAddAppointmentOpen = MutableStateFlow(false)
    val isAddDocumentOpen = MutableStateFlow(false)

    // Lists observed from Repository
    val allUsers: StateFlow<List<User>> = repository.allUsers
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val allBeneficiaries: StateFlow<List<Beneficiary>> = combine(_searchQuery, _currentUser) { query, user ->
        Pair(query, user)
    }.flatMapLatest { (query, user) ->
        val flow = if (query.isBlank()) repository.allBeneficiaries else repository.searchBeneficiaries(query)
        flow.map { list ->
            val u = user ?: return@map emptyList()
            when {
                u.isAdminUser -> list
                u.isHqUser -> list
                u.isRegionsLawyer -> list.filter { it.region.equals(u.region, ignoreCase = true) }
                u.isParalegalUser -> list.filter { it.region.equals(u.region, ignoreCase = true) }
                u.isPromoterUser -> list.filter { it.region.equals(u.region, ignoreCase = true) }
                else -> list
            }
        }
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val allCases: StateFlow<List<LegalAidCase>> = combine(_searchQuery, _currentUser, repository.allBeneficiaries) { query, user, beneficiaries ->
        Triple(query, user, beneficiaries)
    }.flatMapLatest { (query, user, beneficiaries) ->
        val flow = if (query.isBlank()) repository.allCases else repository.searchCases(query)
        flow.map { list ->
            val u = user ?: return@map emptyList()
            val benRegionMap = beneficiaries.associate { it.id to it.region }
            val filtered = list.filter { c ->
                val caseRegion = benRegionMap[c.beneficiaryId] ?: "Maroodi-jeex"
                when {
                    u.isAdminUser -> true
                    u.isRegionsLawyer -> caseRegion.equals(u.region, ignoreCase = true)
                    u.isParalegalUser -> c.submittedBy.equals(u.username, ignoreCase = true) && caseRegion.equals(u.region, ignoreCase = true)
                    u.isPromoterUser -> caseRegion.equals(u.region, ignoreCase = true)
                    else -> true
                }
            }
            filtered
        }
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val allAppointments: StateFlow<List<Appointment>> = repository.allAppointments
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val allDocuments: StateFlow<List<CaseDocument>> = repository.allDocuments
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val activityLogs: StateFlow<List<ActivityLog>> = repository.allActivityLogs
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val orgProfile: StateFlow<OrgProfile?> = repository.orgProfileFlow
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), null)

    // File export dialog states
    val exportSuccessMessage = MutableStateFlow<String?>(null)

    init {
        viewModelScope.launch {
            // Seed default records if the db is empty
            repository.seedDatabaseIfEmpty()
            
            // Sync with default profile settings language
            repository.orgProfileFlow.filterNotNull().collectLatest { profile ->
                _language.value = profile.defaultLanguage
            }
        }
    }

    // Setters
    fun setScreen(screen: String) {
        _currentScreen.value = screen
        _searchQuery.value = "" // clear searches on switch
    }

    fun setSearchQuery(query: String) {
        _searchQuery.value = query
    }

    fun setLanguage(lang: String) {
        _language.value = lang
        viewModelScope.launch {
            val profile = repository.getOrgProfile() ?: OrgProfile()
            repository.updateOrgProfile(profile.copy(defaultLanguage = lang), _currentUser.value?.username ?: "System")
        }
    }

    fun setDarkMode(dark: Boolean) {
        _darkMode.value = dark
    }

    // Authentication Actions
    fun loginWithPassword(userStr: String, passStr: String) {
        _loginError.value = null
        viewModelScope.launch {
            val user = repository.getUserByUsername(userStr.trim())
            if (user != null && user.passwordHash == passStr.trim() && user.isActive) {
                _currentUser.value = user
                repository.logAction(user.username, "Logged in via Password Authentication")
                _currentScreen.value = when {
                    user.isAdminUser -> "dashboard"
                    user.isHqUser -> "beneficiaries"
                    user.isRegionsLawyer -> "dashboard"
                    user.isParalegalUser -> "cases"
                    user.isPromoterUser -> "cases"
                    else -> "dashboard"
                }
            } else {
                _loginError.value = if (_language.value == "Somali") 
                    "Magac isticmaale ama fure khaldan!" 
                else 
                    "Invalid username or password!"
            }
        }
    }

    fun loginWithPin(pinStr: String) {
        _loginError.value = null
        viewModelScope.launch {
            val user = repository.getUserByPin(pinStr.trim())
            if (user != null && user.isActive) {
                _currentUser.value = user
                repository.logAction(user.username, "Logged in via Quick PIN Authentication")
                _currentScreen.value = when {
                    user.isAdminUser -> "dashboard"
                    user.isHqUser -> "beneficiaries"
                    user.isRegionsLawyer -> "dashboard"
                    user.isParalegalUser -> "cases"
                    user.isPromoterUser -> "cases"
                    else -> "dashboard"
                }
            } else {
                _loginError.value = if (_language.value == "Somali")
                    "PIN khaldan ama aqoonsi laguma helin!"
                else
                    "Invalid PIN entered or unrecognized user!"
            }
        }
    }

    fun loginWithBiometrics(username: String) {
        _loginError.value = null
        viewModelScope.launch {
            val user = repository.getUserByUsername(username.trim().lowercase())
            if (user != null && user.isActive) {
                _currentUser.value = user
                repository.logAction(user.username, "Logged in via Biometric Authentication")
                _currentScreen.value = when {
                    user.isAdminUser -> "dashboard"
                    user.isHqUser -> "beneficiaries"
                    user.isRegionsLawyer -> "dashboard"
                    user.isParalegalUser -> "cases"
                    user.isPromoterUser -> "cases"
                    else -> "dashboard"
                }
            } else {
                _loginError.value = if (_language.value == "Somali")
                    "Cinwaanka isticmaalaha ma firfircona!"
                else
                    "User account is inactive!"
            }
        }
    }

    fun logUserAction(action: String) {
        viewModelScope.launch {
            val user = _currentUser.value
            if (user != null) {
                repository.logAction(user.username, action)
            }
        }
    }

    fun forgotPasswordReset(username: String, pinStr: String, newPass: String) {
        _loginError.value = null
        viewModelScope.launch {
            val user = repository.getUserByUsername(username.trim())
            if (user != null && user.pin == pinStr.trim()) {
                val updated = user.copy(passwordHash = newPass.trim())
                repository.updateUser(updated)
                _loginError.value = if (_language.value == "Somali")
                    "Furihii waa la baddalay! Fadlan soo gal."
                else
                    "Password successfully recovered! Please sign in."
            } else {
                _loginError.value = if (_language.value == "Somali")
                    "PIN-ka ama Magaca isticmaalaha ma dhigmo!"
                else
                    "Username and PIN validation failed!"
            }
        }
    }

    fun logout() {
        viewModelScope.launch {
            _currentUser.value?.let {
                repository.logAction(it.username, "User logged out safely.")
            }
            _currentUser.value = null
            _currentScreen.value = "login"
        }
    }

    // Beneficiary CRUD
    fun registerBeneficiary(
        clientName: String,
        address: String,
        phone: String,
        gender: String,
        region: String,
        caseType: String,
        courtLevel: String,
        status: String,
        beneficiaryType: String
    ) {
        viewModelScope.launch {
            val count = repository.getBeneficiaryCount() + 1
            val currentYear = SimpleDateFormat("yyyy", Locale.US).format(Date())
            val sollaNo = "SOLLA-B-$currentYear-${count.toString().padStart(4, '0')}"
            val receivedMonth = SimpleDateFormat("MMMM", Locale.US).format(Date())

            val actor = _currentUser.value?.username ?: "Anonymous"
            val newBeneficiary = Beneficiary(
                sollaCaseNo = sollaNo,
                clientName = clientName.trim(),
                clientAddress = address.trim(),
                clientPhone = phone.trim(),
                gender = gender,
                region = region,
                caseType = caseType,
                courtLevel = courtLevel,
                receivedMonth = receivedMonth,
                status = status,
                beneficiaryType = beneficiaryType,
                submittedBy = actor
            )

            repository.insertBeneficiary(newBeneficiary, actor)
            isAddBeneficiaryOpen.value = false
        }
    }

    fun updateBeneficiary(beneficiary: Beneficiary) {
        viewModelScope.launch {
            val actor = _currentUser.value?.username ?: "System"
            repository.updateBeneficiary(beneficiary, actor)
            if (selectedBeneficiary.value?.id == beneficiary.id) {
                selectedBeneficiary.value = beneficiary
            }
        }
    }

    fun deleteBeneficiary(beneficiary: Beneficiary) {
        viewModelScope.launch {
            val actor = _currentUser.value?.username ?: "System"
            repository.deleteBeneficiary(beneficiary, actor)
            if (selectedBeneficiary.value?.id == beneficiary.id) {
                selectedBeneficiary.value = null
            }
        }
    }

    // Legal Cases CRUD
    fun registerCase(
        beneficiaryId: Int,
        clientName: String,
        category: String,
        description: String,
        assignedLawyer: String
    ) {
        viewModelScope.launch {
            val count = repository.getCaseCount() + 1
            val currentYear = SimpleDateFormat("yyyy", Locale.US).format(Date())
            val caseNo = "SOLLA-C-$currentYear-${count.toString().padStart(4, '0')}"
            val todayStr = SimpleDateFormat("yyyy-MM-dd", Locale.US).format(Date())

            val actor = _currentUser.value?.username ?: "Anonymous"
            val newCase = LegalAidCase(
                caseNumber = caseNo,
                beneficiaryId = beneficiaryId,
                clientName = clientName,
                caseCategory = category,
                description = description.trim(),
                dateOpened = todayStr,
                assignedLawyerName = assignedLawyer.trim(),
                status = "Ongoing",
                hearingDates = "",
                caseNotes = "Case registered.",
                submittedBy = actor
            )

            repository.insertCase(newCase, actor)
            isAddCaseOpen.value = false
        }
    }

    fun updateCase(legalCase: LegalAidCase) {
        viewModelScope.launch {
            val actor = _currentUser.value?.username ?: "System"
            repository.updateCase(legalCase, actor)
            if (selectedCase.value?.id == legalCase.id) {
                selectedCase.value = legalCase
            }
        }
    }

    fun appendCaseNote(legalCase: LegalAidCase, newNote: String) {
        if (newNote.isBlank()) return
        viewModelScope.launch {
            val today = SimpleDateFormat("yyyy-MM-dd HH:mm", Locale.US).format(Date())
            val author = _currentUser.value?.fullName ?: "Counsel"
            val currentNotes = legalCase.caseNotes
            val appendedNotes = if (currentNotes.isBlank()) {
                "[$today - $author]: $newNote"
            } else {
                "$currentNotes\n[$today - $author]: $newNote"
            }
            val updated = legalCase.copy(caseNotes = appendedNotes)
            repository.updateCase(updated, _currentUser.value?.username ?: "System")
            selectedCase.value = updated
        }
    }

    fun addHearingDate(legalCase: LegalAidCase, dateStr: String) {
        if (dateStr.isBlank()) return
        viewModelScope.launch {
            val currentDates = legalCase.hearingDates
            val updatedDates = if (currentDates.isBlank()) {
                dateStr
            } else {
                val list = currentDates.split(";").toMutableList()
                if (!list.contains(dateStr)) {
                    list.add(dateStr)
                    list.sort()
                }
                list.joinToString(";")
            }
            val updated = legalCase.copy(hearingDates = updatedDates)
            repository.updateCase(updated, _currentUser.value?.username ?: "System")
            selectedCase.value = updated

            // Create an appointment entity automatically for the scheduled Hearing!
            repository.insertAppointment(
                Appointment(
                    caseId = legalCase.id,
                    clientName = legalCase.clientName,
                    title = "Scheduled Court Hearing - ${legalCase.caseNumber}",
                    appointmentDate = dateStr,
                    appointmentTime = "09:00",
                    type = "Court Hearing",
                    notes = "Automatically scheduled court hearing from case logs."
                ),
                _currentUser.value?.username ?: "System"
            )
        }
    }

    fun deleteCase(legalCase: LegalAidCase) {
        viewModelScope.launch {
            val actor = _currentUser.value?.username ?: "System"
            repository.deleteCase(legalCase, actor)
            if (selectedCase.value?.id == legalCase.id) {
                selectedCase.value = null
            }
        }
    }

    // Appointment CRUD
    fun createAppointment(
        caseId: Int?,
        clientName: String,
        title: String,
        date: String,
        time: String,
        type: String,
        notes: String
    ) {
        viewModelScope.launch {
            val actor = _currentUser.value?.username ?: "System"
            val appt = Appointment(
                caseId = caseId,
                clientName = clientName.trim(),
                title = title.trim(),
                appointmentDate = date,
                appointmentTime = time,
                type = type,
                notes = notes.trim()
            )
            repository.insertAppointment(appt, actor)
            isAddAppointmentOpen.value = false
        }
    }

    fun deleteAppointment(appt: Appointment) {
        viewModelScope.launch {
            val actor = _currentUser.value?.username ?: "System"
            repository.deleteAppointment(appt, actor)
        }
    }

    // Document CRUD
    fun addDocumentMock(
        caseId: Int,
        fileName: String,
        category: String
    ) {
        viewModelScope.launch {
            val todayStr = SimpleDateFormat("yyyy-MM-dd", Locale.US).format(Date())
            val actor = _currentUser.value?.username ?: "System"
            val fileType = if (fileName.lowercase().endsWith(".pdf")) "PDF" 
                           else if (fileName.lowercase().endsWith(".docx") || fileName.lowercase().endsWith(".doc")) "Word"
                           else "Image"
            val path = "content://com.aistudio.legalaid/cases/$caseId/${UUID.randomUUID()}_$fileName"

            val document = CaseDocument(
                caseId = caseId,
                fileName = fileName.trim(),
                fileType = fileType,
                filePath = path,
                uploadDate = todayStr,
                category = category
            )
            repository.insertDocument(document, actor)
            isAddDocumentOpen.value = false
        }
    }

    fun deleteDocument(doc: CaseDocument) {
        viewModelScope.launch {
            val actor = _currentUser.value?.username ?: "System"
            repository.deleteDocument(doc, actor)
        }
    }

    // Settings Profile CRUD
    fun updateProfile(orgName: String, email: String, phone: String, address: String) {
        viewModelScope.launch {
            val actor = _currentUser.value?.username ?: "System"
            val original = repository.getOrgProfile() ?: OrgProfile()
            val updated = original.copy(
                orgName = orgName,
                email = email,
                phone = phone,
                address = address
            )
            repository.updateOrgProfile(updated, actor)
        }
    }

    fun resetActivityLogs() {
        viewModelScope.launch {
            repository.clearAllLogs()
            repository.logAction(_currentUser.value?.username ?: "System", "Auditing logs cleared by administrator.")
        }
    }

    // Admin-Only action: Create new application system accounts
    fun createSystemAccount(username: String, pass: String, pin: String, role: String, fullName: String, region: String = "Maroodi-jeex") {
        if (_currentUser.value?.isAdminUser != true) {
            return
        }
        viewModelScope.launch {
            val newUser = User(
                username = username.trim().lowercase(),
                passwordHash = pass.trim(),
                pin = pin.trim(),
                role = role,
                fullName = fullName.trim(),
                region = region,
                isActive = true
            )
            repository.insertUser(newUser)
            repository.logAction(_currentUser.value?.username ?: "Admin", "Created user account: ${fullName} (${role}) in ${region}")
        }
    }

    fun updateSystemAccount(user: User) {
        if (_currentUser.value?.isAdminUser != true) {
            return
        }
        viewModelScope.launch {
            repository.updateUser(user)
            repository.logAction(_currentUser.value?.username ?: "Admin", "Updated user: ${user.fullName} (${user.role})")
        }
    }

    fun deleteSystemAccount(user: User) {
        if (_currentUser.value?.isAdminUser != true) {
            return
        }
        viewModelScope.launch {
            repository.deleteUser(user)
            repository.logAction(_currentUser.value?.username ?: "Admin", "Deleted user account: ${user.username}")
        }
    }

    // Report Generation Triggers
    fun triggerExportCases(context: Context, format: String) { // format = "PDF" or "CSV"
        viewModelScope.launch {
            val cacheDir = context.cacheDir
            val filename = "Legal_Aid_Cases_Report_${System.currentTimeMillis()}.${format.lowercase()}"
            val file = File(cacheDir, filename)
            val casesList = allCases.value

            if (format == "PDF") {
                ReportExporter.exportCasesToPdf(context, casesList, file)
            } else {
                ReportExporter.exportCasesToCsv(casesList, file)
            }

            exportSuccessMessage.value = if (_language.value == "Somali")
                "Warbixinta Kiisaska (${format}) waxaa lagu kaydiyay: ${file.absolutePath}"
            else
                "Cases Report (${format}) exported successfully to: ${file.absolutePath}"
            
            repository.logAction(_currentUser.value?.username ?: "System", "Exported cases report as $format")
        }
    }

    fun triggerExportBeneficiaries(context: Context, format: String) {
        viewModelScope.launch {
            val cacheDir = context.cacheDir
            val filename = "Legal_Aid_Beneficiaries_Report_${System.currentTimeMillis()}.${format.lowercase()}"
            val file = File(cacheDir, filename)
            val beneficiariesList = allBeneficiaries.value

            if (format == "PDF") {
                ReportExporter.exportBeneficiariesToPdf(context, beneficiariesList, file)
            } else {
                ReportExporter.exportBeneficiariesToCsv(beneficiariesList, file)
            }

            exportSuccessMessage.value = if (_language.value == "Somali")
                "Warbixinta Dadka Faa'iidaystay (${format}) waxaa lagu kaydiyay: ${file.absolutePath}"
            else
                "Beneficiaries Report (${format}) exported successfully to: ${file.absolutePath}"

            repository.logAction(_currentUser.value?.username ?: "System", "Exported beneficiaries list as $format")
        }
    }

    fun closeExportDialog() {
        exportSuccessMessage.value = null
    }
}

class LegalAidViewModelFactory(private val repository: LegalAidRepository) : ViewModelProvider.Factory {
    override fun <T : ViewModel> create(modelClass: Class<T>): T {
        if (modelClass.isAssignableFrom(LegalAidViewModel::class.java)) {
            @Suppress("UNCHECKED_CAST")
            return LegalAidViewModel(repository) as T
        }
        throw IllegalArgumentException("Unknown ViewModel class")
    }
}
