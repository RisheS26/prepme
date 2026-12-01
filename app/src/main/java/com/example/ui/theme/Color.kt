package com.example.ui.theme

import androidx.compose.runtime.Immutable
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.graphics.Color

// Clean, vibrant, distraction-free brand palette (Light)
val EmeraldPrimaryLight = Color(0xFF16A34A)
val EmeraldDarkShadowLight = Color(0xFF12803A)
val EmeraldContainerLight = Color(0xFFE6F7EC)
val OnEmeraldContainerLight = Color(0xFF0A4722)

// Luminous, comfortable high-contrast palette (Dark)
val EmeraldPrimaryDark = Color(0xFF34D399)
val EmeraldDarkShadowDark = Color(0xFF0E9467)
val EmeraldContainerDark = Color(0xFF103B2C)
val OnEmeraldContainerDark = Color(0xFFA7F3D0)

val CobaltSecondaryLight = Color(0xFF2563EB)
val CobaltContainerLight = Color(0xFFEBF2FE)
val OnCobaltContainerLight = Color(0xFF1E3A8A)

val CobaltSecondaryDark = Color(0xFF60A5FA)
val CobaltContainerDark = Color(0xFF162C52)
val OnCobaltContainerDark = Color(0xFFDBEAFE)

val AmberTertiaryLight = Color(0xFFD97706)
val AmberContainerLight = Color(0xFFFEF6E4)
val OnAmberContainerLight = Color(0xFF78350F)

val AmberTertiaryDark = Color(0xFFFBBF24)
val AmberContainerDark = Color(0xFF3D2A09)
val OnAmberContainerDark = Color(0xFFFDE68A)

val ErrorLight = Color(0xFFDC2626)
val ErrorContainerLight = Color(0xFFFEECEC)
val OnErrorContainerLight = Color(0xFF7F1D1D)

val ErrorDark = Color(0xFFF87171)
val ErrorContainerDark = Color(0xFF45161A)
val OnErrorContainerDark = Color(0xFFFECACA)

// Airy, open surfaces - Light (Calm Alabaster, high-contrast ink)
val BackgroundLight = Color(0xFFFAFBF9)
val SurfaceLight = Color(0xFFFFFFFF)
val SurfaceVariantLight = Color(0xFFF0F4F1)
val OnSurfaceLight = Color(0xFF0F172A)
val OnSurfaceVariantLight = Color(0xFF475569)
val OutlineLight = Color(0xFFE2E8E4)

// Deep, soothing surfaces - Dark (High-contrast slate)
val BackgroundDark = Color(0xFF0B1220)
val SurfaceDark = Color(0xFF131D2E)
val SurfaceVariantDark = Color(0xFF1C2A40)
val OnSurfaceDark = Color(0xFFF8FAFC)
val OnSurfaceVariantDark = Color(0xFFA8B8CD)
val OutlineDark = Color(0xFF26364D)

val BossPlumLight = Color(0xFF7C3AED)
val BossPlumDark = Color(0xFFA78BFA)
val BossPlumShadow = Color(0xFF5B21B6)
val WeekendTealLight = Color(0xFF0D9488)
val WeekendTealDark = Color(0xFF2DD4BF)

@Immutable
data class PyPathExtendedColors(
    val emeraldShadow: Color,
    val xpGold: Color,
    val xpGoldBg: Color,
    val streakFlame: Color,
    val streakFlameBg: Color,
    val bossAccent: Color,
    val bossContainer: Color,
    val bossShadow: Color,
    val weekendAccent: Color,
    val weekendContainer: Color,
    val codeBackground: Color,
    val codeSurface: Color,
    val codeBorder: Color,
    val codeText: Color,
    val codeLineNum: Color,
    val codeKeyword: Color,
    val codeBuiltin: Color,
    val codeString: Color,
    val codeNumber: Color,
    val codeComment: Color,
    val codeErrorLineBg: Color,
    val codeTraceLineBg: Color,
    val lockedNodeBg: Color,
    val lockedNodeShadow: Color,
    val subtleDivider: Color
)

val LightPyPathExtendedColors = PyPathExtendedColors(
    emeraldShadow = EmeraldDarkShadowLight,
    xpGold = Color(0xFFD97706),
    xpGoldBg = Color(0xFFFEF3C7),
    streakFlame = Color(0xFFEA580C),
    streakFlameBg = Color(0xFFFFEDD5),
    bossAccent = BossPlumLight,
    bossContainer = Color(0xFFF3EEFF),
    bossShadow = BossPlumShadow,
    weekendAccent = WeekendTealLight,
    weekendContainer = Color(0xFFE6FAF7),
    codeBackground = Color(0xFF0F172A),
    codeSurface = Color(0xFF1A2538),
    codeBorder = Color(0xFF2C3B54),
    codeText = Color(0xFFF1F5F9),
    codeLineNum = Color(0xFF64748B),
    codeKeyword = Color(0xFFC084FC),
    codeBuiltin = Color(0xFF38BDF8),
    codeString = Color(0xFF4ADE80),
    codeNumber = Color(0xFFFBBF24),
    codeComment = Color(0xFF94A3B8),
    codeErrorLineBg = Color(0x44EF4444),
    codeTraceLineBg = Color(0x4434D399),
    lockedNodeBg = Color(0xFFE2E8E4),
    lockedNodeShadow = Color(0xFFC8D3CC),
    subtleDivider = Color(0xFFE8EEE9)
)

val DarkPyPathExtendedColors = PyPathExtendedColors(
    emeraldShadow = EmeraldDarkShadowDark,
    xpGold = Color(0xFFFBBF24),
    xpGoldBg = Color(0xFF3A290B),
    streakFlame = Color(0xFFFB923C),
    streakFlameBg = Color(0xFF3B1F0B),
    bossAccent = BossPlumDark,
    bossContainer = Color(0xFF261945),
    bossShadow = Color(0xFF6D28D9),
    weekendAccent = WeekendTealDark,
    weekendContainer = Color(0xFF0D3532),
    codeBackground = Color(0xFF080E1A),
    codeSurface = Color(0xFF121C2E),
    codeBorder = Color(0xFF25354D),
    codeText = Color(0xFFF8FAFC),
    codeLineNum = Color(0xFF64748B),
    codeKeyword = Color(0xFFD8B4FE),
    codeBuiltin = Color(0xFF7DD3FC),
    codeString = Color(0xFF86EFAC),
    codeNumber = Color(0xFFFDE047),
    codeComment = Color(0xFF94A3B8),
    codeErrorLineBg = Color(0x44F87171),
    codeTraceLineBg = Color(0x4434D399),
    lockedNodeBg = Color(0xFF223044),
    lockedNodeShadow = Color(0xFF152030),
    subtleDivider = Color(0xFF1E2D42)
)

val LocalPyPathColors = staticCompositionLocalOf { LightPyPathExtendedColors }
