package com.volio.vn.boom_project.engine.services

import android.app.Application
import android.content.Intent
import android.os.Build
import com.volio.vn.boom_project.extension.plusAction
import com.volio.vn.boom_project.utils.Constants
import javax.inject.Inject

class ServiceManager @Inject constructor(
    private val application: Application
): RecordServiceController {

    override fun startService() {
        // Start service without notification
        if (!RecordService.isRunning){
            application.startService(Intent(application, RecordService::class.java))
        }
    }

    override fun startForegroundService() {
        // Start foreground service with type media projection
        runCatching {
            application.startService(Intent(application, RecordService::class.java).apply {
                action = application.packageName.plusAction(Constants.ACTION_START_FOREGROUND)
            })
        }
    }

    override fun startRecording(isReal: Boolean) {
        // Start recording service
        // If isReal is true, start a real recording service
        // If isReal is false, start a mock recording service to check projection
        application.startService(Intent(application, RecordService::class.java).apply {
            action = application.packageName.plusAction(Constants.ACTION_START_RECORDING)
        })
    }

    override fun startScreenShot() {
        application.startService(Intent(application, RecordService::class.java).apply {
            action = application.packageName.plusAction(Constants.ACTION_TAKE_SCREENSHOT)
        })
    }

    override fun startEnableFab(isVisible: Boolean) {
        application.startService(Intent(application, RecordService::class.java).apply {
            action = application.packageName.plusAction(Constants.ACTION_UPDATE_STATE_FAB)
        })
    }

    override fun stopRecording(stopService: Boolean) {
        // Stop recording service
        // If stopService is true, stop the service immediately
        // If stopService is false, just stop recording
        if (stopService){
            application.stopService(Intent(application, RecordService::class.java))
        } else {
            application.startService(Intent(application, RecordService::class.java).apply {
                action = application.packageName.plusAction(Constants.ACTION_STOP_RECORDING)
            })
        }
    }

}