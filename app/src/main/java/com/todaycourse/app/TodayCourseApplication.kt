package com.todaycourse.app

import android.app.Application
import com.todaycourse.app.data.AppController

class TodayCourseApplication : Application() {
    val controller: AppController by lazy { AppController(this) }
}