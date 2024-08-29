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
import kotlin.system.exitProcess

class CapturedScreenActivity: AppCompatActivity() {

    private var resultCaptureDialog: ResultCaptureDialog? = null
    private var path: String? = ""

    private val launchDelete = registerForActivityResult(ActivityResultContracts.StartIntentSenderForResult()){
        if (it.resultCode == Activity.RESULT_OK){
            Handler(Looper.getMainLooper()).postDelayed({
                resultCaptureDialog?.dismissDialog()
                finish()
            }, 100)
        }
    }

    @SuppressLint("SourceLockedOrientationActivity")
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        runCatching {
            if (!isOreo()){
                requestedOrientation = ActivityInfo.SCREEN_ORIENTATION_PORTRAIT
            }
        }
        resultCaptureDialog = ResultCaptureDialog(supportFragmentManager)
        getDataResult()
    }

    private fun getDataResult() {
        intent.extras?.let {
            path = it.getString(Constants.EXTRA_PATH_TO_RESULT)
            path?.let {
                resultCaptureDialog?.apply {
                    setPath(path!!)
                    onEventResultCapturedListener = onEventCapturedListener
                    showDialog()
                }
            }
        }
    }

    private val onEventCapturedListener = object : ResultCaptureDialog.IOnResultCapturedListener{
        override fun onMoveToDetail() {
            handleMoveToAnotherScreen(Constants.ACTION_TO_DETAIL_VIDEO, true)
            finish()
        }

        override fun onShare() {
            path?.let {
                if (FileUtils.isImage(it.mimeType())){
                    FileUtils.shareImage(this@CapturedScreenActivity, it)
                }else{
                    FileUtils.shareVideo(this@CapturedScreenActivity, it)
                }
            }
        }

        override fun onDelete() {
            path?.let {
                FileUtils.deleteFile(this@CapturedScreenActivity, it, launchDelete, onSuccess = {
                    resultCaptureDialog?.dismissDialog()
                    toast(resources.getString(R.string.delete_successfully))
                    finish()
                }, onFailed = {})
            }
        }

        override fun onMoveToCut() {
            if (MainActivity.wasStopMain){
                handleMoveToAnotherScreen(Constants.ACTION_TO_EDIT_VIDEO, true)
            }else{
                showInter{
                    handleMoveToAnotherScreen(Constants.ACTION_TO_EDIT_VIDEO, true)
                }
            }
            finish()
        }

        override fun onMoveToEdit() {
            if (MainActivity.wasStopMain){
                handleMoveToAnotherScreen(Constants.ACTION_TO_EDIT_PHOTO, true)
            }else{
                showInter{
                    handleMoveToAnotherScreen(Constants.ACTION_TO_EDIT_PHOTO, true)
                }
            }
            finish()
        }

        override fun onMoveToHome() {
            handleMoveToAnotherScreen(Constants.ACTION_TO_HOME, true)
            finish()
        }

        override fun onClose() {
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
//                    Tracking.logShowInterScreenParams(
//                        fragment.screenName(),
//                        if (MMKVUtils.firstOpen) ScreenTracking.screenLanguage else ScreenTracking.screenHome,
//                        bundle
//                    )
                }
            },
            nextAction = {
                action.invoke()
            }
        )
    }

}