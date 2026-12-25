package com.example.ui.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp

private val LightColorScheme = lightColorScheme(
    primary = TealPrimary,
    onPrimary = OnTealPrimary,
    primaryContainer = TealContainer,
    onPrimaryContainer = OnTealContainer,
    secondary = AmberSecondary,
    onSecondary = OnAmberSecondary,
    secondaryContainer = AmberContainer,
    onSecondaryContainer = OnAmberContainer,
    tertiary = SlateTertiary,
    onTertiary = OnSlateTertiary,
    tertiaryContainer = SlateContainer,
    onTertiaryContainer = OnSlateContainer,
    background = WarmBackground,
    onBackground = WarmOnBackground,
    surface = CrispSurface,
    onSurface = WarmOnBackground,
    surfaceVariant = SurfaceMuted,
    onSurfaceVariant = MutedText,
    surfaceContainerLowest = CrispSurface,
    surfaceContainerLow = SurfaceCardLow,
    surfaceContainer = SurfaceMuted,
    surfaceContainerHigh = SurfaceCardHigh,
    surfaceContainerHighest = SurfaceCardHigh,
    outline = SubtleOutline,
    outlineVariant = OutlineHairline,
    error = StatusOverdue,
    onError = Color.White,
    errorContainer = StatusOverdueBg,
    onErrorContainer = StatusOverdue,
)

private val DarkColorScheme = darkColorScheme(
    primary = TealPrimaryDark,
    onPrimary = OnTealPrimaryDark,
    primaryContainer = TealContainerDark,
    onPrimaryContainer = OnTealContainerDark,
    secondary = AmberSecondaryDark,
    onSecondary = OnAmberSecondaryDark,
    secondaryContainer = AmberContainerDark,
    onSecondaryContainer = OnAmberContainerDark,
    tertiary = SlateTertiaryDark,
    onTertiary = OnSlateTertiaryDark,
    tertiaryContainer = SlateContainerDark,
    onTertiaryContainer = OnSlateContainerDark,
    background = PineBackgroundDark,
    onBackground = PineOnBackgroundDark,
    surface = PineSurfaceDark,
    onSurface = PineOnBackgroundDark,
    surfaceVariant = PineSurfaceHighDark,
    onSurfaceVariant = MutedTextDark,
    surfaceContainerLowest = PineBackgroundDark,
    surfaceContainerLow = PineSurfaceDark,
    surfaceContainer = PineSurfaceHighDark,
    surfaceContainerHigh = PineSurfaceHighDark,
    surfaceContainerHighest = Color(0xFF283530),
    outline = PineOutlineDark,
    outlineVariant = Color(0xFF25312D),
    error = StatusOverdueDark,
    onError = Color(0xFF3E0F0A),
    errorContainer = StatusOverdueBgDark,
    onErrorContainer = StatusOverdueDark,
)

data class StatusColors(
    val completed: Color,
    val completedBg: Color,
    val upcoming: Color,
    val upcomingBg: Color,
    val overdue: Color,
    val overdueBg: Color,
    val paused: Color,
    val pausedBg: Color,
)

val LocalStatusColors = staticCompositionLocalOf {
    StatusColors(
        completed = StatusCompleted,
        completedBg = StatusCompletedBg,
        upcoming = StatusUpcoming,
        upcomingBg = StatusUpcomingBg,
        overdue = StatusOverdue,
        overdueBg = StatusOverdueBg,
        paused = StatusPaused,
        pausedBg = StatusPausedBg,
    )
}

val AppShapes = Shapes(
    small = RoundedCornerShape(10.dp),
    medium = RoundedCornerShape(16.dp),
    large = RoundedCornerShape(22.dp),
    extraLarge = RoundedCornerShape(28.dp),
)

@Composable
fun MyAlarmTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    content: @Composable () -> Unit,
) {
    val colorScheme = if (darkTheme) DarkColorScheme else LightColorScheme
    val statusColors = if (darkTheme) {
        StatusColors(
            completed = StatusCompletedDark,
            completedBg = StatusCompletedBgDark,
            upcoming = StatusUpcomingDark,
            upcomingBg = StatusUpcomingBgDark,
            overdue = StatusOverdueDark,
            overdueBg = StatusOverdueBgDark,
            paused = StatusPausedDark,
            pausedBg = StatusPausedBgDark,
        )
    } else {
        StatusColors(
            completed = StatusCompleted,
            completedBg = StatusCompletedBg,
            upcoming = StatusUpcoming,
            upcomingBg = StatusUpcomingBg,
            overdue = StatusOverdue,
            overdueBg = StatusOverdueBg,
            paused = StatusPaused,
            pausedBg = StatusPausedBg,
        )
    }

    CompositionLocalProvider(LocalStatusColors provides statusColors) {
        MaterialTheme(
            colorScheme = colorScheme,
            typography = AppTypography,
            shapes = AppShapes,
            content = content,
        )
    }
}
