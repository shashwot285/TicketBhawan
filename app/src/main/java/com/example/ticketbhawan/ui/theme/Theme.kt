package com.example.ticketbhawan.ui.theme

import android.app.Activity
import android.os.Build
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.dynamicDarkColorScheme
import androidx.compose.material3.dynamicLightColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext

private val SandStoneLightColorScheme = lightColorScheme(
    primary          = InkDark,
    onPrimary        = Parchment,
    secondary        = GoldAccent,
    onSecondary      = Parchment,
    tertiary         = InkMid,
    onTertiary       = Parchment,
    background       = Parchment,
    onBackground     = InkDark,
    surface          = ParchmentLight,
    onSurface        = InkDark,
    surfaceVariant   = ParchmentDark,
    onSurfaceVariant = InkMid,
    outline          = InkMid,
    error            = Color(0xFF8B1A1A),
    onError          = Parchment
)

private val SandStoneDarkColorScheme = darkColorScheme(
    primary          = GoldAccent,
    onPrimary        = InkDark,
    secondary        = ParchmentDark,
    onSecondary      = InkDark,
    tertiary         = InkMid,
    onTertiary       = Parchment,
    background       = InkDark,
    onBackground     = Parchment,
    surface          = Color(0xFF3A2E18),
    onSurface        = Parchment,
    surfaceVariant   = Color(0xFF4A3C22),
    onSurfaceVariant = ParchmentDark,
    outline          = GoldAccent,
    error            = Color(0xFFCF6679),
    onError          = InkDark
)

@Composable
fun TicketBhawanTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    // Dynamic color is available on Android 12+
    dynamicColor: Boolean = false,
    content: @Composable () -> Unit
) {
    val colorScheme = when {
        dynamicColor && Build.VERSION.SDK_INT >= Build.VERSION_CODES.S -> {
            val context = LocalContext.current
            if (darkTheme) dynamicDarkColorScheme(context) else dynamicLightColorScheme(context)
        }
        darkTheme -> SandStoneDarkColorScheme
        else -> SandStoneLightColorScheme
    }
    //test

    MaterialTheme(
        colorScheme = colorScheme,
        typography = Typography,
        content = content
    )
}