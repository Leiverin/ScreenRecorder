package com.volio.vn.boom_project.ui.media.images.image_edit

import android.graphics.Bitmap
import android.graphics.Canvas
import android.graphics.Color
import androidx.fragment.app.viewModels
import androidx.navigation.fragment.navArgs
import com.bumptech.glide.Glide
import com.volio.model.Data
import com.volio.utils.BitmapUtils.resize
import com.volio.utils.DrawUtils
import com.volio.utils.UpdateDataListener
import com.volio.vn.boom_project.R
import com.volio.vn.boom_project.base.BaseFragment
import com.volio.vn.boom_project.databinding.FragmentImageEditBinding
import com.volio.vn.boom_project.extension.askWriteStoragePermission
import com.volio.vn.boom_project.itemDrawColor
import com.volio.vn.boom_project.ui.loadImage
import com.volio.vn.boom_project.ui.media.images.image_edit.drawing.TypeDraw
import com.volio.vn.boom_project.ui.visible
import com.volio.vn.boom_project.utils.FileUtils
import com.volio.vn.boom_project.utils.FileUtils.exportFileToGallery
import com.volio.vn.boom_project.utils.dialog.text.TextDialogFragment
import com.volio.vn.boom_project.utils.mmkv.MMKVUtils
import com.volio.vn.common.utils.setBackPressListener
import com.volio.vn.common.utils.setPreventDoubleClick
import dagger.hilt.android.AndroidEntryPoint
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.io.File
import java.io.FileOutputStream

@AndroidEntryPoint
class ImageEditFragment : BaseFragment<FragmentImageEditBinding, ImageEditNavigation>() {

    val viewModel: ImageEditViewModel by viewModels()

