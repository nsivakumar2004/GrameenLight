package com.grameenlight.app.ui.theme

import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color

// Dark theme palette
val GreenPrimary    = Color(0xFF4ADE80)
val GreenDark       = Color(0xFF16A34A)
val GreenContainer  = Color(0xFF14532D)
val BgDark          = Color(0xFF1A1C1E)
val SurfaceDark     = Color(0xFF1A1C1E)
val SurfaceVariantDark = Color(0xFF2A2D31)
val BorderDark      = Color(0xFF323639)
val OnBgDark        = Color(0xFFD1E3FF) // Light Blue for dark theme text
val OnBgDimDark     = Color(0xFF93C5FD) // Sky Blue for dimmed text

// Light theme palette
val GreenPrimaryLight   = Color(0xFF16A34A)
val BgLight             = Color(0xFFF8FAFC)
val SurfaceLight        = Color(0xFFFFFFFF)
val SurfaceVariantLight = Color(0xFFF1F5F9)
val BorderLight         = Color(0xFFE2E8F0)
val OnBgLight           = Color(0xFF1E3A8A) // Deep Blue for light theme text
val OnBgDimLight        = Color(0xFF3B82F6) // Bright Blue for dimmed text

// Status colors
val StatusWorking   = Color(0xFF22C55E)
val StatusFused     = Color(0xFFEF4444)
val StatusBurning   = Color(0xFFF59E0B)
val StatusFixed     = Color(0xFF22C55E)
val StatusAssigned  = Color(0xFF3B82F6)
val StatusPending   = Color(0xFFF59E0B)

// Misc
val Amber           = Color(0xFFFBBF24)
val Blue            = Color(0xFF93C5FD)
val Purple          = Color(0xFFA78BFA)

// Gradients
val PrimaryGradient = Brush.horizontalGradient(
    colors = listOf(Color(0xFF22C55E), Color(0xFF10B981))
)

val HeaderGradientDark = Brush.verticalGradient(
    colors = listOf(Color(0xFF111E17), Color(0xFF1A1C1E))
)
