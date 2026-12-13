package com.example.data

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "users")
data class User(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val username: String,
    val passwordHash: String, // simple passcode-based
    val pin: String,          // fast PIN login
    val role: String,         // Administrators, Hq users, Regions lawyers, Paralegals at Regions, Justice promoters at Regions
    val fullName: String,
    val organization: String = "Somaliland Lawyers Association (SOLLA)",
    val region: String = "Maroodi-jeex", // Regional Assignment: Awdal, Gabiley, Maroodi-jeex, Togdheer, Saaxil, Sanaag
    val isActive: Boolean = true
)

val User.isAdminUser: Boolean
    get() = role == "Administrator" || role == "Administrators"

val User.isHqUser: Boolean
    get() = role == "Hq users" || role == "hq-registrars" || role == "hq-registrar" || role == "Management"

val User.isRegionsLawyer: Boolean
    get() = role == "Legal Aid Lawyer" || role == "Regions lawyers" || role == "Region lawyer"

val User.isParalegalUser: Boolean
    get() = role == "Paralegal" || role == "Paralegals at Regions" || role == "Paralegal at Regions"

val User.isPromoterUser: Boolean
    get() = role == "Justice Promoter" || role == "Justice promoters at Regions" || role == "Justice promoter at Regions"

@Entity(tableName = "beneficiaries")
data class Beneficiary(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val sollaCaseNo: String,             // Auto-generated like "SOLLA-B-2026-0001"
    val clientName: String,
    val clientAddress: String,
    val clientPhone: String,
    val gender: String,                  // Male, Female
    val region: String,                  // Awdal, Gabiley, Maroodi-jeex, Togdheer, Saaxil, Sanaag
    val caseType: String,                // Civil, Criminal
    val courtLevel: String,              // District Court, Regional Court, Court of Appeal, Supreme Court
    val receivedMonth: String,           // e.g. "January", "February" ...
    val status: String,                  // Ongoing, Opening, Pending, Completed
    val beneficiaryType: String,         // e.g. "Child", "IDP / Refugee", "Prisoner", "Women", "Other"
    val submittedBy: String,             // username
    val dateCreated: Long = System.currentTimeMillis()
)

@Entity(tableName = "cases")
data class LegalAidCase(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val caseNumber: String,              // Auto-generated "SOLLA-C-2026-0001"
    val beneficiaryId: Int,
    val clientName: String,
    val caseCategory: String,            // Family Law, Criminal Law, Civil Law, Land Disputes, Labour Law, Human Rights, Child Protection, Gender-Based Violence, Other
    val description: String,
    val dateOpened: String,              // YYYY-MM-DD
    val assignedLawyerName: String,      // Lawyer name
    val status: String,                  // Ongoing, Opening, Pending, Completed
    val hearingDates: String,            // Semicolon-separated string of dates
    val caseNotes: String,               // Appendable journal / notes
    val outcome: String = "Pending",     // Won, Settled, Lost, Pending, Dismissed, Appealed
    val dateClosed: String? = null,      // YYYY-MM-DD or null
    val submittedBy: String = "admin"    // Username of whoever registered this case
)

@Entity(tableName = "documents")
data class CaseDocument(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val caseId: Int,
    val fileName: String,
    val fileType: String,                // PDF, Word, Image
    val filePath: String,                // Simulated URL/file uri
    val uploadDate: String,              // YYYY-MM-DD
    val category: String                 // Pleadings, Evidence, ID Document, Court Decision, Power of Attorney, Other
)

@Entity(tableName = "appointments")
data class Appointment(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val caseId: Int? = null,
    val clientName: String,
    val title: String,
    val appointmentDate: String,         // YYYY-MM-DD
    val appointmentTime: String,         // HH:MM
    val type: String,                    // Client Meeting, Court Hearing, Other
    val notes: String
)

@Entity(tableName = "activity_logs")
data class ActivityLog(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val username: String,
    val action: String,
    val timestamp: Long = System.currentTimeMillis()
)

@Entity(tableName = "org_profile")
data class OrgProfile(
    @PrimaryKey val id: Int = 1,
    val orgName: String = "Somaliland Lawyers Association (SOLLA)",
    val email: String = "info@solla.org",
    val phone: String = "+252 63 4424363",
    val address: String = "Main Street, Hargeisa, Somaliland",
    val defaultLanguage: String = "English" // English or Somali
)
