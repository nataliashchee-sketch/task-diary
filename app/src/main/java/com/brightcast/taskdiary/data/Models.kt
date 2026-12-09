package com.brightcast.taskdiary.data

import java.time.LocalDate

/** A life area, like "Здоров'я" or "Робота". */
data class Category(
    val id: Long,
    val name: String,
    val color: Long,
)

/**
 * A self-grade. [value] is from 0 up to the chosen scale maximum.
 * [mod] is -1 for "мінус", 0 for none and +1 for "плюс".
 */
data class Grade(val value: Int, val mod: Int = 0) {
    fun label(): String = value.toString() + when (mod) {
        1 -> "+"
        -1 -> "−"
        else -> ""
    }

    fun numeric(settings: Settings): Double =
        value + if (value > 0 && settings.usePlusMinus) mod * settings.modWeight else 0.0
}

data class TaskItem(
    val id: Long,
    val title: String,
    val epochDay: Long,
    val categoryId: Long?,
    val grade: Grade?,
    val note: String,
    val createdAt: Long,
) {
    val date: LocalDate get() = LocalDate.ofEpochDay(epochDay)
}

/** Everything the person can configure about grades. */
data class Settings(
    val maxGrade: Int = 5,
    val usePlusMinus: Boolean = true,
    val modWeight: Double = 0.25,
    val zeroInAverage: Boolean = false,
    val showMotivation: Boolean = true,
    val gradeRules: Map<Int, String> = defaultRules(5),
) {
    companion object {
        fun defaultRules(max: Int): Map<Int, String> = when (max) {
            5 -> mapOf(
                5 to "Зроблено повністю і якісно",
                4 to "Зроблено добре, є що покращити",
                3 to "Зроблено частково або поспіхом",
                2 to "Лише почала",
                1 to "Була спроба",
                0 to "Не вийшло, і це нормально",
            )
            else -> mapOf(
                max to "Зроблено повністю і якісно",
                (max * 3 + 3) / 4 to "Добре, є що покращити",
                (max + 1) / 2 to "Зроблено частково",
                1 to "Була спроба",
                0 to "Не вийшло, і це нормально",
            )
        }
    }
}

data class AppData(
    val categories: List<Category> = emptyList(),
    val tasks: List<TaskItem> = emptyList(),
    val settings: Settings = Settings(),
    val nextId: Long = 1,
)

val CategoryPalette: List<Long> = listOf(
    0xFF43A047, 0xFF1E88E5, 0xFFE53935, 0xFFFB8C00,
    0xFF8E24AA, 0xFF00897B, 0xFF6D4C41, 0xFFD81B60,
    0xFF3949AB, 0xFF7CB342, 0xFF546E7A, 0xFFFDD835,
)

fun defaultCategories(): List<Category> = listOf(
    "Здоров'я", "Робота", "Сім'я", "Спорт", "Навчання", "Побут",
).mapIndexed { i, name -> Category(id = (i + 1).toLong(), name = name, color = CategoryPalette[i]) }
