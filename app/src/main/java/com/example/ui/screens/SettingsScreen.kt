package com.example.ui.screens

import android.content.Context
import androidx.compose.ui.platform.LocalContext
import com.example.util.BiometricHelper
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.*
import com.example.ui.LegalAidViewModel
import com.example.util.TranslationHelper
import java.text.SimpleDateFormat
import java.util.*

@Composable
fun SettingsScreen(viewModel: LegalAidViewModel) {
    val lang by viewModel.language.collectAsState()
    val isDark by viewModel.darkMode.collectAsState()
    val orgProfileState by viewModel.orgProfile.collectAsState()
    val logs by viewModel.activityLogs.collectAsState()
    val currentUserState by viewModel.currentUser.collectAsState()

    val isAdmin = currentUserState?.isAdminUser == true
    val allUsers by viewModel.allUsers.collectAsState()

    // Edit profile states
    var orgName by remember { mutableStateOf(orgProfileState?.orgName ?: "Somaliland Lawyers Association (SOLLA)") }
    var email by remember { mutableStateOf(orgProfileState?.email ?: "info@solla.org") }
    var phone by remember { mutableStateOf(orgProfileState?.phone ?: "+252 63 XXXXXXX") }
    var address by remember { mutableStateOf(orgProfileState?.address ?: "Hargeisa, Somaliland") }

    // Admin new user states
    var newUsername by remember { mutableStateOf("") }
    var newPassword by remember { mutableStateOf("") }
    var newPin by remember { mutableStateOf("") }
    var newRole by remember { mutableStateOf("Regions lawyers") }
    var newRegion by remember { mutableStateOf("Maroodi-jeex") }
    var newFullName by remember { mutableStateOf("") }

    var userSuccessAlert by remember { mutableStateOf(false) }
    var userEditingTarget by remember { mutableStateOf<com.example.data.User?>(null) }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        // Settings Header Title
        Column {
            Text(
                text = TranslationHelper.get("settings", lang),
                fontSize = 20.sp,
                fontWeight = FontWeight.Black,
                color = MaterialTheme.colorScheme.primary
            )
            Text(
                text = "Manage system preferences, language options, and user access records",
                fontSize = 11.sp,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }

        // BILINGUAL LANGUAGE SELECTOR CARD
        Card(
            shape = RoundedCornerShape(16.dp),
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
        ) {
            Column(modifier = Modifier.padding(16.dp)) {
                Text(
                    text = "System Language Selection",
                    fontWeight = FontWeight.Bold,
                    fontSize = 14.sp
                )
                Spacer(modifier = Modifier.height(10.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Button(
                        onClick = { viewModel.setLanguage("English") },
                        colors = ButtonDefaults.buttonColors(
                            containerColor = if (lang == "English") MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.secondaryContainer
                        ),
                        modifier = Modifier.weight(1f).testTag("lang_en_btn"),
                        shape = RoundedCornerShape(10.dp)
                    ) {
                        Text("English", fontWeight = FontWeight.Bold)
                    }

                    Button(
                        onClick = { viewModel.setLanguage("Somali") },
                        colors = ButtonDefaults.buttonColors(
                            containerColor = if (lang == "Somali") MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.secondaryContainer
                        ),
                        modifier = Modifier.weight(1f).testTag("lang_so_btn"),
                        shape = RoundedCornerShape(10.dp)
                    ) {
                        Text("Somali (Af-Soomaali)", fontWeight = FontWeight.Bold)
                    }
                }
            }
        }

        // DOCK SYSTEM DARK LIGHT THEME
        Card(
            shape = RoundedCornerShape(16.dp),
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(16.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column {
                    Text(text = "Visual Interface Preference", fontWeight = FontWeight.Bold, fontSize = 14.sp)
                    Text(text = if (isDark) "Active Theme: Dark Atmosphere" else "Active Theme: Crisp Light Mode", fontSize = 11.sp, color = Color.Gray)
                }

                Switch(
                    checked = isDark,
                    onCheckedChange = { viewModel.setDarkMode(it) },
                    thumbContent = {
                        Icon(
                            imageVector = if (isDark) Icons.Default.DarkMode else Icons.Default.LightMode,
                            contentDescription = "Theme switcher",
                            modifier = Modifier.size(SwitchDefaults.IconSize)
                        )
                    },
                    modifier = Modifier.testTag("dark_mode_switch")
                )
            }
        }

        // BIOMETRIC AUTHENTICATION MULTI-FACTOR PREFERENCES
        val context = LocalContext.current
        val sharedPrefs = remember { context.getSharedPreferences("solla_prefs", Context.MODE_PRIVATE) }
        val username = currentUserState?.username ?: ""
        var isBiometricEnabled by remember(username) {
            mutableStateOf(sharedPrefs.getBoolean("biometric_enabled_$username", false))
        }
        val isHardwareAvailable = remember { BiometricHelper.isBiometricAvailable(context) }

        Card(
            shape = RoundedCornerShape(16.dp),
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(16.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(modifier = Modifier.weight(1f).padding(end = 12.dp)) {
                    Text(
                        text = TranslationHelper.get("biometric_security", lang),
                        fontWeight = FontWeight.Bold,
                        fontSize = 14.sp
                    )
                    Text(
                        text = TranslationHelper.get("biometric_desc", lang),
                        fontSize = 11.sp,
                        color = Color.Gray
                    )
                    if (!isHardwareAvailable) {
                        Text(
                            text = "(Hardware sensor not enrolled/detected — simulator enabled for testing)",
                            fontSize = 10.sp,
                            color = MaterialTheme.colorScheme.error,
                            fontWeight = FontWeight.SemiBold,
                            modifier = Modifier.padding(top = 2.dp)
                        )
                    }
                }

                Switch(
                    checked = isBiometricEnabled,
                    onCheckedChange = { isChecked ->
                        isBiometricEnabled = isChecked
                        sharedPrefs.edit().putBoolean("biometric_enabled_$username", isChecked).apply()
                        viewModel.logUserAction(
                            if (isChecked) "Enabled Biometric Log-In Security Preference"
                            else "Disabled Biometric Log-In Security Preference"
                        )
                    },
                    thumbContent = {
                        Icon(
                            imageVector = if (isBiometricEnabled) Icons.Default.Fingerprint else Icons.Default.LockOpen,
                            contentDescription = "Biometric Toggle",
                            modifier = Modifier.size(SwitchDefaults.IconSize)
                        )
                    },
                    modifier = Modifier.testTag("biometric_mode_switch")
                )
            }
        }

        // PHYSICAL ORGANIZATION PROFILE
        Card(
            shape = RoundedCornerShape(16.dp),
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
        ) {
            Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Text(
                    text = TranslationHelper.get("org_profile", lang),
                    fontWeight = FontWeight.Bold,
                    fontSize = 14.sp,
                    color = MaterialTheme.colorScheme.primary
                )

                OutlinedTextField(
                    value = orgName,
                    onValueChange = { orgName = it },
                    label = { Text("Association Branch Title") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )

                OutlinedTextField(
                    value = email,
                    onValueChange = { email = it },
                    label = { Text("Emergency Response Contact Email") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )

                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                    OutlinedTextField(
                        value = phone,
                        onValueChange = { phone = it },
                        label = { Text("Phone") },
                        singleLine = true,
                        modifier = Modifier.weight(1.2f)
                    )

                    OutlinedTextField(
                        value = address,
                        onValueChange = { address = it },
                        label = { Text("Main HQ Address") },
                        singleLine = true,
                        modifier = Modifier.weight(1f)
                    )
                }

                Button(
                    onClick = { viewModel.updateProfile(orgName, email, phone, address) },
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier.align(Alignment.End).testTag("save_profile_btn")
                ) {
                    Icon(Icons.Default.Save, contentDescription = null)
                    Spacer(modifier = Modifier.width(4.dp))
                    Text(TranslationHelper.get("update", lang))
                }
            }
        }

        // ROLE-BASED ADMIN ACTION: REGISTER NEW LOCAL COUNSEL SYSTEM USERS
        if (isAdmin) {
            Card(
                shape = RoundedCornerShape(16.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f))
            ) {
                Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Text(
                        text = TranslationHelper.get("create_account", lang),
                        fontWeight = FontWeight.Black,
                        fontSize = 15.sp,
                        color = MaterialTheme.colorScheme.primary
                    )
                    Text("Provision secure logins for additional staff and associates", fontSize = 11.sp, color = Color.Gray)

                    OutlinedTextField(
                        value = newFullName,
                        onValueChange = { newFullName = it },
                        label = { Text(TranslationHelper.get("full_name", lang)) },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth()
                    )

                    OutlinedTextField(
                        value = newUsername,
                        onValueChange = { newUsername = it },
                        label = { Text(TranslationHelper.get("username", lang)) },
                        trailingIcon = {
                            if (newFullName.isNotBlank()) {
                                IconButton(
                                    onClick = {
                                        val parts = newFullName.trim().lowercase().split("\\s+".toRegex())
                                        newUsername = if (parts.size >= 2) {
                                            "${parts[0]}.${parts[1]}"
                                        } else if (parts.isNotEmpty()) {
                                            parts[0]
                                        } else {
                                            "user"
                                        }
                                    }
                                ) {
                                    Icon(
                                        imageVector = Icons.Default.Refresh,
                                        contentDescription = "Auto-generate Username",
                                        tint = MaterialTheme.colorScheme.primary
                                    )
                                }
                            }
                        },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth()
                    )

                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                        OutlinedTextField(
                            value = newPassword,
                            onValueChange = { newPassword = it },
                            label = { Text(TranslationHelper.get("password", lang)) },
                            singleLine = true,
                            modifier = Modifier.weight(1.2f)
                        )

                        OutlinedTextField(
                            value = newPin,
                            onValueChange = { input ->
                                if (input.all { it.isDigit() } && input.length <= 4) {
                                    newPin = input
                                }
                            },
                            label = { Text(TranslationHelper.get("pin_code", lang)) },
                            trailingIcon = {
                                IconButton(
                                    onClick = {
                                        newPin = (1000..9999).random().toString()
                                    }
                                ) {
                                    Icon(
                                        imageVector = Icons.Default.Refresh,
                                        contentDescription = "Generate PIN",
                                        tint = MaterialTheme.colorScheme.primary
                                    )
                                }
                            },
                            singleLine = true,
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                            modifier = Modifier.weight(1f)
                        )
                    }

                    LabelledSpinner(
                        label = TranslationHelper.get("role", lang),
                        options = listOf("Administrators", "Hq users", "Regions lawyers", "Paralegals at Regions", "Justice promoters at Regions"),
                        selected = newRole,
                        onSelect = { newRole = it }
                    )

                    LabelledSpinner(
                        label = "Assigned Region / Office",
                        options = listOf("Awdal", "Gabiley", "Maroodi-jeex", "Togdheer", "Saaxil", "Sanaag"),
                        selected = newRegion,
                        onSelect = { newRegion = it }
                    )

                    Button(
                        onClick = {
                            if (newUsername.isNotBlank() && newPassword.isNotBlank()) {
                                viewModel.createSystemAccount(newUsername, newPassword, newPin, newRole, newFullName, newRegion)
                                newFullName = ""
                                newUsername = ""
                                newPassword = ""
                                newPin = ""
                                userSuccessAlert = true
                            }
                        },
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier.fillMaxWidth().testTag("admin_save_user_btn"),
                        enabled = newUsername.isNotBlank() && newPassword.isNotBlank() && newPin.isNotBlank() && newFullName.isNotBlank()
                    ) {
                        Icon(Icons.Default.GroupAdd, contentDescription = null)
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(TranslationHelper.get("create", lang), fontWeight = FontWeight.Bold)
                    }

                    if (userSuccessAlert) {
                        Text("Staff profile created successfully!", color = Color(0xFF2E7D32), fontWeight = FontWeight.Bold, fontSize = 12.sp, textAlign = TextAlign.Center, modifier = Modifier.fillMaxWidth())
                    }
                }
            }

            Spacer(modifier = Modifier.height(8.dp))

            // STAFF & ASSOCIATES MANAGEMENT SECTION
            Card(
                shape = RoundedCornerShape(16.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
            ) {
                Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Text(
                        text = "Staff & Associates Management",
                        fontWeight = FontWeight.Black,
                        fontSize = 15.sp,
                        color = MaterialTheme.colorScheme.primary
                    )
                    Text("De-provision, edit status, or audit system login accounts, regions and authority rights.", fontSize = 11.sp, color = Color.Gray)

                    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        for (user in allUsers) {
                            Card(
                                shape = RoundedCornerShape(12.dp),
                                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.3f)),
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Row(
                                    modifier = Modifier.padding(12.dp).fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Column(modifier = Modifier.weight(1f)) {
                                        Text(user.fullName, fontWeight = FontWeight.Bold, fontSize = 13.sp)
                                        Text("@${user.username} • ${user.role}", fontSize = 11.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                        Text("Region: ${user.region}", fontSize = 11.sp, fontWeight = FontWeight.SemiBold, color = MaterialTheme.colorScheme.secondary)
                                        Text(
                                            text = if (user.isActive) "Active Status" else "Inactive Status",
                                            fontSize = 10.sp,
                                            fontWeight = FontWeight.Bold,
                                            color = if (user.isActive) Color(0xFF2E7D32) else Color(0xFFC62828)
                                        )
                                    }
                                    
                                    Row(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                                        IconButton(onClick = { userEditingTarget = user }) {
                                            Icon(Icons.Default.Edit, contentDescription = "Edit User Settings", tint = MaterialTheme.colorScheme.primary, modifier = Modifier.size(20.dp))
                                        }
                                        if (user.username != (currentUserState?.username ?: "")) {
                                            IconButton(onClick = { viewModel.deleteSystemAccount(user) }) {
                                                Icon(Icons.Default.Delete, contentDescription = "Delete User", tint = MaterialTheme.colorScheme.error, modifier = Modifier.size(20.dp))
                                            }
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }

        if (userEditingTarget != null) {
            val target = userEditingTarget!!
            var editFullName by remember(target) { mutableStateOf(target.fullName) }
            var editPassword by remember(target) { mutableStateOf(target.passwordHash) }
            var editPin by remember(target) { mutableStateOf(target.pin) }
            var editRole by remember(target) { mutableStateOf(target.role) }
            var editRegion by remember(target) { mutableStateOf(target.region) }
            var editIsActive by remember(target) { mutableStateOf(target.isActive) }

            AlertDialog(
                onDismissRequest = { userEditingTarget = null },
                title = { Text("Edit Staff Member Account", fontWeight = FontWeight.Bold, fontSize = 16.sp) },
                text = {
                    Column(verticalArrangement = Arrangement.spacedBy(10.dp), modifier = Modifier.fillMaxWidth()) {
                        OutlinedTextField(
                            value = editFullName,
                            onValueChange = { editFullName = it },
                            label = { Text("Full Name") },
                            singleLine = true,
                            modifier = Modifier.fillMaxWidth()
                        )

                        OutlinedTextField(
                            value = editPassword,
                            onValueChange = { editPassword = it },
                            label = { Text("Password/Passcode") },
                            singleLine = true,
                            modifier = Modifier.fillMaxWidth()
                        )

                        OutlinedTextField(
                            value = editPin,
                            onValueChange = { input ->
                                if (input.all { it.isDigit() } && input.length <= 4) {
                                    editPin = input
                                }
                            },
                            label = { Text("Quick Login PIN") },
                            trailingIcon = {
                                IconButton(
                                    onClick = {
                                        editPin = (1000..9999).random().toString()
                                    }
                                ) {
                                    Icon(
                                        imageVector = Icons.Default.Refresh,
                                        contentDescription = "Generate PIN",
                                        tint = MaterialTheme.colorScheme.primary
                                    )
                                }
                            },
                            singleLine = true,
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                            modifier = Modifier.fillMaxWidth()
                        )

                        LabelledSpinner(
                            label = "System Role / Authorization Level",
                            options = listOf("Administrators", "Hq users", "Regions lawyers", "Paralegals at Regions", "Justice promoters at Regions"),
                            selected = editRole,
                            onSelect = { editRole = it }
                        )

                        LabelledSpinner(
                            label = "Assigned Region / Office",
                            options = listOf("Awdal", "Gabiley", "Maroodi-jeex", "Togdheer", "Saaxil", "Sanaag"),
                            selected = editRegion,
                            onSelect = { editRegion = it }
                        )

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text("Account Active Status", fontSize = 13.sp, fontWeight = FontWeight.Medium)
                            Switch(
                                checked = editIsActive,
                                onCheckedChange = { editIsActive = it }
                            )
                        }
                    }
                },
                confirmButton = {
                    Button(
                        onClick = {
                            val updated = target.copy(
                                fullName = editFullName.trim(),
                                passwordHash = editPassword.trim(),
                                pin = editPin.trim(),
                                role = editRole,
                                region = editRegion,
                                isActive = editIsActive
                            )
                            viewModel.updateSystemAccount(updated)
                            userEditingTarget = null
                        },
                        enabled = editFullName.isNotBlank() && editPassword.isNotBlank() && editPin.isNotBlank()
                    ) {
                        Text("Save Changes")
                    }
                },
                dismissButton = {
                    TextButton(onClick = { userEditingTarget = null }) {
                        Text("Cancel")
                    }
                }
            )
        }

        // AUDITING SECURITY TRAIL SYSTEM LOGS (Card logs)
        Card(
            shape = RoundedCornerShape(16.dp),
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
        ) {
            Column(modifier = Modifier.padding(16.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = TranslationHelper.get("audit_trail", lang),
                        fontWeight = FontWeight.Bold,
                        fontSize = 14.sp,
                        color = MaterialTheme.colorScheme.primary
                    )

                    if (isAdmin) {
                        IconButton(onClick = { viewModel.resetActivityLogs() }) {
                            Icon(Icons.Default.LayersClear, contentDescription = "Clear logs table", tint = MaterialTheme.colorScheme.error)
                        }
                    }
                }
                Spacer(modifier = Modifier.height(10.dp))

                Box(modifier = Modifier.heightIn(max = 240.dp)) {
                    if (logs.isEmpty()) {
                        Text("No audit log traces found.", fontSize = 11.sp, color = Color.Gray, modifier = Modifier.padding(vertical = 12.dp))
                    } else {
                        Column(modifier = Modifier.verticalScroll(rememberScrollState())) {
                            for (log in logs) {
                                val dateStr = SimpleDateFormat("HH:mm:ss", Locale.US).format(Date(log.timestamp))
                                Column(modifier = Modifier.fillMaxWidth().padding(vertical = 4.dp)) {
                                    Row(horizontalArrangement = Arrangement.SpaceBetween, modifier = Modifier.fillMaxWidth()) {
                                        Text(log.username, fontWeight = FontWeight.Bold, fontSize = 11.sp, color = MaterialTheme.colorScheme.secondary)
                                        Text(dateStr, fontSize = 9.sp, color = Color.Gray)
                                    }
                                    Text(log.action, fontSize = 11.sp, color = MaterialTheme.colorScheme.onSurface)
                                    HorizontalDivider(color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.05f))
                                }
                            }
                        }
                    }
                }
            }
        }

        Spacer(modifier = Modifier.height(24.dp))
    }
}
