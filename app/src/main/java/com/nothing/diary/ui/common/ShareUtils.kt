package com.nothing.diary.ui.common

import android.content.Context
import android.content.Intent
import com.nothing.diary.data.local.AttendanceStatus
import com.nothing.diary.data.local.HomeworkEntity
import com.nothing.diary.data.local.LessonEntity
import com.nothing.diary.data.local.StarostaStudent
import java.time.DayOfWeek
import java.time.LocalDate
import java.time.format.DateTimeFormatter

fun sharePlainText(context: Context, title: String, text: String) {
    val intent = Intent(Intent.ACTION_SEND).apply {
        type = "text/plain"
        putExtra(Intent.EXTRA_SUBJECT, title)
        putExtra(Intent.EXTRA_TEXT, text)
    }
    val chooser = Intent.createChooser(intent, title).apply {
        addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
    }
    runCatching { context.startActivity(chooser) }
}

private fun shortDayOfWeekRu(day: DayOfWeek): String = when (day) {
    DayOfWeek.MONDAY -> "ПН"
    DayOfWeek.TUESDAY -> "ВТ"
    DayOfWeek.WEDNESDAY -> "СР"
    DayOfWeek.THURSDAY -> "ЧТ"
    DayOfWeek.FRIDAY -> "ПТ"
    DayOfWeek.SATURDAY -> "СБ"
    DayOfWeek.SUNDAY -> "ВС"
}

private fun formatShortDateRu(date: LocalDate): String {
    val ddmm = date.format(DateTimeFormatter.ofPattern("dd.MM"))
    return "$ddmm (${shortDayOfWeekRu(date.dayOfWeek)})"
}

fun buildHomeworkShareText(
    date: LocalDate,
    showAllWeek: Boolean,
    items: List<HomeworkEntity>
): String {
    val header = if (showAllWeek) {
        val mon = date.with(java.time.temporal.TemporalAdjusters.previousOrSame(DayOfWeek.MONDAY))
        val sun = mon.plusDays(6)
        "📚 ДЗ на неделю ${mon.format(DateTimeFormatter.ofPattern("dd.MM"))}–${sun.format(DateTimeFormatter.ofPattern("dd.MM"))}:"
    } else {
        "📚 ДЗ на ${formatShortDateRu(date)}:"
    }

    if (items.isEmpty()) {
        return "$header\n\nЗаданий нет."
    }

    val lines = items.map { hw ->
        val doneTag = if (hw.isDone) " [✓]" else ""
        val datePrefix = if (showAllWeek && hw.dueDate.isNotBlank()) "[${hw.dueDate}] " else ""
        "• $datePrefix${hw.subject}: ${hw.task}$doneTag"
    }
    return buildString {
        appendLine(header)
        appendLine()
        lines.forEach { appendLine(it) }
    }.trim()
}

fun buildLessonsShareText(
    date: LocalDate,
    lessons: List<LessonEntity>
): String {
    val header = "📅 Расписание на ${formatShortDateRu(date)}:"
    if (lessons.isEmpty()) {
        return "$header\n\nУроков нет."
    }

    val lines = lessons.sortedBy { it.orderIndex }.map { l ->
        val cancelled = l.teacher.startsWith("ОТМЕНЁН")
        val room = l.room.takeIf { it.isNotBlank() && it != "—" }?.let { " (каб. $it)" }.orEmpty()
        val time = if (l.startTime.isNotBlank() && l.endTime.isNotBlank()) "${l.startTime}–${l.endTime} · " else ""
        val statusSuffix = if (cancelled) " [ОТМЕНЁН]" else ""
        "${l.orderIndex}. $time${l.subject}$room$statusSuffix"
    }
    return buildString {
        appendLine(header)
        appendLine()
        lines.forEach { appendLine(it) }
    }.trim()
}

fun buildAttendanceShareText(
    date: LocalDate,
    students: List<StarostaStudent>
): String {
    val present = students.count { it.status == AttendanceStatus.PRESENT }
    val late = students.filter { it.status == AttendanceStatus.LATE }
    val absent = students.filter { it.status == AttendanceStatus.ABSENT }
    val sick = students.filter { it.status == AttendanceStatus.SICK }

    return buildString {
        appendLine("📋 Посещаемость · ${formatShortDateRu(date)}")
        appendLine("Всего: ${students.size} · Были: $present · Опоздали: ${late.size} · Нет: ${absent.size} · Болеют: ${sick.size}")

        if (late.isNotEmpty()) {
            appendLine()
            appendLine("Опоздали:")
            late.forEach { appendLine("• ${it.name}") }
        }
        if (absent.isNotEmpty() || sick.isNotEmpty()) {
            appendLine()
            appendLine("Отсутствуют:")
            absent.forEach { appendLine("• ${it.name}") }
            sick.forEach { appendLine("• ${it.name} (болеет)") }
        }
        if (late.isEmpty() && absent.isEmpty() && sick.isEmpty() && students.isNotEmpty()) {
            appendLine()
            appendLine("Все на месте ✓")
        }
    }.trim()
}
