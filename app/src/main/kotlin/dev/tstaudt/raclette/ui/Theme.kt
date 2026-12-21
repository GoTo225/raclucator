package dev.tstaudt.raclette.ui

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.ExperimentalMaterial3ExpressiveApi
import androidx.compose.material3.MaterialExpressiveTheme
import androidx.compose.material3.MotionScheme
import androidx.compose.material3.Typography
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.Font
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.em
import androidx.compose.ui.unit.sp
import dev.tstaudt.raclette.R

private val Beet = Color(0xFF8E1B4D)
/** Beetroot for marks on cheese yellow, which stays yellow in the dark theme. */
internal val CheeseCardPrimary = Beet
private val Cheese = Color(0xFFFFCB45)
private val OnCheese = Color(0xFF3A2600)
private val Spruce = Color(0xFF1E5A48)
private val Mint = Color(0xFFBFE9D3)

/** Cheese yellow (secondary container) marks what is selected; mint or spruce (tertiary container) is the stage for the pan. */
private val LightColors = lightColorScheme(
    primary = Beet, onPrimary = Color.White, primaryContainer = Color(0xFFFFD9E4), onPrimaryContainer = Color(0xFF3B0019), inversePrimary = Color(0xFFFFB0CB),
    secondary = Color(0xFF7A5900), onSecondary = Color.White, secondaryContainer = Cheese, onSecondaryContainer = OnCheese,
    tertiary = Spruce, onTertiary = Color.White, tertiaryContainer = Mint, onTertiaryContainer = Color(0xFF00291C),
    background = Color(0xFFFFF6F8), onBackground = Color(0xFF2B0F1B), surface = Color(0xFFFFF6F8), onSurface = Color(0xFF2B0F1B),
    surfaceVariant = Color(0xFFF3CFDB), onSurfaceVariant = Color(0xFF6B4453), surfaceTint = Beet,
    surfaceContainerLowest = Color.White, surfaceContainerLow = Color(0xFFFDEDF2), surfaceContainer = Color(0xFFFBE4EB),
    surfaceContainerHigh = Color(0xFFF3CFDB), surfaceContainerHighest = Color(0xFFEEC2D1),
    outline = Color(0xFF8A6071), outlineVariant = Color(0xFFE0BBC9),
)

private val DarkColors = darkColorScheme(
    primary = Color(0xFFFFB0CB), onPrimary = Color(0xFF5A0A2F), primaryContainer = Color(0xFF75133E), onPrimaryContainer = Color(0xFFFFD9E4), inversePrimary = Beet,
    secondary = Color(0xFFF2C04A), onSecondary = OnCheese, secondaryContainer = Cheese, onSecondaryContainer = OnCheese,
    tertiary = Color(0xFF9ADBBE), onTertiary = Color(0xFF00382A), tertiaryContainer = Spruce, onTertiaryContainer = Color(0xFFC9F2DD),
    background = Color(0xFF1D0D14), onBackground = Color(0xFFFFE3EB), surface = Color(0xFF1D0D14), onSurface = Color(0xFFFFE3EB),
    surfaceVariant = Color(0xFF4F2938), onSurfaceVariant = Color(0xFFDDB6C4), surfaceTint = Color(0xFFFFB0CB),
    surfaceContainerLowest = Color(0xFF16090F), surfaceContainerLow = Color(0xFF29131C), surfaceContainer = Color(0xFF351A25),
    surfaceContainerHigh = Color(0xFF4F2938), surfaceContainerHighest = Color(0xFF5E3445),
    outline = Color(0xFFA67F8E), outlineVariant = Color(0xFF573341),
)

private val Bricolage = FontFamily(Font(R.font.bricolage_700, FontWeight.Bold), Font(R.font.bricolage_800, FontWeight.ExtraBold))

private val Type = Typography().run {
    fun TextStyle.display(size: Int, weight: FontWeight = FontWeight.ExtraBold) =
        copy(fontFamily = Bricolage, fontWeight = weight, fontSize = size.sp, lineHeight = (size * 1.1f).sp, letterSpacing = (-0.02).em)
    copy(
        displayMedium = displayMedium.display(40),
        headlineLarge = headlineLarge.display(28),
        headlineMedium = headlineMedium.display(28),
        titleLarge = titleLarge.display(19, FontWeight.Bold),
        titleMedium = titleMedium.copy(fontWeight = FontWeight.SemiBold, fontSize = 17.sp),
        labelLarge = labelLarge.copy(fontWeight = FontWeight.SemiBold),
        labelMedium = labelMedium.copy(fontWeight = FontWeight.SemiBold, fontSize = 13.sp),
    )
}

@OptIn(ExperimentalMaterial3ExpressiveApi::class)
@Composable
fun RacletteTheme(content: @Composable () -> Unit) = MaterialExpressiveTheme(
    colorScheme = if (isSystemInDarkTheme()) DarkColors else LightColors,
    motionScheme = MotionScheme.expressive(),
    typography = Type,
    content = content,
)
