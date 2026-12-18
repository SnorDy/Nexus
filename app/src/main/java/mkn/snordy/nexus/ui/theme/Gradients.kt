package mkn.snordy.nexus.ui.theme

import androidx.compose.ui.graphics.Brush

object NexusGradients {

    val Primary = Brush.linearGradient(
        colors = listOf(
            NexusPrimary,
            NexusSecondary,
            NexusTertiary
        )
    )

    val Background = Brush.linearGradient(
        colors = listOf(
            NexusBackground,
            NexusSurface
        )
    )

    val Active = Brush.linearGradient(
        colors = listOf(
            NexusPrimary,
            NexusSecondary
        )
    )
}
