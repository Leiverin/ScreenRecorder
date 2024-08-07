package com.volio.vn.boom_project.engine.overlay

import android.app.Application
import android.content.Context
import android.os.Handler
import android.os.Looper
import com.volio.vn.boom_project.engine.overlay.views.OverlayButtonFab
import com.volio.vn.boom_project.engine.overlay.views.OverlayCountdownView
import com.volio.vn.boom_project.engine.record.StateRecord
import com.volio.vn.boom_project.utils.mmkv.MMKVUtils
import javax.inject.Inject

class OverlayManager @Inject constructor(
    application: Application
): OverlayController {

    private var isCountingDown = false

    private val fab by lazy {
        OverlayButtonFab(application).apply {
            onClickFab = {
//                controller.show()
                hide()
            }
        }
    }

    private val countDownView by lazy { OverlayCountdownView(application) }

    override fun countDown(finished: () -> Unit) {
        isCountingDown = true
        countDownView.show()
        fab.hide()

        val timeCountdown = MMKVUtils.timeCountDown
        if (timeCountdown <= 0){
            isCountingDown = false
            fab.show()
            countDownView.hide()
            finished.invoke()
            return
        }
        countDownView.update(timeCountdown.toString())
        nextCountdown(timeCountdown, finished)
    }

    private fun nextCountdown(
        timeCountdown: Int,
        finished: () -> Unit
    ) {
        countDownView.update(timeCountdown.toString())
        if (timeCountdown <= 0){
            isCountingDown = false
            countDownView.hide()
            fab.show()
            finished.invoke()
            return
        }
        Handler(Looper.getMainLooper()).postDelayed({
            nextCountdown(timeCountdown - 1, finished)
        }, 1000)
    }

    override fun willCountDown(): Boolean = MMKVUtils.timeCountDown > 0

    override fun isCountingDown(): Boolean = isCountingDown

    override fun enableFab(): Boolean = MMKVUtils.enableFab

    override fun setStatusRecord(stateRecord: StateRecord) {

    }

    override fun statusFab(isVisible: Boolean) {
        if (isVisible && MMKVUtils.enableFab){
            fab.show()
        }else{
            fab.hide()
        }
        countDownView.hide()
    }

    override fun onStop() {
        fab.hide()
        countDownView.hide()
    }

}