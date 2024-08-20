package com.volio.vn.boom_project.engine.record.encoder

import android.media.MediaCodec
import android.media.MediaCodec.Callback
import android.media.MediaFormat
import android.media.projection.MediaProjection
import android.os.Handler

abstract class MediaEncoder {

    companion object{
        const val TIMEOUT_USEC = 10000
    }
    var codec: MediaCodec? = null
    protected var allowCallback = true
    var wasPaused = false
    protected var pauseStartTime: Long = 0

    var trackIndex = -1

    abstract fun prepare(projection: MediaProjection?, handler: Handler)

    abstract fun startRecording()

    abstract fun stopRecording()

    fun setEnableCallback(allowCallback: Boolean){
        this.allowCallback = allowCallback
    }

    fun onPause(){
        this.wasPaused = true
        pauseStartTime = System.nanoTime()
    }

    fun onResume(){
        this.wasPaused = false
    }


    fun release(){
        codec?.stop()
        codec?.release()
        codec = null
        trackIndex = -1
    }

}