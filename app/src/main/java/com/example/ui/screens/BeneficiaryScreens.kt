package com.example.ui.screens

import androidx.compose.animation.*
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.*
import com.example.ui.LegalAidViewModel
import com.example.util.TranslationHelper

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun BeneficiaryScreen(viewModel: LegalAidViewModel) {
    val lang by viewModel.language.collectAsState()
    val beneficiaries by viewModel.allBeneficiaries.collectAsState()
    val searchQ by viewModel.searchQuery.collectAsState()
    val isAddOpen by viewModel.isAddBeneficiaryOpen.collectAsState()
    val selectedBen by viewModel.selectedBeneficiary.collectAsState()
    val currentUserState by viewModel.currentUser.collectAsState()

    val isPromoter = currentUserState?.isPromoterUser == true

    if (isPromoter) {
        AddBeneficiaryForm(viewModel)
    } else if (selectedBen != null) {
        BeneficiaryDetailsView(selectedBen!!, viewModel)
    } else if (isAddOpen) {
        AddBeneficiaryForm(viewModel)
    } else {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(16.dp)
        ) {
            // Screen Header title with Add Floating Option
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column {
                    Text(
                        text = TranslationHelper.get("beneficiaries", lang),
                        fontSize = 20.sp,
                        fontWeight = FontWeight.Black,
                        color = MaterialTheme.colorScheme.primary
                    )
                    Text(
                        text = "Register and manage system legal clients",
                        fontSize = 11.sp,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }

                Button(
                    onClick = { viewModel.isAddBeneficiaryOpen.value = true },
                    shape = RoundedCornerShape(12.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.primary),
                    modifier = Modifier.testTag("add_beneficiary_fab")
                ) {
                    Icon(Icons.Default.Add, contentDescription = "Add", tint = MaterialTheme.colorScheme.onPrimary)
                    Spacer(modifier = Modifier.width(4.dp))
                    Text(TranslationHelper.get("register_beneficiary", lang), fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.onPrimary, fontSize = 11.sp)
                }
            }

            Spacer(modifier = Modifier.height(16.dp))

            // Search Bar Input
            OutlinedTextField(
                value = searchQ,
                onValueChange = { viewModel.setSearchQuery(it) },
                placeholder = { Text(TranslationHelper.get("search_here", lang)) },
                leadingIcon = { Icon(Icons.Default.Search, contentDescription = "Search icon") },
                singleLine = true,
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("search_beneficiary_input")
            )

            Spacer(modifier = Modifier.height(16.dp))

            // Beneficiaries list view
            if (beneficiaries.isEmpty()) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .weight(1f),
                    contentAlignment = Alignment.Center
                ) {
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Icon(
                            Icons.Default.PersonSearch,
                            contentDescription = "No searches",
                            modifier = Modifier.size(64.dp),
                            tint = MaterialTheme.colorScheme.primary.copy(alpha = 0.3f)
                        )
                        Spacer(modifier = Modifier.height(8.dp))
                        Text(
                            text = TranslationHelper.get("no_record", lang),
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            fontSize = 14.sp
                        )
                    }
                }
            } else {
                LazyColumn(
                    modifier = Modifier.weight(1f),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    items(beneficiaries) { b ->
                        BeneficiaryRowCard(b, lang) {
                            viewModel.selectedBeneficiary.value = b
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun BeneficiaryRowCard(b: Beneficiary, lang: String, onClick: () -> Unit) {
    Card(
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        elevation = CardDefaults.cardElevation(defaultElevation = 1.dp),
        modifier = Modifier
            .fillMaxWidth()
            .clickable { onClick() }
    ) {
        Row(
            modifier = Modifier.padding(16.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                modifier = Modifier
                    .size(40.dp)
                    .clip(CircleShape)
                    .background(
                        if (b.gender == "Male") MaterialTheme.colorScheme.primary.copy(alpha = 0.1f)
                        else MaterialTheme.colorScheme.secondary.copy(alpha = 0.1f)
                    ),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = if (b.gender == "Male") Icons.Default.Male else Icons.Default.Female,
                    contentDescription = b.gender,
                    tint = if (b.gender == "Male") MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.secondary
                )
            }

            Spacer(modifier = Modifier.width(12.dp))

            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = b.clientName,
                    fontWeight = FontWeight.Bold,
                    fontSize = 15.sp,
                    color = MaterialTheme.colorScheme.onSurface
                )
                Row(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = b.sollaCaseNo,
                        fontFamily = androidx.compose.ui.text.font.FontFamily.Monospace,
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.primary
                    )
                    Text(
                        text = "• ${b.region}",
                        fontSize = 11.sp,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }

            val (tagBg, tagFg) = when (b.status.uppercase()) {
                "COMPLETED", "CLOSED" -> Pair(Color(0xFFCDE7D1), Color(0xFF00210B))
                "PENDING" -> Pair(Color(0xFFD0E4FF), Color(0xFF001D34))
                else -> Pair(Color(0xFFE1E2EC), Color(0xFF1B1B1F))
            }
            Text(
                text = b.status.uppercase(),
                fontSize = 10.sp,
                fontWeight = FontWeight.Black,
                color = tagFg,
                modifier = Modifier
                    .background(tagBg, RoundedCornerShape(8.dp))
                    .padding(horizontal = 8.dp, vertical = 4.dp)
            )
        }
    }
}

@Composable
fun AddBeneficiaryForm(viewModel: LegalAidViewModel) {
    val lang by viewModel.language.collectAsState()

    var name by remember { mutableStateOf("") }
    var address by remember { mutableStateOf("") }
    var phone by remember { mutableStateOf("") }
    var gender by remember { mutableStateOf("Male") }
    var region by remember { mutableStateOf("Maroodi-jeex") }
    var caseType by remember { mutableStateOf("Civil") }
    var courtLevel by remember { mutableStateOf("District Court") }
    var status by remember { mutableStateOf("Ongoing") }
    var beneficiaryType by remember { mutableStateOf("Women") }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        Text(
            text = TranslationHelper.get("register_beneficiary", lang),
            fontWeight = FontWeight.Black,
            fontSize = 20.sp,
            color = MaterialTheme.colorScheme.primary
        )

        OutlinedTextField(
            value = name,
            onValueChange = { name = it },
            label = { Text(TranslationHelper.get("client_name", lang)) },
            leadingIcon = { Icon(Icons.Default.Person, contentDescription = null) },
            singleLine = true,
            modifier = Modifier.fillMaxWidth().testTag("ben_name_field")
        )

        OutlinedTextField(
            value = address,
            onValueChange = { address = it },
            label = { Text(TranslationHelper.get("client_address", lang)) },
            leadingIcon = { Icon(Icons.Default.Home, contentDescription = null) },
            singleLine = true,
            modifier = Modifier.fillMaxWidth().testTag("ben_address_field")
        )

        OutlinedTextField(
            value = phone,
            onValueChange = { phone = it },
            label = { Text(TranslationHelper.get("client_phone", lang)) },
            leadingIcon = { Icon(Icons.Default.Phone, contentDescription = null) },
            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Phone),
            singleLine = true,
            modifier = Modifier.fillMaxWidth().testTag("ben_phone_field")
        )

        // Select Gender dropdown alternatives
        LabelledRadioGroup(
            label = TranslationHelper.get("gender", lang),
            options = listOf("Male", "Female"),
            selected = gender,
            onSelect = { gender = it }
        )

        // Select Region dropdown alternatives
        LabelledSpinner(
            label = TranslationHelper.get("regions", lang),
            options = listOf("Awdal", "Gabiley", "Maroodi-jeex", "Togdheer", "Saaxil", "Sanaag"),
            selected = region,
            onSelect = { region = it }
        )

        // Select Case Type dropdown alternatives
        LabelledRadioGroup(
            label = TranslationHelper.get("case_type", lang),
            options = listOf("Civil", "Criminal"),
            selected = caseType,
            onSelect = { caseType = it }
        )

        LabelledSpinner(
            label = TranslationHelper.get("court_level", lang),
            options = listOf("District Court", "Regional Court", "Court of Appeal", "Supreme Court"),
            selected = courtLevel,
            onSelect = { courtLevel = it }
        )

        LabelledSpinner(
            label = TranslationHelper.get("status", lang),
            options = listOf("Ongoing", "Opening", "Pending", "Completed"),
            selected = status,
            onSelect = { status = it }
        )

        LabelledSpinner(
            label = TranslationHelper.get("beneficiary_type", lang),
            options = listOf("Child", "IDP / Refugee", "Prisoner", "Women", "Minority Groups", "Other"),
            selected = beneficiaryType,
            onSelect = { beneficiaryType = it }
        )

        val currentUserState by viewModel.currentUser.collectAsState()
        val isPromoter = currentUserState?.isPromoterUser == true

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            OutlinedButton(
                onClick = {
                    if (isPromoter) {
                        name = ""
                        address = ""
                        phone = ""
                    } else {
                        viewModel.isAddBeneficiaryOpen.value = false
                    }
                },
                shape = RoundedCornerShape(12.dp),
                modifier = Modifier.weight(1f)
            ) {
                Text(TranslationHelper.get("cancel", lang))
            }

            Button(
                onClick = {
                    if (name.isNotBlank()) {
                        viewModel.registerBeneficiary(name, address, phone, gender, region, caseType, courtLevel, status, beneficiaryType)
                        if (isPromoter) {
                            name = ""
                            address = ""
                            phone = ""
                        }
                    }
                },
                shape = RoundedCornerShape(12.dp),
                modifier = Modifier.weight(1f).testTag("save_beneficiary_btn"),
                enabled = name.isNotBlank()
            ) {
                Text(TranslationHelper.get("create", lang))
            }
        }
    }
}

