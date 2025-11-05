package tn.esprit.planora.ui.theme

import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp

data class Dimens(
    val extraSmall: Dp = 0.dp,
    val small1: Dp = 0.dp,
    val small2: Dp = 0.dp,
    val small3: Dp = 0.dp,
    val medium1: Dp = 0.dp,
    val medium2: Dp = 0.dp,
    val medium3: Dp = 0.dp,
    val large: Dp = 0.dp,
    val buttonHeight: Dp = 40.dp,
    val logoSize: Dp = 42.dp
)

// Extra Small Phones (< 360dp width, < 600dp height)
val CompactExtraSmallDimens = Dimens(
    extraSmall = 2.dp,
    small1 = 4.dp,
    small2 = 8.dp,
    small3 = 12.dp,
    medium1 = 16.dp,
    medium2 = 20.dp,
    medium3 = 24.dp,
    large = 32.dp,
    buttonHeight = 44.dp,
    logoSize = 32.dp
)

// Small Phones (360-400dp width, 600-700dp height)
val CompactSmallDimens = Dimens(
    extraSmall = 4.dp,
    small1 = 6.dp,
    small2 = 10.dp,
    small3 = 14.dp,
    medium1 = 18.dp,
    medium2 = 22.dp,
    medium3 = 28.dp,
    large = 40.dp,
    buttonHeight = 48.dp,
    logoSize = 36.dp
)

// Medium Phones (400-600dp width, 700-800dp height)
val CompactMediumDimens = Dimens(
    extraSmall = 4.dp,
    small1 = 8.dp,
    small2 = 12.dp,
    small3 = 16.dp,
    medium1 = 20.dp,
    medium2 = 24.dp,
    medium3 = 32.dp,
    large = 48.dp,
    buttonHeight = 52.dp,
    logoSize = 40.dp
)

// Large Phones (600-840dp width, 800-900dp height)
val CompactDimens = Dimens(
    extraSmall = 6.dp,
    small1 = 10.dp,
    small2 = 15.dp,
    small3 = 20.dp,
    medium1 = 24.dp,
    medium2 = 30.dp,
    medium3 = 36.dp,
    large = 60.dp,
    buttonHeight = 56.dp,
    logoSize = 45.dp
)

// Tablets and Large Screens (> 840dp width)
val ExpandedDimens = Dimens(
    extraSmall = 8.dp,
    small1 = 15.dp,
    small2 = 20.dp,
    small3 = 25.dp,
    medium1 = 30.dp,
    medium2 = 40.dp,
    medium3 = 50.dp,
    large = 80.dp,
    buttonHeight = 60.dp,
    logoSize = 60.dp
)
