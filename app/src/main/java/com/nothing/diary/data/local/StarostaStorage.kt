package com.nothing.diary.data.local

import android.content.Context
import com.google.gson.Gson
import com.google.gson.reflect.TypeToken
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import java.util.UUID

enum class AttendanceStatus(val shortLabel: String, val fullLabel: String) {
    PRESENT("БЫЛ", "Присутствует"),
    LATE("ОПОЗД", "Опоздал(а)"),
    ABSENT("НЕТ", "Отсутствует"),
    SICK("БОЛЕЕТ", "Болеет")
}

data class StarostaStudent(
    val id: String = UUID.randomUUID().toString(),
    val name: String,
    val status: AttendanceStatus = AttendanceStatus.PRESENT
)

/**
 * Isolated persistent storage for Starosta class attendance.
 * Uses a dedicated SharedPreferences file so app updates, portal syncs,
 * and account logouts never wipe the student roster or attendance marks.
 */
class StarostaStorage(context: Context) {

    private val prefs = context.applicationContext
        .getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
    private val gson = Gson()
    private val listType = object : TypeToken<List<StarostaStudent>>() {}.type

    private val _students = MutableStateFlow(loadStudents())
    val students: StateFlow<List<StarostaStudent>> = _students.asStateFlow()

    private fun loadStudents(): List<StarostaStudent> {
        val raw = prefs.getString(KEY_STUDENTS, null) ?: return emptyList()
        return runCatching {
            gson.fromJson<List<StarostaStudent>>(raw, listType).orEmpty()
        }.getOrDefault(emptyList())
    }

    private fun save(list: List<StarostaStudent>) {
        val sorted = list.sortedBy { it.name.lowercase() }
        _students.value = sorted
        prefs.edit().putString(KEY_STUDENTS, gson.toJson(sorted)).apply()
    }

    fun addStudentsFromInput(rawInput: String) {
        val names = rawInput
            .split('\n', ',', ';')
            .map { it.trim() }
            .filter { it.isNotBlank() }
        if (names.isEmpty()) return

        val existingLower = _students.value.map { it.name.lowercase() }.toMutableSet()
        val added = names.mapNotNull { name ->
            if (existingLower.add(name.lowercase())) {
                StarostaStudent(name = name, status = AttendanceStatus.PRESENT)
            } else {
                null
            }
        }
        if (added.isNotEmpty()) {
            save(_students.value + added)
        }
    }

    fun setStatus(id: String, status: AttendanceStatus) {
        save(_students.value.map { if (it.id == id) it.copy(status = status) else it })
    }

    fun cycleStatus(id: String) {
        val order = AttendanceStatus.entries
        save(
            _students.value.map { student ->
                if (student.id == id) {
                    val next = order[(order.indexOf(student.status) + 1) % order.size]
                    student.copy(status = next)
                } else {
                    student
                }
            }
        )
    }

    fun removeStudent(id: String) {
        save(_students.value.filterNot { it.id == id })
    }

    fun markAllPresent() {
        save(_students.value.map { it.copy(status = AttendanceStatus.PRESENT) })
    }

    companion object {
        private const val PREFS_NAME = "starosta_class_prefs"
        private const val KEY_STUDENTS = "students_json"
    }
}
