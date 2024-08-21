package com.volio.vn.boom_project.ui.media.images.image_edit

import androidx.fragment.app.viewModels
import androidx.navigation.fragment.navArgs
import com.volio.vn.boom_project.R
import com.volio.vn.boom_project.base.BaseFragment
import com.volio.vn.boom_project.databinding.FragmentImageEditBinding
import com.volio.vn.boom_project.draw.model.TypeDraw
import com.volio.vn.boom_project.ui.loadImage
import com.volio.vn.common.utils.setBackPressListener
import com.volio.vn.common.utils.setPreventDoubleClick
import dagger.hilt.android.AndroidEntryPoint

@AndroidEntryPoint
class ImageEditFragment : BaseFragment<FragmentImageEditBinding, ImageEditNavigation>() {

    val viewModel: ImageEditViewModel by viewModels()

    private val args by navArgs<ImageEditFragmentArgs>()
    override val navigation = ImageEditNavigation(this)

    override fun getLayoutId() = R.layout.fragment_image_edit

    override fun initListener() {
        setBackPressListener(binding.ivClose) {
            navigation.popBackStack()
        }
        binding.btnColor.setPreventDoubleClick {
            viewModel.currentTypeDraw.postValue(TypeDraw.COLOR)
        }
        binding.btnPencil.setPreventDoubleClick {
            viewModel.currentTypeDraw.postValue(TypeDraw.PENCIL)
        }
        binding.btnBrush.setPreventDoubleClick {
            viewModel.currentTypeDraw.postValue(TypeDraw.BRUSH)
        }
        binding.btnEraser.setPreventDoubleClick {
            viewModel.currentTypeDraw.postValue(TypeDraw.ERASER)
        }
        binding.btnText.setPreventDoubleClick {
            viewModel.currentTypeDraw.postValue(TypeDraw.TEXT)
        }
    }

    override fun observersData() {
    }

    override fun onViewReady() {
        binding.viewModel = viewModel
        binding.ivPreview.loadImage(url = args.mediaModel.path)
    }

    override fun screenName(): String = ""
}
