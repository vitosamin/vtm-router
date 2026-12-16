package tm.vitosamin.router.ui

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Typography
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.Font
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.sp
import tm.vitosamin.router.R

object Vtm {
    val Bg = Color(0xFF0A1115)
    val Panel = Color(0xFF10191F)
    val Panel2 = Color(0xFF152128)
    val Border = Color(0xFF263842)
    val Text = Color(0xFFE7EEF3)
    val Dim = Color(0xFF93A4AF)
    val Faint = Color(0xFF7A8D98)
    val Accent = Color(0xFF5AA9C8)
    val OnAccent = Color(0xFF071014)
    val Good = Color(0xFF6FD39A)
    val Warn = Color(0xFFE2B56B)
    val Danger = Color(0xFFEF7A7A)
}

private val Manrope = FontFamily(Font(R.font.manrope))

private val VtmTypography = Typography(
    displaySmall = TextStyle(
        fontFamily = Manrope, fontWeight = FontWeight.Bold,
        fontSize = 31.sp, lineHeight = 34.sp,
    ),
    headlineSmall = TextStyle(
        fontFamily = Manrope, fontWeight = FontWeight.Bold,
        fontSize = 25.sp, lineHeight = 29.sp,
    ),
    titleLarge = TextStyle(
        fontFamily = Manrope, fontWeight = FontWeight.SemiBold,
        fontSize = 20.sp, lineHeight = 24.sp,
    ),
    titleMedium = TextStyle(
        fontFamily = Manrope, fontWeight = FontWeight.SemiBold,
        fontSize = 16.sp, lineHeight = 20.sp,
    ),
    bodyLarge = TextStyle(
        fontFamily = Manrope, fontWeight = FontWeight.Normal,
        fontSize = 14.sp, lineHeight = 21.sp,
    ),
    bodyMedium = TextStyle(
        fontFamily = Manrope, fontWeight = FontWeight.Normal,
        fontSize = 13.sp, lineHeight = 19.sp,
    ),
    labelLarge = TextStyle(
        fontFamily = Manrope, fontWeight = FontWeight.SemiBold,
        fontSize = 12.sp, lineHeight = 16.sp,
    ),
    labelSmall = TextStyle(
        fontFamily = Manrope, fontWeight = FontWeight.Bold,
        fontSize = 10.sp, lineHeight = 14.sp, letterSpacing = 0.8.sp,
    ),
)

private val VtmColors = darkColorScheme(
    primary = Vtm.Accent,
    onPrimary = Vtm.OnAccent,
    primaryContainer = Vtm.Panel2,
    onPrimaryContainer = Vtm.Text,
    secondary = Vtm.Good,
    onSecondary = Vtm.OnAccent,
    background = Vtm.Bg,
    onBackground = Vtm.Text,
    surface = Vtm.Panel,
    onSurface = Vtm.Text,
    surfaceVariant = Vtm.Panel2,
    onSurfaceVariant = Vtm.Dim,
    outline = Vtm.Border,
    error = Vtm.Danger,
    onError = Vtm.OnAccent,
)

@Composable
fun VtmRouterTheme(content: @Composable () -> Unit) {
    MaterialTheme(
        colorScheme = VtmColors,
        typography = VtmTypography,
        content = content,
    )
}
