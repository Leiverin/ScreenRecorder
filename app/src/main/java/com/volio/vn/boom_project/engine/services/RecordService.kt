package com.volio.vn.boom_project.engine.services

import android.content.Intent
import android.content.pm.ServiceInfo
import android.os.Build
import android.os.Bundle
import android.provider.Settings
import android.util.Log
import android.util.SparseIntArray
import android.view.Surface
import androidx.core.app.ServiceCompat
import androidx.lifecycle.LifecycleService
import com.volio.vn.boom_project.R
import com.volio.vn.boom_project.engine.activities.CapturedScreenActivity
import com.volio.vn.boom_project.engine.activities.PermissionActivity
import com.volio.vn.boom_project.engine.notifications.NotificationController
import com.volio.vn.boom_project.engine.overlay.OverlayManager
import com.volio.vn.boom_project.engine.record.RecordController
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
class RecordService : LifecycleService(){

    @Inject
    lateinit var recordController: RecordController

    @Inject
    lateinit var notificationController: NotificationController

    @Inject
    lateinit var overlayManager: OverlayManager


    override fun onCreate() {
        super.onCreate()
        isRunning = true
        if (!isUpsideDownCake()){
            updateForeground(recordController.stateRecord().value!!)
        }else{
            pushControllerNotification(recordController.stateRecord().value!!)
        }
        overlayManager.onCreate()
        updateStatusFab()
        initEventOverlay()
    }

    override fun onStartCommand(intent: Intent?, flags: Int, startId: Int): Int {
        super.onStartCommand(intent, flags, startId)
        handleStartCommand(intent)
        return START_STICKY
    }

    private fun initEventOverlay() {
        overlayManager.onEventOverlayListener = object: OverlayManager.IOnEventOverlayListener{
            override fun onResume() {
                resumeRecording()
            }

            override fun onPause() {
                pauseRecording()
            }

            override fun onCaptureScreenShot() {

            }

            override fun onStopRecording() {
                stopRecording()
            }

            override fun onStartRecording() {
                startRecording()
            }

            override fun onMoveToSettings() {

            }

            override fun onMoveToHome() {

            }

            override fun onStartImmediately() {
                startImmediately()
            }
        }
    }

    private fun handleStartCommand(intent: Intent?) {
        intent?.let {
            when(it.action){
                this.packageName.plusAction(Constants.ACTION_START_FOREGROUND) -> {
                    updateStatusFab()
                    updateForeground(recordController.stateRecord().value!!)
                }
                this.packageName.plusAction(Constants.ACTION_START_RECORDING) -> {
                    startRecording()
                }
                this.packageName.plusAction(Constants.ACTION_TAKE_SCREENSHOT) -> {
                    takeScreenshot()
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

    }

    private fun moveToHome() {

    }

    private fun updateStatusFab() {
        if (Settings.canDrawOverlays(this)){
            overlayManager.statusFab(MMKVUtils.enableFab)
        }else{
            overlayManager.statusFab(false)
        }
    }

    private fun takeScreenshot(){

    }

    private fun pauseRecording(){
        recordController.onPause()
        overlayManager.setStatusRecord(recordController.stateRecord().value!!)
        updateForeground(recordController.stateRecord().value!!)
    }

    private fun resumeRecording(){
        recordController.onResume()
        overlayManager.setStatusRecord(recordController.stateRecord().value!!)
        updateForeground(recordController.stateRecord().value!!)
    }

    private fun startRecording() {
        if (recordController.stateRecord().value != StateRecord.STOPPED){
            return
        }
        if (!hasStoragePermission()){
            startActivity(Intent(this, PermissionActivity::class.java).apply {
                flags = Intent.FLAG_ACTIVITY_NEW_TASK
                putExtra(Constants.EXTRA_TO_REGISTER_PERMISSION, Constants.REGISTER_STORAGE)
            })
            return
        }
        if (!hasNotificationPermission()){
            startActivity(Intent(this, PermissionActivity::class.java).apply {
                flags = Intent.FLAG_ACTIVITY_NEW_TASK
                putExtra(Constants.EXTRA_TO_REGISTER_PERMISSION, Constants.REGISTER_NOTIFICATION)
            })
            return
        }
        if (!Settings.canDrawOverlays(this)){
            startActivity(Intent(this, PermissionActivity::class.java).apply {
                flags = Intent.FLAG_ACTIVITY_NEW_TASK
                putExtra(Constants.EXTRA_TO_REGISTER_PERMISSION, Constants.REGISTER_OVERLAY)
            })
            return
        }
        if (recordController.onStart(StateAction.RECORD) == true){
            overlayManager.countDown {
                startImmediately()
            }
        }
    }

    private fun startImmediately(){
        recordController.startWithCountdown()
        updateForeground(StateRecord.RECORDING)
    }

    private fun stopRecording() {
        if (recordController.stateRecord().value == StateRecord.STOPPED){
            return
        }
        updateForeground(StateRecord.STOPPED)
        recordController.onStop{
            recordController.getPath()?.let {
                if (File(it).exists()){
                    moveToCapturedScreen(it)
                }else{
                    application.toast(resources.getString(R.string.file_not_found))
                }
            }
        }
        overlayManager.setStatusRecord(recordController.stateRecord().value!!)
    }

    private fun moveToCapturedScreen(path: String) {
        application.startActivity<CapturedScreenActivity>(
            flags = Intent.FLAG_ACTIVITY_NEW_TASK,
            extras = Bundle().apply {
                putString(Constants.EXTRA_PATH_TO_RESULT, path)
            }
        )
    }

    private fun pushControllerNotification(stateRecord: StateRecord){
        notificationManager.notify(ID, notificationController.createNotification(
            MainActivity::class.java,
            this::class.java,
            stateRecord
        ))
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
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.R)
                if (hasRecordPermission())
                    ServiceInfo.FOREGROUND_SERVICE_TYPE_MEDIA_PROJECTION or ServiceInfo.FOREGROUND_SERVICE_TYPE_MICROPHONE
                else
                    ServiceInfo.FOREGROUND_SERVICE_TYPE_MEDIA_PROJECTION
            else 0
        )
    }

    private fun exitRecording(){
        stopRecording()
        if (isUpsideDownCake()){
            notificationManager.cancel(ID)
        }
        stopSelf()

    }

    override fun onDestroy() {
        super.onDestroy()
        recordController.onExit()
        overlayManager.onStop()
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