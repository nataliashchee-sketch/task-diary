package com.brightcast.taskdiary.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowLeft
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowRight
import androidx.compose.material3.FilterChip
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.brightcast.taskdiary.data.AppData
import com.brightcast.taskdiary.data.Category
import com.brightcast.taskdiary.data.TaskItem
import com.brightcast.taskdiary.data.average
import com.brightcast.taskdiary.data.formatAvg
import com.brightcast.taskdiary.data.motivation
import com.brightcast.taskdiary.data.weekStart
import java.time.LocalDate

/** "Табель": average grade per category for a week or a month. */
@Composable
fun ReportScreen(data: AppData, modifier: Modifier = Modifier) {
    var monthly by rememberSaveable { mutableStateOf(false) }
    var anchorDay by rememberSaveable { mutableStateOf(LocalDate.now().toEpochDay()) }
    val anchor = LocalDate.ofEpochDay(anchorDay)
    val s = data.settings

    val (from, to) = if (monthly) {
        val f = anchor.withDayOfMonth(1)
        f to f.plusMonths(1).minusDays(1)
    } else {
        val f = anchor.weekStart()
        f to f.plusDays(6)
    }
    val periodTasks = data.tasks.filter { it.epochDay in from.toEpochDay()..to.toEpochDay() }
    val title = if (monthly) UaDates.monthYear(from) else UaDates.weekRange(from)

    Column(
        modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        Text("Табель", style = MaterialTheme.typography.headlineSmall, color = Paper.cover)
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            FilterChip(selected = !monthly, onClick = { monthly = false }, label = { Text("Тиждень") })
            FilterChip(selected = monthly, onClick = { monthly = true }, label = { Text("Місяць") })
        }
        Row(verticalAlignment = Alignment.CenterVertically) {
            IconButton(onClick = {
                anchorDay = (if (monthly) anchor.minusMonths(1) else anchor.minusWeeks(1)).toEpochDay()
            }) { Icon(Icons.AutoMirrored.Filled.KeyboardArrowLeft, "Назад") }
            Text(title, style = MaterialTheme.typography.titleMedium, modifier = Modifier.weight(1f))
            IconButton(onClick = {
                anchorDay = (if (monthly) anchor.plusMonths(1) else anchor.plusWeeks(1)).toEpochDay()
            }) { Icon(Icons.AutoMirrored.Filled.KeyboardArrowRight, "Вперед") }
        }

        // Overall
        Row(
            Modifier.fillMaxWidth().clip(RoundedCornerShape(6.dp)).background(Paper.cover).padding(16.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Column(Modifier.weight(1f)) {
                Text("Загальна середня", color = Color.White.copy(alpha = 0.8f), fontSize = 13.sp)
                Text(
                    "Справ: ${periodTasks.size} · оцінено: ${periodTasks.count { it.grade != null }}",
                    color = Color.White, fontSize = 14.sp,
                )
            }
            Box(
                Modifier.clip(RoundedCornerShape(8.dp)).background(Paper.card).padding(horizontal = 14.dp, vertical = 2.dp)
            ) {
                Text(formatAvg(average(periodTasks, s)), style = gradeStyle.copy(fontSize = 32.sp))
            }
        }
        if (s.showMotivation) {
            Text(motivation(periodTasks, s), fontStyle = FontStyle.Italic)
        }

        // Per category table
        Column(
            Modifier.fillMaxWidth().clip(RoundedCornerShape(6.dp)).background(Paper.card).ruledPaper(lineSpacing = 56.dp)
        ) {
            Row(Modifier.fillMaxWidth().padding(start = 24.dp, end = 16.dp, top = 10.dp, bottom = 6.dp)) {
                Text("Категорія", Modifier.weight(1f), color = Paper.inkSoft, fontSize = 13.sp)
                Text("Оцінка", color = Paper.inkSoft, fontSize = 13.sp)
            }
            HorizontalDivider(color = Paper.line)
            val rows: List<Pair<Category?, List<TaskItem>>> =
                data.categories.map { c -> c to periodTasks.filter { it.categoryId == c.id } } +
                    listOf(null to periodTasks.filter { t -> t.categoryId == null || data.categories.none { it.id == t.categoryId } })
            val visible = rows.filter { it.second.isNotEmpty() || it.first != null }
            visible.forEach { (cat, list) ->
                val avg = average(list, s)
                Row(
                    Modifier.fillMaxWidth().height(56.dp).padding(start = 24.dp, end = 16.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    CategoryDot(cat, 12)
                    Spacer(Modifier.width(10.dp))
                    Column(Modifier.weight(1f)) {
                        Text(cat?.name ?: "Без категорії", style = MaterialTheme.typography.bodyLarge)
                        if (list.isNotEmpty()) {
                            LinearProgressIndicator(
                                progress = { ((avg ?: 0.0) / s.maxGrade).toFloat().coerceIn(0f, 1f) },
                                modifier = Modifier.fillMaxWidth(0.8f).padding(top = 4.dp),
                                color = cat?.let { Color(it.color) } ?: Paper.inkSoft,
                                trackColor = Paper.line,
                                drawStopIndicator = {},
                            )
                        } else {
                            Text("немає справ", fontSize = 12.sp, color = Paper.inkSoft)
                        }
                    }
                    Text(formatAvg(avg), style = gradeStyle.copy(fontSize = 24.sp))
                }
            }
        }

        val best = data.categories
            .mapNotNull { c -> average(periodTasks.filter { it.categoryId == c.id }, s)?.let { c to it } }
            .maxByOrNull { it.second }
        if (best != null && s.showMotivation) {
            Text(
                "Найкраще вийшло: «${best.first.name}». Так тримати!",
                color = Paper.cover, fontStyle = FontStyle.Italic,
            )
        }
    }
}
