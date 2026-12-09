package com.momoit.momolife.ui.theme

import androidx.compose.runtime.Immutable
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color

object BrandTokens {
    val MidnightIndigo = Color(0xFF1A0F5C)
    val IntelligenceViolet = Color(0xFF6A00FF)
    val HumanityPink = Color(0xFFFF3D8F)
    val EnergyOrange = Color(0xFFFF8A00)
    val DarkSurface = Color(0xFF100B35)

    val SignatureGradient = Brush.linearGradient(
        colors = listOf(IntelligenceViolet, HumanityPink, EnergyOrange)
    )
}

@Immutable
data class MomoColors(
    val bgCanvas: Color,
    val bgSurface: Color,
    val bgElevated: Color,
    val bgSubtle: Color,
    val bgPersonal: Color,
    val bgAi: Color,
    val bgDue: Color,
    val textPrimary: Color,
    val textSecondary: Color,
    val textMuted: Color,
    val btnPrimaryBg: Color,
    val btnPrimaryFg: Color,
    val btnAiBg: Color,
    val btnAiFg: Color,
    val btnSecBg: Color,
    val btnSecFg: Color,
    val btnDangerBg: Color,
    val btnDangerFg: Color,
    val accentPrimary: Color,
    val accentAi: Color,
    val accentDue: Color,
    val statusSuccess: Color,
    val statusSuccessBg: Color,
    val statusWarning: Color,
    val statusWarningBg: Color,
    val statusDanger: Color,
    val statusDangerBg: Color,
    val borderSubtle: Color,
    val borderStrong: Color,
    val isDark: Boolean
)

val LightMomoColors = MomoColors(
    bgCanvas = Color(0xFFFAF9FE),
    bgSurface = Color(0xFFFFFFFF),
    bgElevated = Color(0xFFEEEBF8),
    bgSubtle = Color(0xFFF4F2FA),
    bgPersonal = Color(0xFFEEF0FF),
    bgAi = Color(0xFFF5F0FF),
    bgDue = Color(0xFFFFF3E5),
    textPrimary = Color(0xFF120E36),
    textSecondary = Color(0xFF48426E),
    textMuted = Color(0xFF615B87),
    btnPrimaryBg = Color(0xFF1A0F5C),
    btnPrimaryFg = Color(0xFFFFFFFF),
    btnAiBg = Color(0xFF5400CC),
    btnAiFg = Color(0xFFFFFFFF),
    btnSecBg = Color(0xFFEEEBF8),
    btnSecFg = Color(0xFF1A0F5C),
    btnDangerBg = Color(0xFFB81432),
    btnDangerFg = Color(0xFFFFFFFF),
    accentPrimary = Color(0xFF1A0F5C),
    accentAi = Color(0xFF5400CC),
    accentDue = Color(0xFF8F4200),
    statusSuccess = Color(0xFF0C6E50),
    statusSuccessBg = Color(0xFFE6F6F0),
    statusWarning = Color(0xFF8F4200),
    statusWarningBg = Color(0xFFFFF3E5),
    statusDanger = Color(0xFFB81432),
    statusDangerBg = Color(0xFFFFEBEF),
    borderSubtle = Color(0xFFE6E2F3),
    borderStrong = Color(0xFFCFC9E8),
    isDark = false
)

val DarkMomoColors = MomoColors(
    bgCanvas = Color(0xFF0A0720),
    bgSurface = Color(0xFF100B35),
    bgElevated = Color(0xFF1E1754),
    bgSubtle = Color(0xFF161144),
    bgPersonal = Color(0xFF19144A),
    bgAi = Color(0xFF1D154D),
    bgDue = Color(0xFF2B1A10),
    textPrimary = Color(0xFFF7F6FF),
    textSecondary = Color(0xFFD2CDF0),
    textMuted = Color(0xFFAEA8D8),
    btnPrimaryBg = Color(0xFFC6B4FF),
    btnPrimaryFg = Color(0xFF100B35),
    btnAiBg = Color(0xFF5F25D4),
    btnAiFg = Color(0xFFFFFFFF),
    btnSecBg = Color(0xFF1E1754),
    btnSecFg = Color(0xFFF4F2FF),
    btnDangerBg = Color(0xFFD92B4B),
    btnDangerFg = Color(0xFFFFFFFF),
    accentPrimary = Color(0xFFC6B4FF),
    accentAi = Color(0xFFCFB8FF),
    accentDue = Color(0xFFFFB357),
    statusSuccess = Color(0xFF5EE6B5),
    statusSuccessBg = Color(0x245EE6B5),
    statusWarning = Color(0xFFFFC56B),
    statusWarningBg = Color(0x26FFC56B),
    statusDanger = Color(0xFFFF8299),
    statusDangerBg = Color(0x28FF8299),
    borderSubtle = Color(0xFF28205E),
    borderStrong = Color(0xFF3D3382),
    isDark = true
)

val LocalMomoColors = staticCompositionLocalOf { LightMomoColors }
