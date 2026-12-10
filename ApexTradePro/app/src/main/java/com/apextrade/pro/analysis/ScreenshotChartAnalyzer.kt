package com.apextrade.pro.analysis

import android.content.Context
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.graphics.Color
import android.net.Uri
import com.apextrade.pro.model.ChartAnalysisReport
import com.apextrade.pro.model.ImageVisualMetrics
import kotlin.math.abs
import kotlin.math.sqrt

/**
 * Analyzes ONLY what is visually present inside the user's uploaded chart screenshot.
 * Never fabricates live prices, fake entries, guaranteed signals, or hidden indicators.
 */
object ScreenshotChartAnalyzer {

    fun inspectUri(context: Context, uri: Uri): ImageVisualMetrics? {
        return try {
            context.contentResolver.openInputStream(uri)?.use { stream ->
                val options = BitmapFactory.Options().apply {
                    inSampleSize = 2
                }
                val bitmap = BitmapFactory.decodeStream(stream, null, options) ?: return null
                analyzeBitmap(bitmap)
            }
        } catch (_: Exception) {
            null
        }
    }

    fun analyzeBitmap(bitmap: Bitmap): ImageVisualMetrics {
        val w = bitmap.width.coerceAtLeast(1)
        val h = bitmap.height.coerceAtLeast(1)
        val stepX = (w / 120).coerceAtLeast(1)
        val stepY = (h / 120).coerceAtLeast(1)

        val lumas = ArrayList<Float>()
        var greenCount = 0
        var redCount = 0
        var totalSamples = 0

        var upperSum = 0f
        var upperCount = 0
        var lowerSum = 0f
        var lowerCount = 0

        var y = 0
        while (y < h) {
            var x = 0
            while (x < w) {
                val px = bitmap.getPixel(x, y)
                val r = Color.red(px)
                val g = Color.green(px)
                val b = Color.blue(px)
                val luma = 0.299f * r + 0.587f * g + 0.114f * b
                lumas.add(luma)
                totalSamples++

                if (y < h / 2) {
                    upperSum += luma
                    upperCount++
                } else {
                    lowerSum += luma
                    lowerCount++
                }

                if (g > r + 22 && g > b + 15) {
                    greenCount++
                } else if (r > g + 22 && r > b + 15) {
                    redCount++
                }
                x += stepX
            }
            y += stepY
        }

        val mean = if (lumas.isNotEmpty()) lumas.average().toFloat() else 0f
        var varianceSum = 0f
        for (v in lumas) {
            val diff = v - mean
            varianceSum += diff * diff
        }
        val stdDev = if (lumas.isNotEmpty()) sqrt(varianceSum / lumas.size) else 0f

        var edgeHits = 0
        var edgeChecks = 0
        var row = 0
        while (row < h - stepY) {
            var col = 0
            while (col < w - stepX) {
                val p1 = bitmap.getPixel(col, row)
                val p2 = bitmap.getPixel(col + stepX, row)
                val l1 = 0.299f * Color.red(p1) + 0.587f * Color.green(p1) + 0.114f * Color.blue(p1)
                val l2 = 0.299f * Color.red(p2) + 0.587f * Color.green(p2) + 0.114f * Color.blue(p2)
                if (abs(l1 - l2) > 28f) {
                    edgeHits++
                }
                edgeChecks++
                col += stepX
            }
            row += stepY
        }

        val safeSamples = totalSamples.coerceAtLeast(1).toFloat()
        return ImageVisualMetrics(
            widthPx = w,
            heightPx = h,
            aspectRatio = w.toFloat() / h.toFloat(),
            averageLuma = mean,
            contrastStdDev = stdDev,
            edgeDensity = if (edgeChecks > 0) edgeHits.toFloat() / edgeChecks.toFloat() else 0f,
            greenRatio = greenCount / safeSamples,
            redRatio = redCount / safeSamples,
            upperHalfLuma = if (upperCount > 0) upperSum / upperCount else mean,
            lowerHalfLuma = if (lowerCount > 0) lowerSum / lowerCount else mean
        )
    }

