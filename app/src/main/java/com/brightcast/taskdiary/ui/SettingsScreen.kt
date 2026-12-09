package com.brightcast.taskdiary.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.brightcast.taskdiary.BuildConfig
import com.brightcast.taskdiary.data.AppData
import com.brightcast.taskdiary.data.Category
import com.brightcast.taskdiary.data.CategoryPalette
import com.brightcast.taskdiary.data.Repository
import com.brightcast.taskdiary.data.Settings

private data class CategoryEdit(val category: Category?)

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun SettingsScreen(data: AppData, repo: Repository, modifier: Modifier = Modifier) {
    val s = data.settings
    var editCat by remember { mutableStateOf<CategoryEdit?>(null) }

    Column(
        modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp),
    ) {
        Text("Налаштування", style = MaterialTheme.typography.headlineSmall, color = Paper.cover)

        Section("Шкала оцінок") {
            FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                listOf(5, 10, 12).forEach { max ->
                    FilterChip(
                        selected = s.maxGrade == max,
                        onClick = {
                            if (s.maxGrade != max) {
                                repo.updateSettings { it.copy(maxGrade = max, gradeRules = Settings.defaultRules(max)) }
                            }
                        },
                        label = { Text("від 1 до $max") },
                    )
                }
            }
            Text("0 означає «не вийшло». Можна також не ставити оцінку зовсім.", fontSize = 13.sp, color = Paper.inkSoft)
        }

        Section("Плюси й мінуси") {
            SwitchRow("Дозволити 4+ і 4−", s.usePlusMinus) { v -> repo.updateSettings { it.copy(usePlusMinus = v) } }
            if (s.usePlusMinus) {
                Text("Скільки важить плюс або мінус", fontSize = 14.sp)
                FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    listOf(0.25 to "0,25", 0.33 to "0,33", 0.5 to "0,5").forEach { (w, label) ->
                        FilterChip(
                            selected = s.modWeight == w,
                            onClick = { repo.updateSettings { it.copy(modWeight = w) } },
                            label = { Text(label) },
                        )
                    }
                }
            }
        }

        Section("Середня оцінка") {
            SwitchRow("Рахувати 0 у середню", s.zeroInAverage) { v -> repo.updateSettings { it.copy(zeroInAverage = v) } }
            Text(
                if (s.zeroInAverage) "Пропущені справи знижують середню."
                else "Пропущені справи не псують середню. Рахуються лише зроблені.",
                fontSize = 13.sp, color = Paper.inkSoft,
            )
            SwitchRow("Підбадьорливі підказки", s.showMotivation) { v -> repo.updateSettings { it.copy(showMotivation = v) } }
        }

        Section("Правила оцінок") {
            Text("Опиши, за що ставиш кожну оцінку. Підказка з'явиться, коли оцінюєш справу.", fontSize = 13.sp, color = Paper.inkSoft)
            for (g in s.maxGrade downTo 0) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text(g.toString(), style = gradeStyle.copy(fontSize = 22.sp), modifier = Modifier.widthIn(min = 36.dp))
                    OutlinedTextField(
                        value = s.gradeRules[g] ?: "",
                        onValueChange = { txt -> repo.updateSettings { it.copy(gradeRules = it.gradeRules + (g to txt)) } },
                        modifier = Modifier.weight(1f),
                        singleLine = true,
                        placeholder = { Text("Наприклад: зроблено поспіхом") },
                    )
                }
            }
        }

        Section("Категорії") {
            data.categories.forEach { c ->
                Row(
                    Modifier.fillMaxWidth().clickable { editCat = CategoryEdit(c) }.padding(vertical = 6.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    CategoryDot(c, 14)
                    Spacer(Modifier.width(12.dp))
                    Text(c.name, Modifier.weight(1f), style = MaterialTheme.typography.bodyLarge)
                    Icon(Icons.Filled.Edit, contentDescription = "Змінити", tint = Paper.inkSoft, modifier = Modifier.size(18.dp))
                }
            }
            TextButton(onClick = { editCat = CategoryEdit(null) }) {
                Icon(Icons.Filled.Add, contentDescription = null, modifier = Modifier.size(18.dp))
                Spacer(Modifier.width(4.dp))
                Text("Нова категорія")
            }
        }

        Text(
            "Щоденник справ ${BuildConfig.VERSION_NAME}. Усі записи зберігаються лише на цьому телефоні.",
            fontSize = 12.sp, color = Paper.inkSoft, fontStyle = FontStyle.Italic,
        )
    }

    editCat?.let { edit ->
        CategoryDialog(
            initial = edit.category,
            onDismiss = { editCat = null },
            onSave = { name, color ->
                val c = edit.category
                if (c == null) repo.addCategory(name, color) else repo.updateCategory(c.copy(name = name.trim(), color = color))
                editCat = null
            },
            onDelete = edit.category?.let { c -> { repo.deleteCategory(c.id); editCat = null } },
        )
    }
}

@Composable
private fun Section(title: String, content: @Composable ColumnScope.() -> Unit) {
    Column(
        Modifier.fillMaxWidth().clip(RoundedCornerShape(6.dp)).background(Paper.card).padding(14.dp),
        verticalArrangement = Arrangement.spacedBy(8.dp),
    ) {
        Text(title, style = MaterialTheme.typography.titleMedium, color = Paper.cover)
        content()
    }
}

@Composable
private fun SwitchRow(label: String, checked: Boolean, onChange: (Boolean) -> Unit) {
    Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
        Text(label, Modifier.weight(1f))
        Switch(checked = checked, onCheckedChange = onChange)
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun CategoryDialog(
    initial: Category?,
    onDismiss: () -> Unit,
    onSave: (String, Long) -> Unit,
    onDelete: (() -> Unit)?,
) {
    var name by remember { mutableStateOf(initial?.name ?: "") }
    var color by remember { mutableStateOf(initial?.color ?: CategoryPalette.first()) }
    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = Paper.card,
        title = { Text(if (initial == null) "Нова категорія" else "Категорія") },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                OutlinedTextField(
                    value = name, onValueChange = { name = it },
                    label = { Text("Назва") }, singleLine = true,
                )
                FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    CategoryPalette.forEach { c ->
                        Box(
                            Modifier.size(32.dp).clip(CircleShape).background(Color(c))
                                .border(3.dp, if (c == color) Paper.ink else Color.Transparent, CircleShape)
                                .clickable { color = c }
                        )
                    }
                }
                if (onDelete != null) {
                    TextButton(onClick = onDelete) { Text("Видалити категорію", color = Paper.red) }
                }
            }
        },
        confirmButton = {
            TextButton(enabled = name.isNotBlank(), onClick = { onSave(name, color) }) { Text("Зберегти") }
        },
        dismissButton = { TextButton(onClick = onDismiss) { Text("Скасувати") } },
    )
}
