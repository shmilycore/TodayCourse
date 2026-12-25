package com.todaycourse.app

import android.app.Application
import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.content.IntentFilter
import android.util.Log
import androidx.core.content.ContextCompat
import com.todaycourse.app.data.AppController

class TodayCourseApplication : Application() {
    val controller: AppController by lazy { AppController(this) }

    override fun onCreate() {
        super.onCreate()
        // 调试包专用的自检入口，正式包里不会注册。
        if (!BuildConfig.DEBUG) return
        val receiver = object : BroadcastReceiver() {
            override fun onReceive(context: Context?, intent: Intent?) {
                val result = when (intent?.action) {
                    ACTION_DEBUG_EXPIRE -> controller.debugExpireJwcSession()
                    ACTION_DEBUG_COOKIES -> controller.debugCookieNames()
                    else -> return
                }
                Log.i(DEBUG_TAG, result)
            }
        }
        val filter = IntentFilter().apply {
            addAction(ACTION_DEBUG_EXPIRE)
            addAction(ACTION_DEBUG_COOKIES)
        }
        ContextCompat.registerReceiver(this, receiver, filter, ContextCompat.RECEIVER_EXPORTED)
    }

    companion object {
        const val ACTION_DEBUG_EXPIRE = "com.todaycourse.app.DEBUG_EXPIRE"
        const val ACTION_DEBUG_COOKIES = "com.todaycourse.app.DEBUG_COOKIES"
        const val DEBUG_TAG = "TodayCourseDebug"
    }
}