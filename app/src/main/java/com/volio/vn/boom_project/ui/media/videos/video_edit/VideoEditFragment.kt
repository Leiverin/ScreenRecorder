@file:Suppress("DEPRECATION")

package com.volio.vn.boom_project.ui.media.videos.video_edit

import android.media.MediaScannerConnection
import android.widget.Toast
import androidx.fragment.app.viewModels
import androidx.media3.common.MediaItem
import androidx.media3.common.util.UnstableApi
import androidx.media3.transformer.Composition
import androidx.media3.transformer.EditedMediaItem
import androidx.media3.transformer.ExportException
import androidx.media3.transformer.ExportResult
import androidx.media3.transformer.Transformer
import androidx.navigation.fragment.navArgs
import com.android.example.baseprojecthd.utils.exo.CurrentPositionCallback
import com.android.example.baseprojecthd.utils.exo.ExoPlayer
import com.google.android.exoplayer2.Player.STATE_ENDED
import com.volio.vn.boom_project.R
import com.volio.vn.boom_project.base.BaseFragment
import com.volio.vn.boom_project.databinding.FragmentVideoEditBinding
import com.volio.vn.boom_project.extension.toast
import com.volio.vn.boom_project.ui.dialog.ConfirmVideoDialog
import com.volio.vn.boom_project.ui.gone
import com.volio.vn.boom_project.ui.visible
import com.volio.vn.boom_project.utils.Constants
import com.volio.vn.boom_project.utils.FileUtils
import com.volio.vn.boom_project.utils.FileUtils.getFolderSaved
import com.volio.vn.boom_project.utils.exo_player.VideoCutterView
import com.volio.vn.boom_project.utils.tracking.ScreenTracking
import com.volio.vn.common.utils.setBackPressListener
import com.volio.vn.common.utils.setPreventDoubleClick
import dagger.hilt.android.AndroidEntryPoint
import java.io.File
import java.io.IOException

@UnstableApi
@AndroidEntryPoint
class VideoEditFragment : BaseFragment<FragmentVideoEditBinding, VideoEditNavigation>(),
    Transformer.Listener {
    val viewModel: VideoEditViewModel by viewModels()
    private var isTouching = false
    private var path: String? = null
    private var transformer: Transformer? = null
    private var isStartDestination = false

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

    private val dialogConfirmVideo by lazy {
        ConfirmVideoDialog().apply {
            onEventPositive = {
                if (isStartDestination) {
                    navigation.navToHome()
                } else {
                    navigation.popBackStack()
                }
            }
        }
    }

    private var pathResult: String? = ""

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
            if (isTouching && !dialogConfirmVideo.isAdded && isAdded) {
                dialogConfirmVideo.show(childFragmentManager, this::class.java.name)
            } else {
                if (isStartDestination) {
                    navigation.navToHome()
                } else {
                    navigation.popBackStack()
                }
            }
        }
        binding.ivSave.setPreventDoubleClick {
            binding.ivSave.isEnabled = false
            transformVideo()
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
                isTouching = true
                viewModel.startTime.postValue(time)
                if (isStopTouch) {
                    playVideo()
                } else {
                    pauseVideo(true)
                }
            }

            override fun onChangeEndTime(time: Long, isStopTouch: Boolean) {
                isTouching = true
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

    private fun transformVideo() {
        transformer = with(Transformer.Builder(requireContext())) {
            addListener(this@VideoEditFragment)
            build()
        }
        val inputMediaItem = MediaItem.Builder().apply {
            setUri(path)
            setClippingConfiguration(
                MediaItem.ClippingConfiguration.Builder()
                    .setStartPositionMs(viewModel.startTime.value!!)
                    .setEndPositionMs(viewModel.endTime.value!!)
                    .build()
            )
        }.build()
        val editedMediaItem =
            EditedMediaItem.Builder(inputMediaItem).setRemoveAudio(viewModel.isMute.value ?: false)
        pathResult = createExternalFile().absolutePath
        pathResult?.let {
            transformer!!.start(editedMediaItem.build(), it)
        }
    }

    override fun observersData() {
        viewModel.isMute.observe(viewLifecycleOwner) {
            setMute(it)
        }
    }

    override fun onViewReady() {
        args.mediaModel?.let {
            this.path = it.path
        }
        // Data when MainActivity is deactivated
        arguments?.getString(Constants.EXTRA_PATH_TO_DETAIL)?.let {
            isStartDestination = true
            if (it != Constants.EMPTY) this.path = it
        }
        // Data when MainActivity is activated
        arguments?.getString(Constants.EXTRA_PATH_TO_EDIT)?.let {
            isStartDestination = true
            if (it != Constants.EMPTY) this.path = it
        }
        viewModel.isMute.value?.let { if (path != null) setPath(path!!, it) }
        loadNative(
            binding.layoutAds,
            "Admob_Native_GeneralID",
            R.layout.layout_native_small,
            screenName()
        )
    }

    override fun onDestroyView() {
        runCatching {
            releaseExo()
        }
        super.onDestroyView()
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

    @Throws(IOException::class)
    private fun createExternalFile(): File {
        val file = File(getFolderSaved(), "Edit_${System.currentTimeMillis()}.mp4")
        check(!(file.exists() && !file.delete())) { "Could not delete the previous transformer output file" }
        check(file.createNewFile()) { "Could not create the transformer output file" }
        return file
    }

    override fun onCompleted(composition: Composition, exportResult: ExportResult) {
        super.onCompleted(composition, exportResult)
        binding.ivSave.isEnabled = true
        showInter(space = "Admob_Interstitial_GeneralID", nextScreen = ScreenTracking.screenOptionsEditVideo) {
            pathResult?.let { path ->
                FileUtils.getInfoPath(context, path) { mediaModel ->
                    mediaModel?.let {
                        removeOldFile(this.path)
                        Toast.makeText(
                            context,
                            resources.getString(R.string.export_successfully),
                            Toast.LENGTH_SHORT
                        ).show()
                        navigation.navToPreview(it)
                    }
                }
            }
        }
    }

    private fun removeOldFile(path: String?) {
        if (isStartDestination) {
            path?.let {
                if (File(it).exists()) {
                    File(it).delete()
                    MediaScannerConnection.scanFile(context, arrayOf(it), null, null)
                }
            }
        }
    }


    override fun onError(
        composition: Composition,
        exportResult: ExportResult,
        exportException: ExportException
    ) {
        super.onError(composition, exportResult, exportException)
        binding.ivSave.isEnabled = true
        pathResult?.let {
            removeOldFile(it)
        }
        if (isStartDestination) {
            context?.toast("Unknown error occurred")
            navigation.navToHome()
        } else {
            context?.toast("Unknown error occurred")
            navigation.popBackStack()
        }
    }

    override fun screenName(): String = ScreenTracking.screenTrimVideo
}
