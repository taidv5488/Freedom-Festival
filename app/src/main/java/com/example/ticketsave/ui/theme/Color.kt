package com.example.ticketsave.ui.theme

import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color

// TicketSave Soft-3D Brand Palette
val LogoPinkStart = Color(0xFFFF2A7A)
val LogoPinkEnd = Color(0xFFE11D48)

// Primary Blue (Soft-3D Glossy Blue from design)
val SecondaryBlue = Color(0xFF1A73F8)
val SecondaryBlueLight = Color(0xFF4CA3FF)
val SecondaryBlueDark = Color(0xFF0B57D0)
val PastelBlueBg = Color(0xFFEAF2FF)
val SoftBlueSurface = Color(0xFFF2F6FE)
val BorderBlueLight = Color(0xFFD6E6FF)

// Primary Orange (Warm Glossy Orange from design)
val PrimaryOrange = Color(0xFFFF7A18)
val PrimaryOrangeLight = Color(0xFFFF9F43)
val PrimaryOrangeDark = Color(0xFFEC5800)
val PastelOrangeBg = Color(0xFFFFF2E6)
val BorderOrangeLight = Color(0xFFFFCFA6)

// Semantic & Accent Colors
val SuccessGreen = Color(0xFF22C55E)
val SuccessGreenDark = Color(0xFF16A34A)
val PastelGreenBg = Color(0xFFE5F9ED)

val DiscountBadgeRed = Color(0xFFFF4D4F)
val PastelRedBg = Color(0xFFFFECEE)

val BrandPurple = Color(0xFF8B5CF6)
val PastelPurpleBg = Color(0xFFF3ECFF)

val BrandGold = Color(0xFFFFB020)
val BrandGoldDark = Color(0xFFF59E0B)

// Neutrals
val DarkNavy = Color(0xFF0F172A)
val SurfaceDark = Color(0xFF1E293B)
val SurfaceVariantDark = Color(0xFF273449)

val BackgroundLight = Color(0xFFF7FAFF)
val SurfaceLight = Color(0xFFFFFFFF)

val TextPrimary = Color(0xFF141E30)
val TextSecondary = Color(0xFF6B7B93)
val CategoryChipBg = Color(0xFFEFF4FC)

// Shared Soft-3D Gradients
val BlueButtonGradient = Brush.horizontalGradient(
    colors = listOf(Color(0xFF3B93FF), Color(0xFF166CF5), Color(0xFF0D59E6))
)

val OrangeButtonGradient = Brush.horizontalGradient(
    colors = listOf(Color(0xFFFF9A3C), Color(0xFFFF7A18), Color(0xFFF25C05))
)

val ProfileHeaderGradient = Brush.linearGradient(
    colors = listOf(Color(0xFF3390FF), Color(0xFF1A73F8), Color(0xFF0E5BD8))
)

val TicketDetailHeaderGradient = Brush.verticalGradient(
    colors = listOf(Color(0xFF1E7BFF), Color(0xFF6D8EB8), Color(0xFFFF8824))
)
