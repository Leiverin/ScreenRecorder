package com.volio.vn.boom_project.ui.media.images.image_edit

import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.graphics.Canvas
import android.graphics.Color
import android.os.Bundle
import android.util.Log
import android.widget.Toast
import androidx.fragment.app.viewModels
import androidx.navigation.fragment.navArgs
import com.volio.model.Data
import com.volio.utils.DrawUtils
import com.volio.utils.UpdateDataListener
import com.volio.vn.boom_project.R
import com.volio.vn.boom_project.base.BaseFragment
import com.volio.vn.boom_project.databinding.FragmentImageEditBinding
import com.volio.vn.boom_project.extension.askWriteStoragePermission
import com.volio.vn.boom_project.extension.toast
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
    var isFlip = false
    var rotation = 0f
    val viewModel: ImageEditViewModel by viewModels()
    var mainBitMap: Bitmap? = null
    private val args by navArgs<ImageEditFragmentArgs>()
    override val navigation = ImageEditNavigation(this)
    private var currentData: Data = Data()

    override fun getLayoutId() = R.layout.fragment_image_edit
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        CoroutineScope(Dispatchers.IO).launch {
            val bmOptions = BitmapFactory.Options()
            mainBitMap = BitmapFactory.decodeFile(args.mediaModel.path, bmOptions)
        }
    }

    override fun initListener() {
        setBackPressListener(binding.ivClose) {
            navigation.popBackStack()
        }
        binding.ivFlip.setPreventDoubleClick {
            isFlip = !isFlip
        }
        binding.ivRotateLeft.setPreventDoubleClick {
            val layoutParams = binding.layoutControll.layoutParams
            Log.d("ngoc", "w:${binding.drawView.width}, h:${binding.drawView.height}")
            rotation -= 90
            binding.layoutDraw.rotation = rotation
            binding.layoutDraw.requestLayout()
        }
        binding.ivRotateRight.setPreventDoubleClick {
            rotation += 90
            binding.layoutDraw.rotation = rotation
            binding.layoutDraw.requestLayout()
        }
        binding.btnColor.setPreventDoubleClick {
            viewModel.changeType(TypeDraw.COLOR)
        }
        binding.btnPencil.setPreventDoubleClick {
            viewModel.changeType(TypeDraw.PEN_OPACITY)
            binding.drawView.drawUtils.setTypeDraw(com.volio.model.TypeDraw.PEN_OPACITY)
        }
        binding.btnBrush.setPreventDoubleClick {
            viewModel.changeType(TypeDraw.BRUSH)
            binding.drawView.drawUtils.setTypeDraw(com.volio.model.TypeDraw.BRUSH)
        }
        binding.btnEraser.setPreventDoubleClick {
            viewModel.changeType(TypeDraw.ERASER)
            binding.drawView.drawUtils.setTypeDraw(com.volio.model.TypeDraw.ERASER)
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
            }

            override fun updateTypeDraw(typeDraw: com.volio.model.TypeDraw) {
            }

            override fun isTouchDown(isTouch: Boolean) {}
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
        binding.drawView.onStateImage = {}
    }


    override fun observersData() {
        viewModel.color.observe(viewLifecycleOwner) {
            MMKVUtils.currentColor = it
            binding.color.setBackgroundColor(it)
            binding.drawView.drawUtils.setBrushColor(it)
            binding.drawView.drawUtils.setNeonColor(it)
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
                }

                TypeDraw.BRUSH -> {
                    binding.brushSize.setProgress(viewModel.brushSize.value ?: 0f)
                    binding.drawView.drawUtils.setBrushSize((viewModel.brushSize.value ?: 0f) * 100)
                }

                TypeDraw.ERASER -> {
                    binding.brushSize.setProgress(viewModel.eraserSize.value ?: 0f)
                    binding.drawView.drawUtils.setBrushSize(
                        (viewModel.eraserSize.value ?: 0f) * 100
                    )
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
        mainBitMap?.let { bm ->
            context?.let { context ->
                DrawUtils(context, stateImageLoad = {}).export(currentData, bm.width, bm.height) {
                    CoroutineScope(Dispatchers.Default).launch {
                        runCatching {
                            val bitmap =
                                Bitmap.createBitmap(it.width, it.height, Bitmap.Config.ARGB_8888)
                                    .apply {
                                        Canvas(this).apply {
                                            drawBitmap(bm, 0f, 0f, null)
                                            drawBitmap(it, 0f, 0f, null)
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
                                    context.toast(R.string.save_successfully, Toast.LENGTH_SHORT)
                                }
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
            Color.WHITE,
            Color.BLACK,
            Color.parseColor("#FF0000"),
            Color.parseColor("#FFC700"),
            Color.parseColor("#05FF00"),
            Color.parseColor("#00D1FF"),
            Color.parseColor("#0057FF"),
            Color.parseColor("#AD00FF"),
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
