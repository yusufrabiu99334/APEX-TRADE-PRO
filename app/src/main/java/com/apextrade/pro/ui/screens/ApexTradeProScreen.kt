package com.apextrade.pro.ui.screens

import android.net.Uri
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material.icons.outlined.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.rememberAsyncImagePainter
import com.apextrade.pro.R
import com.apextrade.pro.analysis.ScreenshotChartAnalyzer
import com.apextrade.pro.model.ChartAnalysisReport
import com.apextrade.pro.ui.theme.*

enum class ApexTab(val title: String) {
    HOME("Home"),
    ANALYSIS("Analysis"),
    RULES("Rules"),
    MORE("More")
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ApexTradeProScreen() {
    val context = LocalContext.current
    var selectedTab by remember { mutableStateOf(ApexTab.HOME) }
    var selectedPair by remember { mutableStateOf("EUR/USD") }
    var selectedTimeframe by remember { mutableStateOf("1H") }
    var selectedScreenshotUri by remember { mutableStateOf<Uri?>(null) }
    var report by remember { mutableStateOf<ChartAnalysisReport?>(null) }

    val pairs = listOf("EUR/USD", "GBP/USD", "XAU/USD", "USD/JPY", "BTC/USDT", "ETH/USDT")
    val timeframes = listOf("15M", "1H", "4H", "1D")

    val imagePickerLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.GetContent()
    ) { uri: Uri? ->
        selectedScreenshotUri = uri
        if (uri != null) {
            val metrics = ScreenshotChartAnalyzer.inspectUri(context, uri)
            report = ScreenshotChartAnalyzer.buildReport(selectedPair, selectedTimeframe, metrics)
        }
    }

    val scrollState = rememberScrollState()

    Scaffold(
        containerColor = ApexBgDark,
        topBar = {
            ApexTopHeader(
                onQuickUpload = { imagePickerLauncher.launch("image/*") }
            )
        },
        bottomBar = {
            ApexBottomNav(
                currentTab = selectedTab,
                onSelectTab = { selectedTab = it }
            )
        }
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .verticalScroll(scrollState)
                .padding(horizontal = 14.dp, vertical = 10.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            when (selectedTab) {
                ApexTab.HOME -> {
                    HeroBannerCard(
                        onStartAnalysis = {
                            selectedTab = ApexTab.ANALYSIS
                            imagePickerLauncher.launch("image/*")
                        }
                    )

                    ScreenshotUploadAndAnalysisCard(
                        pairs = pairs,
                        timeframes = timeframes,
                        selectedPair = selectedPair,
                        selectedTimeframe = selectedTimeframe,
                        onSelectPair = { selectedPair = it },
                        onSelectTimeframe = { selectedTimeframe = it },
                        selectedUri = selectedScreenshotUri,
                        onPickImage = { imagePickerLauncher.launch("image/*") },
                        onAnalyzeNow = {
                            val metrics = selectedScreenshotUri?.let {
                                ScreenshotChartAnalyzer.inspectUri(context, it)
                            }
                            report = ScreenshotChartAnalyzer.buildReport(
                                selectedPair,
                                selectedTimeframe,
                                metrics
                            )
                            selectedTab = ApexTab.ANALYSIS
                        }
                    )

                    if (report != null) {
                        AnalysisReportCard(report = report!!)
                    }

                    StrictRulesSummaryCard()
                }

                ApexTab.ANALYSIS -> {
                    ScreenshotUploadAndAnalysisCard(
                        pairs = pairs,
                        timeframes = timeframes,
                        selectedPair = selectedPair,
                        selectedTimeframe = selectedTimeframe,
                        onSelectPair = { selectedPair = it },
                        onSelectTimeframe = { selectedTimeframe = it },
                        selectedUri = selectedScreenshotUri,
                        onPickImage = { imagePickerLauncher.launch("image/*") },
                        onAnalyzeNow = {
                            val metrics = selectedScreenshotUri?.let {
                                ScreenshotChartAnalyzer.inspectUri(context, it)
                            }
                            report = ScreenshotChartAnalyzer.buildReport(
                                selectedPair,
                                selectedTimeframe,
                                metrics
                            )
                        }
                    )

                    if (report != null) {
                        AnalysisReportCard(report = report!!)
                    } else {
                        Surface(
                            color = ApexCardDark,
                            shape = RoundedCornerShape(16.dp),
                            border = BorderStroke(1.dp, ApexCyan.copy(alpha = 0.25f)),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Text(
                                text = "Zabi hoton screenshot na kasuwa (ko wani pair) sannan danna 'Analyze Screenshot' domin ganin nazari bisa abin da ke cikin hoton kawai.",
                                color = ApexTextMuted,
                                fontSize = 13.sp,
                                modifier = Modifier.padding(16.dp)
                            )
                        }
                    }
                }

                ApexTab.RULES -> {
                    StrictRulesSummaryCard()
                    WhatAppDoesCard()
                }

                ApexTab.MORE -> {
                    WhatAppDoesCard()
                    StrictRulesSummaryCard()
                }
            }

            Spacer(modifier = Modifier.height(12.dp))
        }
    }
}

