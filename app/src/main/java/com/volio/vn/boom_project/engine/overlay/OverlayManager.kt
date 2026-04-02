package com.volio.vn.boom_project.engine.overlay

import android.app.Application
import android.content.Context
import android.os.Build
import android.os.Handler
import android.os.Looper
import android.os.VibrationEffect
import android.util.Log
import android.view.View
import androidx.lifecycle.MutableLiveData
import com.volio.vn.boom_project.R
import com.volio.vn.boom_project.engine.overlay.views.OverlayButtonFab
import com.volio.vn.boom_project.engine.overlay.views.OverlayCountdownView
import com.volio.vn.boom_project.engine.overlay.views.OverlayExitFab
import com.volio.vn.boom_project.engine.overlay.views.OverlayOptionView
import com.volio.vn.boom_project.engine.record.StateRecord
import com.volio.vn.boom_project.engine.services.RecordServiceController
import com.volio.vn.boom_project.extension.toast
import com.volio.vn.boom_project.extension.vibrator
import com.volio.vn.boom_project.extension.vibratorManager
import com.volio.vn.boom_project.extension.windowManager
import com.volio.vn.boom_project.utils.mmkv.MMKVUtils
import javax.inject.Inject

class OverlayManager @Inject constructor(
    private val application: Application
) : OverlayController {

    private var isCountingDown = MutableLiveData(false)
    private var stateRecord = StateRecord.STOPPED
    private var timeCounting = MutableLiveData(0L)
    var onEventOverlayListener: IOnEventOverlayListener? = null

    private val optionsView by lazy {
        OverlayOptionView(application).apply {
            onOptionsHidden = { x, y ->
                handleUpdatePosFab(x, y, true)
            }
            onEventOptionsListener = onEventOptions
        }
    }

    private val fab by lazy {
        OverlayButtonFab(application).apply {
            onEventStatusFabListener = onStatusFabListener
        }
    }

    private val countDownView by lazy {
        OverlayCountdownView(application).apply {
            onStartImmediately = {
                hide()
                isCountingDown.value = false
                stateRecord = StateRecord.RECORDING
                setStatusRecord(stateRecord)
                Handler(Looper.getMainLooper()).postDelayed({
                    onEventOverlayListener?.onStartImmediately()
                }, 300)
            }
        }
    }

    private val fabExitView by lazy { OverlayExitFab(application) }

    private fun handleUpdatePosFab(x: Int, y: Int, moveImmediately: Boolean) {
        fab.updatePosFab(x, y, moveImmediately)
    }

    private var validToShowFab: Boolean = false

    private val onStatusFabListener = object : OverlayButtonFab.IOnEventStatusFabListener {
        override fun onFabCollapse() {
            optionsView.hide(false)
        }

        override fun onPosFabChanged(x: Int, y: Int) {
            optionsView.updatePosOptions(x, y)
        }

        override fun onClickFab(view: View, x: Int, y: Int) {
            optionsView.show(stateRecord, x, y) { xPos, yPos ->
                // Trường hợp người dùng click vào fab khi nó đang move về góc màn hình
                handleUpdatePosFab(xPos, yPos, false)
            }
        }

        override fun onFocusChanged(isFocus: Boolean) {
            if (isFocus) {
                if (stateRecord == StateRecord.STOPPED){
                    validToShowFab = true
                    Handler(Looper.getMainLooper()).postDelayed({
                        if (validToShowFab){
                            fabExitView.show(true)
                        }
                    }, 120)
                }
            } else {
                validToShowFab = false
                fabExitView.hide(true)
            }
        }

        override fun onMakeVibrate() {
            val effect = VibrationEffect.createOneShot(100, VibrationEffect.DEFAULT_AMPLITUDE)
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
                val defaultVibrator = application.vibratorManager?.defaultVibrator
                if (defaultVibrator?.hasVibrator() == true) {
                    defaultVibrator.vibrate(effect)
                }
            } else {
                if (application.vibrator.hasVibrator()) {
                    application.vibrator.vibrate(effect)
                }
            }
        }

    }

    private val onEventOptions = object : OverlayOptionView.IOnEventOptionsListener {
        override fun onHome() {
            onEventOverlayListener?.onMoveToHome()
        }

        override fun onSetting() {
            onEventOverlayListener?.onMoveToSettings()
        }

        override fun onStartRecording() {
            onEventOverlayListener?.onStartRecording()
        }

        override fun onPause() {
            onEventOverlayListener?.onPause()
        }

        override fun onStop() {
            onEventOverlayListener?.onStopRecording()
        }

        override fun onResume() {
            onEventOverlayListener?.onResume()
        }

        override fun onScreenShot() {
            onEventOverlayListener?.onCaptureScreenShot()
        }
    }

    override fun onCreate() {
        fabExitView.show(false)
    }

    override fun countDown(finished: () -> Unit) {
        if (isCountingDown.value == false && this.stateRecord == StateRecord.STOPPED){
            val timeCountdown = MMKVUtils.timeCountDown
            if (timeCountdown <= 0) {
                this.stateRecord = StateRecord.RECORDING
                setStatusRecord(this.stateRecord)
                isCountingDown.value = false
                countDownView.hide()
                finished.invoke()
                return
            }
            isCountingDown.value = true
            countDownView.show()
            fab.hide()

            countDownView.update(timeCountdown.toString())
            nextCountdown(timeCountdown, finished)
        }else{
            application.toast(application.resources.getString(com.example.common.R.string.time_is_counting_down))
        }
    }

    private fun nextCountdown(
        timeCountdown: Int,
        finished: () -> Unit
    ) {
        if (this.stateRecord != StateRecord.RECORDING){
            countDownView.update(timeCountdown.toString())
            if (timeCountdown <= 0) {
                this.stateRecord = StateRecord.RECORDING
                setStatusRecord(this.stateRecord)
                isCountingDown.value = false
                countDownView.hide()
                Handler(Looper.getMainLooper()).postDelayed({
                    finished.invoke()
                }, 300)
                return
            }
            if (isCountingDown.value == true){
                Handler(Looper.getMainLooper()).postDelayed({
                    nextCountdown(timeCountdown - 1, finished)
                }, 1000)
            }
        }
    }

    override fun willCountDown(): Boolean = MMKVUtils.timeCountDown > 0

    override fun isCountingDown(): MutableLiveData<Boolean> = isCountingDown

    override fun timeCounting(): MutableLiveData<Long> = timeCounting

    override fun enableFab(): Boolean = MMKVUtils.enableFab

    override fun setStatusRecord(stateRecord: StateRecord) {
        this.stateRecord = stateRecord
        fabExitView.show(false)
        setCountingTime(stateRecord)
        if (MMKVUtils.enableFab) fab.show(stateRecord) else fab.hide()
        if (this.stateRecord == StateRecord.STOPPED){
            isCountingDown.postValue(false)
        }
    }

    private fun setCountingTime(stateRecord: StateRecord) {
        if (stateRecord == StateRecord.RECORDING) {
            Handler(Looper.getMainLooper()).postDelayed({
                if (this.stateRecord == StateRecord.RECORDING) {
                    timeCounting.value = timeCounting.value?.plus(1000L)
                    setCountingTime(stateRecord)
                    fab.setTimeCounting(stateRecord, timeCounting.value!!)
                }
                if (this.stateRecord == StateRecord.STOPPED) {
                    timeCounting.value = 0L
                }
            }, 1000)
        }
        if (stateRecord == StateRecord.STOPPED) {
            timeCounting.postValue(0L)
            fab.setTimeCounting(stateRecord, timeCounting.value!!)
        }
    }

    fun updateCountingTime(stateRecord: StateRecord, timeCounting: Long){
        fab.setTimeCounting(stateRecord, timeCounting)
    }

    override fun statusFab(isVisible: Boolean) {
        if (isCountingDown.value == false){
            if (isVisible && MMKVUtils.enableFab) {
                fabExitView.show(false)
                fab.show(stateRecord)
            } else {
                fab.hide()
            }
            countDownView.hide()
        }
    }

    override fun updatePosFab(width: Int, height: Int) {
        fab.updatePosByOrientation(width, height)
    }

    override fun onStop() {
        fab.hide()
        countDownView.hide()
    }

    interface IOnEventOverlayListener {
        fun onMoveToHome()
        fun onMoveToSettings()
        fun onStartRecording()
        fun onStartImmediately()
        fun onStopRecording()
        fun onCaptureScreenShot()
        fun onPause()
        fun onResume()
    }
}