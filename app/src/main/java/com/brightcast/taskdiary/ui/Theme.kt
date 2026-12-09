package com.brightcast.taskdiary.ui

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Typography
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.sp

object Paper {
    val background = Color(0xFFFBF6E9)
    val card = Color(0xFFFFFCF3)
    val line = Color(0xFFD5E1EE)
    val margin = Color(0xFFE8A0A0)
    val ink = Color(0xFF243A5E)
    val inkSoft = Color(0xFF5C6F8E)
    val red = Color(0xFFC62828)
    val cover = Color(0xFF2B4C7E)
}

val GradeFont = FontFamily.Cursive

private val colors = lightColorScheme(
    primary = Paper.cover,
    onPrimary = Color.White,
    secondary = Paper.red,
    background = Paper.background,
    surface = Paper.card,
    onSurface = Paper.ink,
    onBackground = Paper.ink,
    surfaceVariant = Color(0xFFF1EADA),
    onSurfaceVariant = Paper.inkSoft,
    secondaryContainer = Color(0xFFE3EAF5),
    onSecondaryContainer = Paper.ink,
    surfaceContainer = Color(0xFFF4EEDF),
    surfaceContainerLow = Paper.card,
    surfaceContainerHigh = Color(0xFFF4EEDF),
)

private val base = Typography()
private val typography = Typography(
    headlineSmall = base.headlineSmall.copy(fontFamily = FontFamily.Serif, fontWeight = FontWeight.Bold),
    titleLarge = base.titleLarge.copy(fontFamily = FontFamily.Serif, fontWeight = FontWeight.Bold),
    titleMedium = base.titleMedium.copy(fontFamily = FontFamily.Serif, fontWeight = FontWeight.SemiBold),
    bodyLarge = base.bodyLarge.copy(fontFamily = FontFamily.Serif),
    bodyMedium = base.bodyMedium.copy(fontFamily = FontFamily.Serif),
)

val gradeStyle = TextStyle(fontFamily = GradeFont, fontWeight = FontWeight.Bold, fontSize = 26.sp, color = Paper.red)

@Composable
fun DiaryTheme(content: @Composable () -> Unit) {
    MaterialTheme(colorScheme = colors, typography = typography, content = content)
}
