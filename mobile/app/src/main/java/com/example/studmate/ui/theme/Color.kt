package com.example.studmate.ui.theme

import androidx.compose.ui.graphics.Color

// StudMate palette — 60/30/10.
//  60% neutral base (Canvas / Surface), 30% ink (text, icons), 10% brand violet (CTAs, key indicators).
// Text hierarchy comes from ink opacity, not from extra colors.

// ---- Brand ----
val Violet = Color(0xFF5B4BFF)          // primary accent (CTA, active state) — 5.4:1 on white
val VioletPressed = Color(0xFF4A3AE8)
val VioletDark = Color(0xFF9D93FF)      // accent in dark mode
val VioletTint = Color(0xFFEFEDFF)      // accent at ~8% on white, secondary buttons / highlights
val VioletTintDark = Color(0xFF262350)

// ---- Neutrals (light) ----
val Canvas = Color(0xFFF6F6F9)
val Surface = Color(0xFFFFFFFF)
val SurfaceSunken = Color(0xFFEFEFF4)
val Ink = Color(0xFF14151A)

// ---- Neutrals (dark) ----
val CanvasDark = Color(0xFF0D0E13)
val SurfaceDark = Color(0xFF17181F)
val SurfaceSunkenDark = Color(0xFF21222B)
val InkDark = Color(0xFFF2F2F7)

// ---- Semantic (used sparingly, only where the meaning matters) ----
val Success = Color(0xFF0E9F6E)
val SuccessTint = Color(0xFFE3F6EE)
val Warning = Color(0xFFC2610C)
val WarningTint = Color(0xFFFDF0E1)
val Danger = Color(0xFFD92D20)
val DangerTint = Color(0xFFFDECEA)

// ---- Category tones: soft solid background + strong foreground, consistent across the app ----
data class Tone(val container: Color, val content: Color)

val ToneAcademic = Tone(Color(0xFFE6EEFF), Color(0xFF2950C9))
val ToneTech = Tone(Color(0xFFEFEDFF), Color(0xFF4F3FE0))
val ToneBusiness = Tone(Color(0xFFFFF1DB), Color(0xFF9A5B00))
val ToneLanguage = Tone(Color(0xFFFFE8F1), Color(0xFFB3245F))
val ToneDesign = Tone(Color(0xFFDDF5F1), Color(0xFF0B7A6A))
val ToneCareer = Tone(Color(0xFFFFEBE3), Color(0xFFB9441A))

val ToneAcademicDark = Tone(Color(0xFF1C2742), Color(0xFFA9C0FF))
val ToneTechDark = Tone(Color(0xFF242150), Color(0xFFB8AFFF))
val ToneBusinessDark = Tone(Color(0xFF3A2C12), Color(0xFFFFCB7A))
val ToneLanguageDark = Tone(Color(0xFF3B1A29), Color(0xFFFFA8CB))
val ToneDesignDark = Tone(Color(0xFF123530), Color(0xFF8BE3D4))
val ToneCareerDark = Tone(Color(0xFF3C2117), Color(0xFFFFB497))