@Composable
fun BeneficiaryDetailsView(b: Beneficiary, viewModel: LegalAidViewModel) {
    val lang by viewModel.language.collectAsState()

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            IconButton(onClick = { viewModel.selectedBeneficiary.value = null }) {
                Icon(Icons.Default.ArrowBack, contentDescription = "Back")
            }

            Text(
                text = TranslationHelper.get("details", lang),
                fontWeight = FontWeight.Bold,
                fontSize = 16.sp
            )

            val currentUserState by viewModel.currentUser.collectAsState()
            val hasDeleteAuthority = currentUserState?.isAdminUser == true || currentUserState?.isRegionsLawyer == true

            if (hasDeleteAuthority) {
                IconButton(onClick = { viewModel.deleteBeneficiary(b) }) {
                    Icon(Icons.Default.Delete, contentDescription = "Delete record", tint = MaterialTheme.colorScheme.error)
                }
            } else {
                Spacer(modifier = Modifier.size(48.dp))
            }
        }

        // Beneficiary profile card details
        Card(
            shape = RoundedCornerShape(20.dp),
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.primaryContainer),
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(modifier = Modifier.padding(20.dp)) {
                Text(b.sollaCaseNo, fontSize = 12.sp, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.onPrimaryContainer.copy(alpha = 0.5f))
                Spacer(modifier = Modifier.height(4.dp))
                Text(b.clientName, fontSize = 22.sp, fontWeight = FontWeight.Black, color = MaterialTheme.colorScheme.onPrimaryContainer)
                Text("Registered by recruiter: ${b.submittedBy}", fontSize = 11.sp, fontWeight = FontWeight.SemiBold, color = MaterialTheme.colorScheme.onPrimaryContainer.copy(alpha = 0.7f))
            }
        }

        // Property rows list details
        DetailParamRow(TranslationHelper.get("client_address", lang), b.clientAddress)
        DetailParamRow(TranslationHelper.get("client_phone", lang), b.clientPhone)
        DetailParamRow(TranslationHelper.get("gender", lang), b.gender)
        DetailParamRow(TranslationHelper.get("regions", lang), b.region)
        DetailParamRow(TranslationHelper.get("case_type", lang), b.caseType)
        DetailParamRow(TranslationHelper.get("court_level", lang), b.courtLevel)
        DetailParamRow(TranslationHelper.get("status", lang), b.status)
        DetailParamRow(TranslationHelper.get("beneficiary_type", lang), b.beneficiaryType)

        Spacer(modifier = Modifier.height(8.dp))

        // Open A legal case button based directly on this beneficiary details
        Button(
            onClick = {
                viewModel.isAddCaseOpen.value = true
                viewModel.selectedBeneficiary.value = null // clear looking detail view
                viewModel.setScreen("cases")
            },
            shape = RoundedCornerShape(12.dp),
            modifier = Modifier.fillMaxWidth().testTag("add_case_related_btn")
        ) {
            Icon(Icons.Default.FolderOpen, contentDescription = "Add Related Case")
            Spacer(modifier = Modifier.width(8.dp))
            Text(TranslationHelper.get("add_case", lang), fontWeight = FontWeight.Bold)
        }
    }
}

