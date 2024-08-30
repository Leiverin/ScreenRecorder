package com.volio.vn.boom_project.engine.record

import android.content.Context
import android.content.Intent
import androidx.lifecycle.MutableLiveData

interface RecordController {

    fun onPreparing()

    fun onStart(context: Context, state: StateAction): Boolean?

    fun isReadyToTakeScreenshot(): Boolean

    fun takeScreenshotWhenRecording(onSuccess: (String) -> Unit, onFailure: (Int) -> Unit)

    fun takeScreenShot(onSuccess: (String) -> Unit, onFailure: (Int) -> Unit, onReCapture: () -> Unit)

    fun startWithCountdown(onFailed: () -> Unit)

    fun onReceiveProjection(context: Context, resultCode: Int, intent: Intent)

    fun onPause()

    fun onResume()

    fun onStop(action: () -> Unit)

    fun onExit()

    fun stateRecord(): MutableLiveData<StateRecord>

    fun getPath(): String?

}