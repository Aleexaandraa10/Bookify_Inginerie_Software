package com.bookifyapp.presentation.ui.theme

import androidx.compose.material3.Typography
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.Font
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.sp
import com.bookifyapp.R

/* ---------- FONT FAMILY ---------- */

val Lillex = FontFamily(
    Font(R.font.lilex_light, FontWeight.Light),
    Font(R.font.lilex_regular, FontWeight.Normal),
    Font(R.font.lilex_medium, FontWeight.Medium)
)

/* ---------- TYPOGRAPHY ---------- */

val Typography = Typography(

    /* 🔹 Body text / input text */
    bodyLarge = TextStyle(
        fontFamily = Lillex,
        fontWeight = FontWeight.Normal,
        fontSize = 16.sp,
        lineHeight = 24.sp,
        letterSpacing = 0.5.sp
    ),

    /* 🔹 Smaller body (TextField text) */
    bodyMedium = TextStyle(
        fontFamily = Lillex,
        fontWeight = FontWeight.Normal,
        fontSize = 14.sp,
        lineHeight = 20.sp
    ),

    /* 🔹 Big titles (Register / Login title) */
    titleLarge = TextStyle(
        fontFamily = Lillex,
        fontWeight = FontWeight.Medium,
        fontSize = 48.sp,
        lineHeight = 52.sp
    ),

    /* 🔹 Section titles / buttons */
    titleMedium = TextStyle(
        fontFamily = Lillex,
        fontWeight = FontWeight.Medium,
        fontSize = 16.sp
    ),

    /* 🔹 Labels (Email / Password) */
    labelSmall = TextStyle(
        fontFamily = Lillex,
        fontWeight = FontWeight.Light,
        fontSize = 11.sp,
        lineHeight = 16.sp,
        letterSpacing = 0.5.sp
    )
)
