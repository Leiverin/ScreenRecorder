package com.volio.vn.boom_project.ui.media.videos.video_edit

import android.content.Context
import android.util.AttributeSet
import android.view.LayoutInflater
import android.widget.FrameLayout
import com.android.example.baseprojecthd.utils.exo.CurrentPositionCallback
import com.android.example.baseprojecthd.utils.exo.ExoPlayer
import com.volio.vn.boom_project.databinding.LayoutEditVideoBinding
import com.volio.vn.boom_project.ui.gone
import com.volio.vn.boom_project.ui.visible
import com.volio.vn.boom_project.utils.exo_player.VideoCutterView
import com.volio.vn.common.utils.setPreventDoubleClick

class EditVideoView @JvmOverloads constructor(
    context: Context, attrs: AttributeSet? = null, defStyleAttr: Int = 0
) : FrameLayout(context, attrs, defStyleAttr) {
    var binding: LayoutEditVideoBinding =
        LayoutEditVideoBinding.inflate(LayoutInflater.from(context), this, true)

    private val onPositionExoChangedListener by lazy {
        object : CurrentPositionCallback {
            override fun onCurrentPositionChanged(duration: Long) {
                binding.cutterView.setProgressTime(duration)
            }
        }
    }

    private val exoPlayer by lazy {
        this.let {
            ExoPlayer(
                context = context,
                timeDelayUpdateMs = 500,
                isPlayWhenReady = false,
            ).apply {
                registerCurrentPositionChanged(onPositionExoChangedListener)
                setPreview(binding.playerView)
            }
        }
    }

    init {
        initExoPlayer()
    }

    private fun initExoPlayer() {
        binding.playerView.setPreventDoubleClick {
            if (exoPlayer.isPlaying()) {
                pauseVideo(true)
            } else {
                playVideo()
            }
        }
        binding.tvMute.setPreventDoubleClick {
            setMute(true)
        }
        binding.tvUnMute.setPreventDoubleClick {
            setMute(false)
        }
        binding.cutterView.setListener(object : VideoCutterView.Listener {
            override fun onChangeStartTime(time: Long, isStopTouch: Boolean) {
                if (isStopTouch) {
                    playVideo()
                } else {
                    pauseVideo(true)
                }
            }

            override fun onChangeEndTime(time: Long, isStopTouch: Boolean) {
                if (isStopTouch) {
                    playVideo()
                } else {
                    pauseVideo(true)
                }
            }

            override fun onChangeProgressTime(time: Long, isStopTouch: Boolean) {
                exoPlayer.onSeekChanged(time)
                if (isStopTouch) {
                    playVideo()
                } else {
                    pauseVideo(true)
                }
            }
        })
    }

    fun setPath(path: String, isMute: Boolean) {
        exoPlayer.setSingleSongPath(path, isPlayWhenReady = true, isRepeat = true)
        setMute(isMute)
        binding.cutterView.setData(path)
    }

    fun releaseExo() {
        exoPlayer.unregisterCurrentPositionChanged(onPositionExoChangedListener)
        exoPlayer.release()
    }

    fun playVideo() {
        exoPlayer.onPlay()
        binding.ivPlay.gone(true)
    }

    fun pauseVideo(isHide: Boolean) {
        exoPlayer.onPause()
        binding.ivPlay.visible(!isHide)
    }

    fun setMute(isMute: Boolean) {
        binding.tvMute.visible(isMute)
        binding.tvUnMute.gone(isMute)
        exoPlayer.setVolume(if (isMute) 1f else 0f)
    }

}