package com.example.ui.screens

import android.content.Context
import androidx.compose.ui.platform.LocalContext
import com.example.util.BiometricHelper
import com.example.util.findActivity
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.ui.LegalAidViewModel
import com.example.util.TranslationHelper

@Composable
fun AuthScreen(viewModel: LegalAidViewModel) {
    val currentScreen by viewModel.currentScreen.collectAsState()
    val lang by viewModel.language.collectAsState()
    val currentUserState by viewModel.currentUser.collectAsState()

    val context = LocalContext.current
    val sharedPrefs = remember { context.getSharedPreferences("solla_prefs", Context.MODE_PRIVATE) }
    var lastUser by remember { mutableStateOf(sharedPrefs.getString("last_logged_in_user", "") ?: "") }

    var showSimulatedBiometric by remember { mutableStateOf(false) }
    var biometricTargetUser by remember { mutableStateOf("") }

    // Save the last user when any login succeeds
    LaunchedEffect(currentUserState) {
        currentUserState?.username?.let { name ->
            if (name.isNotBlank()) {
                sharedPrefs.edit().putString("last_logged_in_user", name).apply()
                lastUser = name
            }
        }
    }

    // Auto-trigger biometric login on screen display if enabled
    LaunchedEffect(currentScreen) {
        if ((currentScreen == "login" || currentScreen == "pinsignin") && lastUser.isNotBlank()) {
            val enabled = sharedPrefs.getBoolean("biometric_enabled_$lastUser", false)
            if (enabled) {
                biometricTargetUser = lastUser
                if (BiometricHelper.isBiometricAvailable(context)) {
                    val activity = context.findActivity()
                    if (activity != null) {
                        BiometricHelper.showBiometricPrompt(
                            activity = activity,
                            title = TranslationHelper.get("prompt_biometric_title", lang),
                            subtitle = TranslationHelper.get("prompt_biometric_subtitle", lang),
                            onSuccess = {
                                viewModel.loginWithBiometrics(lastUser)
                            },
                            onError = {
                                showSimulatedBiometric = true
                            }
                        )
                    } else {
                        showSimulatedBiometric = true
                    }
                } else {
                    showSimulatedBiometric = true
                }
            }
        }
    }

    // Helper lambda to relaunch biometric scan
    val requestBiometrics: (String) -> Unit = { targetUser ->
        if (targetUser.isNotBlank()) {
            biometricTargetUser = targetUser
            if (BiometricHelper.isBiometricAvailable(context)) {
                val activity = context.findActivity()
                if (activity != null) {
                    BiometricHelper.showBiometricPrompt(
                        activity = activity,
                        title = TranslationHelper.get("prompt_biometric_title", lang),
                        subtitle = TranslationHelper.get("prompt_biometric_subtitle", lang),
                        onSuccess = {
                            viewModel.loginWithBiometrics(targetUser)
                        },
                        onError = {
                            showSimulatedBiometric = true
                        }
                    )
                } else {
                    showSimulatedBiometric = true
                }
            } else {
                showSimulatedBiometric = true
            }
        }
    }

    if (showSimulatedBiometric && biometricTargetUser.isNotBlank()) {
        SimulatedBiometricDialog(
            lang = lang,
            username = biometricTargetUser,
            onSuccess = {
                viewModel.loginWithBiometrics(biometricTargetUser)
            },
            onDismiss = {
                showSimulatedBiometric = false
            }
        )
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(
                Brush.verticalGradient(
                    colors = listOf(
                        MaterialTheme.colorScheme.primary.copy(alpha = 0.08f),
                        MaterialTheme.colorScheme.background
                    )
                )
            )
            .padding(16.dp),
        contentAlignment = Alignment.Center
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth(0.95f)
                .wrapContentHeight(),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            // Logo / Scales of Justice Icon representation
            Icon(
                imageVector = Icons.Default.Balance,
                contentDescription = "Justice Scales logo",
                tint = MaterialTheme.colorScheme.primary,
                modifier = Modifier
                    .size(80.dp)
                    .background(
                        MaterialTheme.colorScheme.primary.copy(alpha = 0.12f),
                        CircleShape
                    )
                    .padding(16.dp)
            )

            Spacer(modifier = Modifier.height(12.dp))

            Text(
                text = "SOLLA",
                fontSize = 24.sp,
                fontWeight = FontWeight.Black,
                color = MaterialTheme.colorScheme.primary,
                letterSpacing = 2.sp
            )

            Text(
                text = TranslationHelper.get("app_name", lang),
                fontSize = 14.sp,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.secondary,
                textAlign = TextAlign.Center,
                modifier = Modifier.padding(horizontal = 8.dp)
            )

            Spacer(modifier = Modifier.height(24.dp))

            val biometricEnabled = lastUser.isNotBlank() && sharedPrefs.getBoolean("biometric_enabled_$lastUser", false)

            when (currentScreen) {
                "login" -> PasswordLogin(
                    viewModel = viewModel,
                    lastUser = lastUser,
                    isBiometricEnabled = biometricEnabled,
                    onBiometricClick = { requestBiometrics(lastUser) }
                )
                "pinsignin" -> PinLogin(
                    viewModel = viewModel,
                    lastUser = lastUser,
                    isBiometricEnabled = biometricEnabled,
                    onBiometricClick = { requestBiometrics(lastUser) }
                )
                "forgotpassword" -> ForgotPasswordRecovery(viewModel)
            }
        }
    }
}

