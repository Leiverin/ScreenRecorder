package com.volio.vn.boom_project.ui.media.videos.video_preview

import android.app.Activity
import android.os.Bundle
import android.os.Handler
import android.os.Looper
import androidx.activity.result.contract.ActivityResultContracts
import androidx.fragment.app.viewModels
import androidx.navigation.fragment.navArgs
import com.volio.vn.boom_project.R
import com.volio.vn.boom_project.base.BaseFragment
import com.volio.vn.boom_project.databinding.FragmentVideoPreviewBinding
import com.volio.vn.boom_project.extension.getObjectParcelable
import com.volio.vn.boom_project.extension.shareVideoFile
import com.volio.vn.boom_project.extension.toast
import com.volio.vn.boom_project.ui.loadImage
import com.volio.vn.boom_project.utils.Constants
import com.volio.vn.boom_project.utils.FileUtils
import com.volio.vn.boom_project.utils.dialog.openDialogDelete
import com.volio.vn.boom_project.utils.dialog.openDialogInfo
import com.volio.vn.boom_project.utils.tracking.ScreenTracking
import com.volio.vn.common.utils.setBackPressListener
import com.volio.vn.common.utils.setPreventDoubleClick
import com.volio.vn.data.models.MediaModel
import dagger.hilt.android.AndroidEntryPoint

@AndroidEntryPoint
class VideoPreviewFragment : BaseFragment<FragmentVideoPreviewBinding, VideoPreviewNavigation>() {

    val viewModel: VideoPreviewViewModel by viewModels()
    private var mediaModel: MediaModel? = null
    private var fromMain = false

    private val args by navArgs<VideoPreviewFragmentArgs>()
    override val navigation = VideoPreviewNavigation(this)
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        if (args.mediaModel == null) {
            fromMain = true
            // Data when MainActivity is deactivated
            arguments?.getString(Constants.EXTRA_PATH_TO_DETAIL)?.let {
                fromMain = true
                FileUtils.getInfoPath(context, it) { mediaModel ->
                    this.mediaModel = mediaModel
                    viewModel.mediaModel.postValue(mediaModel)
                }
            }
            // Data when MainActivity is activated
            arguments?.getObjectParcelable<MediaModel>(Constants.EXTRA_MEDIA_MODEL_TO_PREVIEW)
                ?.let {
                    mediaModel = it
                }
        } else {
            mediaModel = args.mediaModel
        }
        viewModel.mediaModel.postValue(mediaModel)
    }

    private val launchIntent =
        registerForActivityResult(ActivityResultContracts.StartIntentSenderForResult()) {
            if (it.resultCode == Activity.RESULT_OK) {
                context?.toast(R.string.delete_successfully)
                Handler(Looper.getMainLooper()).postDelayed({
                    if (args.fromEdit || fromMain) {
                        navigation.navToHome()
                    } else {
                        navigation.popBackStack()
                    }
                }, 200)
            }
        }

    override fun getLayoutId() = R.layout.fragment_video_preview

    override fun initListener() {
        setBackPressListener(binding.ivBack) {
            if (args.fromEdit || fromMain) {
                navigation.navToHome()
            } else {
                navigation.popBackStack()
            }
        }
        binding.ivInfo.setPreventDoubleClick {
            viewModel.mediaModel.value?.let {
                dialogInfor?.openDialogInfo(it)
            }
        }
        binding.btnTrim.setPreventDoubleClick {
            navigation.navToEdit(mediaModel)
        }
        binding.btnDelete.setPreventDoubleClick {
            dialogDelete?.openDialogDelete(
                context?.getString(R.string.do_you_want_to_delete_this_video_this_action_cannot_be_undone)
                    ?: ""
            ) {
                mediaModel?.path?.let {
                    FileUtils.deleteFile(
                        context,
                        it,
                        launchIntent,
                        onSuccess = {
                            Handler(Looper.getMainLooper()).postDelayed({
                                if (args.fromEdit || fromMain) {
                                    navigation.navToHome()
                                } else {
                                    navigation.popBackStack()
                                }
                            }, 200)
                        },
                        onFailed = {})
                }
            }
        }
        binding.btnShare.setPreventDoubleClick {
            context?.let {
                viewModel.mediaModel.value?.let { media ->
                    it.shareVideoFile(it.packageName, media.path)
                }
            }
        }
        binding.ivPreview.setPreventDoubleClick {
            navigation.navToPlay(mediaModel)
        }
    }

    override fun observersData() {
        viewModel.mediaModel.observe(viewLifecycleOwner) {
            binding.apply {
                it?.let {
                    tvTitle.text = it.name
                    ivPreview.loadImage(url = it.path)
                }
            }
        }
    }

    override fun onViewReady() {
        loadNative(binding.layoutAds, "Admob_Native_GeneralID", R.layout.layout_native_small, screenName())
//        loadCollapsibleBanner(binding.layoutAds, "ADMOB_CollapsibleBanner_Preview", screenName())
    }

    override fun screenName(): String = ScreenTracking.screenOptionsEditVideo
}
