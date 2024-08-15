package com.volio.vn.boom_project.engine.overlay

import android.app.Application
import android.content.Context
import android.os.Handler
import android.os.Looper
import com.volio.vn.boom_project.engine.overlay.views.OverlayButtonFab
import com.volio.vn.boom_project.engine.overlay.views.OverlayCountdownView
import com.volio.vn.boom_project.engine.overlay.views.OverlayOptionView
import com.volio.vn.boom_project.engine.record.StateRecord
import com.volio.vn.boom_project.utils.mmkv.MMKVUtils
import javax.inject.Inject

class OverlayManager @Inject constructor(
    private val application: Application
): OverlayController {

    private var isCountingDown = false
    private var stateRecord = StateRecord.STOPPED
    private var timeCounting = 0L

    private val optionsView by lazy { OverlayOptionView(application) }

    private val fab by lazy {
        OverlayButtonFab(application).apply {
            onClickFab = { view, x, y ->
                optionsView.show(stateRecord, x, y)
            }
            onPosFabChanged = { x, y ->
                optionsView.updatePosOptions(x, y)
            }
            onFabCollapse = {
                optionsView.hide()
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
            this.stateRecord = StateRecord.RECORDING
            setStatusRecord(this.stateRecord)
            isCountingDown = false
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
            this.stateRecord = StateRecord.RECORDING
            setStatusRecord(this.stateRecord)
            isCountingDown = false
            countDownView.hide()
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
        this.stateRecord = stateRecord
        setCountingTime(stateRecord)
        if (MMKVUtils.enableFab) fab.show() else fab.hide()
    }

    private fun setCountingTime(stateRecord: StateRecord) {
        if (stateRecord == StateRecord.RECORDING){
            Handler(Looper.getMainLooper()).postDelayed({
                if (this.stateRecord == StateRecord.RECORDING){
                    timeCounting += 1000L
                    setCountingTime(stateRecord)
                    fab.setTimeCounting(stateRecord, timeCounting)
                }
                if (this.stateRecord == StateRecord.STOPPED){
                    timeCounting = 0L
                }
            },1000)
        }
        if (stateRecord == StateRecord.STOPPED){
            timeCounting = 0L
            fab.setTimeCounting(stateRecord, timeCounting)
        }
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