package com.brightcast.taskdiary.ui

import java.time.LocalDate

object UaDates {
    val daysFull = listOf("Понеділок", "Вівторок", "Середа", "Четвер", "П'ятниця", "Субота", "Неділя")
    val daysShort = listOf("Пн", "Вт", "Ср", "Чт", "Пт", "Сб", "Нд")
    val monthsNom = listOf(
        "Січень", "Лютий", "Березень", "Квітень", "Травень", "Червень",
        "Липень", "Серпень", "Вересень", "Жовтень", "Листопад", "Грудень",
    )
    val monthsGen = listOf(
        "січня", "лютого", "березня", "квітня", "травня", "червня",
        "липня", "серпня", "вересня", "жовтня", "листопада", "грудня",
    )

    fun dayMonth(d: LocalDate) = "${d.dayOfMonth} ${monthsGen[d.monthValue - 1]}"
    fun dayName(d: LocalDate) = daysFull[d.dayOfWeek.value - 1]
    fun monthYear(d: LocalDate) = "${monthsNom[d.monthValue - 1]} ${d.year}"

    fun weekRange(start: LocalDate): String {
        val end = start.plusDays(6)
        return if (start.month == end.month) "${start.dayOfMonth}–${end.dayOfMonth} ${monthsGen[end.monthValue - 1]}"
        else "${dayMonth(start)} – ${dayMonth(end)}"
    }
}
