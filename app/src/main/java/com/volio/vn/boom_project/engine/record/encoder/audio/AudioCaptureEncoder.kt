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
import android.media.projection.MediaProjection
import android.os.Build
import android.util.Log
import com.volio.vn.boom_project.engine.record.encoder.MediaEncoder
import com.volio.vn.boom_project.extension.hasRecordPermission
import com.volio.vn.boom_project.utils.mmkv.MMKVUtils
import java.nio.ByteBuffer

class AudioCaptureEncoder(
    private val context: Context
): MediaEncoder() {

    val bufferSize = AudioRecord.getMinBufferSize(44100, MMKVUtils.channelAudioCurrent, AudioFormat.ENCODING_PCM_16BIT)
    private var audioRecord: AudioRecord? = null
    var onEventCodecCallback: IOnEventCodecCallback? = null

    override fun prepare(projection: MediaProjection?) {
        if (MMKVUtils.appVolume > 0){
            prepareRecorder(projection)
            prepareEncoder()
        }
    }

    @SuppressLint("MissingPermission")
    private fun prepareRecorder(projection: MediaProjection?){
        // Configure audio record
        val config = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
            projection?.let {
                AudioPlaybackCaptureConfiguration.Builder(it)
                    .addMatchingUsage(AudioAttributes.USAGE_MEDIA)
                    .build()
            }
        } else { null }
        val audioFormat = AudioFormat.Builder()
            .setEncoding(AudioFormat.ENCODING_PCM_16BIT)
            .setSampleRate(SAMPLE_RATE)
            .setChannelMask(MMKVUtils.channelAudioCurrent)
            .build()
        val builder = AudioRecord.Builder()
            .setAudioFormat(audioFormat)
            .setBufferSizeInBytes(AudioRecord.getMinBufferSize(SAMPLE_RATE, MMKVUtils.channelAudioCurrent, AudioFormat.ENCODING_PCM_16BIT))

        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q)
            config?.let { builder.setAudioPlaybackCaptureConfig(config) }
        if (context.hasRecordPermission()){
            audioRecord = builder.build()
        }
    }

    private fun prepareEncoder(){
        // setup audio encoder
        val audioEncoderFormat = MediaFormat.createAudioFormat(MediaFormat.MIMETYPE_AUDIO_AAC, SAMPLE_RATE, MMKVUtils.channelAudioCurrent)
        audioEncoderFormat.setInteger(MediaFormat.KEY_BIT_RATE, 64 * 1024) // 64Kbps
        audioEncoderFormat.setInteger(MediaFormat.KEY_AAC_PROFILE, MediaCodecInfo.CodecProfileLevel.AACObjectLC)
        audioEncoderFormat.setInteger(MediaFormat.KEY_MAX_INPUT_SIZE, 192000)
        codec = MediaCodec.createEncoderByType(MediaFormat.MIMETYPE_AUDIO_AAC)
        if (allowCallback){
            codec?.setCallback(audioEncoderCallback)
        }
        codec?.configure(audioEncoderFormat, null, null, MediaCodec.CONFIGURE_FLAG_ENCODE)
    }

    override fun startRecording() {
        runCatching {
            codec?.start()
            audioRecord?.startRecording()
        }.onFailure {
            stopRecording()
        }
    }

    fun adjustVolume(audioData: ShortArray, volumeFactor: Float) {
        for (i in audioData.indices) {
            val adjustedSample = (audioData[i] * volumeFactor).toInt()
            audioData[i] = adjustedSample.coerceIn(Short.MIN_VALUE.toInt(), Short.MAX_VALUE.toInt()).toShort()
        }
    }

    private val audioEncoderCallback = object : MediaCodec.Callback() {
        override fun onInputBufferAvailable(codec: MediaCodec, inputBufferId: Int) {
            Log.d("asasas", "onInputBufferAvailable: ${inputBufferId}")
            val inputBuffer = codec.getInputBuffer(inputBufferId)
            inputBuffer?.clear()

            inputBuffer?.let {
                val readBytes = audioRecord?.read(inputBuffer, bufferSize)
                readBytes?.let {
                    if (readBytes > 0) {

                        codec.queueInputBuffer(inputBufferId, 0, readBytes, System.nanoTime() / 1000, 0)
                        Log.d("TAGGGGG", "Bytes readed: $readBytes")
                    }
                }
            }

        }

        override fun onOutputBufferAvailable(
            codec: MediaCodec,
            outputBufferId: Int,
            bufferInfo: MediaCodec.BufferInfo
        ) {
//            Log.d("TAGGGG", "onOutputBufferAvailable: ${codec.hashCode()}")
            Log.d("asasas", "onOutputBufferAvailable: ${outputBufferId}")
            val outputBuffer = codec.getOutputBuffer(outputBufferId)

            if (bufferInfo.flags and MediaCodec.BUFFER_FLAG_CODEC_CONFIG != 0) {
                bufferInfo.size = 0
            }

            if (bufferInfo.size != 0) {
                outputBuffer?.let {
                    onEventCodecCallback?.onOutputBufferAvailable(it, bufferInfo)
                }
            }
            codec.releaseOutputBuffer(outputBufferId, false)
            Log.d("TAGGGGG", "onOutputBufferAvailable: audio ${outputBuffer}")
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

    override fun stopRecording() {
        audioRecord?.stop()
        audioRecord?.release()
        audioRecord = null
        release()
    }

    companion object{
        const val SAMPLE_RATE = 44100
    }

    interface IOnEventCodecCallback{
        fun onOutputBufferAvailable(outputBuffer: ByteBuffer, bufferInfo: MediaCodec.BufferInfo)
        fun onOutputFormatChanged(mediaFormat: MediaFormat)
    }

}