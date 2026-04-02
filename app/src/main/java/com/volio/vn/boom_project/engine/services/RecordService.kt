package com.volio.vn.boom_project.engine.services

import android.app.AlarmManager
import android.app.PendingIntent
import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.content.IntentFilter
import android.content.pm.ServiceInfo
import android.graphics.Bitmap
import android.media.MediaScannerConnection
import android.os.Build
import android.os.Bundle
import android.os.Handler
import android.os.Looper
import android.os.SystemClock
import android.provider.Settings
import android.util.Log
import android.util.SparseIntArray
import android.view.Surface
import androidx.core.app.ServiceCompat
import androidx.lifecycle.LifecycleService
import com.volio.vn.boom_project.R
import com.volio.vn.boom_project.data.model.Orientation
import com.volio.vn.boom_project.data.receiver.ScreenStateReceiver
import com.volio.vn.boom_project.engine.activities.CapturedScreenActivity
import com.volio.vn.boom_project.engine.activities.PermissionActivity
import com.volio.vn.boom_project.engine.notifications.NotificationController
import com.volio.vn.boom_project.engine.overlay.OverlayController
import com.volio.vn.boom_project.engine.overlay.OverlayManager
import com.volio.vn.boom_project.engine.record.RecordController
import com.volio.vn.boom_project.engine.record.RecordManager
import com.volio.vn.boom_project.engine.record.StateAction
import com.volio.vn.boom_project.engine.record.StateRecord
import com.volio.vn.boom_project.extension.hasNotificationPermission
import com.volio.vn.boom_project.extension.hasRecordPermission
import com.volio.vn.boom_project.extension.hasStoragePermission
import com.volio.vn.boom_project.extension.isUpsideDownCake
import com.volio.vn.boom_project.extension.notificationManager
import com.volio.vn.boom_project.extension.plusAction
import com.volio.vn.boom_project.extension.startActivity
import com.volio.vn.boom_project.extension.toast
import com.volio.vn.boom_project.ui.MainActivity
import com.volio.vn.boom_project.utils.Constants
import com.volio.vn.boom_project.utils.mmkv.MMKVUtils
import dagger.hilt.android.AndroidEntryPoint
import java.io.File
import java.lang.Thread.State
import javax.inject.Inject

@AndroidEntryPoint
class RecordService : LifecycleService() {

    @Inject
    lateinit var recordController: RecordController

    @Inject
    lateinit var notificationController: NotificationController

    @Inject
    lateinit var overlayManager: OverlayController

    private var elapsedTimeSecond = -1

    private var screenStateReceiver: ScreenStateReceiver? = null

    private val configurationReceiver = object : BroadcastReceiver() {
        override fun onReceive(context: Context, intent: Intent) {
            if (intent.action == Intent.ACTION_CONFIGURATION_CHANGED) {
                val newWidth = resources.displayMetrics.widthPixels
                val newHeight = resources.displayMetrics.heightPixels
                overlayManager.updatePosFab(newWidth, newHeight)
            }
        }
    }

    override fun onCreate() {
        super.onCreate()
        isRunning = true
        if (!isUpsideDownCake()) {
            updateForeground(recordController.stateRecord().value!!)
        } else {
            pushControllerNotification(recordController.stateRecord().value!!)
        }
        overlayManager.onCreate()
        updateStatusFab()
        initEventOverlay()
        (recordController as RecordManager).onDurationChanged = {
            val timeCounting = it.toInt() * 1000
            if (elapsedTimeSecond != timeCounting) {
                elapsedTimeSecond = timeCounting
//                overlayManager.updateCountingTime(StateRecord.RECORDING, elapsedTimeSecond.toLong())
            }
        }
        // Receiver state screen
        registerStateScreen()
        registerConfigurationChangeListener()
    }

    private fun registerConfigurationChangeListener() {
        val filter = IntentFilter(Intent.ACTION_CONFIGURATION_CHANGED)
        registerReceiver(configurationReceiver, filter)
    }

    private fun registerStateScreen() {
        screenStateReceiver = ScreenStateReceiver()
        val filter = IntentFilter(Intent.ACTION_SCREEN_ON)
        filter.addAction(Intent.ACTION_SCREEN_OFF)
        if (isUpsideDownCake()) {
            registerReceiver(screenStateReceiver, filter, Context.RECEIVER_EXPORTED)
        } else {
            registerReceiver(screenStateReceiver, filter)
        }
    }


    override fun onStartCommand(intent: Intent?, flags: Int, startId: Int): Int {
        super.onStartCommand(intent, flags, startId)
        handleStartCommand(intent)
        return START_STICKY
    }

    private fun initEventOverlay() {
        (overlayManager as OverlayManager).onEventOverlayListener =
            object : OverlayManager.IOnEventOverlayListener {
                override fun onResume() {
                    resumeRecording()
                }

                override fun onPause() {
                    pauseRecording()
                }

                override fun onCaptureScreenShot() {
                    startTakeScreenshot()
                }

                override fun onStopRecording() {
                    stopRecording()
                }

                override fun onStartRecording() {
                    startRecording()
                }

                override fun onMoveToSettings() {
                    moveToSettings()
                }

                override fun onMoveToHome() {
                    moveToHome()
                }

                override fun onStartImmediately() {
                    startImmediately()
                }
            }
    }

