package mkn.snordy.nexus.ui.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable

private val NexusDarkColorScheme = darkColorScheme(
    primary = NexusPrimary,
    onPrimary = NexusBackground,

    secondary = NexusSecondary,
    onSecondary = NexusBackground,

    tertiary = NexusTertiary,
    onTertiary = NexusBackground,

    background = NexusBackground,
    onBackground = NexusOnBackground,

    surface = NexusSurface,
    onSurface = NexusOnSurface,

    surfaceVariant = NexusSurfaceVariant,
    onSurfaceVariant = NexusOnSurfaceVariant,

    error = NexusError,
    outline = NexusOutline
)

@Composable
fun NexusTheme(
    content: @Composable () -> Unit
) {
    MaterialTheme(
        colorScheme = NexusDarkColorScheme,
        typography = Typography,
        content = content
    )
}
