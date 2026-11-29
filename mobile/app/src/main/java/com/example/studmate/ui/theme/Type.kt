package com.example.studmate.ui.theme

import androidx.compose.material3.Typography
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.Font
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontVariation
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.em
import androidx.compose.ui.unit.sp
import com.example.studmate.R

/** Plus Jakarta Sans (OFL, by Indonesian foundry Tokotype) — the only family in the app. */
@OptIn(androidx.compose.ui.text.ExperimentalTextApi::class)
val Jakarta = FontFamily(
    Font(R.font.plus_jakarta_sans, FontWeight.Normal, variationSettings = FontVariation.Settings(FontVariation.weight(400))),
    Font(R.font.plus_jakarta_sans, FontWeight.SemiBold, variationSettings = FontVariation.Settings(FontVariation.weight(650))),
)

// Four sizes, two weights. Hierarchy beyond that comes from color opacity.
//   Display 28 · Title 18 · Body 15 · Caption 12   |   Regular 400 · SemiBold 600
private val Display = TextStyle(fontFamily = Jakarta, fontWeight = FontWeight.SemiBold, fontSize = 28.sp, lineHeight = 34.sp, letterSpacing = (-0.02).em)
private val Title = TextStyle(fontFamily = Jakarta, fontWeight = FontWeight.SemiBold, fontSize = 18.sp, lineHeight = 24.sp, letterSpacing = (-0.01).em)
private val Body = TextStyle(fontFamily = Jakarta, fontWeight = FontWeight.Normal, fontSize = 15.sp, lineHeight = 22.sp)
private val BodyStrong = Body.copy(fontWeight = FontWeight.SemiBold)
private val Caption = TextStyle(fontFamily = Jakarta, fontWeight = FontWeight.Normal, fontSize = 12.sp, lineHeight = 16.sp, letterSpacing = 0.01.em)
private val CaptionStrong = Caption.copy(fontWeight = FontWeight.SemiBold)

val StudMateTypography = Typography(
    displayLarge = Display, displayMedium = Display, displaySmall = Display,
    headlineLarge = Display, headlineMedium = Display, headlineSmall = Display,
    titleLarge = Title, titleMedium = BodyStrong, titleSmall = BodyStrong,
    bodyLarge = Body, bodyMedium = Body, bodySmall = Caption,
    labelLarge = BodyStrong, labelMedium = CaptionStrong, labelSmall = CaptionStrong,
)

/** Tabular figures so prices, counts and stats line up and do not jitter when they change. */
val Numeric = TextStyle(fontFeatureSettings = "tnum, lnum")
