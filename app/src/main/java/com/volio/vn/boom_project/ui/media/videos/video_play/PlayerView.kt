@file:Suppress("DEPRECATION")

package com.volio.vn.boom_project.ui.media.videos.video_play

import android.content.Context
import android.os.Handler
import android.util.AttributeSet
import android.view.LayoutInflater
import android.widget.FrameLayout
import android.widget.SeekBar
import androidx.core.view.isVisible
import com.android.example.baseprojecthd.utils.exo.CurrentPositionCallback
import com.android.example.baseprojecthd.utils.exo.ExoPlayer
import com.google.android.exoplayer2.Player
import com.volio.vn.boom_project.R
import com.volio.vn.boom_project.databinding.LayoutVideoViewBinding
import com.volio.vn.boom_project.ui.gone
import com.volio.vn.boom_project.ui.loadImage
import com.volio.vn.boom_project.ui.visible
import com.volio.vn.boom_project.utils.getClock
import com.volio.vn.common.utils.setPreventDoubleClick

class PlayerView @JvmOverloads constructor(
    context: Context, attrs: AttributeSet? = null, defStyleAttr: Int = 0
) : FrameLayout(context, attrs, defStyleAttr) {
    var binding: LayoutVideoViewBinding =
        LayoutVideoViewBinding.inflate(LayoutInflater.from(context), this, true)
    private val onPositionExoChangedListener by lazy {
        object : CurrentPositionCallback {
            override fun onCurrentPositionChanged(duration: Long) {
                binding.seekbar.progress = duration.toInt()
                binding.tvCurrTime.text = getClock(duration)
            }
        }
    }
    val controllHandler = Handler()
    val controllRunable = Runnable {
        binding.layoutControll.gone(true)
    }

    private val exoPlayer by lazy {
        this.let {
            ExoPlayer(
                context = context,
                timeDelayUpdateMs = 500,
                isPlayWhenReady = false,
                playerCallback = object : Player.Listener {
                    override fun onPlaybackStateChanged(playbackState: Int) {
                        super.onPlaybackStateChanged(playbackState)
                        when (playbackState) {
                            Player.STATE_READY -> {
                                setDuration()
                            }

                            else -> {}
                        }
                    }
                }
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
        binding.bgControll.loadImage(drawableRes = R.drawable.bg_controll_exo_player)
        binding.playerView.setPreventDoubleClick {
            if (binding.layoutControll.isVisible) {
                binding.layoutControll.gone(true)
                binding.ivPlayControll.gone(true)
                controllHandler.removeCallbacks(controllRunable)
            } else {
                binding.layoutControll.visible(true)
                binding.ivPlayControll.visible(true)
                resetControllTimer()
            }
        }
        binding.ivPlayControll.setPreventDoubleClick {
            resetControllTimer()
            if (exoPlayer.isPlaying()) {
                pauseVideo()
            } else {
                playVideo()
            }
        }
        binding.seekbar.setOnSeekBarChangeListener(object : SeekBar.OnSeekBarChangeListener {
            override fun onProgressChanged(seekBar: SeekBar?, progress: Int, fromUser: Boolean) {}
            override fun onStartTrackingTouch(seekBar: SeekBar?) {
                controllHandler.removeCallbacks(controllRunable)
            }

            override fun onStopTrackingTouch(seekBar: SeekBar?) {
                exoPlayer.onSeekChanged(binding.seekbar.progress.toLong())
                resetControllTimer()
            }
        })
    }

    fun setPath(path: String?) {
        path?.let {
            exoPlayer.setSingleSongPath(path, isPlayWhenReady = true, isRepeat = true)
        }
    }

    fun setDuration() {
        val duration = exoPlayer.getDuration()
        binding.seekbar.max = duration.toInt()
        binding.seekbar.progress = 0
        binding.tvCurrTime.text = getClock(0)
        binding.tvTotalTime.text = getClock(duration)
    }

    fun release() {
        exoPlayer.unregisterCurrentPositionChanged(onPositionExoChangedListener)
        exoPlayer.release()
    }

    private fun playVideo() {
        exoPlayer.onPlay()
        binding.ivPlayControll.loadImage(drawableRes = R.drawable.ic_pause)
    }

    private fun pauseVideo() {
        exoPlayer.onPause()
        binding.ivPlayControll.loadImage(drawableRes = R.drawable.ic_play)
    }

    fun resetControllTimer() {
        controllHandler.removeCallbacks(controllRunable)
        controllHandler.postDelayed(controllRunable, 3000)
    }

}