    fun buildReport(
        pairSelection: String,
        timeframeSelection: String,
        metrics: ImageVisualMetrics?
    ): ChartAnalysisReport {
        if (metrics == null) {
            return ChartAnalysisReport(
                pairLabel = pairSelection,
                timeframeLabel = timeframeSelection,
                isImageSufficient = false,
                qualityNote = "Ba a samu karanta hoton screenshot ba ko bai cika ba.",
                observedElements = listOf("Babu bayanin hoto da aka iya tantancewa a halin yanzu."),
                missingFromScreenshot = listOf(
                    "Ba a iya ganin farashi, kyandirori, ko layukan chart ba.",
                    "Ba a tabbatar da timeframe ko sunan pair a cikin hoto ba."
                ),
                referenceWatchNote = "Ba a nuna yankin kallo ba saboda hoton bai karantu ba. Ba a kirkirar bayani ba.",
                strictRuleCompliance = "Dokar hana karya ta yi aiki: an ki kintata kowane bayani.",
                disclaimer = "Nazari ne bisa hoton da aka saka kawai; ba shawara ko tabbacin ciniki ba ne."
            )
        }

        val lowResolution = metrics.widthPx < 240 || metrics.heightPx < 240
        val tooFlat = metrics.contrastStdDev < 10f
        val tooDarkOrWashed = metrics.averageLuma < 8f || metrics.averageLuma > 248f
        val sufficient = !lowResolution && !tooFlat && !tooDarkOrWashed

        val qualityNote = when {
            lowResolution -> "Hoton yana da karamin girma (${metrics.widthPx}x${metrics.heightPx}); wasu rubutu ko layuka na iya boyuwa."
            tooFlat -> "Hoton ba shi da isasshen bambancin launi (low contrast) don tabbatar da dukkan layukan chart."
            tooDarkOrWashed -> "Hasken hoton ya yi duhu ko haske sosai; ana bukatar screenshot mai haske."
            else -> "Hoton yana da isasshen haske da bambanci (${metrics.widthPx}x${metrics.heightPx}) don duba abin da ke bayyane a ciki."
        }

        val observed = ArrayList<String>()
        observed.add("Girman hoton da aka duba: ${metrics.widthPx} x ${metrics.heightPx} px.")
        observed.add("Yawan bambancin layuka/alamomi a hoto (edge density): ${String.format("%.1f", metrics.edgeDensity * 100f)}%.")

        if (metrics.greenRatio > 0.015f || metrics.redRatio > 0.015f) {
            observed.add(
                "An lura da alamomin launi masu kama da kore (${String.format("%.1f", metrics.greenRatio * 100f)}%) da ja (${String.format("%.1f", metrics.redRatio * 100f)}%) a cikin hoton."
            )
        } else {
            observed.add("Babu yawan alamomin launi na ja ko kore da suka fito karara a samfurin pixel na hoton.")
        }

        val verticalShift = metrics.lowerHalfLuma - metrics.upperHalfLuma
        if (abs(verticalShift) > 12f) {
            val side = if (verticalShift > 0f) "kasa" else "sama"
            observed.add("Akwai bambancin haske tsakanin saman hoto da kasansa (bangaren $side ya fi haske/bambanci).")
        }

        val missing = listOf(
            "Ba a karanta ainihin lambobin farashi na live market ba daga hoton kadai.",
            "Ba a tabbatar da makomar kasuwa ko abin da zai faru nan gaba ba.",
            "Idan rubutun pair ko timeframe bai bayyana karara a hoton ba, zabin '$pairSelection' / '$timeframeSelection' zabi ne na mai amfani."
        )

        val watchNote = if (sufficient) {
            "Yankin kallo (reference watch area): duba yankunan da layukan farashi ko alamomin da kuka zana suka hadu a cikin hoton kawai—wannan ba tabbataccen 'entry' ko umarnin saye/sayarwa ba ne."
        } else {
            "Ba a fitar da yankin kallo ba saboda ingancin hoton bai cika ba."
        }

        return ChartAnalysisReport(
            pairLabel = pairSelection,
            timeframeLabel = timeframeSelection,
            isImageSufficient = sufficient,
            qualityNote = qualityNote,
            observedElements = observed,
            missingFromScreenshot = missing,
            referenceWatchNote = watchNote,
            strictRuleCompliance = "An bi doka: an bayyana abin da ke cikin hoton kawai ba tare da kirkirar fake analysis ba.",
            disclaimer = "Gargadi: Ciniki yana da hadari. Wannan nazari ya dogara ne da hoton screenshot da kuka saka kawai ba shawara ko tabbacin riba ba."
        )
    }
}
