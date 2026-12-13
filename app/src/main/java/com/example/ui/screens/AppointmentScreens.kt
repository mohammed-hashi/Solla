package com.example.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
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
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.Appointment
import com.example.ui.LegalAidViewModel
import com.example.util.TranslationHelper

@Composable
fun AppointmentScreen(viewModel: LegalAidViewModel) {
    val lang by viewModel.language.collectAsState()
    val appointments by viewModel.allAppointments.collectAsState()
    val isAddOpen by viewModel.isAddAppointmentOpen.collectAsState()

    if (isAddOpen) {
        AddAppointmentForm(viewModel)
    } else {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(16.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column {
                    Text(
                        text = TranslationHelper.get("appointments", lang),
                        fontSize = 20.sp,
                        fontWeight = FontWeight.Black,
                        color = MaterialTheme.colorScheme.primary
                    )
                    Text(
                        text = "Track court events and client meetings",
                        fontSize = 11.sp,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }

                Button(
                    onClick = { viewModel.isAddAppointmentOpen.value = true },
                    shape = RoundedCornerShape(12.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.primary),
                    modifier = Modifier.testTag("add_appt_fab")
                ) {
                    Icon(Icons.Default.Add, contentDescription = "Add Appointment", tint = MaterialTheme.colorScheme.onPrimary)
                    Spacer(modifier = Modifier.width(4.dp))
                    Text(TranslationHelper.get("add_appointment", lang), fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.onPrimary, fontSize = 11.sp)
                }
            }

            Spacer(modifier = Modifier.height(16.dp))

            if (appointments.isEmpty()) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .weight(1f),
                    contentAlignment = Alignment.Center
                ) {
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Icon(
                            Icons.Default.CalendarToday,
                            contentDescription = "No events",
                            modifier = Modifier.size(64.dp),
                            tint = MaterialTheme.colorScheme.primary.copy(alpha = 0.3f)
                        )
                        Spacer(modifier = Modifier.height(8.dp))
                        Text(
                            text = "No upcoming hearings or meetings registered.",
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            fontSize = 13.sp
                        )
                    }
                }
            } else {
                LazyColumn(
                    modifier = Modifier.weight(1f),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    items(appointments) { appt ->
                        AppointmentRowCard(appt) {
                            viewModel.deleteAppointment(appt)
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun AppointmentRowCard(appt: Appointment, onDelete: () -> Unit) {
    val isHearing = appt.type == "Court Hearing"

    Card(
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        elevation = CardDefaults.cardElevation(defaultElevation = 1.dp)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                modifier = Modifier
                    .size(44.dp)
                    .clip(RoundedCornerShape(12.dp))
                    .background(
                        if (isHearing) MaterialTheme.colorScheme.errorContainer
                        else MaterialTheme.colorScheme.primaryContainer
                    ),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = if (isHearing) Icons.Default.Gavel else Icons.Default.Handshake,
                    contentDescription = appt.type,
                    tint = if (isHearing) Color(0xFFC62828) else MaterialTheme.colorScheme.primary
                )
            }

            Spacer(modifier = Modifier.width(16.dp))

            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = appt.title,
                    fontWeight = FontWeight.Bold,
                    fontSize = 14.sp,
                    color = MaterialTheme.colorScheme.onSurface
                )
                Text(
                    text = "Client: ${appt.clientName}",
                    fontSize = 12.sp,
                    fontWeight = FontWeight.SemiBold,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                Text(
                    text = "${appt.appointmentDate} at ${appt.appointmentTime} • ${appt.type}",
                    fontSize = 11.sp,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.secondary
                )
                if (appt.notes.isNotBlank()) {
                    Text(
                        text = appt.notes,
                        fontSize = 11.sp,
                        color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.8f)
                    )
                }
            }

            IconButton(onClick = onDelete) {
                Icon(Icons.Default.Cancel, contentDescription = "Cancel event", tint = MaterialTheme.colorScheme.error.copy(alpha = 0.6f))
            }
        }
    }
}

@Composable
fun AddAppointmentForm(viewModel: LegalAidViewModel) {
    val lang by viewModel.language.collectAsState()
    val cases by viewModel.allCases.collectAsState()

    var title by remember { mutableStateOf("") }
    var clientName by remember { mutableStateOf("") }
    var date by remember { mutableStateOf("") }
    var time by remember { mutableStateOf("") }
    var type by remember { mutableStateOf("Client Meeting") }
    var notes by remember { mutableStateOf("") }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        Text(
            text = TranslationHelper.get("add_appointment", lang),
            fontWeight = FontWeight.Black,
            fontSize = 20.sp,
            color = MaterialTheme.colorScheme.primary
        )

        OutlinedTextField(
            value = title,
            onValueChange = { title = it },
            label = { Text("Event Title (e.g., Pre-Trial Interview)") },
            singleLine = true,
            modifier = Modifier.fillMaxWidth().testTag("appt_title_field")
        )

        OutlinedTextField(
            value = clientName,
            onValueChange = { clientName = it },
            label = { Text("Client Name") },
            singleLine = true,
            modifier = Modifier.fillMaxWidth().testTag("appt_client_field")
        )

        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(12.dp)) {
            OutlinedTextField(
                value = date,
                onValueChange = { date = it },
                label = { Text("Date (YYYY-MM-DD)") },
                singleLine = true,
                modifier = Modifier.weight(1f).testTag("appt_date_field")
            )

            OutlinedTextField(
                value = time,
                onValueChange = { time = it },
                label = { Text("Time (HH:MM)") },
                singleLine = true,
                modifier = Modifier.weight(1f).testTag("appt_time_field")
            )
        }

        LabelledRadioGroup(
            label = "Appointment Event Type",
            options = listOf("Client Meeting", "Court Hearing", "Other"),
            selected = type,
            onSelect = { type = it }
        )

        OutlinedTextField(
            value = notes,
            onValueChange = { notes = it },
            label = { Text("Instructions / Notes") },
            modifier = Modifier
                .fillMaxWidth()
                .height(90.dp)
                .testTag("appt_notes_field")
        )

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            OutlinedButton(
                onClick = { viewModel.isAddAppointmentOpen.value = false },
                shape = RoundedCornerShape(12.dp),
                modifier = Modifier.weight(1f)
            ) {
                Text(TranslationHelper.get("cancel", lang))
            }

            Button(
                onClick = {
                    if (title.isNotBlank() && clientName.isNotBlank() && date.isNotBlank()) {
                        viewModel.createAppointment(
                            caseId = null,
                            clientName = clientName,
                            title = title,
                            date = date,
                            time = time,
                            type = type,
                            notes = notes
                        )
                    }
                },
                shape = RoundedCornerShape(12.dp),
                modifier = Modifier.weight(1f).testTag("save_appt_btn"),
                enabled = title.isNotBlank() && clientName.isNotBlank() && date.isNotBlank()
            ) {
                Text(TranslationHelper.get("create", lang))
            }
        }
    }
}