@Composable
private fun ApexTopHeader(onQuickUpload: () -> Unit) {
    Surface(
        color = Color(0xFF0A1024),
        modifier = Modifier.fillMaxWidth()
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 14.dp, vertical = 10.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Image(
                    painter = painterResource(id = R.drawable.apex_logo),
                    contentDescription = "Apex Trade Pro Logo",
                    modifier = Modifier
                        .size(38.dp)
                        .clip(RoundedCornerShape(10.dp)),
                    contentScale = ContentScale.Crop
                )
                Spacer(modifier = Modifier.width(10.dp))
                Column {
                    Text(
                        text = "APEX TRADE PRO",
                        color = ApexTextPrimary,
                        fontWeight = FontWeight.Bold,
                        fontSize = 16.sp
                    )
                    Text(
                        text = "Screenshot Chart Reader • No Fake Data",
                        color = ApexGold,
                        fontSize = 11.sp
                    )
                }
            }

            FilledTonalButton(
                onClick = onQuickUpload,
                colors = ButtonDefaults.filledTonalButtonColors(
                    containerColor = ApexCardAlt,
                    contentColor = ApexCyan
                ),
                contentPadding = PaddingValues(horizontal = 12.dp, vertical = 6.dp)
            ) {
                Icon(Icons.Default.UploadFile, contentDescription = null, modifier = Modifier.size(16.dp))
                Spacer(modifier = Modifier.width(6.dp))
                Text("Screenshot", fontSize = 12.sp)
            }
        }
    }
}

@Composable
private fun HeroBannerCard(onStartAnalysis: () -> Unit) {
    Surface(
        shape = RoundedCornerShape(18.dp),
        border = BorderStroke(1.dp, ApexCyan.copy(alpha = 0.4f)),
        modifier = Modifier.fillMaxWidth()
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .background(
                    Brush.horizontalGradient(
                        listOf(Color(0xFF0E1B3B), Color(0xFF1A1845), Color(0xFF0D2847))
                    )
                )
                .padding(16.dp)
        ) {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Surface(
                    color = ApexCyan.copy(alpha = 0.16f),
                    shape = RoundedCornerShape(8.dp)
                ) {
                    Text(
                        text = "APEX TRADE PRO • KOTLIN ANDROID APP",
                        color = ApexCyan,
                        fontSize = 11.sp,
                        fontWeight = FontWeight.SemiBold,
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                    )
                }

                Text(
                    text = "Nazartar Screenshot din Market Bisa Abin da Ke Ciki Kawai",
                    color = ApexTextPrimary,
                    fontSize = 18.sp,
                    fontWeight = FontWeight.Bold,
                    lineHeight = 23.sp
                )

                Text(
                    text = "Yana karbar hoton screenshot na kowane pair, yana duba abin da ke bayyane a hoton kawai, ba tare da kirkirar fake analysis ko tabbataccen signal ba.",
                    color = ApexTextMuted,
                    fontSize = 12.5.sp,
                    lineHeight = 18.sp
                )

                Image(
                    painter = painterResource(id = R.drawable.apex_dashboard_preview),
                    contentDescription = "Apex Trade Pro Interface Preview",
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(145.dp)
                        .clip(RoundedCornerShape(12.dp)),
                    contentScale = ContentScale.Crop
                )

                Button(
                    onClick = onStartAnalysis,
                    colors = ButtonDefaults.buttonColors(
                        containerColor = ApexCyan,
                        contentColor = Color(0xFF061124)
                    ),
                    shape = RoundedCornerShape(10.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Icon(Icons.Default.ImageSearch, contentDescription = null, modifier = Modifier.size(18.dp))
                    Spacer(modifier = Modifier.width(8.dp))
                    Text("Zabi Screenshot na Market Yanzu", fontWeight = FontWeight.Bold)
                }
            }
        }
    }
}

