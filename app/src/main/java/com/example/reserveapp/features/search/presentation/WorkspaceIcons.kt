package com.example.reserveapp.features.search.presentation

import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.graphics.vector.PathParser
import androidx.compose.ui.unit.dp
import com.example.reserveapp.features.home.presentation.HomeIcons

internal object WorkspaceIcons {
    val Search = HomeIcons.Search
    val Bell = HomeIcons.Bell
    val Calendar = HomeIcons.Calendar
    val People = HomeIcons.People
    val Heart = outline("Heart", "M20.8 4.6C18.8 2.6 15.6 2.6 13.6 4.6L12 6.2L10.4 4.6C8.4 2.6 5.2 2.6 3.2 4.6C1.2 6.6 1.2 9.8 3.2 11.8L12 21L20.8 11.8C22.8 9.8 22.8 6.6 20.8 4.6Z")
    val Home = outline("Home", "M3 10L12 2L21 10V21H15V14H9V21H3Z")
    val Person = outline("Person", "M16 6A4 4 0 1 1 8 6A4 4 0 0 1 16 6 M4 22V20A8 8 0 0 1 20 20V22Z")
    val Office = outline("Office", "M5 22V3H18V22 M2 22H22 M9 7H10 M14 7H15 M9 11H10 M14 11H15 M9 15H10 M14 15H15 M10 22V19H14V22")
    val Desk = outline("Desk", "M7 2H17V14H7Z M4 7V13Q4 17 8 17H16Q20 17 20 13V7 M12 17V22 M7 22H17")
    val Wifi = outline("Wifi", "M2 8C7 3 17 3 22 8 M5 12C9 8 15 8 19 12 M9 16C11 14 13 14 15 16 M12 20H12.01")
    val Filters = outline("Filters", "M2 5H13 M17 5H22 M2 12H6 M10 12H22 M2 19H14 M18 19H22 M17 5A2 2 0 1 1 13 5A2 2 0 0 1 17 5 M10 12A2 2 0 1 1 6 12A2 2 0 0 1 10 12 M18 19A2 2 0 1 1 14 19A2 2 0 0 1 18 19")
}

private fun outline(name: String, data: String): ImageVector = ImageVector.Builder(
    name = name, defaultWidth = 24.dp, defaultHeight = 24.dp, viewportWidth = 24f, viewportHeight = 24f,
).apply {
    addPath(
        pathData = PathParser().parsePathString(data).toNodes(),
        stroke = SolidColor(Color.Black), strokeLineWidth = 1.7f,
        strokeLineCap = StrokeCap.Round, strokeLineJoin = StrokeJoin.Round,
    )
}.build()
