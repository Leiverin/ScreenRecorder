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
import android.media.MediaCodecList
import android.media.MediaFormat
import android.media.MediaRecorder
import android.media.audiofx.AcousticEchoCanceler
import android.media.audiofx.NoiseSuppressor
import android.media.projection.MediaProjection
import android.os.Build
import android.os.Handler
import android.os.HandlerThread
import android.util.Log
import com.volio.vn.boom_project.engine.record.encoder.MediaEncoder
import com.volio.vn.boom_project.extension.hasRecordPermission
import com.volio.vn.boom_project.utils.Constants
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

    private var totalPausedDurationUs = 0L
    private var prevOutputPTSUs = 0L
    private var offsetPTSUs = 0L
    private var startTimeNs = 0L
    private var isPaused: Boolean = false

    val internalData = ShortArray(bufferSize / 2)
    val voiceData = ShortArray(bufferSize / 2)

    override fun prepare(projection: MediaProjection?, handler: Handler) {
        this.handler = handler
        runCatching {
            if (isAllowedAppSound()) prepareRecorder(projection)
            if (isAllowedMicSound()) prepareVoiceRecorder()
            if (isAllowedMicSound() || isAllowedAppSound()) prepareEncoder()
        }.onFailure {
            it.printStackTrace()
            throw RuntimeException(Constants.ERROR_NOT_SUPPORT_AUDIO_ENCODER)
        }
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
        if (MMKVUtils.enableNoiseReduction) {
            voiceRecord?.let {
                // Remove echoes that occur during recordings
                if (AcousticEchoCanceler.isAvailable()) {
                    val echoCanceler = AcousticEchoCanceler.create(it.audioSessionId)
                    echoCanceler?.setEnabled(true)
                }

                // Reduce bg noise
                if (NoiseSuppressor.isAvailable()) {
                    val noiseSuppressor = NoiseSuppressor.create(it.audioSessionId)
                    noiseSuppressor?.setEnabled(true)
                }
            }

        }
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
        runCatching {
            codec = MediaCodec.createEncoderByType(MediaFormat.MIMETYPE_AUDIO_AAC)
            if (allowCallback) {
                codec?.setCallback(audioEncoderCallback, handler)
            }
            codec?.configure(audioEncoderFormat, null, null, MediaCodec.CONFIGURE_FLAG_ENCODE)
        }.onFailure {
            it.printStackTrace()
            throw RuntimeException(Constants.ERROR_NOT_SUPPORT_AUDIO_ENCODER)
        }
    }

    private fun isAacEncodingSupported(sampleRate: Int, channelCount: Int, bitRate: Int, profile: Int): Boolean {
        val codecList = MediaCodecList(MediaCodecList.ALL_CODECS)
        for (i in 0 until codecList.codecInfos.size) {
            val codecInfo = codecList.codecInfos[i]
            if (codecInfo.isEncoder) {
                val types = codecInfo.supportedTypes
                for (j in types.indices) {
                    if (types[j] == MediaFormat.MIMETYPE_AUDIO_AAC) {
                        val capabilities = codecInfo.getCapabilitiesForType(MediaFormat.MIMETYPE_AUDIO_AAC)
                        val audioCapabilities = capabilities.audioCapabilities
                        if (if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
                                audioCapabilities.supportedSampleRates.contains(sampleRate) &&
                                    audioCapabilities.inputChannelCountRanges.any { it.contains(channelCount) } &&
                                    audioCapabilities.bitrateRange.contains(bitRate) &&
                                    capabilities.profileLevels.any { it.profile == profile }
                            } else {
                                audioCapabilities.supportedSampleRates.contains(sampleRate) &&
                                audioCapabilities.bitrateRange.contains(bitRate) &&
                                capabilities.profileLevels.any { it.profile == profile }
                            }
                        ) {
                            return true
                        }
                    }
                }
            }
        }
        return false
    }

    override fun startRecording() {
        runCatching {
            if (context.hasRecordPermission()) {
                codec?.start()
                internalRecord?.startRecording()
                voiceRecord?.startRecording()
                startTimeNs = System.nanoTime()
            }
        }.onFailure {
            throw RuntimeException("Failed to start recording video")
//            it.printStackTrace()
//            stopRecording()
        }
    }

    private val audioEncoderCallback = object : MediaCodec.Callback() {
        override fun onInputBufferAvailable(codec: MediaCodec, inputBufferId: Int) {
            runCatching {
                if (isPaused) {
                    return // Don't feed data while paused
                }
                val inputBuffer = codec.getInputBuffer(inputBufferId)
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

                val presentationTime = calculatePresentationTime()
                codec.queueInputBuffer(
                    inputBufferId,
                    0,
                    byteBuffer.position(),
                    presentationTime,
                    0
                )
            }
        }

        override fun onOutputBufferAvailable(
            codec: MediaCodec,
            outputBufferId: Int,
            info: MediaCodec.BufferInfo
        ) {
            runCatching {
                if (isPaused) {
                    codec.releaseOutputBuffer(outputBufferId, false)
                    return
                }
                val outputBuffer = codec.getOutputBuffer(outputBufferId)

                if (info.flags and MediaCodec.BUFFER_FLAG_CODEC_CONFIG != 0) {
                    info.size = 0
                }

                if (info.size != 0) {
                    outputBuffer?.let {
                        val encodedData = ByteArray(info.size)
                        outputBuffer.get(encodedData)
                        outputBuffer.position(info.offset)
                        outputBuffer.limit(info.offset + info.size)

                        val elapsedTimeSeconds =
                            (info.presentationTimeUs * 1000 - startTimeNs) / 1000000000L
                        onEventCodecCallback?.onOutputBufferAvailable(it, info, elapsedTimeSeconds)
                        prevOutputPTSUs = info.presentationTimeUs
                    }
                }
                codec.releaseOutputBuffer(outputBufferId, false)
            }
        }

        override fun onError(
            codec: MediaCodec,
            e: MediaCodec.CodecException
        ) {
//            Log.e("TAGGGGG", "MediaCodec " + codec.name + " onError:", e)
        }

        override fun onOutputFormatChanged(
            codec: MediaCodec,
            format: MediaFormat
        ) {
            onEventCodecCallback?.onOutputFormatChanged(format)
        }
    }

    fun mixAudio(micData: ShortArray, internalData: ShortArray): ShortArray {

        adjustVolume(internalData, (MMKVUtils.appVolume * 2) / 100)
        val internalAudioBytes = ByteBuffer.allocate(internalData.size * 2)
        internalAudioBytes.asShortBuffer().put(internalData)
        internalAudioBytes.rewind()

        adjustVolume(micData, MMKVUtils.voiceVolume / 100)
        val micAudioBytes = ByteBuffer.allocate(micData.size * 2)
        micAudioBytes.asShortBuffer().put(micData)
        micAudioBytes.rewind()

        val mixedData = ShortArray(bufferSize / 2)
        for (i in internalData.indices) {
            mixedData[i] = ((micData[i] + internalData[i]) / 2).toShort()
        }

        return mixedData
    }

    private fun adjustVolume(audioData: ShortArray, gain: Float) {
        for (i in audioData.indices) {
            val adjustedSample = (audioData[i] * gain).toInt()
            audioData[i] =
                adjustedSample.coerceIn(Short.MIN_VALUE.toInt(), Short.MAX_VALUE.toInt()).toShort()
        }
    }

    fun onPause() {
        isPaused = true
    }

    fun onResume() {
        codec?.flush()
        codec?.start()
        isPaused = false
        totalPausedDurationUs += (System.nanoTime() / 1000 - prevOutputPTSUs)
    }

    private fun calculatePresentationTime(): Long {
        var result = (System.nanoTime() / 1000) - totalPausedDurationUs
        if (result < prevOutputPTSUs) {
            val offset = prevOutputPTSUs - result
            offsetPTSUs -= offset
            result += offset
        }
        return result
    }

    override fun stopRecording() {
        totalPausedDurationUs = 0L
        prevOutputPTSUs = 0L
        offsetPTSUs = 0L
        startTimeNs = 0L
        isPaused = false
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
        fun onOutputBufferAvailable(
            outputBuffer: ByteBuffer,
            bufferInfo: MediaCodec.BufferInfo,
            elapsedTimeSeconds: Long
        )

        fun onOutputFormatChanged(mediaFormat: MediaFormat)
    }

}