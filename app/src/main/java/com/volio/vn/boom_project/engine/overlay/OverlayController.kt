package com.volio.vn.boom_project.engine.overlay

import com.volio.vn.boom_project.engine.record.StateRecord

interface OverlayController {

    fun onCreate()

    fun countDown(finished: () -> Unit)

    fun willCountDown(): Boolean

    fun isCountingDown(): Boolean

    fun enableFab(): Boolean

    fun setStatusRecord(stateRecord: StateRecord)

    fun statusFab(isVisible: Boolean)

    fun onStop()

}