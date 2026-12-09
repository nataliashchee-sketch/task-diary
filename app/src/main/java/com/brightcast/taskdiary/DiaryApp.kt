package com.brightcast.taskdiary

import android.app.Application
import com.brightcast.taskdiary.data.Repository

class DiaryApp : Application() {
    lateinit var repository: Repository
        private set

    override fun onCreate() {
        super.onCreate()
        repository = Repository(this)
        Analytics.init(this)
    }
}
