package com.baverika.r_watch.ui.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color

val DarkBg = Color(0xFF0F1218)
val SurfaceDark = Color(0xFF1A2432)
val SurfaceCard = Color(0xFF223042)
val SurfaceCardBorder = Color(0xFF2D4056)

val PrimaryGold = Color(0xFFF5C518)
val SecondaryIndigo = Color(0xFF6366F1)
val AccentCyan = Color(0xFF0EA5E9)
val TextPrimary = Color(0xFFF1F5F9)
val TextSecondary = Color(0xFF94A3B8)
val TextMuted = Color(0xFF64748B)

val StatusWatching = Color(0xFF3B82F6)
val StatusWatched = Color(0xFF10B981)
val StatusPlanToWatch = Color(0xFF8B5CF6)
val StatusOnHold = Color(0xFFF59E0B)
val StatusDropped = Color(0xFFE11D48)

private val DarkColorScheme = darkColorScheme(
    primary = PrimaryGold,
    onPrimary = Color.Black,
    primaryContainer = Color(0xFF3B2E0A),
    onPrimaryContainer = PrimaryGold,
    secondary = SecondaryIndigo,
    onSecondary = Color.White,
    secondaryContainer = Color(0xFF242747),
    onSecondaryContainer = Color(0xFFC7D2FE),
    background = DarkBg,
    onBackground = TextPrimary,
    surface = SurfaceDark,
    onSurface = TextPrimary,
    surfaceVariant = SurfaceCard,
    onSurfaceVariant = TextSecondary,
    outline = SurfaceCardBorder
)

@Composable
fun RWatchTheme(
    content: @Composable () -> Unit
) {
    MaterialTheme(
        colorScheme = DarkColorScheme,
        content = content
    )
}
