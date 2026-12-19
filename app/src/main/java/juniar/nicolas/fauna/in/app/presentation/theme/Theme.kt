package juniar.nicolas.fauna.`in`.app.presentation.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable

private val LightColors = lightColorScheme(
    primary = ForestPrimary,
    onPrimary = OnForestPrimary,
    primaryContainer = ForestContainer,
    onPrimaryContainer = OnForestContainer,
    secondary = SageSecondary,
    onSecondary = OnSageSecondary,
    secondaryContainer = SageContainer,
    onSecondaryContainer = OnSageContainer,
    tertiary = OchreTertiary,
    onTertiary = OnOchreTertiary,
    tertiaryContainer = OchreContainer,
    onTertiaryContainer = OnOchreContainer,
    background = IvoryBackground,
    onBackground = InkOnBackground,
    surface = PaperSurface,
    onSurface = InkOnBackground,
    surfaceVariant = SurfaceVariantWarm,
    onSurfaceVariant = MutedOnSurfaceVariant,
    surfaceContainerLowest = PaperSurface,
    surfaceContainerLow = IvoryBackground,
    surfaceContainer = SurfaceVariantWarm,
    surfaceContainerHigh = ColorMix.surfaceHighLight,
    outline = HairlineOutline,
    outlineVariant = SoftOutlineVariant,
)

private val DarkColors = darkColorScheme(
    primary = DarkForestPrimary,
    onPrimary = DarkOnForestPrimary,
    primaryContainer = DarkForestContainer,
    onPrimaryContainer = DarkOnForestContainer,
    secondary = DarkSageSecondary,
    onSecondary = DarkOnSageSecondary,
    secondaryContainer = DarkSageContainer,
    onSecondaryContainer = DarkOnSageContainer,
    tertiary = DarkOchreTertiary,
    onTertiary = DarkOnOchreTertiary,
    tertiaryContainer = DarkOchreContainer,
    onTertiaryContainer = DarkOnOchreContainer,
    background = DarkCanvasBackground,
    onBackground = DarkInkOnBackground,
    surface = DarkCardSurface,
    onSurface = DarkInkOnBackground,
    surfaceVariant = DarkSurfaceVariant,
    onSurfaceVariant = DarkMutedOnSurfaceVariant,
    surfaceContainerLowest = DarkCanvasBackground,
    surfaceContainerLow = DarkCardSurface,
    surfaceContainer = DarkSurfaceVariant,
    surfaceContainerHigh = ColorMix.surfaceHighDark,
    outline = DarkOutline,
    outlineVariant = DarkOutlineVariant,
)

private object ColorMix {
    val surfaceHighLight = androidx.compose.ui.graphics.Color(0xFFE5E2D8)
    val surfaceHighDark = androidx.compose.ui.graphics.Color(0xFF2D3932)
}

@Composable
fun FaunaTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    content: @Composable () -> Unit,
) {
    val colorScheme = if (darkTheme) DarkColors else LightColors

    MaterialTheme(
        colorScheme = colorScheme,
        typography = FaunaTypography,
        content = content,
    )
}
