package com.expense.tracker

import android.app.Application
import com.expense.tracker.commons.AppUtils
import dagger.hilt.android.HiltAndroidApp

@HiltAndroidApp
class ExpenseTrackerApp: Application(){
    override fun onCreate() {
        super.onCreate()
        if (AppUtils.isDebug()) {
            timber.log.Timber.plant(timber.log.Timber.DebugTree())
        }
    }
}