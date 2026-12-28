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

data class FinanceExtendedColors(
    val income: Color,
    val incomeContainer: Color,
    val expense: Color,
    val expenseContainer: Color,
    val warning: Color,
    val warningContainer: Color,
    val savings: Color,
    val cardBorder: Color,
    val isDark: Boolean,
)

val LocalFinanceColors = staticCompositionLocalOf {
    FinanceExtendedColors(
        income = IncomeJade,
        incomeContainer = IncomeJadeContainer,
        expense = ExpenseCoral,
        expenseContainer = ExpenseCoralContainer,
        warning = WarningAmber,
        warningContainer = WarningAmberContainer,
        savings = SavingsGold,
        cardBorder = OutlineVariantLight,
        isDark = false,
    )
}

private val LightColorScheme = lightColorScheme(
    primary = EmeraldPrimary,
    onPrimary = EmeraldOnPrimary,
    primaryContainer = EmeraldPrimaryContainer,
    onPrimaryContainer = EmeraldOnPrimaryContainer,
    secondary = JadeSecondary,
    onSecondary = JadeOnSecondary,
    secondaryContainer = JadeSecondaryContainer,
    onSecondaryContainer = JadeOnSecondaryContainer,
    tertiary = ChampagneTertiary,
    onTertiary = ChampagneOnTertiary,
    tertiaryContainer = ChampagneTertiaryContainer,
    onTertiaryContainer = ChampagneOnTertiaryContainer,
    background = IvoryBackground,
    onBackground = IvoryOnBackground,
    surface = PureSurface,
    onSurface = PureOnSurface,
    surfaceVariant = SurfaceVariantLight,
    onSurfaceVariant = OnSurfaceVariantLight,
    surfaceContainerLowest = Color(0xFFFFFFFF),
    surfaceContainerLow = Color(0xFFFAFBF8),
    surfaceContainer = Color(0xFFF1F4EE),
    surfaceContainerHigh = Color(0xFFEAEFE8),
    surfaceContainerHighest = Color(0xFFE1E8DF),
    outline = OutlineLight,
    outlineVariant = OutlineVariantLight,
    error = ExpenseCoral,
    onError = Color.White,
    errorContainer = ExpenseCoralContainer,
    onErrorContainer = ExpenseOnCoralContainer,
)

private val DarkColorScheme = darkColorScheme(
    primary = DarkEmeraldPrimary,
    onPrimary = DarkEmeraldOnPrimary,
    primaryContainer = DarkEmeraldPrimaryContainer,
    onPrimaryContainer = DarkEmeraldOnPrimaryContainer,
    secondary = DarkJadeSecondary,
    onSecondary = DarkJadeOnSecondary,
    secondaryContainer = DarkJadeSecondaryContainer,
    onSecondaryContainer = DarkJadeOnSecondaryContainer,
    tertiary = DarkChampagneTertiary,
    onTertiary = DarkChampagneOnTertiary,
    tertiaryContainer = DarkChampagneTertiaryContainer,
    onTertiaryContainer = DarkChampagneOnTertiaryContainer,
    background = ObsidianBackground,
    onBackground = ObsidianOnBackground,
    surface = ObsidianSurface,
    onSurface = ObsidianOnSurface,
    surfaceVariant = ObsidianSurfaceElevated,
    onSurfaceVariant = ObsidianOnSurfaceVariant,
    surfaceContainerLowest = Color(0xFF0A100E),
    surfaceContainerLow = ObsidianSurface,
    surfaceContainer = ObsidianSurfaceElevated,
    surfaceContainerHigh = Color(0xFF1D2B27),
    surfaceContainerHighest = ObsidianSurfaceHighest,
    outline = ObsidianOutline,
    outlineVariant = ObsidianOutlineVariant,
    error = DarkExpenseCoral,
    onError = Color(0xFF470D00),
    errorContainer = DarkExpenseCoralContainer,
    onErrorContainer = Color(0xFFFFDAD2),
)

val AppShapes = Shapes(
    small = RoundedCornerShape(10.dp),
    medium = RoundedCornerShape(16.dp),
    large = RoundedCornerShape(22.dp),
    extraLarge = RoundedCornerShape(28.dp),
)

enum class ThemeMode {
    SYSTEM, LIGHT, DARK
}

@Composable
fun MisGastosUltimateTheme(
    themeMode: ThemeMode = ThemeMode.SYSTEM,
    content: @Composable () -> Unit,
) {
    val darkTheme = when (themeMode) {
        ThemeMode.SYSTEM -> isSystemInDarkTheme()
        ThemeMode.LIGHT -> false
        ThemeMode.DARK -> true
    }

    val colorScheme = if (darkTheme) DarkColorScheme else LightColorScheme
    val extendedColors = if (darkTheme) {
        FinanceExtendedColors(
            income = DarkIncomeJade,
            incomeContainer = DarkIncomeJadeContainer,
            expense = DarkExpenseCoral,
            expenseContainer = DarkExpenseCoralContainer,
            warning = DarkWarningAmber,
            warningContainer = DarkWarningAmberContainer,
            savings = DarkChampagneTertiary,
            cardBorder = ObsidianOutlineVariant,
            isDark = true,
        )
    } else {
        FinanceExtendedColors(
            income = IncomeJade,
            incomeContainer = IncomeJadeContainer,
            expense = ExpenseCoral,
            expenseContainer = ExpenseCoralContainer,
            warning = WarningAmber,
            warningContainer = WarningAmberContainer,
            savings = SavingsGold,
            cardBorder = OutlineVariantLight,
            isDark = false,
        )
    }

    CompositionLocalProvider(LocalFinanceColors provides extendedColors) {
        MaterialTheme(
            colorScheme = colorScheme,
            typography = AppTypography,
            shapes = AppShapes,
            content = content,
        )
    }
}