@Composable
private fun ScreenshotUploadAndAnalysisCard(
    pairs: List<String>,
    timeframes: List<String>,
    selectedPair: String,
    selectedTimeframe: String,
    onSelectPair: (String) -> Unit,
    onSelectTimeframe: (String) -> Unit,
    selectedUri: Uri?,
    onPickImage: () -> Unit,
    onAnalyzeNow: () -> Unit
) {
    Surface(
        color = ApexCardDark,
        shape = RoundedCornerShape(16.dp),
        border = BorderStroke(1.dp, ApexPurple.copy(alpha = 0.35f)),
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(
            modifier = Modifier.padding(14.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Text(
                text = "Saka Screenshot din Market",
                color = ApexTextPrimary,
                fontWeight = FontWeight.Bold,
                fontSize = 15.sp
            )

            Text(
                text = "Zabi Pair (ko a rubuta a kan hoton):",
                color = ApexTextMuted,
                fontSize = 12.sp
            )
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                pairs.forEach { pair ->
                    val active = pair == selectedPair
                    FilterChip(
                        selected = active,
                        onClick = { onSelectPair(pair) },
                        label = { Text(pair, fontSize = 12.sp) }
                    )
                }
            }

            Text(
                text = "Zabi Timeframe:",
                color = ApexTextMuted,
                fontSize = 12.sp
            )
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                timeframes.forEach { tf ->
                    val active = tf == selectedTimeframe
                    FilterChip(
                        selected = active,
                        onClick = { onSelectTimeframe(tf) },
                        label = { Text(tf, fontSize = 12.sp) }
                    )
                }
            }

            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(150.dp)
                    .clip(RoundedCornerShape(12.dp))
                    .background(ApexCardAlt)
                    .clickable { onPickImage() },
                contentAlignment = Alignment.Center
            ) {
                if (selectedUri != null) {
                    Image(
                        painter = rememberAsyncImagePainter(selectedUri),
                        contentDescription = "Selected Market Screenshot",
                        modifier = Modifier.fillMaxSize(),
                        contentScale = ContentScale.Fit
                    )
                } else {
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Icon(
                            Icons.Default.CloudUpload,
                            contentDescription = null,
                            tint = ApexCyan,
                            modifier = Modifier.size(34.dp)
                        )
                        Spacer(modifier = Modifier.height(6.dp))
                        Text(
                            text = "Danna nan don zabar screenshot daga waya",
                            color = ApexTextPrimary,
                            fontSize = 13.sp,
                            fontWeight = FontWeight.Medium
                        )
                    }
                }
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                OutlinedButton(
                    onClick = onPickImage,
                    modifier = Modifier.weight(1f),
                    shape = RoundedCornerShape(10.dp)
                ) {
                    Text("Canza Hoto", color = ApexTextPrimary)
                }
                Button(
                    onClick = onAnalyzeNow,
                    modifier = Modifier.weight(1.3f),
                    shape = RoundedCornerShape(10.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = ApexPurple,
                        contentColor = Color.White
                    )
                ) {
                    Text("Yi Nazari (No Fake)", fontWeight = FontWeight.Bold)
                }
            }
        }
    }
}

@Composable
private fun AnalysisReportCard(report: ChartAnalysisReport) {
    Surface(
        color = ApexCardDark,
        shape = RoundedCornerShape(16.dp),
        border = BorderStroke(
            1.dp,
            if (report.isImageSufficient) ApexGreen.copy(alpha = 0.5f) else ApexGold.copy(alpha = 0.6f)
        ),
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(
            modifier = Modifier.padding(14.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "Sakamakon Duban Hoto (${report.pairLabel} • ${report.timeframeLabel})",
                    color = ApexTextPrimary,
                    fontWeight = FontWeight.Bold,
                    fontSize = 14.sp,
                    modifier = Modifier.weight(1f)
                )
                Surface(
                    color = if (report.isImageSufficient) ApexGreen.copy(alpha = 0.18f) else ApexGold.copy(alpha = 0.18f),
                    shape = RoundedCornerShape(6.dp)
                ) {
                    Text(
                        text = if (report.isImageSufficient) "Hoto Ya Cika" else "Hoto Bai Cika Ba",
                        color = if (report.isImageSufficient) ApexGreen else ApexGold,
                        fontSize = 11.sp,
                        fontWeight = FontWeight.SemiBold,
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                    )
                }
            }

            Text(text = report.qualityNote, color = ApexTextMuted, fontSize = 12.5.sp)

            Text(
                text = "Abin da aka gani a hoton kawai:",
                color = ApexCyan,
                fontWeight = FontWeight.SemiBold,
                fontSize = 13.sp
            )
            report.observedElements.forEach { item ->
                Text(text = "• $item", color = ApexTextPrimary, fontSize = 12.5.sp)
            }

            Text(
                text = "Abin da ba a iya tabbatarwa daga hoto guda ba:",
                color = ApexGold,
                fontWeight = FontWeight.SemiBold,
                fontSize = 13.sp
            )
            report.missingFromScreenshot.forEach { item ->
                Text(text = "• $item", color = ApexTextMuted, fontSize = 12.sp)
            }

            Surface(
                color = ApexCardAlt,
                shape = RoundedCornerShape(10.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                Text(
                    text = report.referenceWatchNote,
                    color = ApexTextPrimary,
                    fontSize = 12.5.sp,
                    modifier = Modifier.padding(10.dp)
                )
            }

            Text(
                text = report.disclaimer,
                color = ApexRed.copy(alpha = 0.9f),
                fontSize = 11.5.sp,
                lineHeight = 16.sp
            )
        }
    }
}

