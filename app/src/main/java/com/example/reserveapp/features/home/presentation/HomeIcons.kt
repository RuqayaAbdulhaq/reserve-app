package com.example.reserveapp.features.home.presentation

import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.graphics.vector.PathParser
import androidx.compose.ui.unit.dp

// Small outline vectors keep the screen independent of an additional icon library.
internal object HomeIcons {
    val Search = outlineIcon("Search", "M21 21L16.5 16.5 M18 10.5A7.5 7.5 0 1 1 3 10.5A7.5 7.5 0 0 1 18 10.5")
    val Bell = outlineIcon("Bell", "M18 8A6 6 0 0 0 6 8C6 15 4 15 4 17L20 17C20 15 18 15 18 8 M10 20C10 22 14 22 14 20")
    val Calendar = outlineIcon("Calendar", "M5 4H19Q21 4 21 6V20Q21 22 19 22H5Q3 22 3 20V6Q3 4 5 4 M7 2V7 M17 2V7 M3 10H21 M7 14H7.1 M12 14H12.1 M17 14H17.1 M7 18H7.1 M12 18H12.1 M17 18H17.1")
    val People = outlineIcon("People", "M14 7A4 4 0 1 1 6 7A4 4 0 0 1 14 7 M3 21V19A7 7 0 0 1 17 19V21 M18 3A4 4 0 0 1 18 11 M21 21V19A7 7 0 0 0 18 13")
    val Desk = outlineIcon("Desk", "M5 10V5Q5 3 7 3H17Q19 3 19 5V10 M5 13V10Q2 8 2 12V18H22V12Q22 8 19 10V13Z M4 18V21 M20 18V21")
    val Chevron = outlineIcon("Chevron", "M9 5L16 12L9 19", autoMirror = true)
    val Arrow = outlineIcon("Arrow", "M4 12H20 M14 6L20 12L14 18", autoMirror = true)
}

private fun outlineIcon(name: String, data: String, autoMirror: Boolean = false): ImageVector =
    ImageVector.Builder(
        name = name,
        defaultWidth = 24.dp,
        defaultHeight = 24.dp,
        viewportWidth = 24f,
        viewportHeight = 24f,
        autoMirror = autoMirror,
    ).apply {
        addPath(
            pathData = PathParser().parsePathString(data).toNodes(),
            stroke = SolidColor(Color.Black),
            strokeLineWidth = 1.7f,
            strokeLineCap = StrokeCap.Round,
            strokeLineJoin = StrokeJoin.Round,
        )
    }.build()
