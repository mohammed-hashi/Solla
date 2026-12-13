package com.example.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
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
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.*
import com.example.ui.LegalAidViewModel
import com.example.util.TranslationHelper

@Composable
fun CaseScreen(viewModel: LegalAidViewModel) {
    val lang by viewModel.language.collectAsState()
    val cases by viewModel.allCases.collectAsState()
    val searchQ by viewModel.searchQuery.collectAsState()
    val isAddOpen by viewModel.isAddCaseOpen.collectAsState()
    val selectedCase by viewModel.selectedCase.collectAsState()
    val currentUserState by viewModel.currentUser.collectAsState()

    val isPromoter = currentUserState?.isPromoterUser == true

    if (isPromoter) {
        AddCaseForm(viewModel)
    } else if (selectedCase != null) {
        CaseDetailsView(selectedCase!!, viewModel)
    } else if (isAddOpen) {
        AddCaseForm(viewModel)
    } else {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(16.dp)
        ) {
            // Header Section
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column {
                    Text(
                        text = TranslationHelper.get("cases", lang),
                        fontSize = 20.sp,
                        fontWeight = FontWeight.Black,
                        color = MaterialTheme.colorScheme.primary
                    )
                    Text(
                        text = "Represent and manage legal proceedings",
                        fontSize = 11.sp,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }

                Button(
                    onClick = { viewModel.isAddCaseOpen.value = true },
                    shape = RoundedCornerShape(12.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.primary),
                    modifier = Modifier.testTag("add_case_btn_floating")
                ) {
                    Icon(Icons.Default.Add, contentDescription = "Add Client Case", tint = MaterialTheme.colorScheme.onPrimary)
                    Spacer(modifier = Modifier.width(4.dp))
                    Text(TranslationHelper.get("add_case", lang), fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.onPrimary, fontSize = 11.sp)
                }
            }

            Spacer(modifier = Modifier.height(16.dp))

            // Search input field
            OutlinedTextField(
                value = searchQ,
                onValueChange = { viewModel.setSearchQuery(it) },
                placeholder = { Text(TranslationHelper.get("search_by_case", lang)) },
                leadingIcon = { Icon(Icons.Default.Search, contentDescription = "Search case index") },
                singleLine = true,
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("search_cases_input")
            )

            Spacer(modifier = Modifier.height(16.dp))

            // Cases logs list
            if (cases.isEmpty()) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .weight(1f),
                    contentAlignment = Alignment.Center
                ) {
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Icon(
                            Icons.Default.FolderOff,
                            contentDescription = "No case searches found",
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
                    items(cases) { c ->
                        CaseRowCard(c, lang) {
                            viewModel.selectedCase.value = c
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun CaseRowCard(c: LegalAidCase, lang: String, onClick: () -> Unit) {
    Card(
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        elevation = CardDefaults.cardElevation(defaultElevation = 1.dp),
        modifier = Modifier
            .fillMaxWidth()
            .clickable { onClick() }
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = c.caseNumber,
                    fontFamily = androidx.compose.ui.text.font.FontFamily.Monospace,
                    fontWeight = FontWeight.Bold,
                    fontSize = 13.sp,
                    color = MaterialTheme.colorScheme.primary
                )

                val (tagBg, tagFg) = when (c.status.uppercase()) {
                    "COMPLETED", "CLOSED" -> Pair(Color(0xFFCDE7D1), Color(0xFF00210B))
                    "PENDING" -> Pair(Color(0xFFD0E4FF), Color(0xFF001D34))
                    else -> Pair(Color(0xFFE1E2EC), Color(0xFF1B1B1F))
                }
                Text(
                    text = c.status.uppercase(),
                    fontSize = 10.sp,
                    fontWeight = FontWeight.Black,
                    color = tagFg,
                    modifier = Modifier
                        .background(tagBg, RoundedCornerShape(8.dp))
                        .padding(horizontal = 8.dp, vertical = 4.dp)
                )
            }

            Spacer(modifier = Modifier.height(8.dp))

            Text(
                text = "${TranslationHelper.get("client_name", lang)}: ${c.clientName}",
                fontSize = 14.sp,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.onSurface
            )

            Text(
                text = "${TranslationHelper.get("case_categories", lang)}: ${c.caseCategory}",
                fontSize = 12.sp,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )

            Spacer(modifier = Modifier.height(8.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "Lawyer: ${c.assignedLawyerName}",
                    fontSize = 11.sp,
                    fontWeight = FontWeight.SemiBold,
                    color = MaterialTheme.colorScheme.primary
                )
                Text(
                    text = "Opened: ${c.dateOpened}",
                    fontSize = 11.sp,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }
    }
}

@Composable
fun AddCaseForm(viewModel: LegalAidViewModel) {
    val lang by viewModel.language.collectAsState()
    val beneficiaries by viewModel.allBeneficiaries.collectAsState()

    var selectedBenIndex by remember { mutableStateOf(-1) }
    var category by remember { mutableStateOf("Family Law") }
    var description by remember { mutableStateOf("") }
    var lawyer by remember { mutableStateOf("") }

    val standardCategories = listOf(
        "Family Law", "Criminal Law", "Civil Law",
        "Land Disputes", "Labour Law", "Human Rights",
        "Child Protection", "Gender-Based Violence", "Other"
    )

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        Text(
            text = TranslationHelper.get("add_case", lang),
            fontWeight = FontWeight.Black,
            fontSize = 20.sp,
            color = MaterialTheme.colorScheme.primary
        )

        // Select client link
        Text(
            text = "Link to Beneficiary Client",
            fontWeight = FontWeight.Bold,
            fontSize = 12.sp,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )

        if (beneficiaries.isEmpty()) {
            Text(
                text = "Please register a beneficiary first!",
                color = MaterialTheme.colorScheme.error,
                fontSize = 13.sp,
                fontWeight = FontWeight.SemiBold
            )
        } else {
            val benOptions = beneficiaries.map { "${it.clientName} [${it.sollaCaseNo}]" }
            val selectedLabel = if (selectedBenIndex >= 0) benOptions[selectedBenIndex] else "Select target beneficiary client..."
            
            var expandedBen by remember { mutableStateOf(false) }
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(12.dp))
                    .background(MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f))
                    .clickable { expandedBen = !expandedBen }
                    .padding(16.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(selectedLabel, fontSize = 13.sp, fontWeight = FontWeight.Bold)
                    Icon(Icons.Default.ArrowDropDown, contentDescription = null)
                }

                DropdownMenu(expanded = expandedBen, onDismissRequest = { expandedBen = false }) {
                    beneficiaries.forEachIndexed { idx, b ->
                        DropdownMenuItem(
                            text = { Text("${b.clientName} (${b.sollaCaseNo})") },
                            onClick = {
                                selectedBenIndex = idx
                                expandedBen = false
                            }
                        )
                    }
                }
            }
        }

        LabelledSpinner(
            label = TranslationHelper.get("case_categories", lang),
            options = standardCategories,
            selected = category,
            onSelect = { category = it }
        )

        OutlinedTextField(
            value = description,
            onValueChange = { description = it },
            label = { Text(TranslationHelper.get("description", lang)) },
            modifier = Modifier
                .fillMaxWidth()
                .height(110.dp)
                .testTag("case_description_field"),
            maxLines = 4
        )

        OutlinedTextField(
            value = lawyer,
            onValueChange = { lawyer = it },
            label = { Text(TranslationHelper.get("assigned_lawyer", lang)) },
            singleLine = true,
            modifier = Modifier.fillMaxWidth().testTag("case_lawyer_field")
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
                        selectedBenIndex = -1
                        description = ""
                        lawyer = ""
                    } else {
                        viewModel.isAddCaseOpen.value = false
                    }
                },
                shape = RoundedCornerShape(12.dp),
                modifier = Modifier.weight(1f)
            ) {
                Text(TranslationHelper.get("cancel", lang))
            }

            Button(
                onClick = {
                    if (selectedBenIndex >= 0 && lawyer.isNotBlank()) {
                        val ben = beneficiaries[selectedBenIndex]
                        viewModel.registerCase(
                            beneficiaryId = ben.id,
                            clientName = ben.clientName,
                            category = category,
                            description = description,
                            assignedLawyer = lawyer
                        )
                        if (isPromoter) {
                            selectedBenIndex = -1
                            description = ""
                            lawyer = ""
                        }
                    }
                },
                shape = RoundedCornerShape(12.dp),
                modifier = Modifier.weight(1f).testTag("save_case_btn"),
                enabled = selectedBenIndex >= 0 && lawyer.isNotBlank()
            ) {
                Text(TranslationHelper.get("create", lang))
            }
        }
    }
}

