package com.example.data

import androidx.room.*
import kotlinx.coroutines.flow.Flow

@Dao
interface UserDao {
    @Query("SELECT * FROM users ORDER BY fullName ASC")
    fun getAllUsers(): Flow<List<User>>

    @Query("SELECT * FROM users WHERE username = :username LIMIT 1")
    suspend fun getUserByUsername(username: String): User?

    @Query("SELECT * FROM users WHERE pin = :pin LIMIT 1")
    suspend fun getUserByPin(pin: String): User?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertUser(user: User): Long

    @Update
    suspend fun updateUser(user: User)

    @Delete
    suspend fun deleteUser(user: User)

    @Query("SELECT COUNT(*) FROM users")
    suspend fun getUserCount(): Int
}

@Dao
interface BeneficiaryDao {
    @Query("SELECT * FROM beneficiaries ORDER BY dateCreated DESC")
    fun getAllBeneficiaries(): Flow<List<Beneficiary>>

    @Query("SELECT * FROM beneficiaries WHERE id = :id LIMIT 1")
    suspend fun getBeneficiaryById(id: Int): Beneficiary?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertBeneficiary(beneficiary: Beneficiary): Long

    @Update
    suspend fun updateBeneficiary(beneficiary: Beneficiary)

    @Delete
    suspend fun deleteBeneficiary(beneficiary: Beneficiary)

    @Query("SELECT COUNT(*) FROM beneficiaries")
    suspend fun getCount(): Int

    @Query("""
        SELECT * FROM beneficiaries 
        WHERE clientName LIKE :query OR sollaCaseNo LIKE :query OR clientPhone LIKE :query 
        ORDER BY dateCreated DESC
    """)
    fun searchBeneficiaries(query: String): Flow<List<Beneficiary>>
}

@Dao
interface CaseDao {
    @Query("SELECT * FROM cases ORDER BY dateOpened DESC")
    fun getAllCases(): Flow<List<LegalAidCase>>

    @Query("SELECT * FROM cases WHERE id = :id LIMIT 1")
    suspend fun getCaseById(id: Int): LegalAidCase?

    @Query("SELECT * FROM cases WHERE beneficiaryId = :beneficiaryId")
    fun getCasesForBeneficiary(beneficiaryId: Int): Flow<List<LegalAidCase>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertCase(legalCase: LegalAidCase): Long

    @Update
    suspend fun updateCase(legalCase: LegalAidCase)

    @Delete
    suspend fun deleteCase(legalCase: LegalAidCase)

    @Query("SELECT COUNT(*) FROM cases")
    suspend fun getCount(): Int

    @Query("""
        SELECT * FROM cases 
        WHERE caseNumber LIKE :query OR clientName LIKE :query OR assignedLawyerName LIKE :query OR status LIKE :query
        ORDER BY dateOpened DESC
    """)
    fun searchCases(query: String): Flow<List<LegalAidCase>>
}

@Dao
interface DocumentDao {
    @Query("SELECT * FROM documents WHERE caseId = :caseId ORDER BY uploadDate DESC")
    fun getDocumentsForCase(caseId: Int): Flow<List<CaseDocument>>

    @Query("SELECT * FROM documents ORDER BY uploadDate DESC")
    fun getAllDocuments(): Flow<List<CaseDocument>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertDocument(document: CaseDocument): Long

    @Delete
    suspend fun deleteDocument(document: CaseDocument)
}

@Dao
interface AppointmentDao {
    @Query("SELECT * FROM appointments ORDER BY appointmentDate ASC, appointmentTime ASC")
    fun getAllAppointments(): Flow<List<Appointment>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAppointment(appointment: Appointment): Long

    @Delete
    suspend fun deleteAppointment(appointment: Appointment)
}

@Dao
interface ActivityLogDao {
    @Query("SELECT * FROM activity_logs ORDER BY timestamp DESC")
    fun getAllLogs(): Flow<List<ActivityLog>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertLog(log: ActivityLog): Long

    @Query("DELETE FROM activity_logs")
    suspend fun clearLogs()
}

@Dao
interface OrgProfileDao {
    @Query("SELECT * FROM org_profile WHERE id = 1 LIMIT 1")
    fun getProfileFlow(): Flow<OrgProfile?>

    @Query("SELECT * FROM org_profile WHERE id = 1 LIMIT 1")
    suspend fun getProfile(): OrgProfile?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertOrUpdateProfile(profile: OrgProfile): Long
}
