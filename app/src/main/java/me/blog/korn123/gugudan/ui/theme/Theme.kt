package me.blog.korn123.gugudan.ui.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color

val TealPrimary = Color(0xFF07ABB3)
val TealPrimaryContainer = Color(0xFFCEF2F4)
val OnTealPrimary = Color(0xFF00363A)
val CoralSecondary = Color(0xFFC2491F)
val CoralSecondaryContainer = Color(0xFFFFE5DA)
val OnCoralSecondaryContainer = Color(0xFF5A1D06)
val SunnyTertiary = Color(0xFFFFB703)
val SunnyTertiaryContainer = Color(0xFFFFF1C2)
val OnSunnyTertiaryContainer = Color(0xFF3D2E00)
val WarmBackground = Color(0xFFFFFBF7)
val CardSurface = Color(0xFFFFFFFF)
val WarmSurfaceVariant = Color(0xFFF2ECE6)
val WarmOutline = Color(0xFF8A8180)
val WarmOutlineVariant = Color(0xFFDCD4CE)
val InkDark = Color(0xFF231F20)
val InkMuted = Color(0xFF6B6566)
val CorrectGreen = Color(0xFF2E9E5B)
val WrongRed = Color(0xFFE04848)

private val GugudanColorScheme =
    lightColorScheme(
        primary = TealPrimary,
        onPrimary = OnTealPrimary,
        primaryContainer = TealPrimaryContainer,
        onPrimaryContainer = OnTealPrimary,
        secondary = CoralSecondary,
        onSecondary = Color.White,
        secondaryContainer = CoralSecondaryContainer,
        onSecondaryContainer = OnCoralSecondaryContainer,
        tertiary = SunnyTertiary,
        onTertiary = InkDark,
        tertiaryContainer = SunnyTertiaryContainer,
        onTertiaryContainer = OnSunnyTertiaryContainer,
        background = WarmBackground,
        onBackground = InkDark,
        surface = CardSurface,
        onSurface = InkDark,
        surfaceVariant = WarmSurfaceVariant,
        onSurfaceVariant = InkMuted,
        outline = WarmOutline,
        outlineVariant = WarmOutlineVariant,
    )

@Composable
fun GugudanTheme(content: @Composable () -> Unit) {
    MaterialTheme(
        colorScheme = GugudanColorScheme,
        content = content,
    )
}
