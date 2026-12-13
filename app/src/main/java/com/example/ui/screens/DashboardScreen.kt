package com.example.ui.screens

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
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
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.Beneficiary
import com.example.data.LegalAidCase
import com.example.ui.LegalAidViewModel
import com.example.util.TranslationHelper

@Composable
fun DashboardScreen(viewModel: LegalAidViewModel) {
    val lang by viewModel.language.collectAsState()
    val cases by viewModel.allCases.collectAsState()
    val beneficiaries by viewModel.allBeneficiaries.collectAsState()

    // Calculations for KPIs
    val totalCasesCount = cases.size
    val openCasesCount = cases.count { it.status.lowercase() == "ongoing" || it.status.lowercase() == "opening" }
    val closedCasesCount = cases.count { it.status.lowercase() == "completed" || it.status.lowercase() == "closed" }
    val totalBeneficiaries = beneficiaries.size

    val pendingGbvCasesCount = cases.count { 
        (it.caseCategory.lowercase().contains("gbv") || it.caseCategory.lowercase().contains("violence") || it.caseCategory.lowercase().contains("gender")) && 
        !(it.status.lowercase().contains("completed") || it.status.lowercase().contains("closed")) 
    }
    val resolutionRate = if (totalCasesCount > 0) (closedCasesCount * 100) / totalCasesCount else 89

    val categoryMetrics = cases.groupBy { it.caseCategory }
        .mapValues { it.value.size }
    val regionMetrics = beneficiaries.groupBy { it.region }
        .mapValues { it.value.size }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        // Welcome and Header Card
        GreetingHeaderCard(viewModel)

        // KPI Metrix grid (2x2) designed per Professional Polish Theme
        val isDark = MaterialTheme.colorScheme.background.run { red < 0.2f && green < 0.2f && blue < 0.2f }
        val card1Bag = if (isDark) Color(0xFF00497D) else Color(0xFFD0E4FF)
        val card1Fg = if (isDark) Color(0xFFD0E4FF) else Color(0xFF001D34)

        val card2Bag = if (isDark) Color(0xFF3B4858) else Color(0xFFE1E2EC)
        val card2Fg = if (isDark) Color(0xFFD7E3F7) else Color(0xFF1B1B1F)

        val card3Bag = if (isDark) Color(0xFF8C1D18) else Color(0xFFF2B8B5)
        val card3Fg = if (isDark) Color(0xFFF9DEDC) else Color(0xFF601410)

        val card4Bag = if (isDark) Color(0xFF0F522B) else Color(0xFFCDE7D1)
        val card4Fg = if (isDark) Color(0xFFCDE7D1) else Color(0xFF00210B)

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                PolishKpiCard(
                    value = totalCasesCount.toString(),
                    label = TranslationHelper.get("total_cases", lang).uppercase(),
                    containerColor = card1Bag,
                    contentColor = card1Fg
                )
                PolishKpiCard(
                    value = pendingGbvCasesCount.toString(),
                    label = "PENDING GBV",
                    containerColor = card3Bag,
                    contentColor = card3Fg
                )
            }
            Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                PolishKpiCard(
                    value = openCasesCount.toString(),
                    label = TranslationHelper.get("open_cases", lang).uppercase(),
                    containerColor = card2Bag,
                    contentColor = card2Fg
                )
                PolishKpiCard(
                    value = "$resolutionRate%",
                    label = "RESOLUTION",
                    containerColor = card4Bag,
                    contentColor = card4Fg
                )
            }
        }

        // Custom Canvas Chart for Monthly Registration (Slick layout!)
        Card(
            shape = RoundedCornerShape(16.dp),
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
            elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(modifier = Modifier.padding(16.dp)) {
                Text(
                    text = TranslationHelper.get("monthly_stats", lang),
                    fontSize = 16.sp,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.onSurface
                )
                Text(
                    text = "Registrations distribution",
                    fontSize = 11.sp,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )

                Spacer(modifier = Modifier.height(16.dp))

                // Custom Canvas Bar-Chart representation
                CustomSleekChart(cases, beneficiaries, MaterialTheme.colorScheme)
            }
        }

        // Cases by category breakdowns and Regions splits
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            // Categories Card progress logs
            Card(
                shape = RoundedCornerShape(16.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                modifier = Modifier
                    .weight(1f)
                    .heightIn(min = 220.dp, max = 320.dp)
            ) {
                Column(modifier = Modifier.padding(16.dp).verticalScroll(rememberScrollState())) {
                    Text(
                        text = TranslationHelper.get("case_categories", lang),
                        fontWeight = FontWeight.Bold,
                        fontSize = 14.sp
                    )
                    Spacer(modifier = Modifier.height(12.dp))

                    val standardCategories = listOf(
                        "Family Law", "Criminal Law", "Civil Law",
                        "Land Disputes", "Labour Law", "Human Rights",
                        "Child Protection", "Gender-Based Violence"
                    )

                    for (category in standardCategories) {
                        val count = categoryMetrics[category] ?: 0
                        val percentage = if (totalCasesCount > 0) count.toFloat() / totalCasesCount else 0f

                        CategoryProgressRow(
                            label = category,
                            count = count,
                            percentage = percentage,
                            color = MaterialTheme.colorScheme.primary
                        )
                        Spacer(modifier = Modifier.height(8.dp))
                    }
                }
            }

            // Region Distribution Card Progress logs
            Card(
                shape = RoundedCornerShape(16.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                modifier = Modifier
                    .weight(1f)
                    .heightIn(min = 220.dp, max = 320.dp)
            ) {
                Column(modifier = Modifier.padding(16.dp).verticalScroll(rememberScrollState())) {
                    Text(
                        text = TranslationHelper.get("regions", lang),
                        fontWeight = FontWeight.Bold,
                        fontSize = 14.sp
                    )
                    Spacer(modifier = Modifier.height(12.dp))

                    val somalilandRegions = listOf(
                        "Awdal", "Gabiley", "Maroodi-jeex", "Togdheer", "Saaxil", "Sanaag"
                    )

                    for (reg in somalilandRegions) {
                        val count = regionMetrics[reg] ?: 0
                        val percentage = if (totalBeneficiaries > 0) count.toFloat() / totalBeneficiaries else 0f

                        CategoryProgressRow(
                            label = reg,
                            count = count,
                            percentage = percentage,
                            color = MaterialTheme.colorScheme.secondary
                        )
                        Spacer(modifier = Modifier.height(8.dp))
                    }
                }
            }
        }
        Spacer(modifier = Modifier.height(12.dp))
    }
}

