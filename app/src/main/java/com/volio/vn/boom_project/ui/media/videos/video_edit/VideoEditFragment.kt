@file:Suppress("DEPRECATION")

package com.volio.vn.boom_project.ui.media.videos.video_edit

import androidx.fragment.app.viewModels
import androidx.navigation.fragment.navArgs
import com.android.example.baseprojecthd.utils.exo.CurrentPositionCallback
import com.android.example.baseprojecthd.utils.exo.ExoPlayer
import com.google.android.exoplayer2.Player.STATE_ENDED
import com.volio.vn.boom_project.R
import com.volio.vn.boom_project.base.BaseFragment
import com.volio.vn.boom_project.databinding.FragmentVideoEditBinding
import com.volio.vn.boom_project.ui.gone
import com.volio.vn.boom_project.ui.visible
import com.volio.vn.boom_project.utils.exo_player.VideoCutterView
import com.volio.vn.common.utils.setBackPressListener
import com.volio.vn.common.utils.setPreventDoubleClick
import dagger.hilt.android.AndroidEntryPoint

@AndroidEntryPoint
class VideoEditFragment : BaseFragment<FragmentVideoEditBinding, VideoEditNavigation>() {
    val viewModel: VideoEditViewModel by viewModels()

    private val onPositionExoChangedListener by lazy {
        object : CurrentPositionCallback {
            override fun onCurrentPositionChanged(duration: Long) {
                binding.cutterView.setProgressTime(duration)
                viewModel.endTime.value?.let {
                    if (it in 1..duration) {
                        seekToStart()
                    }
                }
            }
        }
    }

    private val exoPlayer by lazy {
        this.let {
            context?.let { it1 ->
                ExoPlayer(
                    context = it1,
                    timeDelayUpdateMs = 500,
                    isPlayWhenReady = true,
                    playerCallback = object : com.google.android.exoplayer2.Player.Listener {
                        override fun onPlaybackStateChanged(playbackState: Int) {
                            super.onPlaybackStateChanged(playbackState)
                            when (playbackState) {
                                STATE_ENDED -> {
                                    seekToStart()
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
    }

    private val args by navArgs<VideoEditFragmentArgs>()
    override val navigation = VideoEditNavigation(this)

    override fun getLayoutId() = R.layout.fragment_video_edit
    override fun initListener() {
        setBackPressListener(binding.ivBack) {
            navigation.popBackStack()
        }
        binding.playerView.setPreventDoubleClick {
            if (exoPlayer?.isPlaying() == true) {
                pauseVideo()
            } else {
                playVideo()
            }
        }
        binding.tvMute.setPreventDoubleClick {
            viewModel.isMute.postValue(true)
        }
        binding.tvUnMute.setPreventDoubleClick {
            viewModel.isMute.postValue(false)
        }
        binding.cutterView.setListener(object : VideoCutterView.Listener {
            override fun onChangeStartTime(time: Long, isStopTouch: Boolean) {
                viewModel.startTime.postValue(time)
                if (isStopTouch) {
                    playVideo()
                } else {
                    pauseVideo(true)
                }
            }

            override fun onChangeEndTime(time: Long, isStopTouch: Boolean) {
                viewModel.endTime.postValue(time)
                if (isStopTouch) {
                    playVideo()
                } else {
                    pauseVideo(true)
                }
            }

            override fun onChangeProgressTime(time: Long, isStopTouch: Boolean) {
                exoPlayer?.onSeekChanged(time)
                if (isStopTouch) {
                    playVideo()
                } else {
                    pauseVideo(true)
                }
            }
        })
    }

    override fun observersData() {
        viewModel.isMute.observe(viewLifecycleOwner) {
            setMute(it)
        }
    }

    override fun onViewReady() {
        viewModel.isMute.value?.let { setPath(args.mediaModel.path, it) }
    }

    override fun onDestroy() {
        super.onDestroy()
        releaseExo()
    }

    fun setPath(path: String, isMute: Boolean) {
        exoPlayer?.setSingleSongPath(path, isPlayWhenReady = true, isRepeat = false)
        setMute(isMute)
        binding.cutterView.setData(path)
    }

    fun releaseExo() {
        exoPlayer?.unregisterCurrentPositionChanged(onPositionExoChangedListener)
        exoPlayer?.release()
    }

    fun playVideo() {
        exoPlayer?.onPlay()
        binding.ivPlay.gone(true)
    }

    fun pauseVideo(isHide: Boolean = false) {
        exoPlayer?.onPause()
        binding.ivPlay.visible(!isHide)
    }

    fun setMute(isMute: Boolean) {
        binding.tvMute.gone(isMute)
        binding.tvUnMute.visible(isMute)
        exoPlayer?.setVolume(if (isMute) 0f else 1f)
    }

    fun seekToStart() {
        pauseVideo()
        viewModel.startTime.value?.let {
            exoPlayer?.onSeekChanged(it)
        }
    }

    override fun screenName(): String = ""
}
