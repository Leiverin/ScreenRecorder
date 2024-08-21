package com.volio.vn.boom_project.engine.record.encoder

import android.media.MediaCodec
import android.media.MediaCodec.Callback
import android.media.MediaFormat
import android.media.projection.MediaProjection
import android.os.Bundle
import android.os.Handler
import android.util.Log

abstract class MediaEncoder {

    companion object{
        const val TIMEOUT_USEC = 10000
    }
    var codec: MediaCodec? = null
    protected var allowCallback = true
    var wasPaused = false
    protected var totalPausedTime: Long = 0
    protected var pauseStartTime: Long = 0

    var trackIndex = -1

    abstract fun prepare(projection: MediaProjection?, handler: Handler)

    abstract fun startRecording()

    abstract fun stopRecording()

    fun setEnableCallback(allowCallback: Boolean){
        this.allowCallback = allowCallback
    }

    // Ensure that a keyframe is generated immediately after resuming the recording
    // This to helps decoder correctly interpret the subsequent frames, avoiding visual artifacts or glitches.

    // Bị nhiều khi pause, resume ở đây là do P-Frames phải dựa vào th I-Frames để generate ra frame tiếp theo
    // Mà P-Frames không nhận ra được thằng I-Frames trước đó của nó nên P-Frames không có đủ thông tin để xử lý khung hình nên sẽ bị vỡ
    private fun forceKeyFrame() {
        val params = Bundle()
        params.putInt(MediaCodec.PARAMETER_KEY_REQUEST_SYNC_FRAME, 0)
        codec?.setParameters(params)
    }

    fun onPause(forceKeyFrame: Boolean) {
        pauseStartTime = 0
        this.wasPaused = true
        if (forceKeyFrame){
            forceKeyFrame()
        }
    }

    fun onResume(forceKeyFrame: Boolean){
        this.wasPaused = false
        totalPausedTime += (System.nanoTime() / 1000 - pauseStartTime)
        if (forceKeyFrame){
            forceKeyFrame()
        }
    }


    fun release(){
        codec?.stop()
        codec?.release()
        codec = null
        trackIndex = -1
    }

}