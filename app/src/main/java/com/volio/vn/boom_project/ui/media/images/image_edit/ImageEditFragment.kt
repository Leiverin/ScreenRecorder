package com.volio.vn.boom_project.ui.media.images.image_edit

import android.graphics.Color
import androidx.fragment.app.viewModels
import androidx.navigation.fragment.navArgs
import com.volio.vn.boom_project.R
import com.volio.vn.boom_project.base.BaseFragment
import com.volio.vn.boom_project.databinding.FragmentImageEditBinding
import com.volio.vn.boom_project.itemDrawColor
import com.volio.vn.boom_project.ui.loadImage
import com.volio.vn.boom_project.ui.media.images.image_edit.drawing.TypeDraw
import com.volio.vn.boom_project.ui.media.images.image_edit.drawing.brushtool.data.Brush
import com.volio.vn.boom_project.ui.media.images.image_edit.drawing.brushtool.data.BrushesRepository
import com.volio.vn.boom_project.ui.visible
import com.volio.vn.boom_project.utils.mmkv.MMKVUtils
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
            viewModel.changeType(TypeDraw.COLOR)
        }
        binding.btnPencil.setPreventDoubleClick {
            viewModel.changeType(TypeDraw.PEN_OPACITY)
            binding.drawingView.drawContext.brushConfig = BrushesRepository(resources).get(Brush.Pen)
        }
        binding.btnBrush.setPreventDoubleClick {
            viewModel.changeType(TypeDraw.BRUSH)
            binding.drawingView.drawContext.brushConfig = BrushesRepository(resources).get(Brush.AirBrush)
        }
        binding.btnEraser.setPreventDoubleClick {
            viewModel.changeType(TypeDraw.ERASER)
            binding.drawingView.drawContext.brushConfig = BrushesRepository(resources).get(Brush.HardEraser)
        }
        binding.btnText.setPreventDoubleClick {
            viewModel.changeType(TypeDraw.TEXT)
            binding.drawingView.drawContext.brushConfig = BrushesRepository(resources).get(Brush.Marker)
        }
        binding.brushSize.apply {
            updateProgress = { progress ->
                binding.drawingView.drawContext.brushConfig.size = progress
                when (viewModel.typeDraw.value) {
                    TypeDraw.PEN_OPACITY -> {
                        MMKVUtils.penOpacitySize = progress
                        viewModel.penSize.postValue(progress)
                    }

                    TypeDraw.BRUSH -> {
                        MMKVUtils.brushSize = progress
                        viewModel.brushSize.postValue(progress)
                    }

                    TypeDraw.ERASER -> {
                        MMKVUtils.eraserSize = progress
                        viewModel.eraserSize.postValue(progress)
                    }

                    else -> {}
                }
            }
        }
    }

    override fun observersData() {
        viewModel.color.observe(viewLifecycleOwner) {
            MMKVUtils.currentColor = it
            binding.color.setBackgroundColor(it)
            binding.drawingView.drawContext.brushColor = it
        }
        viewModel.typeDraw.observe(viewLifecycleOwner) {
            binding.bgPen.visible(it == TypeDraw.PEN_OPACITY)
            binding.bgBrush.visible(it == TypeDraw.BRUSH)
            binding.bgEraser.visible(it == TypeDraw.ERASER)
            binding.bgText.visible(it == TypeDraw.TEXT)
            binding.ervColor.visible(it == TypeDraw.COLOR)
            binding.brushSize.visible(it == TypeDraw.BRUSH || it == TypeDraw.PEN_OPACITY || it == TypeDraw.ERASER)

            when (it) {
                TypeDraw.PEN_OPACITY -> {
                    binding.brushSize.setProgress(viewModel.penSize.value ?: 0f)
                    binding.drawingView.drawContext.brushConfig.size = viewModel.penSize.value?:0f
                }
                TypeDraw.BRUSH -> {
                    binding.brushSize.setProgress(viewModel.brushSize.value ?: 0f)
                    binding.drawingView.drawContext.brushConfig.size = viewModel.brushSize.value?:0f
                }
                TypeDraw.ERASER -> {
                    binding.brushSize.setProgress(viewModel.eraserSize.value ?: 0f)
                    binding.drawingView.drawContext.brushConfig.size = viewModel.eraserSize.value?:0f
                }
                else -> {}
            }
        }
    }

    override fun onViewReady() {
        binding.imgBackgroundDraw.loadImage(url = args.mediaModel.path)
        binding.ervColor.withModels {
            colors.forEachIndexed { index, color ->
                itemDrawColor {
                    id(index)
                    color(color)
                    isSelect(color == viewModel.color.value)
                    onClickItem { _ ->
                        viewModel.color.postValue(color)
                        binding.ervColor.requestModelBuild()
                    }
                }
            }
        }

    }

    override fun screenName(): String = ""

    companion object {
        val colors: MutableList<Int> = mutableListOf(
            Color.BLACK,
            Color.WHITE,
            Color.parseColor("#F7FB61"),
            Color.parseColor("#E7A53A"),
            Color.parseColor("#D83C39"),
            Color.parseColor("#D456A4"),
            Color.parseColor("#A65AEF"),
            Color.parseColor("#636BE8"),
            Color.parseColor("#6AB2E7"),
            Color.parseColor("#73E179"),
        )
    }
}
