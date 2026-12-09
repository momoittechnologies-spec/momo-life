package com.momoit.momolife.ui.theme

import androidx.compose.material3.Typography
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.Font
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.sp
import com.momoit.momolife.R

val MomoDisplayFamily = FontFamily(
    Font(R.font.plus_jakarta_sans, FontWeight.SemiBold),
    Font(R.font.plus_jakarta_sans, FontWeight.Bold),
    Font(R.font.noto_sans_telugu, FontWeight.Bold)
)

val MomoBodyFamily = FontFamily(
    Font(R.font.inter, FontWeight.Normal),
    Font(R.font.inter, FontWeight.Medium),
    Font(R.font.inter, FontWeight.SemiBold),
    Font(R.font.noto_sans_telugu, FontWeight.Normal)
)

fun momoTypography(comfortMode: Boolean): Typography {
    val scale = if (comfortMode) 1.24f else 1.0f
    return Typography(
        displaySmall = TextStyle(
            fontFamily = MomoDisplayFamily,
            fontWeight = FontWeight.Bold,
            fontSize = (27f * scale).sp,
            lineHeight = (35f * scale).sp,
            letterSpacing = (-0.5f).sp
        ),
        headlineSmall = TextStyle(
            fontFamily = MomoDisplayFamily,
            fontWeight = FontWeight.Bold,
            fontSize = (21f * scale).sp,
            lineHeight = (29f * scale).sp
        ),
        titleMedium = TextStyle(
            fontFamily = MomoBodyFamily,
            fontWeight = FontWeight.SemiBold,
            fontSize = (15.5f * scale).sp,
            lineHeight = (23f * scale).sp
        ),
        bodyMedium = TextStyle(
            fontFamily = MomoBodyFamily,
            fontWeight = FontWeight.Normal,
            fontSize = (14.5f * scale).sp,
            lineHeight = (23f * scale).sp
        ),
        labelLarge = TextStyle(
            fontFamily = MomoBodyFamily,
            fontWeight = FontWeight.SemiBold,
            fontSize = (14f * scale).sp,
            lineHeight = (20f * scale).sp
        ),
        labelSmall = TextStyle(
            fontFamily = MomoBodyFamily,
            fontWeight = FontWeight.Medium,
            fontSize = (12f * scale).sp,
            lineHeight = (18f * scale).sp
        )
    )
}
