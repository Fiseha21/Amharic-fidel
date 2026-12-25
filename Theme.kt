package com.fiseha.fidelstudio.ui.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color

val EmeraldDeep = Color(0xFF0F5E45)
val EmeraldSoft = Color(0xFFE8F2EE)
val OchreGold = Color(0xFFB5820D)
val OchreSoft = Color(0xFFFBF4E2)
val CrimsonError = Color(0xFFB42318)
val CrimsonSoft = Color(0xFFFDECEB)
val CanvasBg = Color(0xFFF6F8F6)
val SurfaceWhite = Color(0xFFFFFFFF)
val InkPrimary = Color(0xFF141D1A)
val InkMuted = Color(0xFF54635E)
val Hairline = Color(0xFFE1E7E4)

private val FidelColorScheme = lightColorScheme(
    primary = EmeraldDeep,
    onPrimary = Color.White,
    primaryContainer = EmeraldSoft,
    onPrimaryContainer = EmeraldDeep,
    secondary = OchreGold,
    onSecondary = Color.White,
    error = CrimsonError,
    errorContainer = CrimsonSoft,
    onErrorContainer = CrimsonError,
    background = CanvasBg,
    onBackground = InkPrimary,
    surface = SurfaceWhite,
    onSurface = InkPrimary,
    outlineVariant = Hairline,
)

@Composable
fun FidelStudioTheme(content: @Composable () -> Unit) {
    MaterialTheme(
        colorScheme = FidelColorScheme,
        content = content
    )
}
