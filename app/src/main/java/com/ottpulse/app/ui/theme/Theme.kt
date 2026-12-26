package com.ottpulse.app.ui.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Typography
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.sp

object OttColors {
    val Background = Color(0xFF0A0E17)
    val Surface = Color(0xFF121826)
    val SurfaceElevated = Color(0xFF1A2235)
    val SurfaceHighlight = Color(0xFF232E47)
    val Border = Color(0xFF263149)

    val TextPrimary = Color(0xFFF3F6FC)
    val TextSecondary = Color(0xFF9AA8C7)
    val TextMuted = Color(0xFF6B7998)

    val Gold = Color(0xFFF5B73B)
    val GoldContainer = Color(0xFF33260C)
    val IndianAccent = Color(0xFFFF8A4C)
    val HollywoodAccent = Color(0xFF56B4FF)
    val Success = Color(0xFF34D399)

    fun platformColor(platform: String): Color = when (platform.lowercase()) {
        "netflix" -> Color(0xFFE50914)
        "prime video" -> Color(0xFF00A8E1)
        "jiohotstar" -> Color(0xFF2E86FF)
        "zee5" -> Color(0xFFA855F7)
        "sonyliv" -> Color(0xFF38BDF8)
        "sun nxt" -> Color(0xFFF97316)
        "lionsgate play" -> Color(0xFFFACC15)
        "aha" -> Color(0xFFFF6B35)
        else -> Color(0xFF64748B)
    }

    fun posterGradient(palette: String): Brush = when (palette.lowercase()) {
        "crimson" -> Brush.linearGradient(listOf(Color(0xFF5E1122), Color(0xFF1B1020)))
        "amber" -> Brush.linearGradient(listOf(Color(0xFF6B420D), Color(0xFF1E1710)))
        "cyan" -> Brush.linearGradient(listOf(Color(0xFF0C4A6E), Color(0xFF0F172A)))
        "emerald" -> Brush.linearGradient(listOf(Color(0xFF064E3B), Color(0xFF0E1B24)))
        "violet" -> Brush.linearGradient(listOf(Color(0xFF4C1D95), Color(0xFF17132A)))
        "rose" -> Brush.linearGradient(listOf(Color(0xFF831843), Color(0xFF1B1124)))
        "orange" -> Brush.linearGradient(listOf(Color(0xFF7C2D12), Color(0xFF1D1418)))
        "teal" -> Brush.linearGradient(listOf(Color(0xFF115E59), Color(0xFF0E1A24)))
        "slate" -> Brush.linearGradient(listOf(Color(0xFF334155), Color(0xFF0F172A)))
        else -> Brush.linearGradient(listOf(Color(0xFF1E3A8A), Color(0xFF111827)))
    }

    fun posterAccent(palette: String): Color = when (palette.lowercase()) {
        "crimson" -> Color(0xFFFB7185)
        "amber" -> Color(0xFFFBBF24)
        "cyan" -> Color(0xFF38BDF8)
        "emerald" -> Color(0xFF34D399)
        "violet" -> Color(0xFFC084FC)
        "rose" -> Color(0xFFF472B6)
        "orange" -> Color(0xFFFB923C)
        "teal" -> Color(0xFF2DD4BF)
        "slate" -> Color(0xFF94A3B8)
        else -> Color(0xFF60A5FA)
    }
}

private val OttDarkScheme = darkColorScheme(
    primary = OttColors.Gold,
    onPrimary = Color(0xFF1C1400),
    primaryContainer = OttColors.GoldContainer,
    onPrimaryContainer = OttColors.Gold,
    secondary = OttColors.HollywoodAccent,
    onSecondary = Color(0xFF03192E),
    tertiary = OttColors.IndianAccent,
    background = OttColors.Background,
    onBackground = OttColors.TextPrimary,
    surface = OttColors.Surface,
    onSurface = OttColors.TextPrimary,
    surfaceVariant = OttColors.SurfaceElevated,
    onSurfaceVariant = OttColors.TextSecondary,
    outline = OttColors.Border
)

private val OttTypography = Typography(
    headlineSmall = TextStyle(
        fontSize = 22.sp,
        lineHeight = 28.sp,
        fontWeight = FontWeight.Bold,
        color = OttColors.TextPrimary
    ),
    titleLarge = TextStyle(
        fontSize = 18.sp,
        lineHeight = 24.sp,
        fontWeight = FontWeight.Bold,
        color = OttColors.TextPrimary
    ),
    titleMedium = TextStyle(
        fontSize = 15.sp,
        lineHeight = 20.sp,
        fontWeight = FontWeight.SemiBold,
        color = OttColors.TextPrimary
    ),
    bodyMedium = TextStyle(
        fontSize = 13.sp,
        lineHeight = 19.sp,
        fontWeight = FontWeight.Normal,
        color = OttColors.TextSecondary
    ),
    labelMedium = TextStyle(
        fontSize = 12.sp,
        lineHeight = 16.sp,
        fontWeight = FontWeight.SemiBold,
        color = OttColors.TextPrimary
    ),
    labelSmall = TextStyle(
        fontSize = 11.sp,
        lineHeight = 14.sp,
        fontWeight = FontWeight.Medium,
        color = OttColors.TextSecondary
    )
)

@Composable
fun OttPulseTheme(content: @Composable () -> Unit) {
    MaterialTheme(
        colorScheme = OttDarkScheme,
        typography = OttTypography,
        content = content
    )
}