@Composable
fun SimulatedBiometricDialog(
    lang: String,
    username: String,
    onSuccess: () -> Unit,
    onDismiss: () -> Unit
) {
    AlertDialog(
        onDismissRequest = onDismiss,
        confirmButton = {
            Button(
                onClick = {
                    onSuccess()
                    onDismiss()
                }
            ) {
                Text(if (lang == "Somali") "Xaqiiji" else "Simulate Scan Success")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text(TranslationHelper.get("cancel", lang))
            }
        },
        title = {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Icon(
                    imageVector = Icons.Default.Fingerprint,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.primary,
                    modifier = Modifier.size(28.dp)
                )
                Text(TranslationHelper.get("prompt_biometric_title", lang), fontWeight = FontWeight.Bold, fontSize = 16.sp)
            }
        },
        text = {
            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                modifier = Modifier.fillMaxWidth().padding(vertical = 12.dp)
            ) {
                Text(
                    text = "${TranslationHelper.get("prompt_biometric_subtitle", lang)}\n(User: $username)",
                    textAlign = TextAlign.Center,
                    fontSize = 13.sp,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                Spacer(modifier = Modifier.height(16.dp))
                // Visual touch point
                Box(
                    contentAlignment = Alignment.Center,
                    modifier = Modifier
                        .size(72.dp)
                        .background(MaterialTheme.colorScheme.primary.copy(alpha = 0.08f), CircleShape)
                        .border(1.dp, MaterialTheme.colorScheme.primary.copy(alpha = 0.5f), CircleShape)
                        .clickable {
                            onSuccess()
                            onDismiss()
                        }
                ) {
                    Icon(
                        imageVector = Icons.Default.Fingerprint,
                        contentDescription = "Simulate Scan",
                        tint = MaterialTheme.colorScheme.primary,
                        modifier = Modifier.size(36.dp)
                    )
                }
                Spacer(modifier = Modifier.height(12.dp))
                Text(
                    text = if (lang == "Somali") "Taabo sumadda farta si aad u xaqiijiso" else "Tap the fingerprint icon to authenticate",
                    fontSize = 11.sp,
                    color = Color.Gray,
                    textAlign = TextAlign.Center
                )
            }
        }
    )
}

