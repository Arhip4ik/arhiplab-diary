package com.nothing.diary.ui.theme

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.graphics.Color

object NothingDarkColors {
    val Black = Color(0xFF000000)
    val Surface = Color(0xFF0E0E10)
    val SurfaceElevated = Color(0xFF18181B)
    val White = Color(0xFFFFFFFF)
    val OffWhite = Color(0xFFEAEAEA)
    val Muted = Color(0xFF8C8C91)
    val Border = Color(0xFF262629)
    val DotInactive = Color(0xFF1D1D20)
}

object NothingLightColors {
    val Background = Color(0xFFF4F4F6)
    val Surface = Color(0xFFFFFFFF)
    val SurfaceElevated = Color(0xFFE6E6EA)
    val Ink = Color(0xFF111114)
    val OffInk = Color(0xFF27272A)
    val Muted = Color(0xFF686870)
    val Border = Color(0xFFDCDCE2)
    val DotInactive = Color(0xFFDDDDE4)
}

internal object NothingPalette {
    var black by mutableStateOf(NothingDarkColors.Black)
    var surface by mutableStateOf(NothingDarkColors.Surface)
    var surfaceElevated by mutableStateOf(NothingDarkColors.SurfaceElevated)
    var white by mutableStateOf(NothingDarkColors.White)
    var offWhite by mutableStateOf(NothingDarkColors.OffWhite)
    var muted by mutableStateOf(NothingDarkColors.Muted)
    var border by mutableStateOf(NothingDarkColors.Border)
    var dotInactive by mutableStateOf(NothingDarkColors.DotInactive)
}

val NothingBlack: Color get() = NothingPalette.black
val NothingSurface: Color get() = NothingPalette.surface
val NothingSurfaceElevated: Color get() = NothingPalette.surfaceElevated
val NothingWhite: Color get() = NothingPalette.white
val NothingOffWhite: Color get() = NothingPalette.offWhite
val NothingMuted: Color get() = NothingPalette.muted
val NothingBorder: Color get() = NothingPalette.border
val NothingDotInactive: Color get() = NothingPalette.dotInactive
val NothingRed = Color(0xFFD71921)
