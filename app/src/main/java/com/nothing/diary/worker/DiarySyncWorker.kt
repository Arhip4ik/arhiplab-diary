package com.nothing.diary.worker

import android.Manifest
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.os.Build
import androidx.core.app.NotificationCompat
import androidx.core.content.ContextCompat
import androidx.work.Constraints
import androidx.work.CoroutineWorker
import androidx.work.ExistingPeriodicWorkPolicy
import androidx.work.NetworkType
import androidx.work.PeriodicWorkRequestBuilder
import androidx.work.WorkManager
import androidx.work.WorkerParameters
import com.nothing.diary.MainActivity
import com.nothing.diary.NothingDiaryApp
import com.nothing.diary.R
import com.nothing.diary.data.local.AppLogger
import com.nothing.diary.data.local.DiaryDatabase
import com.nothing.diary.widget.NothingDiaryWidgetProvider
import java.util.concurrent.TimeUnit

class DiarySyncWorker(
    appContext: Context,
    params: WorkerParameters
) : CoroutineWorker(appContext, params) {

    override suspend fun doWork(): Result {
        val app = applicationContext as? NothingDiaryApp ?: return Result.success()
        val sessionManager = app.container.sessionManager
        if (!sessionManager.isAuthenticated() || sessionManager.isDemoMode()) {
            NothingDiaryWidgetProvider.refreshAllNow(applicationContext)
            return Result.success()
        }

        val dao = DiaryDatabase.getInstance(applicationContext).diaryDao()
        val prevGradeIds = sessionManager.getKnownGradeIds()
        val prevHomeworkIds = sessionManager.getKnownHomeworkIds()

        AppLogger.log("WORKER", "Background periodic sync started")
        app.container.repository.syncFromRemote()

        val currentGrades = dao.getGradesSnapshot()
        val currentHomework = dao.getHomeworkSnapshot()

        if (prevGradeIds != null && prevHomeworkIds != null) {
            val newGrades = currentGrades.filter { it.id !in prevGradeIds && it.id > 0L }
            val newHomework = currentHomework.filter { it.id !in prevHomeworkIds && it.id > 0L }

            if (newGrades.isNotEmpty()) {
                val title = if (newGrades.size == 1) {
                    val g = newGrades.first()
                    "Новая оценка: ${g.score} по ${g.subject}"
                } else {
                    "Новые оценки (${newGrades.size})"
                }
                val body = newGrades.take(3).joinToString(" · ") { "${it.score} (${it.subject})" }
                sendNotification(
                    context = applicationContext,
                    notificationId = 1001,
                    title = title,
                    body = body
                )
            }

            if (newHomework.isNotEmpty()) {
                val title = if (newHomework.size == 1) {
                    "Новое ДЗ: ${newHomework.first().subject}"
                } else {
                    "Новые задания (${newHomework.size})"
                }
                val body = newHomework.first().task.take(120)
                sendNotification(
                    context = applicationContext,
                    notificationId = 1002,
                    title = title,
                    body = body
                )
            }
        }

        sessionManager.saveKnownEntityIds(
            gradeIds = currentGrades.map { it.id },
            homeworkIds = currentHomework.map { it.id }
        )
        NothingDiaryWidgetProvider.refreshAllNow(applicationContext)
        return Result.success()
    }

    private fun sendNotification(
        context: Context,
        notificationId: Int,
        title: String,
        body: String
    ) {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            val granted = ContextCompat.checkSelfPermission(
                context,
                Manifest.permission.POST_NOTIFICATIONS
            ) == PackageManager.PERMISSION_GRANTED
            if (!granted) return
        }

        val manager = context.getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager
        val channel = NotificationChannel(
            CHANNEL_ID,
            "Оценки и ДЗ (ArhipLab)",
            NotificationManager.IMPORTANCE_DEFAULT
        ).apply {
            description = "Уведомления о новых оценках и домашних заданиях из Мосрега"
        }
        manager.createNotificationChannel(channel)

        val intent = Intent(context, MainActivity::class.java).apply {
            flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TOP
        }
        val pendingIntent = PendingIntent.getActivity(
            context,
            notificationId,
            intent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )

        val notification = NotificationCompat.Builder(context, CHANNEL_ID)
            .setSmallIcon(R.drawable.ic_launcher_monochrome)
            .setContentTitle(title)
            .setContentText(body)
            .setStyle(NotificationCompat.BigTextStyle().bigText(body))
            .setVisibility(NotificationCompat.VISIBILITY_PRIVATE)
            .setAutoCancel(true)
            .setContentIntent(pendingIntent)
            .build()

        manager.notify(notificationId, notification)
    }

    companion object {
        private const val WORK_NAME = "arhiplab_periodic_mosreg_sync"
        private const val CHANNEL_ID = "arhiplab_updates"

        fun schedule(context: Context) {
            val constraints = Constraints.Builder()
                .setRequiredNetworkType(NetworkType.CONNECTED)
                .build()

            val request = PeriodicWorkRequestBuilder<DiarySyncWorker>(30, TimeUnit.MINUTES)
                .setConstraints(constraints)
                .build()

            WorkManager.getInstance(context.applicationContext).enqueueUniquePeriodicWork(
                WORK_NAME,
                ExistingPeriodicWorkPolicy.KEEP,
                request
            )
        }
    }
}
