package com.volio.vn.boom_project.engine.services

import android.content.Intent
import android.content.pm.ServiceInfo
import android.os.Build
import android.util.Log
import android.util.SparseIntArray
import android.view.Surface
import androidx.core.app.ServiceCompat
import androidx.lifecycle.LifecycleService
import com.volio.vn.boom_project.engine.notifications.NotificationController
import com.volio.vn.boom_project.engine.record.RecordController
import com.volio.vn.boom_project.engine.record.StateRecord
import com.volio.vn.boom_project.extension.plusAction
import com.volio.vn.boom_project.ui.MainActivity
import com.volio.vn.boom_project.utils.Constants
import dagger.hilt.android.AndroidEntryPoint
import javax.inject.Inject

@AndroidEntryPoint
class RecordService : LifecycleService(){

    @Inject
    lateinit var recordController: RecordController

    @Inject
    lateinit var notificationController: NotificationController

    override fun onCreate() {
        super.onCreate()
        isRunning = true
        updateForeground(recordController.stateRecord())
    }

    override fun onStartCommand(intent: Intent?, flags: Int, startId: Int): Int {
        handleStartCommand(intent)
        recordController.onPreparing()
        return START_STICKY
    }

    private fun handleStartCommand(intent: Intent?) {
        intent?.let {
            when(it.action){
                this.packageName.plusAction(Constants.ACTION_START_FOREGROUND) -> {
                    updateForeground(recordController.stateRecord())
                }
            }
        }
    }

    private fun updateForeground(stateRecord: StateRecord) {
        ServiceCompat.startForeground(
            this,
            ID,
            notificationController.createNotification(
                MainActivity::class.java,
                this::class.java,
                stateRecord
            ),
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) ServiceInfo.FOREGROUND_SERVICE_TYPE_MEDIA_PROJECTION else 0
        )
    }

    override fun onDestroy() {
        super.onDestroy()
        isRunning = false
    }

    companion object{
        var isRunning = false

        private val ORIENTATIONS = SparseIntArray()

        init {
            ORIENTATIONS.append(Surface.ROTATION_0, 90)
            ORIENTATIONS.append(Surface.ROTATION_90, 0)
            ORIENTATIONS.append(Surface.ROTATION_180, 270)
            ORIENTATIONS.append(Surface.ROTATION_270, 180)
        }

        const val ID = 52
    }

}