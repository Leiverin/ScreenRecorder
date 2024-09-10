package com.volio.vn.boom_project.engine.activities

import android.annotation.SuppressLint
import android.app.Activity
import android.content.Context
import android.content.Intent
import android.content.pm.ActivityInfo
import android.net.ConnectivityManager
import android.os.Bundle
import android.os.Handler
import android.os.Looper
import androidx.activity.result.contract.ActivityResultContracts
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.WindowCompat
import androidx.core.view.WindowInsetsCompat
import androidx.core.view.WindowInsetsControllerCompat
import androidx.media3.extractor.mp4.Track
import com.admob.TAdCallback
import com.admob.ads.interstitial.AdmobInter
import com.admob.ads.interstitial.AdmobInterSplash
import com.volio.vn.boom_project.R
import com.volio.vn.boom_project.VolioApplication
import com.volio.vn.boom_project.extension.isOreo
import com.volio.vn.boom_project.extension.mimeType
import com.volio.vn.boom_project.extension.plusAction
import com.volio.vn.boom_project.extension.startActivity
import com.volio.vn.boom_project.extension.toast
import com.volio.vn.boom_project.ui.MainActivity
import com.volio.vn.boom_project.ui.dialog.ResultCaptureDialog
import com.volio.vn.boom_project.utils.Constants
import com.volio.vn.boom_project.utils.FileUtils
import com.volio.vn.boom_project.utils.tracking.ScreenTracking
import com.volio.vn.boom_project.utils.tracking.Tracking
import kotlin.system.exitProcess

class CapturedScreenActivity: AppCompatActivity() {

    private var resultCaptureDialog: ResultCaptureDialog? = null
    private var path: String? = ""
    private var isImage: Boolean = false

    private val launchDelete = registerForActivityResult(ActivityResultContracts.StartIntentSenderForResult()){
        if (it.resultCode == Activity.RESULT_OK){
            Handler(Looper.getMainLooper()).postDelayed({
                runCatching {
                    resultCaptureDialog?.dismissDialog()
                    finish()
                }
            }, 100)
        }
    }

    @SuppressLint("SourceLockedOrientationActivity")
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        resultCaptureDialog = ResultCaptureDialog()
        getDataResult()
    }

    private fun getDataResult() {
        intent.extras?.let {
            path = it.getString(Constants.EXTRA_PATH_TO_RESULT)
            path?.let {
                isImage = FileUtils.isImage(path!!.mimeType())
                resultCaptureDialog?.apply {
                    setPath(path!!)
                    onEventResultCapturedListener = onEventCapturedListener
                    resultCaptureDialog?.show(supportFragmentManager, "")
                }
            }
        }
    }

    private val onEventCapturedListener = object : ResultCaptureDialog.IOnResultCapturedListener{
        override fun onMoveToDetail() {
            Tracking.logParams("hit_100_1"){
                param( "option", "detail")
            }
            handleMoveToAnotherScreen(Constants.ACTION_TO_DETAIL_VIDEO, true)
            finish()
        }

        override fun onShare() {
            Tracking.logParams(getEventName()){
                param( "option", "share")
            }
            path?.let {
                if (FileUtils.isImage(it.mimeType())){
                    FileUtils.shareImage(this@CapturedScreenActivity, it)
                }else{
                    FileUtils.shareVideo(this@CapturedScreenActivity, it)
                }
            }
        }

        override fun onDelete() {
            Tracking.logParams(getEventName()){
                param( "option", "delete")
            }
            path?.let {
                FileUtils.deleteFile(this@CapturedScreenActivity, it, launchDelete, onSuccess = {
                    resultCaptureDialog?.dismissDialog()
                    toast(resources.getString(R.string.delete_successfully))
                    finish()
                }, onFailed = {})
            }
        }

        override fun onMoveToCut() {
            Tracking.logParams(getEventName()){
                param( "option", "cut")
            }
            if (MainActivity.wasStopMain){
                handleMoveToAnotherScreen(Constants.ACTION_TO_EDIT_VIDEO, true)
            }else{
                showInter(nextScreen = ScreenTracking.screenTrimVideo){
                    handleMoveToAnotherScreen(Constants.ACTION_TO_EDIT_VIDEO, true)
                }
            }
            finish()
        }

        override fun onMoveToEdit() {
            Tracking.logParams(getEventName()){
                param("option", "trim")
            }
            if (MainActivity.wasStopMain){
                handleMoveToAnotherScreen(Constants.ACTION_TO_EDIT_PHOTO, true)
            }else{
                showInter(nextScreen = ScreenTracking.screenEditScreenshot){
                    handleMoveToAnotherScreen(Constants.ACTION_TO_EDIT_PHOTO, true)
                }
            }
            finish()
        }

        override fun onMoveToHome() {
            Tracking.logParams(getEventName()){
                param( "option", "home")
            }
            handleMoveToAnotherScreen(Constants.ACTION_TO_HOME, true)
            finish()
        }

        override fun onClose() {
            Tracking.logParams(getEventName()){
                param( "option", "x")
            }
            finish()
        }
    }

    private fun handleMoveToAnotherScreen(action: String, hasAction: Boolean = false) {
        if(!MainActivity.wasStopMain){
            sendBroadcast(Intent(packageName.plusAction(Constants.ACTION_CHANGE_SCREEN_BROADCAST)).apply {
                putExtra(Constants.EXTRA_ACTION_TO_CHANGE_SCREEN, action)
                putExtra(Constants.EXTRA_PATH_TO_DETAIL, path)
            })
        }else{
            startActivity<MainActivity>(
                flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK ,
                extras = Bundle().apply {
                    if (hasAction) putString(Constants.EXTRA_ACTION_TO_CHANGE_SCREEN, action)
                    putString(Constants.EXTRA_PATH_TO_DETAIL, path)
                }
            )
        }
    }

    fun isNetworkConnected(): Boolean {
        val cm = getSystemService(Context.CONNECTIVITY_SERVICE) as ConnectivityManager?
        return cm!!.activeNetworkInfo != null && cm.activeNetworkInfo!!.isConnected
    }

    fun showInter(space: String = "ADMOB_Interstitial_IDchung",  nextScreen: String = "", action: () -> Unit){
        AdmobInter.show(
            space,
            showLoadingInter = false,
            nextActionBeforeDismiss = false,
            nextActionBeforeDismissDelayTime = 200,
            callback = object : TAdCallback {
                override fun onPaidValueListener(bundle: Bundle) {
                    super.onPaidValueListener(bundle)
                    Tracking.logShowInterScreenParams(ScreenTracking.screenCaptured, nextScreen, bundle)
                }
            },
            nextAction = {
                action.invoke()
            }
        )
    }

    private fun getEventName(): String{
        return if (isImage) "hit_101_1" else "hit_100_1"
    }

    override fun onResume() {
        super.onResume()
        ScreenTracking.onScreenResume(ScreenTracking.screenCaptured)
    }

    override fun onPause() {
        super.onPause()
        ScreenTracking.onScreenPause(ScreenTracking.screenCaptured)
    }

}