    private fun handleStartCommand(intent: Intent?) {
        intent?.let {
            when (it.action) {
                this.packageName.plusAction(Constants.ACTION_START_FOREGROUND) -> {
                    updateStatusFab()
                    updateForeground(recordController.stateRecord().value!!)
                }

                this.packageName.plusAction(Constants.ACTION_UPDATE_STATE_FAB) -> {
                    updateStatusFab()
                }

                this.packageName.plusAction(Constants.ACTION_START_RECORDING) -> {
                    startRecording()
                }

                this.packageName.plusAction(Constants.ACTION_TAKE_SCREENSHOT) -> {
                    startTakeScreenshot()
                }

                this.packageName.plusAction(Constants.ACTION_STOP_RECORDING) -> {
                    stopRecording()
                }

                this.packageName.plusAction(Constants.ACTION_EXIT_RECORDING) -> {
                    exitRecording()
                }

                this.packageName.plusAction(Constants.ACTION_PAUSE) -> {
                    pauseRecording()
                }

                this.packageName.plusAction(Constants.ACTION_RESUME) -> {
                    resumeRecording()
                }

                this.packageName.plusAction(Constants.ACTION_TO_HOME) -> {
                    moveToHome()
                }

                this.packageName.plusAction(Constants.ACTION_TO_SETTING) -> {
                    moveToSettings()
                }
            }
        }
    }

    private fun moveToSettings() {
        if (!MainActivity.wasStopMain) {
            sendBroadcast(Intent(packageName.plusAction(Constants.ACTION_CHANGE_SCREEN_BROADCAST)).apply {
                putExtra(Constants.EXTRA_ACTION_TO_CHANGE_SCREEN, Constants.ACTION_TO_SETTING)
            })
        } else {
            startActivity<MainActivity>(
                flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK,
                extras = Bundle().apply {
                    putString(Constants.EXTRA_ACTION_TO_CHANGE_SCREEN, Constants.ACTION_TO_SETTING)
                }
            )
        }
    }

    private fun moveToHome() {
        if (!MainActivity.wasStopMain) {
            sendBroadcast(Intent(packageName.plusAction(Constants.ACTION_CHANGE_SCREEN_BROADCAST)).apply {
                putExtra(Constants.EXTRA_ACTION_TO_CHANGE_SCREEN, Constants.ACTION_TO_HOME)
            })
        } else {
            startActivity<MainActivity>(
                flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK,
                extras = Bundle().apply {
                    putString(Constants.EXTRA_ACTION_TO_CHANGE_SCREEN, Constants.ACTION_TO_HOME)
                }
            )
        }
    }

    private fun updateStatusFab() {
        if (Settings.canDrawOverlays(this)) {
            overlayManager.statusFab(MMKVUtils.enableFab)
        } else {
            overlayManager.statusFab(false)
        }
    }

    private fun startTakeScreenshot() {
        if (!application.hasStoragePermission()) {
            startRequestPermission(Constants.REGISTER_STORAGE, Constants.TYPE_TAKE_SCREENSHOT)
            return
        }
        if (!application.hasNotificationPermission()) {
            startRequestPermission(Constants.REGISTER_NOTIFICATION, Constants.TYPE_TAKE_SCREENSHOT)
            return
        }
        if (recordController.stateRecord().value == StateRecord.STOPPED) {
            if (recordController.isReadyToTakeScreenshot()) {
                overlayManager.statusFab(false)
                Handler(Looper.getMainLooper()).postDelayed({
                    recordController.takeScreenShot(
                        onSuccess = {
                            if (MMKVUtils.enablePopupAfterCaptured) {
                                moveToCapturedScreen(it)
                            } else {
                                toast("${resources.getString(com.example.common.R.string.string_file_saved)} ${File(it).absolutePath}")
                            }
                            overlayManager.statusFab(true)
                        },
                        onFailure = {
                            if (it == Constants.TYPE_ERROR_SECURITY) {
                                overlayManager.statusFab(true)
                            }
                            overlayManager.setStatusRecord(StateRecord.STOPPED)
                        },
                        onReCapture = {
                        }
                    )
                }, 300)
            }
        } else {
            recordController.takeScreenshotWhenRecording(
                onSuccess = {

                },
                onFailure = {

                }
            )
        }
    }


    private fun pauseRecording() {
        recordController.onPause()
        overlayManager.setStatusRecord(recordController.stateRecord().value!!)
        updateForeground(recordController.stateRecord().value!!)
    }

    private fun resumeRecording() {
        recordController.onResume()
        overlayManager.setStatusRecord(recordController.stateRecord().value!!)
        updateForeground(recordController.stateRecord().value!!)
    }

