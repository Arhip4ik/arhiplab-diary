package com.nothing.diary.data.local

import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import java.time.LocalTime
import java.time.format.DateTimeFormatter

data class LogEntry(
    val time: String,
    val tag: String,
    val message: String,
    val isError: Boolean = false
)

/**
 * In-memory ring buffer logger for the hidden 5-tap developer console on DotMatrixClock.
 */
object AppLogger {
    private const val MAX_ENTRIES = 300
    private val timeFmt = DateTimeFormatter.ofPattern("HH:mm:ss.SSS")
    private val lock = Any()
    private val buffer = ArrayDeque<LogEntry>(MAX_ENTRIES)

    private val _logs = MutableStateFlow<List<LogEntry>>(emptyList())
    val logs: StateFlow<List<LogEntry>> = _logs.asStateFlow()

    fun log(tag: String, message: String, isError: Boolean = false) {
        val entry = LogEntry(
            time = LocalTime.now().format(timeFmt),
            tag = tag,
            message = message,
            isError = isError
        )
        synchronized(lock) {
            if (buffer.size >= MAX_ENTRIES) {
                buffer.removeFirst()
            }
            buffer.addLast(entry)
            _logs.value = buffer.toList().asReversed()
        }
    }

    fun error(tag: String, message: String) = log(tag, message, isError = true)

    fun clear() {
        synchronized(lock) {
            buffer.clear()
            _logs.value = emptyList()
        }
    }

    fun exportText(): String {
        return synchronized(lock) {
            buffer.joinToString("\n") { "[${it.time}] [${it.tag}] ${it.message}" }
        }
    }
}
