package tn.esprit.planora.ui.theme

import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.compositionLocalOf
import androidx.compose.runtime.remember
import androidx.compose.ui.platform.LocalConfiguration

@Composable
fun ProvideAppUtils(
    appDimens: Dimens,
    content: @Composable () -> Unit,
) {
    val appDimens = remember { appDimens }
    CompositionLocalProvider(LocalAppDimens provides appDimens) {
        content()
    }
}

val LocalAppDimens = compositionLocalOf {
    CompactMediumDimens
}

@Composable
fun rememberWindowSize(): Dimens {
    val configuration = LocalConfiguration.current
    val screenWidth = configuration.screenWidthDp
    val screenHeight = configuration.screenHeightDp

    return when {
        // Extra small phones (old devices, small screens)
        screenWidth < 360 || screenHeight < 600 -> CompactExtraSmallDimens

        // Small phones (iPhone SE, small Android)
        screenWidth < 400 && screenHeight < 750 -> CompactSmallDimens

        // Medium phones (most modern phones)
        screenWidth < 600 && screenHeight < 850 -> CompactMediumDimens

        // Large phones (Plus/Max models, tall screens)
        screenWidth < 840 && screenHeight < 950 -> CompactDimens

        // Tablets and foldables
        else -> ExpandedDimens
    }
}

val ScreenOrientation
    @Composable
    get() = LocalConfiguration.current.orientation
