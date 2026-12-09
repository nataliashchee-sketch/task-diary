package com.brightcast.taskdiary.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.brightcast.taskdiary.data.Category
import com.brightcast.taskdiary.data.Grade
import com.brightcast.taskdiary.data.Settings
import com.brightcast.taskdiary.data.TaskItem
import com.brightcast.taskdiary.data.average
import com.brightcast.taskdiary.data.formatAvg
import java.time.LocalDate

/** Ruled notebook lines with a red margin on the left. */
fun Modifier.ruledPaper(lineSpacing: Dp = 32.dp, marginX: Dp = 14.dp): Modifier = drawBehind {
    val step = lineSpacing.toPx()
    var y = step
    while (y < size.height) {
        drawLine(Paper.line, Offset(0f, y), Offset(size.width, y), strokeWidth = 1.dp.toPx())
        y += step
    }
    val x = marginX.toPx()
    drawLine(Paper.margin, Offset(x, 0f), Offset(x, size.height), strokeWidth = 1.5.dp.toPx())
}

@Composable
fun GradeBadge(grade: Grade?, modifier: Modifier = Modifier) {
    Box(modifier.widthIn(min = 40.dp), contentAlignment = Alignment.Center) {
        if (grade != null) {
            Text(grade.label(), style = gradeStyle)
        } else {
            Text("·", color = Paper.line, fontSize = 26.sp)
        }
    }
}

@Composable
fun CategoryDot(category: Category?, size: Int = 10) {
    Box(
        Modifier
            .size(size.dp)
            .clip(CircleShape)
            .background(if (category != null) Color(category.color) else Paper.line)
    )
}

@Composable
fun TaskRow(task: TaskItem, category: Category?, onClick: () -> Unit) {
    Row(
        Modifier
            .fillMaxWidth()
            .heightIn(min = 48.dp)
            .clickable(onClick = onClick)
            .padding(start = 22.dp, end = 8.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        CategoryDot(category)
        Spacer(Modifier.width(10.dp))
        Column(Modifier.weight(1f)) {
            val skipped = task.grade?.value == 0
            Text(
                task.title,
                style = MaterialTheme.typography.bodyLarge,
                color = if (skipped) Paper.inkSoft else Paper.ink,
                textDecoration = if (skipped) TextDecoration.LineThrough else null,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis,
            )
            val sub = listOfNotNull(category?.name, task.note.takeIf { it.isNotBlank() }).joinToString(" · ")
            if (sub.isNotEmpty()) {
                Text(
                    sub, fontSize = 12.sp, color = Paper.inkSoft, fontStyle = FontStyle.Italic,
                    maxLines = 1, overflow = TextOverflow.Ellipsis,
                )
            }
        }
        GradeBadge(task.grade)
    }
}

/** One day of the diary: header, tasks, add button and day average. */
@Composable
fun DayPage(
    date: LocalDate,
    tasks: List<TaskItem>,
    categories: Map<Long, Category>,
    settings: Settings,
    onTask: (TaskItem) -> Unit,
    onAdd: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val isToday = date == LocalDate.now()
    Column(
        modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(6.dp))
            .background(Paper.card)
            .border(1.dp, if (isToday) Paper.cover else Paper.line, RoundedCornerShape(6.dp))
            .ruledPaper()
            .padding(bottom = 4.dp)
    ) {
        Row(
            Modifier.fillMaxWidth().padding(start = 22.dp, end = 12.dp, top = 10.dp, bottom = 4.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Text(UaDates.dayName(date), style = MaterialTheme.typography.titleMedium, color = Paper.cover)
            Spacer(Modifier.width(8.dp))
            Text(UaDates.dayMonth(date), color = Paper.inkSoft, fontSize = 14.sp)
            if (isToday) {
                Spacer(Modifier.width(8.dp))
                Text(
                    "сьогодні",
                    fontSize = 12.sp,
                    color = Color.White,
                    modifier = Modifier.clip(RoundedCornerShape(8.dp)).background(Paper.cover)
                        .padding(horizontal = 6.dp, vertical = 1.dp),
                )
            }
            Spacer(Modifier.weight(1f))
            val avg = average(tasks, settings)
            if (avg != null) {
                Text("сер. ", fontSize = 12.sp, color = Paper.inkSoft)
                Text(formatAvg(avg), style = gradeStyle.copy(fontSize = 18.sp))
            }
        }
        tasks.forEach { t -> TaskRow(t, t.categoryId?.let { categories[it] }, onClick = { onTask(t) }) }
        Row(Modifier.fillMaxWidth().padding(start = 14.dp), horizontalArrangement = Arrangement.Start) {
            TextButton(onClick = onAdd) {
                Icon(Icons.Filled.Add, contentDescription = null, modifier = Modifier.size(18.dp))
                Spacer(Modifier.width(4.dp))
                Text("Додати справу")
            }
        }
    }
}
