package com.nothing.diary.widget

import android.app.PendingIntent
import android.appwidget.AppWidgetManager
import android.appwidget.AppWidgetProvider
import android.content.ComponentName
import android.content.Context
import android.content.Intent
import android.view.View
import android.widget.RemoteViews
import com.nothing.diary.MainActivity
import com.nothing.diary.R
import com.nothing.diary.data.local.DiaryDatabase
import com.nothing.diary.data.local.LessonEntity
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import java.time.LocalDate
import java.time.LocalTime
import java.time.format.DateTimeFormatter
import java.time.temporal.ChronoUnit
import java.util.Locale

class NothingDiaryWidgetProvider : AppWidgetProvider() {

    override fun onUpdate(
        context: Context,
        appWidgetManager: AppWidgetManager,
        appWidgetIds: IntArray
    ) {
        val pendingResult = goAsync()
        CoroutineScope(Dispatchers.IO).launch {
            try {
                val views = buildRemoteViews(context)
                appWidgetIds.forEach { id ->
                    appWidgetManager.updateAppWidget(id, views)
                }
            } finally {
                pendingResult.finish()
            }
        }
    }

    companion object {
        fun refreshAll(context: Context) {
            val appCtx = context.applicationContext
            val manager = AppWidgetManager.getInstance(appCtx)
            val ids = manager.getAppWidgetIds(
                ComponentName(appCtx, NothingDiaryWidgetProvider::class.java)
            )
            if (ids.isEmpty()) return

            CoroutineScope(Dispatchers.IO).launch {
                val views = buildRemoteViews(appCtx)
                ids.forEach { id ->
                    manager.updateAppWidget(id, views)
                }
            }
        }

        private suspend fun buildRemoteViews(context: Context): RemoteViews {
            val views = RemoteViews(context.packageName, R.layout.widget_diary)
            val dao = DiaryDatabase.getInstance(context).diaryDao()
            val lessons = dao.getAllLessonsSnapshot()
            val homework = dao.getHomeworkSnapshot()

            val today = LocalDate.now()
            val todayIso = today.toString()
            val now = LocalTime.now()
            val dateBadge = today.format(DateTimeFormatter.ofPattern("d MMM", Locale("ru")))
                .uppercase()
                .replace(".", "")

            val pendingHw = homework.count { !it.isDone }
            views.setTextViewText(R.id.widget_brand, "ARHIPLAB // $dateBadge")
            views.setTextViewText(R.id.widget_hw_badge, "ДЗ: $pendingHw")

            val todayLessons = lessons
                .filter { it.dateIso == todayIso && !it.teacher.startsWith("ОТМЕНЁН") }
                .sortedBy { it.orderIndex }

            val activeTuple = todayLessons.mapNotNull { l ->
                val s = runCatching { LocalTime.parse(l.startTime) }.getOrNull() ?: return@mapNotNull null
                val e = runCatching { LocalTime.parse(l.endTime) }.getOrNull() ?: return@mapNotNull null
                Triple(l, s, e)
            }

            val current = activeTuple.firstOrNull { (_, s, e) -> !now.isBefore(s) && now.isBefore(e) }
            val upcomingToday = activeTuple.filter { (_, s, _) -> now.isBefore(s) }

            when {
                current != null -> {
                    val (l, _, e) = current
                    val mins = ChronoUnit.MINUTES.between(now, e) + 1
                    views.setTextViewText(R.id.widget_primary_status, "СЕЙЧАС · ЧЕРЕЗ $mins МИН")
                    views.setTextViewText(R.id.widget_primary_time, "${l.startTime}–${l.endTime}")
                    views.setTextViewText(R.id.widget_primary_subject, l.subject)
                    views.setTextViewText(R.id.widget_primary_meta, "Каб. ${l.room} · ${l.teacher}")

                    bindNextRows(views, upcomingToday.map { it.first })
                }

                upcomingToday.isNotEmpty() -> {
                    val (first, s, _) = upcomingToday.first()
                    val mins = ChronoUnit.MINUTES.between(now, s).coerceAtLeast(1)
                    val isBreak = activeTuple.any { (_, _, e) -> !now.isBefore(e) }
                    val status = if (isBreak) "ПЕРЕМЕНА · ЧЕРЕЗ $mins МИН" else "СКОРО · ЧЕРЕЗ $mins МИН"
                    views.setTextViewText(R.id.widget_primary_status, status)
                    views.setTextViewText(R.id.widget_primary_time, "${first.startTime}–${first.endTime}")
                    views.setTextViewText(R.id.widget_primary_subject, first.subject)
                    views.setTextViewText(R.id.widget_primary_meta, "Каб. ${first.room} · ${first.teacher}")

                    bindNextRows(views, upcomingToday.drop(1).map { it.first })
                }

                else -> {
                    val futureDay = lessons
                        .filter { it.dateIso > todayIso && !it.teacher.startsWith("ОТМЕНЁН") }
                        .minByOrNull { it.dateIso }
                        ?.dateIso

                    if (futureDay != null) {
                        val futureList = lessons
                            .filter { it.dateIso == futureDay && !it.teacher.startsWith("ОТМЕНЁН") }
                            .sortedBy { it.orderIndex }
                        val first = futureList.first()
                        val dayLabel = runCatching { LocalDate.parse(futureDay) }.getOrNull()?.let { d ->
                            when (d.dayOfWeek.value) {
                                1 -> "ПН"
                                2 -> "ВТ"
                                3 -> "СР"
                                4 -> "ЧТ"
                                5 -> "ПТ"
                                6 -> "СБ"
                                else -> "ВС"
                            } + " ${d.dayOfMonth}"
                        } ?: futureDay

                        views.setTextViewText(R.id.widget_primary_status, "СЛЕД. ДЕНЬ // $dayLabel")
                        views.setTextViewText(R.id.widget_primary_time, "${first.startTime}–${first.endTime}")
                        views.setTextViewText(R.id.widget_primary_subject, first.subject)
                        views.setTextViewText(R.id.widget_primary_meta, "Каб. ${first.room} · ${first.teacher}")

                        bindNextRows(views, futureList.drop(1))
                    } else {
                        views.setTextViewText(
                            R.id.widget_primary_status,
                            if (todayLessons.isNotEmpty()) "ДЕНЬ ЗАКРЫТ" else "ВЫХОДНОЙ"
                        )
                        views.setTextViewText(R.id.widget_primary_time, dateBadge)
                        views.setTextViewText(
                            R.id.widget_primary_subject,
                            if (todayLessons.isNotEmpty()) "УРОКИ ОКОНЧЕНЫ" else "УРОКОВ НЕТ"
                        )
                        views.setTextViewText(R.id.widget_primary_meta, "Открой ArhipLab // Hub для синка")
                        bindNextRows(views, emptyList())
                    }
                }
            }

            val launchIntent = Intent(context, MainActivity::class.java).apply {
                flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TOP
            }
            val pendingIntent = PendingIntent.getActivity(
                context,
                0,
                launchIntent,
                PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
            )
            views.setOnClickPendingIntent(R.id.widget_root, pendingIntent)

            return views
        }

        private fun bindNextRows(views: RemoteViews, nextLessons: List<LessonEntity>) {
            val first = nextLessons.getOrNull(0)
            val second = nextLessons.getOrNull(1)

            if (first != null) {
                views.setViewVisibility(R.id.widget_next_1, View.VISIBLE)
                views.setTextViewText(
                    R.id.widget_next_1,
                    "%02d  %s · %s · %s".format(first.orderIndex, first.subject, first.startTime, first.room)
                )
            } else {
                views.setViewVisibility(R.id.widget_next_1, View.GONE)
            }

            if (second != null) {
                views.setViewVisibility(R.id.widget_next_2, View.VISIBLE)
                views.setTextViewText(
                    R.id.widget_next_2,
                    "%02d  %s · %s · %s".format(second.orderIndex, second.subject, second.startTime, second.room)
                )
            } else {
                views.setViewVisibility(R.id.widget_next_2, View.GONE)
            }
        }
    }
}
