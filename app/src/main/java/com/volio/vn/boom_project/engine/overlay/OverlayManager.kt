package com.volio.vn.boom_project.engine.overlay

import com.volio.vn.boom_project.engine.record.StateRecord
import com.volio.vn.boom_project.utils.mmkv.MMKVUtils

class OverlayManager: OverlayController {
    private var isCountingDown = false

    override fun countDown(finished: () -> Unit) {

    }

    override fun willCountDown(): Boolean = MMKVUtils.timeCountDown > 0

    override fun isCountingDown(): Boolean = isCountingDown

    override fun enableFab(): Boolean = MMKVUtils.enableFab

    override fun setStatusRecord(stateRecord: StateRecord) {

    }

    override fun statusFab(isVisible: Boolean) {

    }

    override fun onStop() {

    }

}