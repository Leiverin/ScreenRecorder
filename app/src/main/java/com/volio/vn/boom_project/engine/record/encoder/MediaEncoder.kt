package com.volio.vn.boom_project.engine.record.encoder

import android.media.MediaCodec
import android.media.MediaCodec.Callback
import android.media.MediaFormat
import android.media.projection.MediaProjection

abstract class MediaEncoder {

    companion object{
        const val TIMEOUT_USEC = 10000
    }
    var codec: MediaCodec? = null

    var trackIndex = 0

    abstract fun prepare(projection: MediaProjection?)

    abstract fun startRecording()

    abstract fun stopRecording()

    fun release(){
        codec?.stop()
        codec?.release()
        codec = null
        trackIndex = -1
    }

}