@Composable
fun CaseDetailsView(c: LegalAidCase, viewModel: LegalAidViewModel) {
    val lang by viewModel.language.collectAsState()
    val allDocs by viewModel.allDocuments.collectAsState()
    val currentUserState by viewModel.currentUser.collectAsState()
    val hasEditAuthority = currentUserState?.isAdminUser == true || currentUserState?.isRegionsLawyer == true

    // Filter documents for this case
    val relatedDocs = allDocs.filter { it.caseId == c.id }

    var newNote by remember { mutableStateOf("") }
    var newHearingDate by remember { mutableStateOf("") }
    var updatedStatus by remember { mutableStateOf(c.status) }
    var updatedOutcome by remember { mutableStateOf(c.outcome) }

    // Dialog attachments states
    val isAttachOpen by viewModel.isAddDocumentOpen.collectAsState()
    var attachFileName by remember { mutableStateOf("") }
    var attachCategory by remember { mutableStateOf("Evidence") }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        // Details Row Header back button
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            IconButton(onClick = { viewModel.selectedCase.value = null }) {
                Icon(Icons.Default.ArrowBack, contentDescription = "Back")
            }

            Text(
                text = "${TranslationHelper.get("details", lang)}: ${c.caseNumber}",
                fontWeight = FontWeight.Bold,
                fontSize = 15.sp,
                color = MaterialTheme.colorScheme.primary
            )

            if (hasEditAuthority) {
                IconButton(onClick = { viewModel.deleteCase(c) }) {
                    Icon(Icons.Default.Delete, contentDescription = "Delete case", tint = MaterialTheme.colorScheme.error)
                }
            } else {
                Spacer(modifier = Modifier.size(48.dp))
            }
        }

        // Main Case Summary Profile
        Card(
            shape = RoundedCornerShape(16.dp),
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
            elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
        ) {
            Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Text(c.caseCategory, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.secondary, fontSize = 12.sp)
                    Text("Opened: ${c.dateOpened}", fontSize = 11.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
                }

                Text("Client: ${c.clientName}", fontSize = 18.sp, fontWeight = FontWeight.Black)
                Text(c.description, fontSize = 13.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)

                HorizontalDivider(color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.05f))

                // Editable properties quick savers
                if (hasEditAuthority) {
                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        // Status picker
                        Box(modifier = Modifier.weight(1f)) {
                            LabelledSpinner(
                                label = TranslationHelper.get("status", lang),
                                options = listOf("Ongoing", "Opening", "Pending", "Completed"),
                                selected = updatedStatus,
                                onSelect = {
                                    updatedStatus = it
                                    viewModel.updateCase(c.copy(status = it))
                                }
                            )
                        }

                        // Outcomes picker
                        Box(modifier = Modifier.weight(1f)) {
                            LabelledSpinner(
                                label = TranslationHelper.get("outcome", lang),
                                options = listOf("Pending", "Won", "Settled", "Lost", "Dismissed", "Appealed"),
                                selected = updatedOutcome,
                                onSelect = {
                                    updatedOutcome = it
                                    viewModel.updateCase(c.copy(outcome = it))
                                }
                            )
                        }
                    }
                } else {
                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(TranslationHelper.get("status", lang), fontWeight = FontWeight.Bold, fontSize = 11.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
                            Text(c.status, fontWeight = FontWeight.Bold, fontSize = 14.sp)
                        }
                        Column(modifier = Modifier.weight(1f)) {
                            Text(TranslationHelper.get("outcome", lang), fontWeight = FontWeight.Bold, fontSize = 11.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
                            Text(c.outcome, fontWeight = FontWeight.Bold, fontSize = 14.sp)
                        }
                    }
                }
            }
        }

        // HEARINGS LOGS
        Card(
            shape = RoundedCornerShape(16.dp),
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f))
        ) {
            Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text(TranslationHelper.get("hearing_dates", lang), fontWeight = FontWeight.Bold, fontSize = 14.sp)
                
                val dates = c.hearingDates.split(";").filter { it.isNotBlank() }
                if (dates.isEmpty()) {
                    Text("No court hearings scheduled yet.", fontSize = 11.sp, color = Color.Gray)
                } else {
                    for (date in dates) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(Icons.Default.CalendarToday, contentDescription = null, modifier = Modifier.size(12.dp), tint = MaterialTheme.colorScheme.primary)
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(date, fontSize = 12.sp, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.onSurface)
                        }
                    }
                }

                if (hasEditAuthority) {
                    Spacer(modifier = Modifier.height(6.dp))
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        OutlinedTextField(
                            value = newHearingDate,
                            onValueChange = { newHearingDate = it },
                            placeholder = { Text(TranslationHelper.get("new_hearing", lang)) },
                            singleLine = true,
                            modifier = Modifier.weight(1f),
                            textStyle = LocalTextStyle.current.copy(fontSize = 11.sp)
                        )
                        Button(
                            onClick = {
                                if (newHearingDate.isNotBlank()) {
                                    viewModel.addHearingDate(c, newHearingDate.trim())
                                    newHearingDate = ""
                                }
                            },
                            shape = RoundedCornerShape(8.dp),
                            contentPadding = PaddingValues(horizontal = 12.dp, vertical = 4.dp),
                            modifier = Modifier.testTag("add_hearing_btn")
                        ) {
                            Text(TranslationHelper.get("add_hearing_btn", lang), fontSize = 11.sp)
                        }
                    }
                }
            }
        }

        // CASE DOCS STORAGE section
        Card(
            shape = RoundedCornerShape(16.dp),
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
        ) {
            Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(TranslationHelper.get("documents", lang), fontWeight = FontWeight.Bold, fontSize = 14.sp)
                    if (hasEditAuthority) {
                        IconButton(onClick = { viewModel.isAddDocumentOpen.value = true }) {
                            Icon(Icons.Default.NoteAdd, contentDescription = "Add doc template", tint = MaterialTheme.colorScheme.primary)
                        }
                    }
                }

                if (isAttachOpen) {
                    // Document upload sheet simulation modal
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .background(
                                MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.2f),
                                RoundedCornerShape(12.dp)
                            )
                            .padding(12.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Text("Simulate Attach Document", fontWeight = FontWeight.Bold, fontSize = 12.sp)
                        OutlinedTextField(
                            value = attachFileName,
                            onValueChange = { attachFileName = it },
                            placeholder = { Text(TranslationHelper.get("file_name", lang)) },
                            singleLine = true,
                            modifier = Modifier.fillMaxWidth()
                        )
                        LabelledSpinner(
                            label = TranslationHelper.get("file_category", lang),
                            options = listOf("Pleadings", "Evidence", "Court Order", "Power of Attorney", "ID Document", "Other"),
                            selected = attachCategory,
                            onSelect = { attachCategory = it }
                        )
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            TextButton(onClick = { viewModel.isAddDocumentOpen.value = false }) {
                                Text(TranslationHelper.get("cancel", lang))
                            }
                            Button(
                                onClick = {
                                    if (attachFileName.isNotBlank()) {
                                        viewModel.addDocumentMock(c.id, attachFileName, attachCategory)
                                        attachFileName = ""
                                    }
                                },
                                shape = RoundedCornerShape(8.dp)
                            ) {
                                Text(TranslationHelper.get("create", lang))
                            }
                        }
                    }
                }

                if (relatedDocs.isEmpty()) {
                    Text("No documents loaded yet for this proceeding.", fontSize = 11.sp, color = Color.Gray)
                } else {
                    for (doc in relatedDocs) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .background(Color.LightGray.copy(alpha = 0.15f), RoundedCornerShape(8.dp))
                                .padding(8.dp),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Icon(Icons.Default.AttachFile, contentDescription = null, modifier = Modifier.size(14.dp), tint = MaterialTheme.colorScheme.primary)
                                Spacer(modifier = Modifier.width(4.dp))
                                Column {
                                    Text(doc.fileName, fontWeight = FontWeight.Bold, fontSize = 12.sp)
                                    Text("${doc.category} • ${doc.fileType}", fontSize = 10.sp, color = Color.Gray)
                                }
                            }
                            if (hasEditAuthority) {
                                IconButton(onClick = { viewModel.deleteDocument(doc) }) {
                                    Icon(Icons.Default.Delete, contentDescription = "Delete doc", modifier = Modifier.size(14.dp), tint = Color.Red)
                                }
                            }
                        }
                    }
                }
            }
        }

        // JOURNAL NOTES logs
        Card(
            shape = RoundedCornerShape(16.dp),
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
        ) {
            Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text(TranslationHelper.get("case_notes", lang), fontWeight = FontWeight.Bold, fontSize = 14.sp)
                
                if (c.caseNotes.isBlank()) {
                    Text("No logs listed yet.", fontSize = 11.sp, color = Color.Gray)
                } else {
                    Text(
                        text = c.caseNotes,
                        fontSize = 12.sp,
                        color = MaterialTheme.colorScheme.onSurface,
                        modifier = Modifier
                            .fillMaxWidth()
                            .background(MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.3f), RoundedCornerShape(12.dp))
                            .padding(12.dp)
                    )
                }

                if (hasEditAuthority) {
                    Spacer(modifier = Modifier.height(4.dp))
                    OutlinedTextField(
                        value = newNote,
                        onValueChange = { newNote = it },
                        placeholder = { Text(TranslationHelper.get("new_note", lang)) },
                        modifier = Modifier.fillMaxWidth().testTag("add_case_note_input"),
                        maxLines = 3
                    )
                    Button(
                        onClick = {
                            if (newNote.isNotBlank()) {
                                viewModel.appendCaseNote(c, newNote.trim())
                                newNote = ""
                            }
                        },
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier.align(Alignment.End).testTag("save_case_note_btn")
                    ) {
                        Icon(Icons.Default.PostAdd, contentDescription = "save note")
                        Spacer(modifier = Modifier.width(4.dp))
                        Text(TranslationHelper.get("add_note_btn", lang))
                    }
                }
            }
        }
        Spacer(modifier = Modifier.height(24.dp))
    }
}