@Composable
fun PasswordLogin(
    viewModel: LegalAidViewModel,
    lastUser: String,
    isBiometricEnabled: Boolean,
    onBiometricClick: () -> Unit
) {
    val lang by viewModel.language.collectAsState()
    val error by viewModel.loginError.collectAsState()

    var username by remember { mutableStateOf(lastUser) }
    var password by remember { mutableStateOf("") }

    Card(
        shape = RoundedCornerShape(24.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        elevation = CardDefaults.cardElevation(defaultElevation = 6.dp),
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(
            modifier = Modifier.padding(24.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text(
                text = TranslationHelper.get("password_login", lang),
                fontSize = 18.sp,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.onSurface
            )

            Spacer(modifier = Modifier.height(16.dp))

            OutlinedTextField(
                value = username,
                onValueChange = { username = it },
                label = { Text(TranslationHelper.get("username", lang)) },
                leadingIcon = { Icon(Icons.Default.Person, contentDescription = "User") },
                singleLine = true,
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("username_input")
            )

            Spacer(modifier = Modifier.height(12.dp))

            OutlinedTextField(
                value = password,
                onValueChange = { password = it },
                label = { Text(TranslationHelper.get("password", lang)) },
                leadingIcon = { Icon(Icons.Default.Lock, contentDescription = "Password") },
                visualTransformation = PasswordVisualTransformation(),
                singleLine = true,
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("password_input")
            )

            error?.let {
                Spacer(modifier = Modifier.height(8.dp))
                Text(
                    text = it,
                    color = MaterialTheme.colorScheme.error,
                    fontSize = 12.sp,
                    textAlign = TextAlign.Center,
                    fontWeight = FontWeight.SemiBold
                )
            }

            Spacer(modifier = Modifier.height(16.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Button(
                    onClick = { viewModel.loginWithPassword(username, password) },
                    modifier = Modifier
                        .weight(1f)
                        .height(50.dp)
                        .testTag("submit_button"),
                    shape = RoundedCornerShape(12.dp)
                ) {
                    Text(TranslationHelper.get("sign_in", lang), fontWeight = FontWeight.Bold)
                }

                if (isBiometricEnabled) {
                    FilledIconButton(
                        onClick = onBiometricClick,
                        modifier = Modifier
                            .size(50.dp)
                            .testTag("biometric_login_btn"),
                        shape = RoundedCornerShape(12.dp),
                        colors = IconButtonDefaults.filledIconButtonColors(
                            containerColor = MaterialTheme.colorScheme.primaryContainer,
                            contentColor = MaterialTheme.colorScheme.onPrimaryContainer
                        )
                    ) {
                        Icon(
                            imageVector = Icons.Default.Fingerprint,
                            contentDescription = TranslationHelper.get("use_biometric", lang),
                            modifier = Modifier.size(28.dp)
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(16.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = TranslationHelper.get("pin_login", lang),
                    color = MaterialTheme.colorScheme.primary,
                    fontWeight = FontWeight.Bold,
                    fontSize = 13.sp,
                    modifier = Modifier
                        .clickable { viewModel.setScreen("pinsignin") }
                        .padding(4.dp)
                )

                Text(
                    text = TranslationHelper.get("forgot_password", lang),
                    color = MaterialTheme.colorScheme.secondary,
                    fontWeight = FontWeight.Bold,
                    fontSize = 13.sp,
                    modifier = Modifier
                        .clickable { viewModel.setScreen("forgotpassword") }
                        .padding(4.dp)
                )
            }
        }
    }

    Spacer(modifier = Modifier.height(24.dp))
    // Help notes showing test credentials
    DemoAccountsCard(lang)
}

@Composable
fun PinLogin(
    viewModel: LegalAidViewModel,
    lastUser: String,
    isBiometricEnabled: Boolean,
    onBiometricClick: () -> Unit
) {
    val lang by viewModel.language.collectAsState()
    val error by viewModel.loginError.collectAsState()

    var pinText by remember { mutableStateOf("") }

    Card(
        shape = RoundedCornerShape(24.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        elevation = CardDefaults.cardElevation(defaultElevation = 6.dp),
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(
            modifier = Modifier.padding(24.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text(
                text = TranslationHelper.get("pin_login", lang),
                fontSize = 18.sp,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.onSurface
            )

            Spacer(modifier = Modifier.height(8.dp))

            Text(
                text = TranslationHelper.get("enter_pin", lang),
                fontSize = 12.sp,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                textAlign = TextAlign.Center
            )

            Spacer(modifier = Modifier.height(16.dp))

            // Display PIN dots representation
            Row(
                horizontalArrangement = Arrangement.spacedBy(16.dp, Alignment.CenterHorizontally),
                modifier = Modifier.fillMaxWidth()
            ) {
                for (i in 0 until 4) {
                    val filled = i < pinText.length
                    Box(
                        modifier = Modifier
                            .size(16.dp)
                            .clip(CircleShape)
                            .background(
                                if (filled) MaterialTheme.colorScheme.primary
                                else MaterialTheme.colorScheme.primary.copy(alpha = 0.2f)
                            )
                            .border(
                                width = 1.dp,
                                color = MaterialTheme.colorScheme.primary,
                                shape = CircleShape
                            )
                    )
                }
            }

            error?.let {
                Spacer(modifier = Modifier.height(12.dp))
                Text(
                    text = it,
                    color = MaterialTheme.colorScheme.error,
                    fontSize = 12.sp,
                    textAlign = TextAlign.Center,
                    fontWeight = FontWeight.SemiBold
                )
            }

            Spacer(modifier = Modifier.height(24.dp))

            // Custom PIN numeric keypad for fast responsive entry
            PinKeypad(
                isBiometricEnabled = isBiometricEnabled,
                onBiometricClick = onBiometricClick,
                onKey = { digit ->
                    if (pinText.length < 4) {
                        pinText += digit
                        if (pinText.length == 4) {
                            viewModel.loginWithPin(pinText)
                        }
                    }
                },
                onBackspace = {
                    if (pinText.isNotEmpty()) {
                        pinText = pinText.dropLast(1)
                    }
                }
            )

            Spacer(modifier = Modifier.height(16.dp))

            Text(
                text = TranslationHelper.get("password_login", lang),
                color = MaterialTheme.colorScheme.primary,
                fontWeight = FontWeight.Bold,
                fontSize = 13.sp,
                modifier = Modifier
                    .clickable { viewModel.setScreen("login") }
                    .padding(8.dp)
            )
        }
    }

    Spacer(modifier = Modifier.height(24.dp))
    DemoAccountsCard(lang)
}

@Composable
fun ForgotPasswordRecovery(viewModel: LegalAidViewModel) {
    val lang by viewModel.language.collectAsState()
    val error by viewModel.loginError.collectAsState()

    var username by remember { mutableStateOf("") }
    var pin by remember { mutableStateOf("") }
    var newPassword by remember { mutableStateOf("") }

    Card(
        shape = RoundedCornerShape(24.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        elevation = CardDefaults.cardElevation(defaultElevation = 6.dp),
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(
            modifier = Modifier.padding(24.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text(
                text = TranslationHelper.get("forgot_password", lang),
                fontSize = 18.sp,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.onSurface
            )

            Spacer(modifier = Modifier.height(12.dp))

            OutlinedTextField(
                value = username,
                onValueChange = { username = it },
                label = { Text(TranslationHelper.get("username", lang)) },
                leadingIcon = { Icon(Icons.Default.Person, contentDescription = "User") },
                singleLine = true,
                modifier = Modifier.fillMaxWidth()
            )

            Spacer(modifier = Modifier.height(8.dp))

            OutlinedTextField(
                value = pin,
                onValueChange = { pin = it },
                label = { Text(TranslationHelper.get("pin_code", lang)) },
                leadingIcon = { Icon(Icons.Default.VpnKey, contentDescription = "PIN") },
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                singleLine = true,
                modifier = Modifier.fillMaxWidth()
            )

            Spacer(modifier = Modifier.height(8.dp))

            OutlinedTextField(
                value = newPassword,
                onValueChange = { newPassword = it },
                label = { Text(TranslationHelper.get("password", lang) + " (New)") },
                leadingIcon = { Icon(Icons.Default.LockReset, contentDescription = "New password") },
                visualTransformation = PasswordVisualTransformation(),
                singleLine = true,
                modifier = Modifier.fillMaxWidth()
            )

            error?.let {
                Spacer(modifier = Modifier.height(8.dp))
                Text(
                    text = it,
                    color = MaterialTheme.colorScheme.error,
                    fontSize = 12.sp,
                    textAlign = TextAlign.Center,
                    fontWeight = FontWeight.SemiBold
                )
            }

            Spacer(modifier = Modifier.height(16.dp))

            Button(
                onClick = { viewModel.forgotPasswordReset(username, pin, newPassword) },
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(12.dp)
            ) {
                Text(TranslationHelper.get("update", lang), fontWeight = FontWeight.Bold)
            }

            Spacer(modifier = Modifier.height(12.dp))

            Text(
                text = TranslationHelper.get("password_login", lang),
                color = MaterialTheme.colorScheme.primary,
                fontWeight = FontWeight.Bold,
                fontSize = 13.sp,
                modifier = Modifier
                    .clickable { viewModel.setScreen("login") }
                    .padding(8.dp)
            )
        }
    }
}

@Composable
fun PinKeypad(
    isBiometricEnabled: Boolean,
    onBiometricClick: () -> Unit,
    onKey: (String) -> Unit,
    onBackspace: () -> Unit
) {
    val keys = listOf(
        listOf("1", "2", "3"),
        listOf("4", "5", "6"),
        listOf("7", "8", "9"),
        listOf(if (isBiometricEnabled) "🧬" else "", "0", "⌫")
    )

    Column(
        verticalArrangement = Arrangement.spacedBy(12.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        modifier = Modifier.padding(horizontal = 8.dp)
    ) {
        for (row in keys) {
            Row(
                horizontalArrangement = Arrangement.spacedBy(24.dp, Alignment.CenterHorizontally),
                modifier = Modifier.fillMaxWidth()
            ) {
                for (key in row) {
                    if (key.isEmpty()) {
                        Spacer(modifier = Modifier.size(56.dp))
                    } else if (key == "🧬") {
                        Box(
                            contentAlignment = Alignment.Center,
                            modifier = Modifier
                                .size(56.dp)
                                .clip(CircleShape)
                                .background(MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.4f))
                                .clickable { onBiometricClick() }
                                .testTag("biometric_keypad_btn")
                        ) {
                            Icon(
                                imageVector = Icons.Default.Fingerprint,
                                contentDescription = "Biometric Login",
                                tint = MaterialTheme.colorScheme.primary,
                                modifier = Modifier.size(24.dp)
                            )
                        }
                    } else {
                        Box(
                            contentAlignment = Alignment.Center,
                            modifier = Modifier
                                .size(56.dp)
                                .clip(CircleShape)
                                .background(MaterialTheme.colorScheme.primary.copy(alpha = 0.06f))
                                .clickable {
                                    if (key == "⌫") onBackspace()
                                    else onKey(key)
                                }
                        ) {
                            if (key == "⌫") {
                                Icon(Icons.Default.Backspace, contentDescription = "Backspace", tint = MaterialTheme.colorScheme.primary)
                            } else {
                                Text(
                                    text = key,
                                    fontSize = 20.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = MaterialTheme.colorScheme.primary
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun DemoAccountsCard(lang: String) {
    var expanded by remember { mutableStateOf(false) }
    Card(
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f)),
        modifier = Modifier
            .fillMaxWidth()
            .clickable { expanded = !expanded }
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = if (lang == "Somali") "AKOONADU DIYAARKA AH (TUKALAD):" else "PRE-CONFIGURED TEST ROLES (DEMO CHUNKS):",
                    fontWeight = FontWeight.Bold,
                    fontSize = 10.sp,
                    color = MaterialTheme.colorScheme.secondary,
                    letterSpacing = 1.sp
                )
                Icon(
                    imageVector = if (expanded) Icons.Default.ExpandLess else Icons.Default.ExpandMore,
                    contentDescription = if (expanded) "Hide Accounts" else "Show Accounts",
                    tint = MaterialTheme.colorScheme.secondary,
                    modifier = Modifier.size(18.dp)
                )
            }

            if (expanded) {
                Spacer(modifier = Modifier.height(12.dp))

                DemoCredentialRow("admin", "1111", "Administrator", "Zamzam Abdi")
                DemoCredentialRow("lawyer", "2222", "Legal Aid Lawyer", "Mustafa Rageh")
                DemoCredentialRow("paralegal", "3333", "Paralegal", "Khadra Omer")
                DemoCredentialRow("promoter", "4444", "Justice Promoter", "Yasin Duale")
            }
        }
    }
}

@Composable
fun DemoCredentialRow(user: String, pin: String, role: String, name: String) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 2.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(
            text = "$role ($name)",
            fontWeight = FontWeight.SemiBold,
            fontSize = 11.sp,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
        Text(
            text = "User: $user | PIN: $pin",
            fontFamily = androidx.compose.ui.text.font.FontFamily.Monospace,
            fontSize = 11.sp,
            fontWeight = FontWeight.ExtraBold,
            color = MaterialTheme.colorScheme.primary
        )
    }
}
