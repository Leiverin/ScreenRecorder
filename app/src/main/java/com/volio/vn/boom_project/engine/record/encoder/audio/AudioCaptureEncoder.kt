package com.volio.vn.boom_project.engine.record.encoder.audio

import android.annotation.SuppressLint
import android.content.Context
import android.media.AudioAttributes
import android.media.AudioFormat
import android.media.AudioManager
import android.media.AudioPlaybackCaptureConfiguration
import android.media.AudioRecord
import android.media.MediaCodec
import android.media.MediaCodecInfo
import android.media.MediaFormat
import android.media.MediaRecorder
import android.media.projection.MediaProjection
import android.os.Build
import android.os.Handler
import android.os.HandlerThread
import android.util.Log
import com.volio.vn.boom_project.engine.record.encoder.MediaEncoder
import com.volio.vn.boom_project.extension.hasRecordPermission
import com.volio.vn.boom_project.utils.mmkv.MMKVUtils
import java.nio.ByteBuffer
import java.nio.ByteOrder

class AudioCaptureEncoder(
    private val context: Context
) : MediaEncoder() {
    val bufferSize = AudioRecord.getMinBufferSize(
        44100,
        MMKVUtils.channelAudioCurrent,
        AudioFormat.ENCODING_PCM_16BIT
    )
    private var internalRecord: AudioRecord? = null
    private var voiceRecord: AudioRecord? = null
    var onEventCodecCallback: IOnEventCodecCallback? = null
    private var handler: Handler? = null
    private var totalPausedTime: Long = 0
    private var pauseStartTime: Long = 0

    override fun prepare(projection: MediaProjection?, handler: Handler) {
        this.handler = handler
        if (MMKVUtils.appVolume > 0) prepareRecorder(projection)
        if (MMKVUtils.voiceVolume > 0) prepareVoiceRecorder()
        if (MMKVUtils.appVolume > 0 || MMKVUtils.voiceVolume > 0) prepareEncoder()
    }

    @SuppressLint("MissingPermission")
    private fun prepareVoiceRecorder() {
        voiceRecord = AudioRecord.Builder()
            .setAudioSource(MediaRecorder.AudioSource.MIC)
            .setAudioFormat(
                AudioFormat.Builder()
                    .setEncoding(AudioFormat.ENCODING_PCM_16BIT)
                    .setSampleRate(SAMPLE_RATE)
                    .setChannelMask(MMKVUtils.channelAudioCurrent)
                    .build()
            )
            .setBufferSizeInBytes(
                AudioRecord.getMinBufferSize(
                    SAMPLE_RATE,
                    MMKVUtils.channelAudioCurrent,
                    AudioFormat.ENCODING_PCM_16BIT
                )
            )
            .build()
    }

    @SuppressLint("MissingPermission")
    private fun prepareRecorder(projection: MediaProjection?) {
        // Configure audio record
        val config = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
            projection?.let {
                AudioPlaybackCaptureConfiguration.Builder(it)
                    .addMatchingUsage(AudioAttributes.USAGE_MEDIA)
                    .build()
            }
        } else {
            null
        }
        val audioFormat = AudioFormat.Builder()
            .setEncoding(AudioFormat.ENCODING_PCM_16BIT)
            .setSampleRate(SAMPLE_RATE)
            .setChannelMask(MMKVUtils.channelAudioCurrent)
            .build()
        val builder = AudioRecord.Builder()
            .setAudioFormat(audioFormat)
            .setBufferSizeInBytes(
                AudioRecord.getMinBufferSize(
                    SAMPLE_RATE,
                    MMKVUtils.channelAudioCurrent,
                    AudioFormat.ENCODING_PCM_16BIT
                )
            )

        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q)
            config?.let { builder.setAudioPlaybackCaptureConfig(config) }
        if (context.hasRecordPermission()) {
            internalRecord = builder.build()
        }
    }

    private fun prepareEncoder() {
        // setup audio encoder
        val audioEncoderFormat = MediaFormat.createAudioFormat(
            MediaFormat.MIMETYPE_AUDIO_AAC,
            SAMPLE_RATE,
            MMKVUtils.channelAudioCurrent
        )
        audioEncoderFormat.setInteger(MediaFormat.KEY_BIT_RATE, 64 * 1024) // 64Kbps
        audioEncoderFormat.setInteger(
            MediaFormat.KEY_AAC_PROFILE,
            MediaCodecInfo.CodecProfileLevel.AACObjectLC
        )
        audioEncoderFormat.setInteger(MediaFormat.KEY_MAX_INPUT_SIZE, 192000)
        codec = MediaCodec.createEncoderByType(MediaFormat.MIMETYPE_AUDIO_AAC)
        if (allowCallback) {
            codec?.setCallback(audioEncoderCallback, handler)
        }
        codec?.configure(audioEncoderFormat, null, null, MediaCodec.CONFIGURE_FLAG_ENCODE)
    }

    override fun startRecording() {
        runCatching {
            if (context.hasRecordPermission()) {
                codec?.start()
                internalRecord?.startRecording()
                voiceRecord?.startRecording()
            }
        }.onFailure {
            it.printStackTrace()
            stopRecording()
        }
    }

    private val audioEncoderCallback = object : MediaCodec.Callback() {
        override fun onInputBufferAvailable(codec: MediaCodec, inputBufferId: Int) {
            runCatching {
                val inputBuffer = codec.getInputBuffer(inputBufferId)

                val internalData = ShortArray(bufferSize / 2)
                val voiceData = ShortArray(bufferSize / 2)

                internalRecord?.read(internalData, 0, internalData.size)
                voiceRecord?.read(voiceData, 0, voiceData.size)

                // Mix the audio data
                val mixData = mixAudio(voiceData, internalData)

                // Convert short array to byte buffer
                inputBuffer?.clear()
                val byteBuffer = ByteBuffer.allocate(mixData.size * 2)
                byteBuffer.order(ByteOrder.nativeOrder())
                byteBuffer.asShortBuffer().put(mixData)

                inputBuffer?.put(byteBuffer)
                codec.queueInputBuffer(
                    inputBufferId,
                    0,
                    byteBuffer.position(),
                    System.nanoTime() / 1000,
                    0
                )
            }
        }

        override fun onOutputBufferAvailable(
            codec: MediaCodec,
            outputBufferId: Int,
            bufferInfo: MediaCodec.BufferInfo
        ) {
            runCatching {
                if (wasPaused) {
                    if(pauseStartTime == 0L){
                        pauseStartTime = bufferInfo.presentationTimeUs
                    }
                    codec.releaseOutputBuffer(outputBufferId, false)
                    return
                }
                // When resuming recording, subtract the time from pause to the present time
                if (totalPausedTime < bufferInfo.presentationTimeUs){
                    bufferInfo.presentationTimeUs -= totalPausedTime
                }

                val outputBuffer = codec.getOutputBuffer(outputBufferId)

                if (bufferInfo.flags and MediaCodec.BUFFER_FLAG_CODEC_CONFIG != 0) {
                    bufferInfo.size = 0
                }

                if (bufferInfo.size != 0) {
                    outputBuffer?.let {
                        val encodedData = ByteArray(bufferInfo.size)
                        outputBuffer.get(encodedData)
                        onEventCodecCallback?.onOutputBufferAvailable(it, bufferInfo)
                    }
                }
                codec.releaseOutputBuffer(outputBufferId, false)
            }
        }

        override fun onError(
            codec: MediaCodec,
            e: MediaCodec.CodecException
        ) {
            Log.e("TAGGGGG", "MediaCodec " + codec.name + " onError:", e)
        }

        override fun onOutputFormatChanged(
            codec: MediaCodec,
            format: MediaFormat
        ) {
            Log.d("TAGGGGG", "Output Format changed audio")
            onEventCodecCallback?.onOutputFormatChanged(format)
        }
    }

    fun mixAudio(micData: ShortArray, internalData: ShortArray): ShortArray {
        val mixedData = ShortArray(bufferSize / 2)
        for (i in internalData.indices) {
            val mixedSample = (micData[i].toInt() + internalData[i].toInt()) / 2
            mixedData[i] = mixedSample.toShort()
        }
        return mixedData
    }

    fun onPause() {
        voiceRecord?.stop()
        internalRecord?.stop()
        pauseStartTime = 0
        this.wasPaused = true

    }

    fun onResume(){
        voiceRecord?.startRecording()
        internalRecord?.startRecording()
        totalPausedTime += (System.nanoTime() / 1000 - pauseStartTime)
        this.wasPaused = false
    }


    override fun stopRecording() {
        internalRecord?.stop()
        voiceRecord?.stop()
        internalRecord?.release()
        voiceRecord?.release()
        internalRecord = null
        voiceRecord = null
        release()
    }

    companion object {
        const val SAMPLE_RATE = 44100
    }

    interface IOnEventCodecCallback {
        fun onOutputBufferAvailable(outputBuffer: ByteBuffer, bufferInfo: MediaCodec.BufferInfo)
        fun onOutputFormatChanged(mediaFormat: MediaFormat)
    }

}