@Composable
fun GreetingHeaderCard(viewModel: LegalAidViewModel) {
    val lang by viewModel.language.collectAsState()
    val currUser by viewModel.currentUser.collectAsState()

    Card(
        shape = RoundedCornerShape(20.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.primaryContainer),
        modifier = Modifier.fillMaxWidth()
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(20.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = "${TranslationHelper.get("welcome", lang)}, ${currUser?.fullName ?: "Counsel"}",
                    fontWeight = FontWeight.Black,
                    fontSize = 20.sp,
                    color = MaterialTheme.colorScheme.onPrimaryContainer
                )
                Text(
                    text = "${currUser?.role ?: "Legal Specialist"} | ${currUser?.organization ?: "SOLLA"}",
                    fontWeight = FontWeight.SemiBold,
                    fontSize = 12.sp,
                    color = MaterialTheme.colorScheme.onPrimaryContainer.copy(alpha = 0.8f)
                )
            }

            Box(
                modifier = Modifier
                    .size(48.dp)
                    .clip(RoundedCornerShape(12.dp))
                    .background(MaterialTheme.colorScheme.primary.copy(alpha = 0.15f)),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = Icons.Default.VerifiedUser,
                    tint = MaterialTheme.colorScheme.primary,
                    contentDescription = "User credentials token logo"
                )
            }
        }
    }
}

@Composable
fun PolishKpiCard(
    value: String,
    label: String,
    containerColor: Color,
    contentColor: Color,
    modifier: Modifier = Modifier
) {
    Card(
        shape = RoundedCornerShape(28.dp),
        colors = CardDefaults.cardColors(containerColor = containerColor),
        modifier = modifier
            .fillMaxWidth()
            .height(112.dp)
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(16.dp),
            verticalArrangement = Arrangement.SpaceBetween
        ) {
            Text(
                text = value,
                fontSize = 28.sp,
                fontWeight = FontWeight.Medium,
                color = contentColor
            )
            Text(
                text = label,
                fontSize = 11.sp,
                fontWeight = FontWeight.Bold,
                color = contentColor.copy(alpha = 0.7f),
                letterSpacing = 0.5.sp
            )
        }
    }
}