@Composable
fun DetailParamRow(label: String, value: String) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 4.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(label, fontWeight = FontWeight.SemiBold, fontSize = 13.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
        Text(value, fontWeight = FontWeight.Bold, fontSize = 13.sp, color = MaterialTheme.colorScheme.onSurface, textAlign = TextAlign.End)
    }
    HorizontalDivider(color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.05f))
}

@Composable
fun LabelledRadioGroup(label: String, options: List<String>, selected: String, onSelect: (String) -> Unit) {
    Column {
        Text(label, fontWeight = FontWeight.Bold, fontSize = 12.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
        Spacer(modifier = Modifier.height(6.dp))
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            for (opt in options) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier.clickable { onSelect(opt) }
                ) {
                    RadioButton(selected = opt == selected, onClick = { onSelect(opt) })
                    Spacer(modifier = Modifier.width(4.dp))
                    Text(opt, fontSize = 13.sp)
                }
            }
        }
    }
}

@Composable
fun LabelledSpinner(label: String, options: List<String>, selected: String, onSelect: (String) -> Unit) {
    var expanded by remember { mutableStateOf(false) }

    Column {
        Text(label, fontWeight = FontWeight.Bold, fontSize = 12.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
        Spacer(modifier = Modifier.height(6.dp))

        Box(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(12.dp))
                .background(MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f))
                .clickable { expanded = !expanded }
                .padding(horizontal = 16.dp, vertical = 14.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(selected, fontSize = 13.sp, fontWeight = FontWeight.Bold)
                Icon(if (expanded) Icons.Default.ArrowDropUp else Icons.Default.ArrowDropDown, contentDescription = "Dropdown indicator")
            }

            DropdownMenu(expanded = expanded, onDismissRequest = { expanded = false }) {
                for (opt in options) {
                    DropdownMenuItem(
                        text = { Text(opt) },
                        onClick = {
                            onSelect(opt)
                            expanded = false
                        }
                    )
                }
            }
        }
    }
}
