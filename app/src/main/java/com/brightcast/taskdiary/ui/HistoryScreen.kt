package com.brightcast.taskdiary.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowLeft
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowRight
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.brightcast.taskdiary.data.AppData
import com.brightcast.taskdiary.data.average
import com.brightcast.taskdiary.data.gradeStrength
import java.time.LocalDate

/** Calendar of past months: tap any day to see and edit what was done. */
@Composable
fun HistoryScreen(
    data: AppData,
    onEdit: (EditorTarget) -> Unit,
    onOpenWeek: (LocalDate) -> Unit,
    modifier: Modifier = Modifier,
) {
    var selectedDay by rememberSaveable { mutableStateOf(LocalDate.now().toEpochDay()) }
    var monthDay by rememberSaveable { mutableStateOf(LocalDate.now().withDayOfMonth(1).toEpochDay()) }
    val selected = LocalDate.ofEpochDay(selectedDay)
    val month = LocalDate.ofEpochDay(monthDay)
    val byDay = data.tasks.groupBy { it.epochDay }
    val s = data.settings

    Column(
        modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        Text("Історія", style = MaterialTheme.typography.headlineSmall, color = Paper.cover)
        Column(Modifier.fillMaxWidth().clip(RoundedCornerShape(6.dp)).background(Paper.card).padding(8.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                IconButton(onClick = { monthDay = month.minusMonths(1).toEpochDay() }) {
                    Icon(Icons.AutoMirrored.Filled.KeyboardArrowLeft, "Попередній місяць")
                }
                Text(
                    UaDates.monthYear(month), style = MaterialTheme.typography.titleMedium,
                    modifier = Modifier.weight(1f), textAlign = TextAlign.Center,
                )
                IconButton(onClick = { monthDay = month.plusMonths(1).toEpochDay() }) {
                    Icon(Icons.AutoMirrored.Filled.KeyboardArrowRight, "Наступний місяць")
                }
            }
            Row(Modifier.fillMaxWidth()) {
                UaDates.daysShort.forEach {
                    Text(it, Modifier.weight(1f), textAlign = TextAlign.Center, fontSize = 12.sp, color = Paper.inkSoft)
                }
            }
            val offset = month.dayOfWeek.value - 1
            val daysInMonth = month.lengthOfMonth()
            val cells = offset + daysInMonth
            val rows = (cells + 6) / 7
            for (r in 0 until rows) {
                Row(Modifier.fillMaxWidth()) {
                    for (c in 0 until 7) {
                        val idx = r * 7 + c - offset
                        Box(Modifier.weight(1f).aspectRatio(1f).padding(2.dp), contentAlignment = Alignment.Center) {
                            if (idx in 0 until daysInMonth) {
                                val d = month.plusDays(idx.toLong())
                                val tasks = byDay[d.toEpochDay()].orEmpty()
                                val isSel = d == selected
                                val isToday = d == LocalDate.now()
                                Column(
                                    Modifier.fillMaxSize().clip(RoundedCornerShape(8.dp))
                                        .background(if (isSel) Paper.cover else Color.Transparent)
                                        .then(if (isToday && !isSel) Modifier.border(1.dp, Paper.cover, RoundedCornerShape(8.dp)) else Modifier)
                                        .clickable { selectedDay = d.toEpochDay() },
                                    horizontalAlignment = Alignment.CenterHorizontally,
                                    verticalArrangement = Arrangement.Center,
                                ) {
                                    Text(
                                        d.dayOfMonth.toString(),
                                        color = if (isSel) Color.White else Paper.ink,
                                        fontWeight = if (isToday) FontWeight.Bold else FontWeight.Normal,
                                    )
                                    if (tasks.isNotEmpty()) {
                                        val strength = gradeStrength(average(tasks, s), s)
                                        Box(
                                            Modifier.padding(top = 2.dp).size(6.dp).clip(CircleShape).background(
                                                if (strength == 0f) Paper.inkSoft.copy(alpha = 0.5f)
                                                else Paper.red.copy(alpha = 0.35f + 0.65f * strength)
                                            )
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }

        DayPage(
            date = selected,
            tasks = byDay[selectedDay].orEmpty().sortedBy { it.createdAt },
            categories = data.categories.associateBy { it.id },
            settings = s,
            onTask = { onEdit(EditorTarget(selected, it)) },
            onAdd = { onEdit(EditorTarget(selected)) },
        )
        TextButton(onClick = { onOpenWeek(selected) }) { Text("Відкрити цей тиждень") }
    }
}
