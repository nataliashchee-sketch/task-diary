package com.brightcast.taskdiary.ui

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowLeft
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowRight
import androidx.compose.material3.Button
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.input.KeyboardCapitalization
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.brightcast.taskdiary.Analytics
import com.brightcast.taskdiary.data.Category
import com.brightcast.taskdiary.data.Grade
import com.brightcast.taskdiary.data.Repository
import com.brightcast.taskdiary.data.Settings
import com.brightcast.taskdiary.data.TaskItem
import java.time.LocalDate

/** What the editor is open for: a new task on [date], or an existing [task]. */
data class EditorTarget(val date: LocalDate, val task: TaskItem? = null)

@OptIn(ExperimentalMaterial3Api::class, ExperimentalLayoutApi::class)
@Composable
fun TaskEditorSheet(
    target: EditorTarget,
    categories: List<Category>,
    settings: Settings,
    repo: Repository,
    onDismiss: () -> Unit,
) {
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    val existing = target.task
    var title by remember { mutableStateOf(existing?.title ?: "") }
    var note by remember { mutableStateOf(existing?.note ?: "") }
    var date by remember { mutableStateOf(existing?.date ?: target.date) }
    var categoryId by remember { mutableStateOf(existing?.categoryId) }
    var gradeValue by remember { mutableStateOf(existing?.grade?.value) }
    var gradeMod by remember { mutableStateOf(existing?.grade?.mod ?: 0) }

    ModalBottomSheet(onDismissRequest = onDismiss, sheetState = sheetState, containerColor = Paper.card) {
        Column(
            Modifier
                .fillMaxWidth()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 20.dp)
                .navigationBarsPadding()
                .imePadding(),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            Text(if (existing == null) "Нова справа" else "Справа", style = MaterialTheme.typography.titleLarge)

            OutlinedTextField(
                value = title,
                onValueChange = { title = it },
                label = { Text("Що треба зробити?") },
                modifier = Modifier.fillMaxWidth(),
                keyboardOptions = KeyboardOptions(capitalization = KeyboardCapitalization.Sentences),
            )

            // Date stepper
            Row(verticalAlignment = Alignment.CenterVertically) {
                IconButton(onClick = { date = date.minusDays(1) }) {
                    Icon(Icons.AutoMirrored.Filled.KeyboardArrowLeft, contentDescription = "Попередній день")
                }
                Text(
                    "${UaDates.dayName(date)}, ${UaDates.dayMonth(date)}",
                    style = MaterialTheme.typography.titleMedium,
                    modifier = Modifier.weight(1f),
                )
                IconButton(onClick = { date = date.plusDays(1) }) {
                    Icon(Icons.AutoMirrored.Filled.KeyboardArrowRight, contentDescription = "Наступний день")
                }
            }

            Text("Категорія", style = MaterialTheme.typography.titleMedium)
            FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                FilterChip(
                    selected = categoryId == null,
                    onClick = { categoryId = null },
                    label = { Text("Без категорії") },
                )
                categories.forEach { c ->
                    FilterChip(
                        selected = categoryId == c.id,
                        onClick = { categoryId = c.id },
                        label = { Text(c.name) },
                        leadingIcon = { CategoryDot(c) },
                    )
                }
            }

            Text("Оцінка", style = MaterialTheme.typography.titleMedium)
            FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                FilterChip(
                    selected = gradeValue == null,
                    onClick = { gradeValue = null; gradeMod = 0 },
                    label = { Text("Без оцінки") },
                )
                for (v in 0..settings.maxGrade) {
                    FilterChip(
                        selected = gradeValue == v,
                        onClick = { gradeValue = v; if (v == 0) gradeMod = 0 },
                        label = {
                            Text(
                                v.toString(),
                                style = gradeStyle.copy(fontSize = 20.sp),
                            )
                        },
                    )
                }
            }
            val gv = gradeValue
            if (settings.usePlusMinus && gv != null && gv > 0) {
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    FilterChip(selected = gradeMod == -1, onClick = { gradeMod = if (gradeMod == -1) 0 else -1 },
                        label = { Text("мінус  −") })
                    FilterChip(selected = gradeMod == 1, onClick = { gradeMod = if (gradeMod == 1) 0 else 1 },
                        label = { Text("плюс  +") })
                }
            }
            if (gv != null) {
                val rule = settings.gradeRules[gv]
                if (!rule.isNullOrBlank()) {
                    Text("${Grade(gv, gradeMod).label()} — $rule", color = Paper.inkSoft, fontStyle = FontStyle.Italic)
                }
            }

            OutlinedTextField(
                value = note,
                onValueChange = { note = it },
                label = { Text("Коментар (за що така оцінка)") },
                modifier = Modifier.fillMaxWidth(),
                keyboardOptions = KeyboardOptions(capitalization = KeyboardCapitalization.Sentences),
            )

            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                if (existing != null) {
                    OutlinedButton(onClick = {
                        repo.deleteTask(existing.id)
                        Analytics.log("task_deleted")
                        onDismiss()
                    }) { Text("Видалити") }
                }
                Spacer(Modifier.weight(1f))
                TextButton(onClick = onDismiss) { Text("Скасувати") }
                Button(
                    enabled = title.isNotBlank(),
                    onClick = {
                        val grade = gradeValue?.let { Grade(it, if (it > 0 && settings.usePlusMinus) gradeMod else 0) }
                        if (existing == null) {
                            repo.addTask(title, date.toEpochDay(), categoryId, grade, note)
                            Analytics.log("task_added", "graded" to (grade != null).toString())
                        } else {
                            repo.updateTask(
                                existing.copy(
                                    title = title.trim(), epochDay = date.toEpochDay(), categoryId = categoryId,
                                    grade = grade, note = note.trim(),
                                )
                            )
                            if (grade != null && grade != existing.grade) {
                                Analytics.log("task_graded", "grade" to grade.value)
                            }
                        }
                        onDismiss()
                    },
                ) { Text("Зберегти") }
            }
            Spacer(Modifier.size(height = 16.dp, width = 1.dp))
        }
    }
}
