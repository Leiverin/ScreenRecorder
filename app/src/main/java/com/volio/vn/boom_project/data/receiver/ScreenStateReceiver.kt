package com.volio.vn.boom_project.data.receiver

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.util.Log
import com.volio.vn.boom_project.engine.record.RecordController
import com.volio.vn.boom_project.engine.record.StateRecord
import com.volio.vn.boom_project.engine.services.RecordServiceController
import com.volio.vn.boom_project.utils.mmkv.MMKVUtils
import dagger.hilt.android.AndroidEntryPoint
import javax.inject.Inject

@AndroidEntryPoint
class ScreenStateReceiver: BroadcastReceiver() {

    @Inject
    lateinit var recordController: RecordController

    @Inject
    lateinit var serviceController: RecordServiceController

    override fun onReceive(context: Context, intent: Intent) {
        when (intent.action) {
            Intent.ACTION_SCREEN_ON -> {

            }
            Intent.ACTION_SCREEN_OFF -> {
                if (!MMKVUtils.enableRecordScreenOff){
                    if (recordController.stateRecord().value != StateRecord.STOPPED){
                        serviceController.stopRecording(false)
                    }
                }
            }
        }
    }

}