    private fun startRecording() {
        if (recordController.stateRecord().value != StateRecord.STOPPED) {
            return
        }
        if (!hasStoragePermission()) {
            startRequestPermission(Constants.REGISTER_STORAGE)
            return
        }
        if (!hasNotificationPermission()) {
            startRequestPermission(Constants.REGISTER_NOTIFICATION)
            return
        }
//        if (!hasRecordPermission()){
//            startRequestPermission(Constants.REGISTER_RECORD_AUDIO)
//            return
//        }

        if (!Settings.canDrawOverlays(this)) {
            startRequestPermission(Constants.REGISTER_OVERLAY)
            return
        }
        if (recordController.onStart(this, StateAction.RECORD) == true) {
            overlayManager.countDown {
                startImmediately()
            }
        }
    }

    private fun startImmediately() {
        runCatching {
            recordController.startWithCountdown {
                overlayManager.setStatusRecord(StateRecord.STOPPED)
            }
            updateForeground(StateRecord.RECORDING)
        }.onFailure {
            it.printStackTrace()
            MMKVUtils.enableMicSound = false
            recordController.getPath()?.let { it1 -> File(it1).delete() }
            toast(com.example.common.R.string.audio_is_not_supported)
            overlayManager.setStatusRecord(StateRecord.STOPPED)
        }
    }

    private fun stopRecording() {
        overlayManager.setStatusRecord(StateRecord.STOPPED)
        updateForeground(StateRecord.STOPPED)
        recordController.onStop {
            recordController.getPath()?.let {
                MediaScannerConnection.scanFile(application, arrayOf(it), null) { path, uri ->
                    if (MMKVUtils.orientation == Orientation.LANDSCAPE.ordinal) {
                        runCatching {
                            MMKVUtils.addLandscape(uri.toString().split("/").lastOrNull())
                        }
                    }
                }
                if (File(it).exists()) {
                    if (File(it).length() == 0L) {
                        File(it).delete()
                        toast(resources.getString(com.example.common.R.string.file_has_no_data))
                    } else {
                        if (MMKVUtils.enablePopupAfterCaptured) {
                            moveToCapturedScreen(it)
                        } else {
                            toast("${resources.getString(com.example.common.R.string.string_file_saved)} ${File(it).absolutePath}")
                        }

                    }
                } else {
                    toast(resources.getString(com.example.common.R.string.file_not_found))
                }
            }
        }
//        overlayManager.updateCountingTime(recordController.stateRecord().value!!, 0)
    }

    private fun moveToCapturedScreen(path: String) {
        application.startActivity<CapturedScreenActivity>(
            flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK or Intent.FLAG_ACTIVITY_MULTIPLE_TASK,
            extras = Bundle().apply {
                putString(Constants.EXTRA_PATH_TO_RESULT, path)
            }
        )
    }

    private fun pushControllerNotification(stateRecord: StateRecord) {
        notificationManager.notify(
            ID, notificationController.createNotification(
                MainActivity::class.java,
                this::class.java,
                stateRecord
            )
        )
    }

    private fun startRequestPermission(
        permissionToRegister: String,
        actionType: Int = Constants.TYPE_RECORDING
    ) {
        this.startActivity<PermissionActivity>(
            flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_MULTIPLE_TASK,
            extras = Bundle().apply {
                putString(Constants.EXTRA_TO_REGISTER_PERMISSION, permissionToRegister)
                putInt(Constants.EXTRA_TYPE_ACTION_TO_PERMISSION, actionType)
            }
        )
    }

    private fun updateForeground(stateRecord: StateRecord) {
        runCatching {
            ServiceCompat.startForeground(
                this,
                ID,
                notificationController.createNotification(
                    MainActivity::class.java,
                    this::class.java,
                    stateRecord
                ),
                if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
                    if (hasRecordPermission())
                        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.R) {
                            ServiceInfo.FOREGROUND_SERVICE_TYPE_MEDIA_PROJECTION or ServiceInfo.FOREGROUND_SERVICE_TYPE_MICROPHONE
                        } else {
                            ServiceInfo.FOREGROUND_SERVICE_TYPE_MEDIA_PROJECTION
                        }
                    else
                        ServiceInfo.FOREGROUND_SERVICE_TYPE_MEDIA_PROJECTION
                } else {
                    0
                }
            )
        }.onFailure {
            it.printStackTrace()
        }
    }

    private fun exitRecording() {
        stopRecording()
        if (isUpsideDownCake()) {
            notificationManager.cancel(ID)
        }
        stopSelf()
    }

    override fun onDestroy() {
        super.onDestroy()
        recordController.onExit()
        overlayManager.onStop()
        isRunning = false
        runCatching {
            unregisterReceiver(screenStateReceiver)
            unregisterReceiver(configurationReceiver)
        }
    }

    companion object {
        var isRunning = false

        private val ORIENTATIONS = SparseIntArray()

        init {
            ORIENTATIONS.append(Surface.ROTATION_0, 90)
            ORIENTATIONS.append(Surface.ROTATION_90, 0)
            ORIENTATIONS.append(Surface.ROTATION_180, 270)
            ORIENTATIONS.append(Surface.ROTATION_270, 180)
        }

        const val ID = 52

        fun startForeground(context: Context) {
            val intent = Intent(context, RecordService::class.java)
            context.startForegroundService(intent)
        }

    }

}