package com.apextrade.pro.model

data class ImageVisualMetrics(
    val widthPx: Int,
    val heightPx: Int,
    val aspectRatio: Float,
    val averageLuma: Float,
    val contrastStdDev: Float,
    val edgeDensity: Float,
    val greenRatio: Float,
    val redRatio: Float,
    val upperHalfLuma: Float,
    val lowerHalfLuma: Float
)

data class ChartAnalysisReport(
    val pairLabel: String,
    val timeframeLabel: String,
    val isImageSufficient: Boolean,
    val qualityNote: String,
    val observedElements: List<String>,
    val missingFromScreenshot: List<String>,
    val referenceWatchNote: String,
    val strictRuleCompliance: String,
    val disclaimer: String
)