@Composable
fun KpiCard(title: String, value: String, icon: ImageVector, tint: Color) {
    Card(
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        elevation = CardDefaults.cardElevation(defaultElevation = 1.dp),
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = title,
                    fontSize = 12.sp,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                Icon(
                    imageVector = icon,
                    contentDescription = title,
                    tint = tint,
                    modifier = Modifier.size(18.dp)
                )
            }
            Spacer(modifier = Modifier.height(10.dp))
            Text(
                text = value,
                fontSize = 24.sp,
                fontWeight = FontWeight.Black,
                color = MaterialTheme.colorScheme.onSurface
            )
        }
    }
}

@Composable
fun CategoryProgressRow(label: String, count: Int, percentage: Float, color: Color) {
    Column {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Text(label, fontSize = 11.sp, fontWeight = FontWeight.SemiBold, color = MaterialTheme.colorScheme.onSurface)
            Text("$count (${(percentage * 100).toInt()}%)", fontSize = 11.sp, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.primary)
        }
        Spacer(modifier = Modifier.height(4.dp))
        LinearProgressIndicator(
            progress = { percentage },
            modifier = Modifier
                .fillMaxWidth()
                .height(6.dp)
                .clip(RoundedCornerShape(3.dp)),
            color = color,
            trackColor = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.1f)
        )
    }
}

@Composable
fun CustomSleekChart(cases: List<LegalAidCase>, beneficiaries: List<Beneficiary>, colors: ColorScheme) {
    // Generate simple data representation: registrations for last 4 calendar months
    val currentMonth = 6 // e.g. June (Index 6)
    val monthsLabels = listOf("March", "April", "May", "June")
    val dataCases = floatArrayOf(2f, 4f, 8f, cases.size.toFloat())
    val dataBens = floatArrayOf(3f, 5f, 10f, beneficiaries.size.toFloat())

    val maxVal = 16f

    Canvas(
        modifier = Modifier
            .fillMaxWidth()
            .height(200.dp)
    ) {
        val width = size.width
        val height = size.height
        val paddingLeft = 40f
        val paddingBottom = 40f
        val paddingTop = 20f
        val paddingRight = 20f

        val graphWidth = width - paddingLeft - paddingRight
        val graphHeight = height - paddingTop - paddingBottom

        // Draw background horizontal grid limits
        val gridCount = 4
        for (i in 0..gridCount) {
            val y = paddingTop + graphHeight - (graphHeight / gridCount * i)
            drawLine(
                color = colors.onSurface.copy(alpha = 0.08f),
                start = Offset(paddingLeft, y),
                end = Offset(width - paddingRight, y),
                strokeWidth = 2f
            )
        }

        // Bar layout constants
        val colWidth = graphWidth / 4f
        val barGroupWidth = colWidth * 0.6f
        val individualBarWidth = barGroupWidth * 0.4f

        for (i in 0 until 4) {
            val columnCenterX = paddingLeft + (colWidth * i) + (colWidth / 2f)

            // Let's compute Heights
            val caseHeight = (dataCases[i] / maxVal) * graphHeight
            val benHeight = (dataBens[i] / maxVal) * graphHeight

            // Draw Case bar (Deep Navy Primary)
            val caseLeft = columnCenterX - individualBarWidth - 4f
            drawRect(
                color = colors.primary,
                topLeft = Offset(caseLeft, paddingTop + graphHeight - caseHeight),
                size = Size(individualBarWidth, caseHeight)
            )

            // Draw Beneficiary bar (Gold Accenting)
            val benLeft = columnCenterX + 4f
            drawRect(
                color = colors.secondary,
                topLeft = Offset(benLeft, paddingTop + graphHeight - benHeight),
                size = Size(individualBarWidth, benHeight)
            )
        }

        // Draw axis details
        drawLine(
            color = colors.onSurface.copy(alpha = 0.15f),
            start = Offset(paddingLeft, paddingTop + graphHeight),
            end = Offset(width - paddingRight, paddingTop + graphHeight),
            strokeWidth = 3f
        )
    }

    // Legend items under canvas
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(top = 8.dp),
        horizontalArrangement = Arrangement.spacedBy(16.dp, Alignment.CenterHorizontally)
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Box(modifier = Modifier.size(10.dp).background(colors.primary, RoundedCornerShape(2.dp)))
            Spacer(modifier = Modifier.width(4.dp))
            Text("Cases Filed", fontSize = 11.sp, fontWeight = FontWeight.Bold)
        }
        Row(verticalAlignment = Alignment.CenterVertically) {
            Box(modifier = Modifier.size(10.dp).background(colors.secondary, RoundedCornerShape(2.dp)))
            Spacer(modifier = Modifier.width(4.dp))
            Text("Beneficiaries", fontSize = 11.sp, fontWeight = FontWeight.Bold)
        }
    }
}
