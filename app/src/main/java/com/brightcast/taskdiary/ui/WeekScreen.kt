package com.brightcast.taskdiary.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.GridItemSpan
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowLeft
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowRight
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.brightcast.taskdiary.data.AppData
import com.brightcast.taskdiary.data.average
import com.brightcast.taskdiary.data.formatAvg
import com.brightcast.taskdiary.data.motivation
import com.brightcast.taskdiary.data.weekStart
import java.time.LocalDate

@Composable
fun WeekScreen(
    data: AppData,
    weekStart: LocalDate,
    onWeekChange: (LocalDate) -> Unit,
    onEdit: (EditorTarget) -> Unit,
    modifier: Modifier = Modifier,
) {
    val cats = data.categories.associateBy { it.id }
    val days = (0L..6L).map { weekStart.plusDays(it) }
    val byDay = data.tasks.groupBy { it.epochDay }
    val weekTasks = days.flatMap { byDay[it.toEpochDay()].orEmpty() }

    Column(modifier.fillMaxSize()) {
        // Diary cover strip with week switcher
        Row(
            Modifier.fillMaxWidth().background(Paper.cover).padding(horizontal = 4.dp, vertical = 6.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            IconButton(onClick = { onWeekChange(weekStart.minusWeeks(1)) }) {
                Icon(Icons.AutoMirrored.Filled.KeyboardArrowLeft, "Попередній тиждень", tint = Color.White)
            }
            Column(Modifier.weight(1f), horizontalAlignment = Alignment.CenterHorizontally) {
                Text("Тиждень", color = Color.White.copy(alpha = 0.7f), fontSize = 12.sp)
                Text(UaDates.weekRange(weekStart), color = Color.White, style = MaterialTheme.typography.titleLarge)
            }
            IconButton(onClick = { onWeekChange(weekStart.plusWeeks(1)) }) {
                Icon(Icons.AutoMirrored.Filled.KeyboardArrowRight, "Наступний тиждень", tint = Color.White)
            }
        }
        val thisWeek = LocalDate.now().weekStart()
        if (weekStart != thisWeek) {
            TextButton(onClick = { onWeekChange(thisWeek) }, modifier = Modifier.align(Alignment.CenterHorizontally)) {
                Text("До поточного тижня")
            }
        }

        // Spread: one column on phones, two pages side by side on wide screens
        LazyVerticalGrid(
            columns = GridCells.Adaptive(minSize = 320.dp),
            contentPadding = PaddingValues(12.dp),
            horizontalArrangement = Arrangement.spacedBy(12.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
            modifier = Modifier.fillMaxSize(),
        ) {
            item(span = { GridItemSpan(maxLineSpan) }) {
                WeekSummary(data, weekTasks)
            }
            items(days, key = { it.toEpochDay() }) { d ->
                DayPage(
                    date = d,
                    tasks = byDay[d.toEpochDay()].orEmpty().sortedBy { it.createdAt },
                    categories = cats,
                    settings = data.settings,
                    onTask = { onEdit(EditorTarget(d, it)) },
                    onAdd = { onEdit(EditorTarget(d)) },
                )
            }
        }
    }
}

@Composable
private fun WeekSummary(data: AppData, weekTasks: List<com.brightcast.taskdiary.data.TaskItem>) {
    val s = data.settings
    val avg = average(weekTasks, s)
    val graded = weekTasks.count { it.grade != null }
    Row(
        Modifier.fillMaxWidth().clip(RoundedCornerShape(6.dp)).background(Paper.card).padding(14.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Column(Modifier.weight(1f)) {
            Text("Справ: ${weekTasks.size} · оцінено: $graded", color = Paper.inkSoft, fontSize = 13.sp)
            if (s.showMotivation) {
                Text(motivation(weekTasks, s), fontStyle = FontStyle.Italic, color = Paper.ink)
            }
        }
        Spacer(Modifier.width(8.dp))
        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            Text("середня", fontSize = 11.sp, color = Paper.inkSoft)
            Text(formatAvg(avg), style = gradeStyle.copy(fontSize = 30.sp))
        }
    }
}
