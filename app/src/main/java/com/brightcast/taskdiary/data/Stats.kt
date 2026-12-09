package com.brightcast.taskdiary.data

import java.time.DayOfWeek
import java.time.LocalDate
import java.time.temporal.TemporalAdjusters
import java.util.Locale

fun LocalDate.weekStart(): LocalDate = with(TemporalAdjusters.previousOrSame(DayOfWeek.MONDAY))

/** Average of the grades that count. Returns null when nothing is graded yet. */
fun average(tasks: List<TaskItem>, s: Settings): Double? {
    val values = tasks.mapNotNull { it.grade }
        .filter { s.zeroInAverage || it.value > 0 }
        .map { it.numeric(s) }
    return if (values.isEmpty()) null else values.average()
}

fun formatAvg(v: Double?): String =
    if (v == null) "—" else String.format(Locale("uk", "UA"), "%.1f", v)

/** Kind words based on how the period went. Never scolding. */
fun motivation(tasks: List<TaskItem>, s: Settings): String {
    if (tasks.isEmpty()) return "Чиста сторінка. Запиши одну маленьку справу, і почнемо."
    val graded = tasks.filter { it.grade != null && it.grade.value > 0 }
    if (graded.isEmpty()) return "Справи заплановані. Кожна оцінка покаже, як ти ростеш."
    val avg = average(tasks, s) ?: return "Гарний початок!"
    val ratio = avg / s.maxGrade
    val done = graded.size
    return when {
        ratio >= 0.9 -> "Відмінна робота! $done ${plural(done)} зроблено на високому рівні."
        ratio >= 0.7 -> "Дуже добре! Ти тримаєш темп: $done ${plural(done)} уже позаду."
        ratio >= 0.5 -> "Ти рухаєшся вперед. $done ${plural(done)} зроблено, і це рахується."
        else -> "Навіть маленькі кроки важливі. Вже зроблено: $done ${plural(done)}."
    }
}

private fun plural(n: Int): String {
    val m10 = n % 10
    val m100 = n % 100
    return when {
        m10 == 1 && m100 != 11 -> "справа"
        m10 in 2..4 && m100 !in 12..14 -> "справи"
        else -> "справ"
    }
}

/** Colour strength of a grade, 0..1, used for calendar dots. */
fun gradeStrength(avg: Double?, s: Settings): Float =
    if (avg == null) 0f else (avg / s.maxGrade).toFloat().coerceIn(0f, 1f)
