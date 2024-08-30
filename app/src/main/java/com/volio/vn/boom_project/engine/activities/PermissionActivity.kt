package com.volio.vn.boom_project.engine.activities

import android.Manifest
import android.annotation.SuppressLint
import android.content.Intent
import android.content.pm.ActivityInfo
import android.os.Bundle
import android.os.Handler
import android.os.Looper
import android.provider.Settings
import androidx.activity.result.ActivityResultLauncher
import androidx.activity.result.contract.ActivityResultContracts
import androidx.appcompat.app.AppCompatActivity
import androidx.core.net.toUri
import androidx.core.view.WindowCompat
import androidx.core.view.WindowInsetsCompat
import androidx.core.view.WindowInsetsControllerCompat
import com.admob.ads.AdsSDK
import com.volio.vn.boom_project.engine.overlay.OverlayController
import com.volio.vn.boom_project.engine.record.RecordController
import com.volio.vn.boom_project.engine.services.RecordServiceController
import com.volio.vn.boom_project.extension.hasNotificationPermission
import com.volio.vn.boom_project.extension.isOreo
import com.volio.vn.boom_project.extension.isUpsideDownCake
import com.volio.vn.boom_project.extension.projectionManager
import com.volio.vn.boom_project.extension.storagePermission
import com.volio.vn.boom_project.ui.dialog.PermissionDialog
import com.volio.vn.boom_project.ui.home.HomeFragment
import com.volio.vn.boom_project.utils.Constants
import com.volio.vn.boom_project.utils.XiaomiUtilities
import com.volio.vn.boom_project.utils.mmkv.MMKVUtils
import dagger.hilt.android.AndroidEntryPoint
import javax.inject.Inject

@AndroidEntryPoint
class PermissionActivity : AppCompatActivity() {

    @Inject
    lateinit var recordController: RecordController

    @Inject
    lateinit var overlayManager: OverlayController

    @Inject
    lateinit var serviceController: RecordServiceController

    private val dialogPermission by lazy { PermissionDialog().apply {
        onActionAllowPer = {
            if (XiaomiUtilities.isMIUI()){
                if (Settings.canDrawOverlays(context)){
                    XiaomiUtilities.openSettingXiaomi(xiaomiActivityResultLauncher){
                    }
                }else{
                    val intent = Intent(Settings.ACTION_MANAGE_OVERLAY_PERMISSION, "package:${packageName}".toUri())
                    launchResultOverlay.launch(intent)
                }
            }else{
                val intent = Intent(Settings.ACTION_MANAGE_OVERLAY_PERMISSION, "package:${packageName}".toUri())
                launchResultOverlay.launch(intent)
            }
        }
        onCanceled = {
            finish()
        }
    } }

    private var actionType = Constants.TYPE_RECORDING

    private val launchPer = registerForActivityResult(ActivityResultContracts.RequestMultiplePermissions()){
        if (it.values.all { granted -> granted }) {
            // All permissions granted
            serviceController.startRecording(true)
            if (!isUpsideDownCake()){
                if (hasNotificationPermission()) actionToService()
            }
        } else {
            // At least one permission denied
//            serviceController.startRecording(true)
        }
        finish()
    }

    private val launchIntent = registerForActivityResult(ActivityResultContracts.StartActivityForResult()){ result ->
        if (result.resultCode == RESULT_OK) {
            result.data?.let {
                if(isUpsideDownCake()){
                    serviceController.startForegroundService()
                    Handler(Looper.getMainLooper()).postDelayed({
                        recordController.onReceiveProjection(applicationContext, result.resultCode, it)
                        actionToService()
                    }, 600)
                }else{
                    recordController.onReceiveProjection(applicationContext, result.resultCode, it)
                    actionToService()
                }
                finish()
            }
        }else{
            finish()
        }
    }

    private val launchResultOverlay = registerForActivityResult(ActivityResultContracts.StartActivityForResult()){ result ->
        if (Settings.canDrawOverlays(this)){
            if (XiaomiUtilities.isMIUI()){
                if (XiaomiUtilities.withXiaomi(this, false)){
                    serviceController.startForegroundService()
                    Handler(Looper.getMainLooper()).postDelayed({
                        serviceController.startRecording(false)
                    }, 600)
                }
            }else{
                Handler(Looper.getMainLooper()).postDelayed({
                    serviceController.startRecording(false)
                }, 600)
            }
        }
        finish()
    }


    private val xiaomiActivityResultLauncher: ActivityResultLauncher<Intent> =
        registerForActivityResult(
            ActivityResultContracts.StartActivityForResult()
        ) {
            if (Settings.canDrawOverlays(this)){
                if (XiaomiUtilities.withXiaomi(this, false)) {
                    serviceController.startRecording(false)
                    finish()
                }else{
                    if(!dialogPermission.isAdded ) dialogPermission.show(supportFragmentManager, this::class.java.name)
                }
            }
        }

    @SuppressLint("SourceLockedOrientationActivity")
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
//        if (!isOreo()){
//            requestedOrientation = ActivityInfo.SCREEN_ORIENTATION_PORTRAIT
//        }
        intent.extras?.let {
            actionType = it.getInt(Constants.EXTRA_TYPE_ACTION_TO_PERMISSION, Constants.TYPE_RECORDING)
            when(it.getString(Constants.EXTRA_TO_REGISTER_PERMISSION)){
                Constants.REGISTER_STORAGE -> {
                    launchPer.launch(storagePermission)
                }
                Constants.REGISTER_NOTIFICATION -> {
                    launchPer.launch(arrayOf(Manifest.permission.POST_NOTIFICATIONS))
                }
                Constants.REGISTER_OVERLAY -> {
                    if(!dialogPermission.isAdded) dialogPermission.show(supportFragmentManager, this::class.java.name)
                }
                Constants.REGISTER_CAPTURE_INTENT -> {
                    launchIntent.launch(projectionManager.createScreenCaptureIntent())
                }
            }
        }
    }

    override fun onResume() {
        super.onResume()
        hideSystemNavigation()
    }

    override fun onWindowFocusChanged(hasFocus: Boolean) {
        super.onWindowFocusChanged(hasFocus)
        hideSystemNavigation()
    }
    private fun hideSystemNavigation() {
        this.let { act ->
//            WindowCompat.getInsetsController(act.window, binding.root).let {
//                it.hide(WindowInsetsCompat.Type.navigationBars())
//                it.hide(WindowInsetsCompat.Type.statusBars())
//                it.systemBarsBehavior =
//                    WindowInsetsControllerCompat.BEHAVIOR_SHOW_TRANSIENT_BARS_BY_SWIPE
//            }
        }
    }

    private fun actionToService(){
        when(actionType){
            Constants.TYPE_TAKE_SCREENSHOT -> {
                serviceController.startScreenShot()
            }
            Constants.TYPE_RECORDING -> {
                serviceController.startRecording(true)
            }
        }
    }

}