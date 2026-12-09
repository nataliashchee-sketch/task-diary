package com.brightcast.taskdiary.ui

import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.DateRange
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material.icons.filled.Star
import androidx.compose.material3.Icon
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import com.brightcast.taskdiary.Analytics
import com.brightcast.taskdiary.data.Repository
import com.brightcast.taskdiary.data.weekStart
import java.time.LocalDate

private data class Tab(val title: String, val icon: ImageVector)

private val tabs = listOf(
    Tab("Тиждень", Icons.Filled.Edit),
    Tab("Табель", Icons.Filled.Star),
    Tab("Історія", Icons.Filled.DateRange),
    Tab("Налаштування", Icons.Filled.Settings),
)

@Composable
fun DiaryRoot(repo: Repository) {
    val data by repo.data.collectAsState()
    var tab by rememberSaveable { mutableStateOf(0) }
    var weekStartDay by rememberSaveable { mutableStateOf(LocalDate.now().weekStart().toEpochDay()) }
    var editor by remember { mutableStateOf<EditorTarget?>(null) }

    Scaffold(
        containerColor = Paper.background,
        bottomBar = {
            NavigationBar(containerColor = Paper.card) {
                tabs.forEachIndexed { i, t ->
                    NavigationBarItem(
                        selected = tab == i,
                        onClick = {
                            tab = i
                            Analytics.log("open_tab", "tab" to i)
                        },
                        icon = { Icon(t.icon, contentDescription = null) },
                        label = { Text(t.title, maxLines = 1) },
                        colors = NavigationBarItemDefaults.colors(indicatorColor = Paper.line),
                    )
                }
            }
        },
    ) { inner ->
        val m = Modifier.padding(inner)
        when (tab) {
            0 -> WeekScreen(
                data = data,
                weekStart = LocalDate.ofEpochDay(weekStartDay),
                onWeekChange = { weekStartDay = it.toEpochDay() },
                onEdit = { editor = it },
                modifier = m,
            )
            1 -> ReportScreen(data = data, modifier = m)
            2 -> HistoryScreen(
                data = data,
                onEdit = { editor = it },
                onOpenWeek = { d ->
                    weekStartDay = d.weekStart().toEpochDay()
                    tab = 0
                },
                modifier = m,
            )
            else -> SettingsScreen(data = data, repo = repo, modifier = m)
        }
    }

    editor?.let { target ->
        TaskEditorSheet(
            target = target,
            categories = data.categories,
            settings = data.settings,
            repo = repo,
            onDismiss = { editor = null },
        )
    }
}
