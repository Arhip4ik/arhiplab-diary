package com.nothing.diary

import android.app.Application
import com.nothing.diary.data.local.DiaryDatabase
import com.nothing.diary.data.local.SessionManager
import com.nothing.diary.data.local.StarostaStorage
import com.nothing.diary.data.remote.NetworkModule
import com.nothing.diary.data.repository.DiaryRepository
import com.nothing.diary.widget.NothingDiaryWidgetProvider
import com.nothing.diary.worker.DiarySyncWorker

class AppContainer(application: Application) {
    val sessionManager: SessionManager by lazy {
        SessionManager(application)
    }

    val starostaStorage: StarostaStorage by lazy {
        StarostaStorage(application)
    }

    private val database: DiaryDatabase by lazy {
        DiaryDatabase.getInstance(application)
    }

    val repository: DiaryRepository by lazy {
        DiaryRepository(
            dao = database.diaryDao(),
            apiProvider = { NetworkModule.createDiaryApi(sessionManager) },
            sessionManager = sessionManager,
            onCacheUpdated = { NothingDiaryWidgetProvider.refreshAll(application) }
        )
    }
}

class NothingDiaryApp : Application() {
    lateinit var container: AppContainer
        private set

    override fun onCreate() {
        super.onCreate()
        container = AppContainer(this)
        DiarySyncWorker.schedule(this)
    }
}
