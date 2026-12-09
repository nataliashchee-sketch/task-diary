package com.brightcast.taskdiary.data

import android.content.Context
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock
import org.json.JSONArray
import org.json.JSONObject
import java.io.File

/** Keeps all diary data in one small JSON file on the phone. */
class Repository(context: Context) {
    private val file = File(context.filesDir, "diary.json")
    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.IO)
    private val writeLock = Mutex()

    private val _data = MutableStateFlow(load())
    val data: StateFlow<AppData> = _data.asStateFlow()

    private fun load(): AppData {
        if (!file.exists()) {
            val cats = defaultCategories()
            return AppData(categories = cats, nextId = cats.size + 1L)
        }
        return try {
            fromJson(JSONObject(file.readText()))
        } catch (e: Exception) {
            file.copyTo(File(file.parentFile, "diary.broken.json"), overwrite = true)
            val cats = defaultCategories()
            AppData(categories = cats, nextId = cats.size + 1L)
        }
    }

    private fun update(block: (AppData) -> AppData) {
        val newData = synchronized(this) {
            val d = block(_data.value)
            _data.value = d
            d
        }
        scope.launch {
            writeLock.withLock {
                val tmp = File(file.parentFile, "diary.json.tmp")
                tmp.writeText(toJson(newData).toString())
                if (!tmp.renameTo(file)) {
                    file.writeText(tmp.readText())
                    tmp.delete()
                }
            }
        }
    }

    // ---- tasks ----
    fun addTask(title: String, epochDay: Long, categoryId: Long?, grade: Grade?, note: String) = update { d ->
        val t = TaskItem(d.nextId, title.trim(), epochDay, categoryId, grade, note.trim(), System.currentTimeMillis())
        d.copy(tasks = d.tasks + t, nextId = d.nextId + 1)
    }

    fun updateTask(task: TaskItem) = update { d ->
        d.copy(tasks = d.tasks.map { if (it.id == task.id) task else it })
    }

    fun deleteTask(id: Long) = update { d -> d.copy(tasks = d.tasks.filterNot { it.id == id }) }

    fun setGrade(id: Long, grade: Grade?) = update { d ->
        d.copy(tasks = d.tasks.map { if (it.id == id) it.copy(grade = grade) else it })
    }

    // ---- categories ----
    fun addCategory(name: String, color: Long) = update { d ->
        d.copy(categories = d.categories + Category(d.nextId, name.trim(), color), nextId = d.nextId + 1)
    }

    fun updateCategory(cat: Category) = update { d ->
        d.copy(categories = d.categories.map { if (it.id == cat.id) cat else it })
    }

    fun deleteCategory(id: Long) = update { d ->
        d.copy(
            categories = d.categories.filterNot { it.id == id },
            tasks = d.tasks.map { if (it.categoryId == id) it.copy(categoryId = null) else it },
        )
    }

    // ---- settings ----
    fun updateSettings(block: (Settings) -> Settings) = update { d -> d.copy(settings = block(d.settings)) }

    companion object {
        fun toJson(d: AppData): JSONObject = JSONObject().apply {
            put("version", 1)
            put("nextId", d.nextId)
            put("categories", JSONArray().apply {
                d.categories.forEach { c ->
                    put(JSONObject().put("id", c.id).put("name", c.name).put("color", c.color))
                }
            })
            put("tasks", JSONArray().apply {
                d.tasks.forEach { t ->
                    put(JSONObject().apply {
                        put("id", t.id)
                        put("title", t.title)
                        put("day", t.epochDay)
                        if (t.categoryId != null) put("cat", t.categoryId)
                        if (t.grade != null) {
                            put("g", t.grade.value)
                            put("gm", t.grade.mod)
                        }
                        put("note", t.note)
                        put("created", t.createdAt)
                    })
                }
            })
            val s = d.settings
            put("settings", JSONObject().apply {
                put("maxGrade", s.maxGrade)
                put("usePlusMinus", s.usePlusMinus)
                put("modWeight", s.modWeight)
                put("zeroInAverage", s.zeroInAverage)
                put("showMotivation", s.showMotivation)
                put("rules", JSONObject().apply { s.gradeRules.forEach { (k, v) -> put(k.toString(), v) } })
            })
        }

        fun fromJson(o: JSONObject): AppData {
            val cats = o.optJSONArray("categories") ?: JSONArray()
            val tasks = o.optJSONArray("tasks") ?: JSONArray()
            val s = o.optJSONObject("settings") ?: JSONObject()
            val rulesObj = s.optJSONObject("rules")
            val maxGrade = s.optInt("maxGrade", 5)
            val rules = if (rulesObj != null) {
                rulesObj.keys().asSequence().mapNotNull { k ->
                    k.toIntOrNull()?.let { it to rulesObj.optString(k) }
                }.toMap()
            } else Settings.defaultRules(maxGrade)
            return AppData(
                categories = (0 until cats.length()).map { i ->
                    val c = cats.getJSONObject(i)
                    Category(c.getLong("id"), c.getString("name"), c.getLong("color"))
                },
                tasks = (0 until tasks.length()).map { i ->
                    val t = tasks.getJSONObject(i)
                    TaskItem(
                        id = t.getLong("id"),
                        title = t.getString("title"),
                        epochDay = t.getLong("day"),
                        categoryId = if (t.has("cat")) t.getLong("cat") else null,
                        grade = if (t.has("g")) Grade(t.getInt("g"), t.optInt("gm", 0)) else null,
                        note = t.optString("note", ""),
                        createdAt = t.optLong("created", 0L),
                    )
                },
                settings = Settings(
                    maxGrade = maxGrade,
                    usePlusMinus = s.optBoolean("usePlusMinus", true),
                    modWeight = s.optDouble("modWeight", 0.25),
                    zeroInAverage = s.optBoolean("zeroInAverage", false),
                    showMotivation = s.optBoolean("showMotivation", true),
                    gradeRules = rules,
                ),
                nextId = o.optLong("nextId", 1L),
            )
        }
    }
}
