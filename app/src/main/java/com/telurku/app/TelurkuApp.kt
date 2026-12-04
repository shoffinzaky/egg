package com.telurku.app

import android.app.Application
import com.telurku.app.notify.CareWorker

class TelurkuApp : Application() {
    override fun onCreate() {
        super.onCreate()
        CareWorker.setup(this)
    }
}
