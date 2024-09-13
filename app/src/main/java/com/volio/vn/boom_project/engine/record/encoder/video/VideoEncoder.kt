package com.volio.vn.boom_project.engine.record.encoder.video

import android.content.Context
import android.graphics.PixelFormat
import android.graphics.SurfaceTexture
import android.media.CamcorderProfile
import android.media.ImageReader
import android.media.MediaCodec
import android.media.MediaCodecInfo
import android.media.MediaFormat
import android.media.projection.MediaProjection
import android.os.Bundle
import android.os.Handler
import android.util.DisplayMetrics
import android.util.Log
import android.util.Size
import android.view.Display
import android.view.Surface
import com.volio.vn.boom_project.data.model.Orientation
import com.volio.vn.boom_project.engine.record.RecordManager
import com.volio.vn.boom_project.engine.record.encoder.MediaEncoder
import com.volio.vn.boom_project.extension.displayManager
import com.volio.vn.boom_project.extension.windowManager
import com.volio.vn.boom_project.utils.Constants
import com.volio.vn.boom_project.utils.SizeEncoderUtils
import com.volio.vn.boom_project.utils.mmkv.MMKVUtils
import java.io.IOException
import java.nio.ByteBuffer

class VideoEncoder(
    val context: Context
) : MediaEncoder() {

    var surface: Surface? = null
    var onCodecCallback: IOnCodecCallback? = null
    private var totalPausedTime: Long = 0
    private var pauseStartTime: Long = 0
    private var startTimeNs = 0L

    var imageCapture: ImageReader? = null
    var captureSurface: Surface? = null

    override fun prepare(projection: MediaProjection?, handler: Handler) {
//        surface = MediaCodec.createPersistentInputSurface()
        val frameRate = MMKVUtils.fpsCurrent
        val scaleByResolution = scaleByResolution()
        val display = context.displayManager.getDisplay(Display.DEFAULT_DISPLAY)
        val metrics = DisplayMetrics()
        display.getRealMetrics(metrics)

        val size = SizeEncoderUtils.getSizeSupport(Size(metrics.widthPixels, metrics.heightPixels))
        val mWidth = if (MMKVUtils.orientation == Orientation.LANDSCAPE.ordinal) size?.height ?: 1280 else size?.width ?: 720
        val mHeight = if (MMKVUtils.orientation == Orientation.LANDSCAPE.ordinal) size?.width ?: 720 else size?.height ?: 1280

        imageCapture = ImageReader.newInstance(mWidth, mHeight, PixelFormat.RGBA_8888, 2)
        captureSurface = imageCapture?.surface

        // --------------------------------------------
//        surfaceTexture.setDefaultBufferSize(mWidth, mHeight)
//        mSurface = Surface(surfaceTexture)

        // Initial recording
        val format = MediaFormat.createVideoFormat(MediaFormat.MIMETYPE_VIDEO_AVC, mWidth, mHeight)
        format.setInteger(MediaFormat.KEY_COLOR_FORMAT, MediaCodecInfo.CodecCapabilities.COLOR_FormatSurface)
        format.setInteger(MediaFormat.KEY_BIT_RATE, calBitrate(mWidth, mHeight, frameRate)) // auto Mbps
        format.setInteger(MediaFormat.KEY_FRAME_RATE, frameRate) // fps
        format.setInteger(MediaFormat.KEY_CAPTURE_RATE, frameRate) // fps
        // Microsecond time for repeating current frame if no new frame is available
        format.setInteger(MediaFormat.KEY_REPEAT_PREVIOUS_FRAME_AFTER, 1000000 / frameRate)
        format.setInteger(MediaFormat.KEY_CHANNEL_COUNT, 1)
        format.setInteger(MediaFormat.KEY_I_FRAME_INTERVAL, 1)
        if (MMKVUtils.orientation == Orientation.LANDSCAPE.ordinal){
            format.setInteger(MediaFormat.KEY_ROTATION, 90)
        }

        // Create instance MediaCodec and config it, take Surface to record
        try {
            codec = MediaCodec.createEncoderByType(MediaFormat.MIMETYPE_VIDEO_AVC)
            // Surface
            codec?.configure(format, null, null, MediaCodec.CONFIGURE_FLAG_ENCODE)
            surface = codec?.createInputSurface()
            codec?.setCallback(encoderCallback, handler)
        } catch (e: IOException) {
            e.printStackTrace()
            release()
        }
    }

    fun calBitrate(mWidth: Int, mHeight: Int, frameRate: Int): Int {
        val bitrate =
            if (MMKVUtils.bitRate == 0) (mWidth * mHeight * frameRate * Constants.bppForH264).toInt() else MMKVUtils.bitRate
        Log.i("TAGGGGGG", String.format("bitrate=%5.2f[Mbps]", bitrate / 1024f / 1024f))
        return bitrate
    }

    private val encoderCallback = object : MediaCodec.Callback() {
        override fun onInputBufferAvailable(codec: MediaCodec, index: Int) {
        }

        override fun onOutputBufferAvailable(
            codec: MediaCodec,
            index: Int,
            info: MediaCodec.BufferInfo
        ) {
            runCatching {
                if (wasPaused) {
                    if (pauseStartTime == 0L){
                        pauseStartTime = info.presentationTimeUs
                    }
                    codec.releaseOutputBuffer(index, false)
                    return
                }
                if (totalPausedTime < info.presentationTimeUs){
                    info.presentationTimeUs -= totalPausedTime
                }
                val elapsedTimeSeconds = (info.presentationTimeUs * 1000 - startTimeNs) / 1000000000L
                onCodecCallback?.onElapsedTime(elapsedTimeSeconds)

                val encodedData = codec.getOutputBuffer(index)
                    ?: throw RuntimeException("couldn't fetch buffer at index $index")

                if ((info.flags and MediaCodec.BUFFER_FLAG_CODEC_CONFIG) != 0) {
                    info.size = 0
                }
                if (info.size != 0) {
                    encodedData.position(info.offset)
                    encodedData.limit(info.offset + info.size)
                    onCodecCallback?.onOutputBufferAvailable(encodedData, info)
                }

                codec.releaseOutputBuffer(index, false)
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
            onCodecCallback?.onOutputFormatChanged(format)
        }
    }



    override fun startRecording() {
        runCatching {
            codec?.start()
            startTimeNs = System.nanoTime()
        }.onFailure {
            throw RuntimeException("Failed to start recording video")
//            stopRecording()
        }
    }

    // Ensure that a keyframe is generated immediately after resuming the recording
    // This to helps decoder correctly interpret the subsequent frames, avoiding visual artifacts or glitches.

    // Bị nhiều khi pause, resume ở đây là do P-Frames phải dựa vào th I-Frames để generate ra frame tiếp theo
    // Mà P-Frames không nhận ra được thằng I-Frames trước đó của nó nên P-Frames không có đủ thông tin để xử lý khung hình nên sẽ bị vỡ
    private fun forceKeyFrame() {
        runCatching {
            val params = Bundle()
            params.putInt(MediaCodec.PARAMETER_KEY_REQUEST_SYNC_FRAME, 0)
            codec?.setParameters(params)
        }
    }

    fun onPause() {
        pauseStartTime = 0
        this.wasPaused = true
        forceKeyFrame()
    }

    fun onResume(){
        totalPausedTime += (System.nanoTime() / 1000 - pauseStartTime)
        this.wasPaused = false
        forceKeyFrame()
    }


    override fun stopRecording() {
        release()
        totalPausedTime = 0
        pauseStartTime = 0
        surface?.release()
        surface = null
    }

    interface IOnCodecCallback {
        fun onOutputBufferAvailable(outputBuffer: ByteBuffer, bufferInfo: MediaCodec.BufferInfo)
        fun onElapsedTime(elapsedTimeSeconds: Long)
        fun onOutputFormatChanged(mediaFormat: MediaFormat)
    }
}