package com.volio.vn.boom_project.ui.media.images.image_preview

import android.app.Activity
import android.os.Handler
import android.os.Looper
import androidx.activity.result.contract.ActivityResultContracts
import androidx.fragment.app.viewModels
import androidx.navigation.fragment.navArgs
import com.volio.vn.boom_project.R
import com.volio.vn.boom_project.base.BaseFragment
import com.volio.vn.boom_project.databinding.FragmentImagePreviewBinding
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
class ImagePreviewFragment : BaseFragment<FragmentImagePreviewBinding, ImagePreviewNavigation>() {

    val viewModel: ImagePreviewViewModel by viewModels()
    private val args by navArgs<ImagePreviewFragmentArgs>()


    private val launchIntent =
        registerForActivityResult(ActivityResultContracts.StartIntentSenderForResult()) {
            if (it.resultCode == Activity.RESULT_OK) {
                context?.toast(R.string.delete_successfully)
                Handler(Looper.getMainLooper()).postDelayed({
                    navigation.popBackStack()
                }, 200)
            }
        }

    override val navigation = ImagePreviewNavigation(this)

    override fun getLayoutId() = R.layout.fragment_image_preview

    override fun initListener() {
        binding.btnEdit.setPreventDoubleClick {
            navigation.navToEdit(args.mediaModel)
        }
        setBackPressListener(binding.ivBack) {
            navigation.popBackStack()
        }
        binding.ivInfo.setPreventDoubleClick {
            dialogInfor?.openDialogInfo(args.mediaModel)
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
                it.shareVideoFile(it.packageName, args.mediaModel.path)
            }
        }
    }

    override fun observersData() {

    }

    override fun onViewReady() {
        binding.tvTitle.text = args.mediaModel.name
        binding.ivMedia.loadImage(url = args.mediaModel.path)
    }

    override fun screenName(): String = ""
}
