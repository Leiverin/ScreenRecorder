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
import com.volio.vn.boom_project.utils.Constants
import com.volio.vn.boom_project.utils.FileUtils
import com.volio.vn.boom_project.utils.FileUtils.exportFileToGallery
import com.volio.vn.boom_project.utils.dialog.text.TextDialogFragment
import com.volio.vn.boom_project.utils.flipRotateBitmap
import com.volio.vn.boom_project.utils.hideKeyboard
import com.volio.vn.boom_project.utils.mmkv.MMKVUtils
import com.volio.vn.common.utils.setBackPressListener
import com.volio.vn.common.utils.setPreventDoubleClick
import dagger.hilt.android.AndroidEntryPoint
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.io.File
import java.io.FileOutputStream
import kotlin.math.abs


@AndroidEntryPoint
class ImageEditFragment : BaseFragment<FragmentImageEditBinding, ImageEditNavigation>() {
    var isFlipX = false
    var isFlipY = false
    var rotation = 0f
    val viewModel: ImageEditViewModel by viewModels()
    var mainBitMap: Bitmap? = null
    private val args by navArgs<ImageEditFragmentArgs>()
    override val navigation = ImageEditNavigation(this)
    private var currentData: Data = Data()
    private var path: String? = null

    override fun getLayoutId() = R.layout.fragment_image_edit
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        CoroutineScope(Dispatchers.IO).launch {
            val bmOptions = BitmapFactory.Options()
            arguments?.getString(Constants.EXTRA_PATH_TO_EDIT)?.let {
                path = it
            }
            args.mediaModel?.let {
                path = it.path
            }
            mainBitMap = BitmapFactory.decodeFile(path, bmOptions)
        }
    }

    override fun initListener() {
        setBackPressListener(binding.ivClose) {
            navigation.popBackStack()
        }
        binding.ivFlip.setPreventDoubleClick {
            if (abs(rotation) == 0f || abs(rotation) == 180f) {
                isFlipX = !isFlipX
            } else if (abs(rotation) == 90f || abs(rotation) == 270f) {
                isFlipY = !isFlipY
            }
            binding.layoutDraw.scaleX = if (isFlipX) -1F else 1F
            binding.layoutDraw.scaleY = if (isFlipY) -1F else 1F
        }
        binding.ivRotateLeft.setPreventDoubleClick {
            rotation -= 90
            if (rotation == -360f) {
                rotation = 0f
            }
            binding.layoutDraw.rotation = rotation
            binding.layoutDraw.requestLayout()
            caculatorView()
        }
        binding.ivRotateRight.setPreventDoubleClick {
            rotation += 90
            if (rotation == 360f) {
                rotation = 0f
            }
            binding.layoutDraw.rotation = rotation
            binding.layoutDraw.requestLayout()
            caculatorView()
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
                        hideKeyboard(requireActivity())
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
        binding.imgBackgroundDraw.loadImage(url = path)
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
        caculatorView(true)
        loadNative(binding.layoutAds, "ADMOB_Native_Edit", R.layout.layout_native_small)
    }

    fun caculatorView(isDelay: Boolean = false) {
        Log.d("ngoc", "-------------------------------------------------")
        CoroutineScope(Dispatchers.Main).launch {
            if (isDelay) {
                delay(500)
            }
            val ratioView: Float =
                binding.layoutDraw.width.toFloat() / binding.layoutDraw.height.toFloat()
            var ratioImage: Float =
                mainBitMap?.width?.toFloat()?.div(mainBitMap?.height?.toFloat()!!)!!
            if (ratioView <= ratioImage) {
                var h: Float = binding.layoutDraw.width / ratioImage
                var w: Float = binding.layoutDraw.width.toFloat()
                if (abs(rotation) == 0f || abs(rotation) == 180f) {
                    h = binding.layoutDraw.width / ratioImage
                    w = binding.layoutDraw.width.toFloat()
                } else if (abs(rotation) == 90f || abs(rotation) == 270f) {
                    var ratioImage1: Float =
                        mainBitMap?.height?.toFloat()?.div(mainBitMap?.width?.toFloat()!!)!!
                    Log.d("ngoc", "w:${binding.layoutDraw.width}, h:${binding.layoutDraw.height}")
                    if (ratioImage1 <= ratioView) {
                        Log.d(
                            "ngoc",
                            "ratioImage1 <= ratioView: ${binding.layoutDraw.height.toFloat()}"
                        )
                        h = binding.layoutDraw.height * ratioImage1
                        w = binding.layoutDraw.height.toFloat()
                    } else {
                        Log.d(
                            "ngoc",
                            "ratioImage1 > ratioView: ${binding.layoutDraw.width.toFloat()}"
                        )
                        h = binding.layoutDraw.width.toFloat()
                        w = binding.layoutDraw.width / ratioImage1
                    }
                }
                Log.d("ngoc", "w: $w, h: $h")
                binding.imgBackgroundDraw.layoutParams.height = h.toInt()
                binding.imgBackgroundDraw.layoutParams.width = w.toInt()
            } else {
                var h: Float = binding.layoutDraw.width / ratioImage
                var w: Float = binding.layoutDraw.width.toFloat()
                if (abs(rotation) == 0f || abs(rotation) == 180f) {
                    h = binding.layoutDraw.width / ratioImage
                    w = binding.layoutDraw.width.toFloat()
                } else if (abs(rotation) == 90f || abs(rotation) == 270f) {
                    h = binding.layoutDraw.width.toFloat()
                    w = binding.layoutDraw.width * ratioImage
                }
                Log.d("ngoc", "w: $w, h: $h")
                binding.imgBackgroundDraw.layoutParams.height = h.toInt()
                binding.imgBackgroundDraw.layoutParams.width = w.toInt()
            }
            withContext(Dispatchers.Main) {
                binding.drawView.layoutParams.height = binding.imgBackgroundDraw.layoutParams.height
                binding.drawView.layoutParams.width = binding.imgBackgroundDraw.layoutParams.width
                binding.drawView.requestLayout()
                binding.imgBackgroundDraw.requestLayout()
                Log.d(
                    "ngoc",
                    "layoutDraw w:${binding.layoutDraw.width}, h:${binding.layoutDraw.height}"
                )
                Log.d("ngoc", "drawView w:${binding.drawView.width}, h:${binding.drawView.height}")
                Log.d(
                    "ngoc",
                    "imgBackgroundDraw w: $${binding.imgBackgroundDraw.width}, h: $${binding.imgBackgroundDraw.height}"
                )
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
                            val lastBmp = flipRotateBitmap(bitmap, isFlipX, isFlipY, rotation)
                            val file = File(
                                FileUtils.getFolderSaved(),
                                "save_${System.currentTimeMillis()}.png"
                            )
                            file.createNewFile()
                            FileOutputStream(file).apply {
                                lastBmp.compress(Bitmap.CompressFormat.PNG, 80, this)
                            }.close()
                            withContext(Dispatchers.Main) {
                                showInter {
//                                    exportFileToGallery(context, file.path)
                                    runCatching {
                                        FileUtils.getInfoPath(context, file.path){
                                            it?.let { mediaModel ->
                                                context.toast(R.string.save_successfully, Toast.LENGTH_SHORT)
                                                navigation.navToPreview(mediaModel)
                                            }
                                        }
                                    }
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
