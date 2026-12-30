package com.xuenai.mural.ui.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable

private val MuralLightColorScheme = lightColorScheme(
    primary = MuralColors.CinnabarPrimary,
    onPrimary = MuralColors.OnCinnabarPrimary,
    secondary = MuralColors.LinkTeal,
    onSecondary = MuralColors.OnCinnabarPrimary,
    tertiary = MuralColors.StoneCyan,
    background = MuralColors.XuanPaper,
    onBackground = MuralColors.InkTeal,
    surface = MuralColors.XuanPaper,
    onSurface = MuralColors.InkTeal,
    surfaceVariant = MuralColors.PaperContainerLow,
    onSurfaceVariant = MuralColors.SubInk,
    surfaceContainerLowest = MuralColors.PaperContainer,
    surfaceContainerLow = MuralColors.PaperContainerLow,
    outline = MuralColors.CheckboxOutline,
    outlineVariant = MuralColors.GoldHairline,
    error = MuralColors.ErrorRed,
    onError = MuralColors.OnCinnabarPrimary
)

@Composable
fun MuralTheme(
    content: @Composable () -> Unit
) {
    MaterialTheme(
        colorScheme = MuralLightColorScheme,
        typography = MuralTypography,
        content = content
    )
}
