package com.example.a212466_drnorizal_project2.ui.theme

import androidx.compose.material3.Typography
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.sp

// ==========================================
// STUDYBUDDY TYPOGRAPHY
// ==========================================

// Default Android Roboto font
val bodyFontFamily = FontFamily.Default
val displayFontFamily = FontFamily.Default

// Material 3 typography
val AppTypography = Typography(

    displayLarge = Typography().displayLarge.copy(
        fontFamily = displayFontFamily,
        fontWeight = FontWeight.Bold
    ),

    displayMedium = Typography().displayMedium.copy(
        fontFamily = displayFontFamily,
        fontWeight = FontWeight.Bold
    ),

    displaySmall = Typography().displaySmall.copy(
        fontFamily = displayFontFamily,
        fontWeight = FontWeight.Bold
    ),

    headlineLarge = Typography().headlineLarge.copy(
        fontFamily = displayFontFamily,
        fontWeight = FontWeight.Bold
    ),

    headlineMedium = Typography().headlineMedium.copy(
        fontFamily = displayFontFamily,
        fontWeight = FontWeight.Bold
    ),

    headlineSmall = Typography().headlineSmall.copy(
        fontFamily = displayFontFamily,
        fontWeight = FontWeight.SemiBold
    ),

    titleLarge = Typography().titleLarge.copy(
        fontFamily = displayFontFamily,
        fontWeight = FontWeight.Bold
    ),

    titleMedium = Typography().titleMedium.copy(
        fontFamily = displayFontFamily,
        fontWeight = FontWeight.SemiBold
    ),

    titleSmall = Typography().titleSmall.copy(
        fontFamily = displayFontFamily,
        fontWeight = FontWeight.Medium
    ),

    bodyLarge = Typography().bodyLarge.copy(
        fontFamily = bodyFontFamily,
        fontSize = 16.sp
    ),

    bodyMedium = Typography().bodyMedium.copy(
        fontFamily = bodyFontFamily,
        fontSize = 14.sp
    ),

    bodySmall = Typography().bodySmall.copy(
        fontFamily = bodyFontFamily,
        fontSize = 12.sp
    ),

    labelLarge = Typography().labelLarge.copy(
        fontFamily = bodyFontFamily,
        fontWeight = FontWeight.Bold
    ),

    labelMedium = Typography().labelMedium.copy(
        fontFamily = bodyFontFamily
    ),

    labelSmall = Typography().labelSmall.copy(
        fontFamily = bodyFontFamily
    )
)
