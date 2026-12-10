package com.apextrade.pro.ui.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color

val ApexBgDark = Color(0xFF070B19)
val ApexCardDark = Color(0xFF0E1730)
val ApexCardAlt = Color(0xFF132042)
val ApexCyan = Color(0xFF23A6FF)
val ApexPurple = Color(0xFF7B4DFF)
val ApexGold = Color(0xFFF6BE38)
val ApexGreen = Color(0xFF24D17E)
val ApexRed = Color(0xFFFF5A6E)
val ApexTextPrimary = Color(0xFFF4F7FF)
val ApexTextMuted = Color(0xFF9FB0D4)

private val ApexDarkColorScheme = darkColorScheme(
    primary = ApexCyan,
    secondary = ApexPurple,
    tertiary = ApexGold,
    background = ApexBgDark,
    surface = ApexCardDark,
    onPrimary = Color(0xFF041021),
    onSecondary = Color.White,
    onTertiary = Color(0xFF1A1200),
    onBackground = ApexTextPrimary,
    onSurface = ApexTextPrimary
)

@Composable
fun ApexTradeProTheme(content: @Composable () -> Unit) {
    MaterialTheme(
        colorScheme = ApexDarkColorScheme,
        content = content
    )
}
