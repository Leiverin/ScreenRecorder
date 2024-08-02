package com.volio.vn.boom_project.engine.record

import android.app.Application
import android.content.Context
import android.content.Intent
import javax.inject.Inject

class RecordManager @Inject constructor(
    private val application: Application
): RecordController {

    private var typeStatusRecord: StateRecord = StateRecord.STOPPED

    override fun onPreparing() {
        typeStatusRecord = StateRecord.RECORDING
    }

    override fun onStart(state: StateAction): Boolean? = false

    override fun takeScreenShot(
        onSuccess: (String) -> Unit,
        onFailure: (String) -> Unit,
        onReCapture: () -> Unit
    ) {

    }

    override fun startWithCountdown() {

    }

    override fun onReceiveProjection(context: Context, resultCode: Int, intent: Intent) {

    }

    override fun onPause() {

    }

    override fun onResume() {

    }

    override fun onStop() {

    }

    override fun onExit() {

    }

    override fun stateRecord(): StateRecord = typeStatusRecord

    override fun getPath(): String? = ""

}