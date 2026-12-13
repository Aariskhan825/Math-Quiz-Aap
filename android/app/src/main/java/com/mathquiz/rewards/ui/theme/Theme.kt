package com.mathquiz.rewards.ui.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Typography
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.sp

val BrandIndigo = Color(0xFF4F46E5)
val BrandIndigoDark = Color(0xFF3730A3)
val BrandSurface = Color(0xFFF8FAFC)
val BrandCard = Color(0xFFFFFFFF)
val CoinGold = Color(0xFFF59E0B)
val CoinGoldLight = Color(0xFFFEF3C7)
val EmeraldGreen = Color(0xFF10B981)
val EmeraldLight = Color(0xFFD1FAE5)
val RoseRed = Color(0xFFEF4444)
val RoseLight = Color(0xFFFEE2E2)
val SlateText = Color(0xFF0F172A)
val SlateMuted = Color(0xFF64748B)
val BorderLight = Color(0xFFE2E8F0)

val RankGold = Color(0xFFF59E0B)
val RankSilver = Color(0xFF94A3B8)
val RankBronze = Color(0xFFD97706)

private val AppColorScheme = lightColorScheme(
    primary = BrandIndigo,
    onPrimary = Color.White,
    primaryContainer = Color(0xFFE0E7FF),
    onPrimaryContainer = BrandIndigoDark,
    secondary = EmeraldGreen,
    onSecondary = Color.White,
    background = BrandSurface,
    onBackground = SlateText,
    surface = BrandCard,
    onSurface = SlateText,
    surfaceVariant = Color(0xFFF1F5F9),
    onSurfaceVariant = SlateMuted,
    error = RoseRed,
    onError = Color.White,
    outline = BorderLight
)

private val AppTypography = Typography(
    headlineMedium = TextStyle(
        fontWeight = FontWeight.Bold,
        fontSize = 24.sp,
        color = SlateText
    ),
    titleLarge = TextStyle(
        fontWeight = FontWeight.Bold,
        fontSize = 20.sp,
        color = SlateText
    ),
    titleMedium = TextStyle(
        fontWeight = FontWeight.SemiBold,
        fontSize = 16.sp,
        color = SlateText
    ),
    bodyMedium = TextStyle(
        fontSize = 14.sp,
        color = SlateText
    ),
    labelMedium = TextStyle(
        fontWeight = FontWeight.SemiBold,
        fontSize = 12.sp
    )
)

@Composable
fun MathQuizRewardsTheme(content: @Composable () -> Unit) {
    MaterialTheme(
        colorScheme = AppColorScheme,
        typography = AppTypography,
        content = content
    )
}
