package com.example.ui.theme

import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp

@Immutable
data class DepartmentColors(
    val deptA: Color,
    val deptAContainer: Color,
    val deptB: Color,
    val deptBContainer: Color,
    val deptD: Color,
    val deptDContainer: Color,
    val deptC: Color,
    val deptCContainer: Color,
)

private val DarkDeptColors = DepartmentColors(
    deptA = DeptATeal,
    deptAContainer = DeptATealContainerDark,
    deptB = DeptBSaffron,
    deptBContainer = DeptBSaffronContainerDark,
    deptD = DeptDVermilion,
    deptDContainer = DeptDVermilionContainerDark,
    deptC = DeptCMango,
    deptCContainer = DeptCMangoContainerDark,
)

private val LightDeptColors = DepartmentColors(
    deptA = DeptATealLight,
    deptAContainer = DeptATealContainerLight,
    deptB = DeptBSaffronLight,
    deptBContainer = DeptBSaffronContainerLight,
    deptD = DeptDVermilionLight,
    deptDContainer = DeptDVermilionContainerLight,
    deptC = DeptCMangoLight,
    deptCContainer = DeptCMangoContainerLight,
)

val LocalDepartmentColors = staticCompositionLocalOf { DarkDeptColors }

private val StudioDarkColorScheme = darkColorScheme(
    primary = SaffronPrimary,
    onPrimary = OnSaffron,
    primaryContainer = SaffronContainerDark,
    onPrimaryContainer = SaffronPrimary,
    secondary = DeptATeal,
    onSecondary = Color(0xFF00201D),
    secondaryContainer = DeptATealContainerDark,
    onSecondaryContainer = DeptATeal,
    tertiary = DeptDVermilion,
    onTertiary = Color(0xFF3D000A),
    tertiaryContainer = DeptDVermilionContainerDark,
    onTertiaryContainer = DeptDVermilion,
    background = StudioVoid,
    onBackground = StudioInk,
    surface = StudioSurface,
    onSurface = StudioInk,
    surfaceVariant = StudioCard,
    onSurfaceVariant = StudioInkMuted,
    surfaceContainerLowest = StudioVoid,
    surfaceContainerLow = StudioSurface,
    surfaceContainer = StudioCard,
    surfaceContainerHigh = StudioCardHigh,
    surfaceContainerHighest = Color(0xFF382F2A),
    outline = StudioOutline,
    outlineVariant = StudioOutlineVariant,
    error = ErrorCoral,
    onError = Color(0xFF3B0004),
    errorContainer = ErrorContainerDark,
    onErrorContainer = Color(0xFFFFDAD6),
)

private val PaperLightColorScheme = lightColorScheme(
    primary = SaffronLight,
    onPrimary = Color.White,
    primaryContainer = SaffronContainerLight,
    onPrimaryContainer = Color(0xFF3B1E00),
    secondary = DeptATealLight,
    onSecondary = Color.White,
    secondaryContainer = DeptATealContainerLight,
    onSecondaryContainer = Color(0xFF002E2A),
    tertiary = DeptDVermilionLight,
    onTertiary = Color.White,
    tertiaryContainer = DeptDVermilionContainerLight,
    onTertiaryContainer = Color(0xFF41000A),
    background = PaperBg,
    onBackground = PaperInk,
    surface = PaperSurface,
    onSurface = PaperInk,
    surfaceVariant = PaperCard,
    onSurfaceVariant = PaperInkMuted,
    surfaceContainerLowest = PaperSurface,
    surfaceContainerLow = PaperBg,
    surfaceContainer = PaperCard,
    surfaceContainerHigh = PaperCardHigh,
    surfaceContainerHighest = Color(0xFFE3D7C8),
    outline = PaperOutline,
    outlineVariant = PaperOutlineVariant,
    error = ErrorLight,
    onError = Color.White,
    errorContainer = ErrorContainerLight,
    onErrorContainer = Color(0xFF410002),
)

val ReelDeskShapes = Shapes(
    extraSmall = RoundedCornerShape(6.dp),
    small = RoundedCornerShape(10.dp),
    medium = RoundedCornerShape(16.dp),
    large = RoundedCornerShape(22.dp),
    extraLarge = RoundedCornerShape(28.dp),
)

@Composable
fun ReelDeskTheme(
    darkTheme: Boolean = true,
    content: @Composable () -> Unit,
) {
    val colorScheme = if (darkTheme) StudioDarkColorScheme else PaperLightColorScheme
    val deptColors = if (darkTheme) DarkDeptColors else LightDeptColors

    CompositionLocalProvider(LocalDepartmentColors provides deptColors) {
        MaterialTheme(
            colorScheme = colorScheme,
            typography = ReelDeskTypography,
            shapes = ReelDeskShapes,
            content = content,
        )
    }
}
