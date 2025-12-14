package com.bookifyapp.presentation.ui.theme

import androidx.compose.material3.Typography
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.Font
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.sp
import com.bookifyapp.R

/* ---------- FONT FAMILY ---------- */

val Lilex = FontFamily(
    Font(R.font.lilex_light, FontWeight.Light),
    Font(R.font.lilex_regular, FontWeight.Normal),
    Font(R.font.lilex_medium, FontWeight.Medium),
    Font(R.font.lilex_bold, FontWeight.Bold)
)

/* ---------- TYPOGRAPHY ---------- */

val Typography = Typography(

    /* 🔹 Body text / input text */
    bodyLarge = TextStyle(
        fontFamily = Lilex,
        fontWeight = FontWeight.Normal,
        fontSize = 20.sp,
        lineHeight = 24.sp,
        letterSpacing = 0.5.sp
    ),

    /* 🔹 Smaller body (TextField text) */
    bodyMedium = TextStyle(
        fontFamily = Lilex,
        fontWeight = FontWeight.Normal,
        fontSize = 18.sp,
        lineHeight = 20.sp
    ),

    bodySmall = TextStyle(
        fontFamily = Lilex,
        fontWeight = FontWeight.Normal,
        fontSize = 16.sp,
        lineHeight = 15.sp
    ),

    titleLarge = TextStyle(
        fontFamily = Lilex,
        fontWeight = FontWeight.Bold,
        fontSize = 40.sp,
        lineHeight = 52.sp
    ),

    /* 🔹 Big titles (Register / Login title) */
    titleMedium = TextStyle(
        fontFamily = Lilex,
        fontWeight = FontWeight.Bold,
        fontSize = 25.sp,
        lineHeight = 30.sp
    ),

    /* 🔹 Section titles / buttons */
    titleSmall = TextStyle(
        fontFamily = Lilex,
        fontWeight = FontWeight.Bold,
        fontSize = 20.sp,
        lineHeight = 20.sp
    ),

    /* 🔹 Labels (Email / Password) */
    labelSmall = TextStyle(
        fontFamily = Lilex,
        fontWeight = FontWeight.Light,
        fontSize = 11.sp,
        lineHeight = 16.sp,
        letterSpacing = 0.5.sp
    )
)
