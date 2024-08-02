package com.volio.vn.boom_project.engine.notifications

import android.app.Notification
import com.volio.vn.boom_project.engine.record.StateRecord

interface NotificationController {

    fun createChannel()

    fun createNotification(
        mainActivity: Class<*>,
        backgroundService: Class<*>,
        stateRecord: StateRecord?
    ): Notification

}