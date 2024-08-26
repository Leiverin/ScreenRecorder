package com.volio.vn.boom_project.engine.record.encoder.audio

import android.annotation.SuppressLint
import android.content.Context
import android.media.AudioFormat
import android.media.AudioRecord
import android.media.MediaCodec
import android.media.MediaCodecInfo
import android.media.MediaFormat
import android.media.MediaRecorder
import android.media.projection.MediaProjection
import android.os.Handler
import android.util.Log
import com.volio.vn.boom_project.engine.record.encoder.MediaEncoder
import com.volio.vn.boom_project.engine.record.encoder.audio.AudioCaptureEncoder.Companion.SAMPLE_RATE
import com.volio.vn.boom_project.extension.hasRecordPermission
import com.volio.vn.boom_project.utils.mmkv.MMKVUtils
import java.nio.ByteBuffer

class AudioMicEncoder(
    private val context: Context
): MediaEncoder() {

    val bufferSize = AudioRecord.getMinBufferSize(SAMPLE_RATE, MMKVUtils.channelAudioCurrent, AudioFormat.ENCODING_PCM_16BIT)
    private var audioRecord: AudioRecord? = null
    private var handler: Handler? = null

    var onEventAudioMicCodecCallback: IOnEventAudioMicCodecCallback? = null

    override fun prepare(projection: MediaProjection?, handler: Handler) {
        this.handler = handler
        if (MMKVUtils.voiceVolume > 0){
            prepareRecorder()
            prepareEncoder()
        }
    }

    @SuppressLint("MissingPermission")
    private fun prepareRecorder() {
        audioRecord = AudioRecord.Builder()
            .setAudioSource(MediaRecorder.AudioSource.MIC)
            .setAudioFormat(AudioFormat.Builder()
                .setSampleRate(SAMPLE_RATE)
                .setEncoding(AudioFormat.ENCODING_PCM_16BIT)
                .setChannelMask(MMKVUtils.channelAudioCurrent)
                .build())
            .setBufferSizeInBytes(bufferSize)
            .build()
    }

    private fun prepareEncoder() {
        // setup audio encoder
        val audioEncoderFormat = MediaFormat.createAudioFormat(MediaFormat.MIMETYPE_AUDIO_AAC, SAMPLE_RATE, MMKVUtils.channelAudioCurrent)
        audioEncoderFormat.setInteger(MediaFormat.KEY_BIT_RATE, 64 * 1024) // 64Kbps
        audioEncoderFormat.setInteger(MediaFormat.KEY_AAC_PROFILE, MediaCodecInfo.CodecProfileLevel.AACObjectLC)
        audioEncoderFormat.setInteger(MediaFormat.KEY_MAX_INPUT_SIZE, 192000)

        codec = MediaCodec.createEncoderByType(MediaFormat.MIMETYPE_AUDIO_AAC)

        if (allowCallback){
            codec?.setCallback(audioEncoderCallback, handler)
        }
        codec?.configure(audioEncoderFormat, null, null, MediaCodec.CONFIGURE_FLAG_ENCODE)
    }

    private val audioEncoderCallback = object : MediaCodec.Callback() {
        override fun onInputBufferAvailable(codec: MediaCodec, inputBufferId: Int) {

            val inputBuffer = codec.getInputBuffer(inputBufferId)
            inputBuffer?.clear()

            val audioData = ShortArray(bufferSize / 2)
            val readBytes = audioRecord?.read(audioData, 0, audioData.size)
            readBytes?.let {
                if (readBytes > 0) {
                    inputBuffer?.asShortBuffer()?.put(audioData)
                    codec.queueInputBuffer(inputBufferId, 0, readBytes * 2, System.nanoTime() / 1000, 0)
                    Log.d("TAGGGG", "Bytes readed: $readBytes")
                }
            }
        }

        override fun onOutputBufferAvailable(
            codec: MediaCodec,
            outputBufferId: Int,
            bufferInfo: MediaCodec.BufferInfo
        ) {
            val outputBuffer = codec.getOutputBuffer(outputBufferId)

            if (bufferInfo.flags and MediaCodec.BUFFER_FLAG_CODEC_CONFIG != 0) {
                bufferInfo.size = 0
            }

            if (bufferInfo.size != 0) {
                outputBuffer?.let {
                    onEventAudioMicCodecCallback?.onOutputBufferAvailable(it, bufferInfo)
                }
            }
            codec.releaseOutputBuffer(outputBufferId, false)
        }

        override fun onError(
            codec: MediaCodec,
            e: MediaCodec.CodecException
        ) {
            Log.e("TAGGGG", "MediaCodec " + codec.name + " onError:", e)
        }

        override fun onOutputFormatChanged(
            codec: MediaCodec,
            format: MediaFormat
        ) {
            Log.d("TAGGGG", "Output Format changed audio")
            onEventAudioMicCodecCallback?.onOutputFormatChanged(format)
        }
    }

    override fun startRecording() {
        runCatching {
            if (context.hasRecordPermission()){
                codec?.start()
                audioRecord?.startRecording()
            }
        }.onFailure {
            it.printStackTrace()
            stopRecording()
        }
    }

    override fun stopRecording() {
        audioRecord?.stop()
        audioRecord?.release()
        audioRecord = null
        release()
    }

    interface IOnEventAudioMicCodecCallback{
        fun onOutputBufferAvailable(buffer: ByteBuffer, bufferInfo: MediaCodec.BufferInfo)
        fun onOutputFormatChanged(mediaFormat: MediaFormat)
    }
}