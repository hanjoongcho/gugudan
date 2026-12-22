package me.blog.korn123.gugudan.ui.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color

val TealPrimary = Color(0xFF12AFB6)
val TealPrimaryContainer = Color(0xFFD2F1F3)
val TealSecondary = Color(0xFF00A896)
val TealContainer = Color(0xFFD7F5F0)
val SunnyTertiary = Color(0xFFFFB703)
val WarmBackground = Color(0xFFFFFBF7)
val CardSurface = Color(0xFFFFFFFF)
val InkDark = Color(0xFF231F20)
val InkMuted = Color(0xFF6B6566)
val CorrectGreen = Color(0xFF2E9E5B)
val WrongRed = Color(0xFFE04848)

private val GugudanColorScheme =
    lightColorScheme(
        primary = TealPrimary,
        onPrimary = Color.White,
        primaryContainer = TealPrimaryContainer,
        onPrimaryContainer = Color(0xFF00363B),
        secondary = TealSecondary,
        onSecondary = Color.White,
        secondaryContainer = TealContainer,
        onSecondaryContainer = Color(0xFF003B34),
        tertiary = SunnyTertiary,
        background = WarmBackground,
        onBackground = InkDark,
        surface = CardSurface,
        onSurface = InkDark,
        onSurfaceVariant = InkMuted,
    )

@Composable
fun GugudanTheme(content: @Composable () -> Unit) {
    MaterialTheme(
        colorScheme = GugudanColorScheme,
        content = content,
    )
}
