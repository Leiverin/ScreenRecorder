package com.volio.vn.boom_project.engine.activities

import com.volio.vn.boom_project.R
import com.volio.vn.boom_project.base.BaseActivity
import com.volio.vn.boom_project.databinding.ActivityCaptureScreenBinding
import com.volio.vn.boom_project.engine.services.RecordServiceController
import com.volio.vn.boom_project.utils.Constants
import dagger.hilt.android.AndroidEntryPoint
import javax.inject.Inject

@AndroidEntryPoint
class CaptureScreenshotActivity: BaseActivity<ActivityCaptureScreenBinding>(){

    @Inject
    lateinit var serviceController: RecordServiceController

    override fun layoutRes(): Int = R.layout.activity_capture_screen

    override fun initView() {
        intent.extras?.let {
            val action = it.getInt(Constants.EXTRA_ACTION_TO_SCREENSHOT)
            when(action){
                Constants.TYPE_FROM_NOTIFICATION -> {
                    serviceController.startScreenShot()
                    finish()
                }
                Constants.TYPE_RESULT_FROM_SERVICE -> {

                }
                Constants.TYPE_RECORD_FROM_NOTIFICATION -> {
                    serviceController.startRecording(false)
                    finish()
                }
            }
        }
    }

    override fun observeData() {

    }

}