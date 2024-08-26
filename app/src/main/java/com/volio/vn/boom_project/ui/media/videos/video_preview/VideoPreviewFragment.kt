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
import com.volio.vn.boom_project.extension.shareVideoFile
import com.volio.vn.boom_project.extension.toast
import com.volio.vn.boom_project.ui.loadImage
import com.volio.vn.boom_project.utils.FileUtils
import com.volio.vn.boom_project.utils.dialog.openDialogDelete
import com.volio.vn.boom_project.utils.dialog.openDialogInfo
import com.volio.vn.common.utils.setBackPressListener
import com.volio.vn.common.utils.setPreventDoubleClick
import dagger.hilt.android.AndroidEntryPoint

@AndroidEntryPoint
class VideoPreviewFragment : BaseFragment<FragmentVideoPreviewBinding, VideoPreviewNavigation>() {

    val viewModel: VideoPreviewViewModel by viewModels()

    private val args by navArgs<VideoPreviewFragmentArgs>()
    override val navigation = VideoPreviewNavigation(this)
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        viewModel.mediaModel.postValue(args.mediaModel)
    }

    private val launchIntent =
        registerForActivityResult(ActivityResultContracts.StartIntentSenderForResult()) {
            if (it.resultCode == Activity.RESULT_OK) {
                context?.toast(R.string.delete_successfully)
                Handler(Looper.getMainLooper()).postDelayed({
                    navigation.popBackStack()
                }, 200)
            }
        }

    override fun getLayoutId() = R.layout.fragment_video_preview
    override fun initListener() {
        setBackPressListener(binding.ivBack) {
            navigation.popBackStack()
        }
        binding.ivInfo.setPreventDoubleClick {
            viewModel.mediaModel.value?.let {
                dialogInfor?.openDialogInfo(it)
            }
        }
        binding.btnTrim.setPreventDoubleClick {
            navigation.navToEdit(args.mediaModel)
        }
        binding.btnDelete.setPreventDoubleClick {
            dialogDelete?.openDialogDelete {
                FileUtils.deleteFile(
                    context,
                    args.mediaModel.path,
                    launchIntent,
                    onSuccess = {},
                    onFailed = {})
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
            navigation.navToPlay(args.mediaModel)
        }
    }

    override fun observersData() {
        viewModel.mediaModel.observe(viewLifecycleOwner) {
            binding.apply {
                tvTitle.text = it.name
                ivPreview.loadImage(url = it.path)
            }
        }
    }

    override fun onViewReady() {

    }

    override fun screenName(): String = ""
}
