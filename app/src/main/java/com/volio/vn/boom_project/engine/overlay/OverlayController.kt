package com.volio.vn.boom_project.engine.overlay

import androidx.lifecycle.MutableLiveData
import com.volio.vn.boom_project.engine.record.StateRecord

interface OverlayController {

    fun onCreate()

    fun countDown(finished: () -> Unit)

    fun willCountDown(): Boolean

    fun isCountingDown(): MutableLiveData<Boolean>

    fun timeCounting(): MutableLiveData<Long>

    fun enableFab(): Boolean

    fun setStatusRecord(stateRecord: StateRecord)

    fun statusFab(isVisible: Boolean)

    fun updatePosFab(width: Int, height: Int)

    fun onStop()

}