@Composable
private fun WhatAppDoesCard() {
    Surface(
        color = ApexCardDark,
        shape = RoundedCornerShape(16.dp),
        border = BorderStroke(1.dp, ApexCyan.copy(alpha = 0.25f)),
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(
            modifier = Modifier.padding(14.dp),
            verticalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            Text(
                text = "Abubuwan da Apex Trade Pro Zai Rika Yi",
                color = ApexCyan,
                fontWeight = FontWeight.Bold,
                fontSize = 14.sp
            )
            Text("• Karbar hoton screenshot na chart daga waya don kowane pair.", color = ApexTextPrimary, fontSize = 12.5.sp)
            Text("• Duba haske, girma, da alamomin da ke bayyane a cikin hoton kawai.", color = ApexTextPrimary, fontSize = 12.5.sp)
            Text("• Nuna yankin kallo (reference watch area) ba tare da tabbatar da riba ko signal ba.", color = ApexTextPrimary, fontSize = 12.5.sp)
            Text("• Bayyana iyakar hoto guda daya da gargadin hadarin ciniki.", color = ApexTextPrimary, fontSize = 12.5.sp)
        }
    }
}

@Composable
private fun StrictRulesSummaryCard() {
    Surface(
        color = ApexCardDark,
        shape = RoundedCornerShape(16.dp),
        border = BorderStroke(1.dp, ApexGold.copy(alpha = 0.35f)),
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(
            modifier = Modifier.padding(14.dp),
            verticalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            Text(
                text = "Dokokin Hana Kirkirar Karya (Rules to Avoid)",
                color = ApexGold,
                fontWeight = FontWeight.Bold,
                fontSize = 14.sp
            )
            Text("• Kada ya kirkiri bayani, layi, ko indicator da ba ya cikin hoton.", color = ApexTextPrimary, fontSize = 12.5.sp)
            Text("• Kada ya ce farashi zai hau ko fadi da tabbaci (no fake predictions).", color = ApexTextPrimary, fontSize = 12.5.sp)
            Text("• Kada ya ba da umarnin 'ka sayi yanzu' ko 'ka sayar yanzu' a matsayin signal.", color = ApexTextPrimary, fontSize = 12.5.sp)
            Text("• Kada ya boye rashin isasshen haske ko karancin bayani a screenshot.", color = ApexTextPrimary, fontSize = 12.5.sp)
        }
    }
}

@Composable
private fun ApexBottomNav(
    currentTab: ApexTab,
    onSelectTab: (ApexTab) -> Unit
) {
    Surface(
        color = Color(0xFF0A1024),
        modifier = Modifier.fillMaxWidth()
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 8.dp, vertical = 8.dp),
            horizontalArrangement = Arrangement.SpaceAround,
            verticalAlignment = Alignment.CenterVertically
        ) {
            ApexTab.entries.forEach { tab ->
                val selected = tab == currentTab
                val icon = when (tab) {
                    ApexTab.HOME -> Icons.Filled.Home
                    ApexTab.ANALYSIS -> Icons.Filled.CandlestickChart
                    ApexTab.RULES -> Icons.Filled.Shield
                    ApexTab.MORE -> Icons.Filled.MoreHoriz
                }
                Column(
                    horizontalAlignment = Alignment.CenterHorizontally,
                    modifier = Modifier
                        .clip(RoundedCornerShape(10.dp))
                        .clickable { onSelectTab(tab) }
                        .padding(horizontal = 12.dp, vertical = 4.dp)
                ) {
                    Icon(
                        imageVector = icon,
                        contentDescription = tab.title,
                        tint = if (selected) ApexCyan else ApexTextMuted,
                        modifier = Modifier.size(22.dp)
                    )
                    Spacer(modifier = Modifier.height(2.dp))
                    Text(
                        text = tab.title,
                        color = if (selected) ApexCyan else ApexTextMuted,
                        fontSize = 11.sp,
                        fontWeight = if (selected) FontWeight.Bold else FontWeight.Normal
                    )
                }
            }
        }
    }
}
