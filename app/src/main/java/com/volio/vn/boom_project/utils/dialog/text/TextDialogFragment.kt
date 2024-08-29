package com.volio.vn.boom_project.utils.dialog.text

import android.annotation.SuppressLint
import android.graphics.Color
import android.os.Handler
import android.os.Looper
import androidx.fragment.app.viewModels
import com.volio.model.TypeStyleText
import com.volio.model.text.TextData
import com.volio.utils.TrueTimerUtils
import com.volio.vn.boom_project.R
import com.volio.vn.boom_project.base.BaseDialogFragment
import com.volio.vn.boom_project.databinding.DialogFragmentTextBinding
import com.volio.vn.boom_project.itemDrawColor
import com.volio.vn.boom_project.ui.media.images.image_edit.ImageEditFragment
import com.volio.vn.common.utils.hideKeyboard
import com.volio.vn.common.utils.setPreventDoubleClick
import com.volio.vn.common.utils.showKeyboard

class TextDialogFragment : BaseDialogFragment<DialogFragmentTextBinding>() {

    private val viewModel: TextDialogViewModel by viewModels()

    private var colorCurrent = Color.WHITE
    private var MAX_TEXT_SIZE = 0F
    private var bgColor = Color.TRANSPARENT
    private var mTextData: TextData? = null

    var onClickDone: (TextData) -> Unit = {}


    override fun layoutRes(): Int = R.layout.dialog_fragment_text

    override fun onViewReady() {
        binding.viewModel = viewModel
        initFirst()
        initRvColor()
        initSizeText()
        initEvent()
        observerData()
        Handler(Looper.getMainLooper()).postDelayed({
            binding.edFillText.showKeyboard()
        }, 350)
    }

    private fun initFirst() {
        MAX_TEXT_SIZE = resources.getDimension(com.intuit.sdp.R.dimen._32ssp)
    }

    fun setTextToUpdate(textData: TextData?) {
        this.mTextData = textData
        colorCurrent = textData?.color ?: Color.WHITE
    }

    @SuppressLint("SetTextI18n")
    private fun observerData() {
        viewModel.typeStyleText.observe(viewLifecycleOwner) { style ->
            when (style) {
                TypeStyleText.NORMAL -> {
                    bgColor = Color.TRANSPARENT
                    binding.edFillText.setBackgroundColor(Color.TRANSPARENT)
                }

                TypeStyleText.BLACK_BACKGROUND -> {
                    bgColor = Color.BLACK
                    binding.edFillText.setBackgroundColor(Color.BLACK)
                    if (colorCurrent == Color.BLACK) {
                        colorCurrent = Color.WHITE
                        binding.edFillText.setTextColor(Color.WHITE)
                    }
                }

                TypeStyleText.WHITE_BACKGROUND -> {
                    bgColor = Color.WHITE
                    binding.edFillText.setBackgroundColor(Color.WHITE)
                    if (colorCurrent == Color.WHITE) {
                        colorCurrent = Color.BLACK
                        binding.edFillText.setTextColor(Color.BLACK)
                    }
                }
            }
            binding.rvColor.requestModelBuild()
        }
        binding.edFillText.requestFocus()
        mTextData?.let {
            binding.edFillText.setText(it.text)
            if (it.text != "") {
                binding.edFillText.setSelection(it.text.length)
            }
            binding.edFillText.setTextColor(it.color)
            binding.edFillText.setBackgroundColor(it.color)
            bgColor = it.backgroundColor
            when (bgColor) {
                Color.WHITE -> viewModel.typeStyleText.value = TypeStyleText.WHITE_BACKGROUND
                Color.BLACK -> viewModel.typeStyleText.value = TypeStyleText.BLACK_BACKGROUND
                Color.TRANSPARENT -> viewModel.typeStyleText.value = TypeStyleText.NORMAL
            }
        } ?: {
            binding.edFillText.setText("")
        }

    }

    private fun initEvent() {
        binding.btnTextColor.setPreventDoubleClick {
            viewModel.typeStyleText.value = TypeStyleText.NORMAL
        }
        binding.btnBgTextBlack.setPreventDoubleClick {
            viewModel.typeStyleText.value = TypeStyleText.BLACK_BACKGROUND
        }
        binding.btnBgTextWhite.setPreventDoubleClick {
            viewModel.typeStyleText.value = TypeStyleText.WHITE_BACKGROUND
        }
        binding.btnClose.setPreventDoubleClick {
            binding.edFillText.hideKeyboard()
            dismiss()
        }
        binding.btnDone.setOnClickListener {
            binding.edFillText.hideKeyboard()
            handleSubmit()
        }
    }

    override fun onDestroy() {
        super.onDestroy()
        Handler(Looper.getMainLooper()).postDelayed({
            binding.edFillText.hideKeyboard()
        }, 350)
    }

    private fun handleSubmit() {
        val text = binding.edFillText.text.toString()
        val size = binding.edFillText.textSize
        if (text.isNotEmpty()) {
            if (mTextData != null) {
                val textData = TextData(
                    text,
                    colorCurrent,
                    size,
                    viewModel.typeStyleText.value,
                    "textFont/inter_medium.ttf",
                    bgColor,
                    mTextData?.timeCreated ?: TrueTimerUtils.currentTimeMillis(),
                    mTextData?.timeUpdated ?: TrueTimerUtils.currentTimeMillis(),
                    mTextData?.centerPercentX ?: 0.5f,
                    mTextData?.centerPercentY ?: 0.5f,
                    mTextData?.scalePercentWidth ?: 0.5f,
                    mTextData?.rotate ?: 0f,
                )
                onClickDone.invoke(textData)
            } else {
                val textData = TextData(
                    text,
                    colorCurrent,
                    size,
                    viewModel.typeStyleText.value,
                    "textFont/inter_medium.ttf",
                    bgColor,
                    TrueTimerUtils.currentTimeMillis(),
                    TrueTimerUtils.currentTimeMillis()
                )
                onClickDone.invoke(textData)
            }
        }
        dismiss()
    }

    private fun initSizeText() {
        binding.brushSize.updateProgress = { size ->
            binding.edFillText.textSize = MAX_TEXT_SIZE * size
        }
        binding.brushSize.setProgress(binding.edFillText.textSize / MAX_TEXT_SIZE)
    }

    private fun initRvColor() {
        binding.edFillText.setTextColor(colorCurrent)
        binding.rvColor.withModels {
            ImageEditFragment.colors.forEachIndexed { index, color ->
                itemDrawColor {
                    id(index)
                    color(color)
                    isSelect(colorCurrent == color)
                    onClickItem { _ ->
                        colorCurrent = color
                        binding.edFillText.setTextColor(colorCurrent)
                        binding.rvColor.requestModelBuild()
                    }
                }
            }
        }
        binding.rvColor.requestModelBuild()
    }

    override fun onDestroyView() {
        super.onDestroyView()
    }

}