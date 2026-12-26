package chronos.skyco.online.ui

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color

private val LightColors = lightColorScheme(
    primary = Color(0xFF3459A8),
    onPrimary = Color(0xFFFFFFFF),
    primaryContainer = Color(0xFFDCE5FF),
    onPrimaryContainer = Color(0xFF071B49),
    secondary = Color(0xFF59647D),
    background = Color(0xFFF6F7FB),
    surface = Color(0xFFFFFFFF),
    surfaceVariant = Color(0xFFE9ECF4),
    outline = Color(0xFF737B8E)
)

private val DarkColors = darkColorScheme(
    primary = Color(0xFFB6C7FF),
    onPrimary = Color(0xFF142D62),
    primaryContainer = Color(0xFF29447D),
    onPrimaryContainer = Color(0xFFE0E7FF),
    secondary = Color(0xFFBEC7E0),
    background = Color(0xFF11141B),
    surface = Color(0xFF191E27),
    surfaceVariant = Color(0xFF292F3A),
    outline = Color(0xFF8D96AA)
)

@Composable
fun ChronosTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    content: @Composable () -> Unit
) {
    MaterialTheme(
        colorScheme = if (darkTheme) DarkColors else LightColors,
        content = content
    )
}
