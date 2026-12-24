package com.mahmutalperenunal.adaptivehz

import android.app.Application
import com.mahmutalperenunal.adaptivehz.core.support.CrashLog
import com.mahmutalperenunal.adaptivehz.core.telemetry.UsageReporter

class AdaptiveHzApplication : Application() {

    override fun onCreate() {
        super.onCreate()
        CrashLog.install(this)
        UsageReporter.start(this)
    }
}