    private val args by navArgs<ImageEditFragmentArgs>()
    override val navigation = ImageEditNavigation(this)
    private var currentData: Data = Data()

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
            binding.drawView.drawUtils.setTypeDraw(com.volio.model.TypeDraw.PEN_OPACITY)
//            binding.drawingView.drawContext.brushConfig =
//                BrushesRepository(resources).get(Brush.Pen)
        }
        binding.btnBrush.setPreventDoubleClick {
            viewModel.changeType(TypeDraw.BRUSH)
            binding.drawView.drawUtils.setTypeDraw(com.volio.model.TypeDraw.BRUSH)
//            binding.drawingView.drawContext.brushConfig =
//                BrushesRepository(resources).get(Brush.AirBrush)
        }
        binding.btnEraser.setPreventDoubleClick {
            viewModel.changeType(TypeDraw.ERASER)
            binding.drawView.drawUtils.setTypeDraw(com.volio.model.TypeDraw.ERASER)
//            binding.drawingView.drawContext.brushConfig =
//                BrushesRepository(resources).get(Brush.HardEraser)
        }
        binding.btnText.setPreventDoubleClick {
            viewModel.changeType(TypeDraw.TEXT)
            binding.drawView.drawUtils.setTypeDraw(com.volio.model.TypeDraw.TEXT)
            val textDialogFragment = TextDialogFragment()
                .apply {
                    onClickDone = {
                        binding.drawView.drawUtils.addText(it)
                    }
                }
            binding.drawView.drawUtils.setStatusDrawStickerController(false)
            binding.drawView.drawUtils.setStatusDrawTextController(true)
            textDialogFragment.show(childFragmentManager, null)
        }
        binding.ivSave.setPreventDoubleClick {
            if (viewModel.permissionManager.hasReadStoragePermission()) {
                saveFile()
            } else {
                askWriteStoragePermission {
                    if (it.isAccepted) {
                        saveFile()
                    }
                }
            }
        }
        binding.brushSize.apply {
            updateProgress = { progress ->
                binding.drawView.drawUtils.setBrushSize(progress * 100)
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

        binding.drawView.drawUtils.updateDataListener = object : UpdateDataListener {
            override fun updateData(data: Data) {
                currentData = data
//                currentData.background = MMKVUtils.getBackground()
//                connectDraw.sendMessage(data.toByteArray())
//                context?.let {
//                    if (!binding.drawView.haveInternet()) {
//                        dialogAnnounce?.setTypeAnnounce(TypeAnnounce.NO_INTERNET)
//                        dialogAnnounce?.show()
//                    }
//                }
            }

            override fun updateTypeDraw(typeDraw: com.volio.model.TypeDraw) {
//                viewModel.typeDraw.value = typeDraw
            }

            override fun isTouchDown(isTouch: Boolean) {
//                viewModel.isNotTouch.value = !isTouch
//                if (!isTouch) {
//                    binding.drawView.drawUtils.isActiveRedo()
//                    updateUndoRedo()
//                }
            }
        }
        binding.drawView.onChangeText = { textData ->
            val index = currentData.listText.indexOf(textData) ?: -1
            if (index > -1) {
                val textDialogFragment = TextDialogFragment()
                    .apply {
                        setTextToUpdate(currentData.listText[index])
                        onClickDone = {
                            currentData.listText.remove(textData)
                            currentData.listText.add(index, it)
                            binding.drawView.drawUtils.setData(currentData)
                        }
                    }
                textDialogFragment.show(childFragmentManager, null)
            }
        }
        binding.drawView.onStateImage = {
//            if (it){
//                isSelectGallery = false
//                context?.dismissDialogLoading()
//            }else{
//                context?.dismissDialogLoading()
//                context?.showDialogLoading()
//            }
        }
    }


    override fun observersData() {
        viewModel.color.observe(viewLifecycleOwner) {
            MMKVUtils.currentColor = it
            binding.color.setBackgroundColor(it)
            binding.drawView.drawUtils.setBrushColor(it)
            binding.drawView.drawUtils.setNeonColor(it)
//            binding.drawingView.drawContext.brushColor = it
        }
        binding.drawView.apply {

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

                    binding.drawView.drawUtils.setBrushSize((viewModel.penSize.value ?: 0f) * 100)
//                    binding.drawingView.drawContext.brushConfig.size = viewModel.penSize.value ?: 0f
                }

                TypeDraw.BRUSH -> {
                    binding.brushSize.setProgress(viewModel.brushSize.value ?: 0f)
                    binding.drawView.drawUtils.setBrushSize((viewModel.brushSize.value ?: 0f) * 100)
//                    binding.drawingView.drawContext.brushConfig.size =
//                        viewModel.brushSize.value ?: 0f
                }

                TypeDraw.ERASER -> {
                    binding.brushSize.setProgress(viewModel.eraserSize.value ?: 0f)
                    binding.drawView.drawUtils.setBrushSize(
                        (viewModel.eraserSize.value ?: 0f) * 100
                    )
//                    binding.drawingView.drawContext.brushConfig.size =
//                        viewModel.eraserSize.value ?: 0f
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

    private fun saveFile() {
        context?.let { context ->
            DrawUtils(context, stateImageLoad = {}).export(currentData, 1440, 2880) {
                CoroutineScope(Dispatchers.Default).launch {
                    var background: Bitmap? = null
                    runCatching {
                        background =
                            Glide.with(this@ImageEditFragment).asBitmap()
                                .load(args.mediaModel.path)
                                .submit().get()?.resize(it.width, it.height)
                    }.onFailure {
                        it.printStackTrace()
                    }

                    runCatching {
                        val bitmap = if (background == null) {
                            it
                        } else {
                            Bitmap.createBitmap(it.width, it.height, Bitmap.Config.ARGB_8888)
                                .apply {
                                    Canvas(this).apply {
                                        drawBitmap(background!!, 0f, 0f, null)
                                        drawBitmap(it, 0f, 0f, null)
                                    }
                                }
                        }
                        val file = File(
                            FileUtils.getFolderSaved(),
                            "save_${System.currentTimeMillis()}.png"
                        )
                        file.createNewFile()
                        FileOutputStream(file).apply {
                            bitmap.compress(Bitmap.CompressFormat.PNG, 80, this)
                        }.close()
                        withContext(Dispatchers.Main) {
                            exportFileToGallery(context, file.path)
                            runCatching {
                            }
                        }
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
