package com.example.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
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
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.ui.LegalAidViewModel
import com.example.util.TranslationHelper

@Composable
fun ReportScreen(viewModel: LegalAidViewModel) {
    val lang by viewModel.language.collectAsState()
    val context = LocalContext.current
    val cases by viewModel.allCases.collectAsState()
    val beneficiaries by viewModel.allBeneficiaries.collectAsState()
    val exportMessage by viewModel.exportSuccessMessage.collectAsState()

    if (exportMessage != null) {
        AlertDialog(
            onDismissRequest = { viewModel.closeExportDialog() },
            confirmButton = {
                Button(onClick = { viewModel.closeExportDialog() }) {
                    Text("OK")
                }
            },
            title = {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(Icons.Default.DownloadDone, contentDescription = null, tint = Color(0xFF2E7D32))
                    Spacer(modifier = Modifier.width(8.dp))
                    Text("Export Confirmed")
                }
            },
            text = { Text(exportMessage ?: "") },
            shape = RoundedCornerShape(16.dp)
        )
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        // Report Header Title
        Column {
            Text(
                text = TranslationHelper.get("reports", lang),
                fontSize = 20.sp,
                fontWeight = FontWeight.Black,
                color = MaterialTheme.colorScheme.primary
            )
            Text(
                text = "Generate and download offline audits of judicial proceedings",
                fontSize = 11.sp,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }

        // Metrics breakdown review
        Card(
            shape = RoundedCornerShape(16.dp),
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
        ) {
            Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                Text(
                    text = "Historical Overview",
                    fontWeight = FontWeight.Bold,
                    fontSize = 14.sp,
                    color = MaterialTheme.colorScheme.primary
                )

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Text("Total Legal Counsel Actions", fontSize = 13.sp, color = Color.Gray)
                    Text("${cases.size} Active Logs", fontWeight = FontWeight.Black, fontSize = 13.sp)
                }

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Text("Won Cases", fontSize = 13.sp, color = Color.Gray)
                    Text(cases.count { it.outcome == "Won" }.toString(), fontWeight = FontWeight.Bold, fontSize = 13.sp, color = Color(0xFF2E7D32))
                }

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Text("Ongoing Cases", fontSize = 13.sp, color = Color.Gray)
                    Text(cases.count { it.status == "Ongoing" }.toString(), fontWeight = FontWeight.Bold, fontSize = 13.sp, color = MaterialTheme.colorScheme.primary)
                }

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Text("Completed Beneficiaries File", fontSize = 13.sp, color = Color.Gray)
                    Text(beneficiaries.count { it.status == "Completed" }.toString(), fontWeight = FontWeight.Bold, fontSize = 13.sp)
                }
            }
        }

        // EXPORT STATS BUTTON MODULES (GORGEOUS ACTION LAYOUT)
        Text(
            text = TranslationHelper.get("export_reports", lang),
            fontWeight = FontWeight.Bold,
            fontSize = 14.sp,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            modifier = Modifier.padding(top = 8.dp)
        )

        // Case lists exporters card
        ExporterRowCard(
            title = "Legal Cases Report Overview",
            desc = "Contains comprehensive data regarding case numbers, categories, client details, assigned qareen (lawyers), timeline indices, and outcome verdicts.",
            onPdf = { viewModel.triggerExportCases(context, "PDF") },
            onCsv = { viewModel.triggerExportCases(context, "CSV") },
            lang = lang
        )

        // Beneficiary lists exporters card
        ExporterRowCard(
            title = "Beneficiary Registry Records",
            desc = "Contains registry details, address parameters, region filters, classification headers (Women, IDP camps, Child cases), and surveyor summaries.",
            onPdf = { viewModel.triggerExportBeneficiaries(context, "PDF") },
            onCsv = { viewModel.triggerExportBeneficiaries(context, "CSV") },
            lang = lang
        )

        Spacer(modifier = Modifier.height(24.dp))
    }
}

@Composable
fun ExporterRowCard(
    title: String,
    desc: String,
    onPdf: () -> Unit,
    onCsv: () -> Unit,
    lang: String
) {
    Card(
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Text(
                text = title,
                fontWeight = FontWeight.Bold,
                fontSize = 15.sp,
                color = MaterialTheme.colorScheme.onSurface
            )
            Spacer(modifier = Modifier.height(4.dp))
            Text(
                text = desc,
                fontSize = 11.sp,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                lineHeight = 16.sp
            )

            Spacer(modifier = Modifier.height(16.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                // PDF Download action
                Button(
                    onClick = onPdf,
                    shape = RoundedCornerShape(10.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.primary),
                    modifier = Modifier.weight(1f).testTag("pdf_${title.lowercase().replace(" ","_")}")
                ) {
                    Icon(Icons.Default.PictureAsPdf, contentDescription = "PDF icon", modifier = Modifier.size(16.dp))
                    Spacer(modifier = Modifier.width(6.dp))
                    Text("PDF Report", fontSize = 12.sp, fontWeight = FontWeight.Bold)
                }

                // CSV/Excel Download action
                Button(
                    onClick = onCsv,
                    shape = RoundedCornerShape(10.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.secondary),
                    modifier = Modifier.weight(1f).testTag("csv_${title.lowercase().replace(" ","_")}")
                ) {
                    Icon(Icons.Default.TableChart, contentDescription = "Excel icon", tint = Color.Black, modifier = Modifier.size(16.dp))
                    Spacer(modifier = Modifier.width(6.dp))
                    Text("Excel (CSV)", fontSize = 12.sp, fontWeight = FontWeight.Bold, color = Color.Black)
                }
            }
        }
    }
}
