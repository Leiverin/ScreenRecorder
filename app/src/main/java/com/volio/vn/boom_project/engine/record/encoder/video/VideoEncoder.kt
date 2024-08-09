package com.volio.vn.boom_project.engine.record.encoder.video

import android.media.MediaCodec
import android.media.MediaCodecInfo
import android.media.MediaFormat
import android.media.projection.MediaProjection
import android.os.Handler
import android.util.Log
import android.util.Size
import android.view.Surface
import com.volio.vn.boom_project.engine.record.StateRecord
import com.volio.vn.boom_project.engine.record.encoder.MediaEncoder
import com.volio.vn.boom_project.extension.isUpsideDownCake
import com.volio.vn.boom_project.utils.Constants
import com.volio.vn.boom_project.utils.SizeEncoderUtils
import com.volio.vn.boom_project.utils.mmkv.MMKVUtils
import java.io.IOException
import java.nio.ByteBuffer

class VideoEncoder: MediaEncoder() {
    var surface: Surface? = null
    private var size: Size = Size(720, 1492)
    var onCodecCallback: IOnCodecCallback? = null
    private var allowCallback = true

    fun setAllowCallback(allowCallback: Boolean){
        this.allowCallback = allowCallback
    }

    override fun prepare(projection: MediaProjection?) {
        val size = SizeEncoderUtils.getSizeSupport(size)
        val mWidth = size?.width ?: 720
        val mHeight = size?.height ?: 1492
        val frameRate = size?.frameRate ?: MMKVUtils.fps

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
        // Create instance MediaCodec and config it, take Surface to record
        try {
            codec = MediaCodec.createEncoderByType(MediaFormat.MIMETYPE_VIDEO_AVC)
            codec?.configure(format, null, null, MediaCodec.CONFIGURE_FLAG_ENCODE)
            surface = codec?.createInputSurface()
            codec?.setCallback(encoderCallback)
            codec?.start()
        } catch (e: IOException) {
            release()
        }
    }

    private fun calBitrate(mWidth: Int, mHeight: Int, frameRate: Int): Int{
        val bitrate = if(MMKVUtils.bitRate != 0) (mWidth * mHeight * frameRate * Constants.bppForH264).toInt() else MMKVUtils.bitRate
        Log.i("TAGGGGGG", String.format("bitrate=%5.2f[Mbps]", bitrate / 1024f / 1024f))
        return bitrate
    }

    private val encoderCallback = object : MediaCodec.Callback() {
        override fun onInputBufferAvailable(codec: MediaCodec, index: Int) {
            Log.d("TAGGGGG", "Input Buffer Avail")
        }

        override fun onOutputBufferAvailable(
            codec: MediaCodec,
            index: Int,
            info: MediaCodec.BufferInfo
        ) {
            Log.d("TAGGGGG", "onOutputBufferAvailable: $index")
            val encodedData = codec.getOutputBuffer(index)
                ?: throw RuntimeException("couldn't fetch buffer at index $index")

            if ((info.flags and MediaCodec.BUFFER_FLAG_CODEC_CONFIG) != 0) {
                info.size = 0
            }

            if (info.size != 0) {
                encodedData.position(info.offset)
                encodedData.limit(info.offset + info.size)
                onCodecCallback?.onOutputBufferAvailable(encodedData, info)
//                    mediaMuxer?.writeSampleData(videoTrack, encodedData, info)
            }

            codec.releaseOutputBuffer(index, false)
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
//            if (trackIndex >= 0) {
//                throw RuntimeException("format changed twice")
//            }
//            trackIndex = mediaMuxer?.addTrack(format) ?: -1
//            if (!muxerStarted && videoTrack >= 0) {
//                mediaMuxer?.start()
//                muxerStarted = true
//            }
            onCodecCallback?.onOutputFormatChanged(format)
        }
    }

    override fun startRecording() {
        runCatching {
            codec?.start()
        }.onFailure {
            stopRecording()
        }
    }

    override fun stopRecording() {
        release()
        surface?.release()
        surface = null
    }

    interface IOnCodecCallback{
        fun onOutputBufferAvailable(outputBuffer: ByteBuffer, bufferInfo: MediaCodec.BufferInfo)
        fun onOutputFormatChanged(mediaFormat: MediaFormat)
    }
}