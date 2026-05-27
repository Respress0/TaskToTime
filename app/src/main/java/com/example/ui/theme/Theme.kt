package com.example.ui.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import com.example.ui.components.PaperColor
import com.example.ui.components.DeepCharcoal
import com.example.ui.components.DuskyPink

private val LightColorScheme = lightColorScheme(
    primary = DeepCharcoal,
    secondary = DuskyPink,
    background = PaperColor,
    surface = PaperColor,
    onPrimary = PaperColor,
    onSecondary = DeepCharcoal,
    onBackground = DeepCharcoal,
    onSurface = DeepCharcoal
)

@Composable
fun MyApplicationTheme(
    content: @Composable () -> Unit,
) {
    MaterialTheme(
        colorScheme = LightColorScheme,
        typography = Typography,
        content = content
    )
}
