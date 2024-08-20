package com.volio.vn.boom_project.engine.activities

import android.Manifest
import android.content.Intent
import android.os.Bundle
import android.os.Handler
import android.os.Looper
import android.provider.Settings
import androidx.activity.result.contract.ActivityResultContracts
import androidx.appcompat.app.AppCompatActivity
import androidx.core.net.toUri
import com.volio.vn.boom_project.engine.record.RecordController
import com.volio.vn.boom_project.engine.services.RecordServiceController
import com.volio.vn.boom_project.extension.hasNotificationPermission
import com.volio.vn.boom_project.extension.isUpsideDownCake
import com.volio.vn.boom_project.extension.projectionManager
import com.volio.vn.boom_project.extension.storagePermission
import com.volio.vn.boom_project.utils.Constants
import dagger.hilt.android.AndroidEntryPoint
import javax.inject.Inject

@AndroidEntryPoint
class PermissionActivity : AppCompatActivity() {

    @Inject
    lateinit var recordController: RecordController

    @Inject
    lateinit var serviceController: RecordServiceController

    private val launchPer = registerForActivityResult(ActivityResultContracts.RequestMultiplePermissions()){
        if (it.values.all { granted -> granted }) {
            // All permissions granted
            serviceController.startRecording(true)
            if (!isUpsideDownCake()){
                if (hasNotificationPermission()) serviceController.startRecording(true)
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
                        serviceController.startRecording(true)
                    }, 600)
                }else{
                    recordController.onReceiveProjection(applicationContext, result.resultCode, it)
                    serviceController.startRecording(true)
                }
                finish()
            }
        }else{
            finish()
        }
    }

    private val launchResultOverlay = registerForActivityResult(ActivityResultContracts.StartActivityForResult()){ result ->
        if (Settings.canDrawOverlays(this)){
            serviceController.startService()
        }
        finish()
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        intent.extras?.let {
            when(it.getString(Constants.EXTRA_TO_REGISTER_PERMISSION)){
                Constants.REGISTER_STORAGE -> {
                    launchPer.launch(storagePermission)
                }
                Constants.REGISTER_NOTIFICATION -> {
                    launchPer.launch(arrayOf(Manifest.permission.POST_NOTIFICATIONS))
                }
                Constants.REGISTER_OVERLAY -> {
                    val intent = Intent(Settings.ACTION_MANAGE_OVERLAY_PERMISSION, "package:${packageName}".toUri())
                    launchResultOverlay.launch(intent)
                }
                Constants.REGISTER_CAPTURE_INTENT -> {
                    launchIntent.launch(projectionManager.createScreenCaptureIntent())
                }
            }
        }
    }

}