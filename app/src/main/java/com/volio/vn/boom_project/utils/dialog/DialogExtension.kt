package com.volio.vn.boom_project.utils.dialog

import android.app.Dialog
import android.graphics.Color
import android.graphics.drawable.ColorDrawable
import android.os.CountDownTimer
import android.view.Gravity
import android.view.WindowManager
import com.volio.vn.boom_project.R
import com.volio.vn.boom_project.databinding.DialogConfirmBinding
import com.volio.vn.boom_project.databinding.DialogInformationBinding
import com.volio.vn.boom_project.databinding.DialogRecordLoadingBinding
import com.volio.vn.boom_project.extension.toSizeString
import com.volio.vn.boom_project.ui.setTextRes
import com.volio.vn.common.utils.setPreventDoubleClick
import com.volio.vn.data.models.MediaModel


private const val TAG = "DialogExtension"
fun Dialog.openDialogInfo(mediaModel: MediaModel) {
    val binding = DialogInformationBinding.inflate(layoutInflater)
    setContentView(binding.root)
    window?.apply {
        setLayout(
            WindowManager.LayoutParams.MATCH_PARENT,
            WindowManager.LayoutParams.MATCH_PARENT
        )
        setBackgroundDrawable(ColorDrawable(Color.TRANSPARENT))
        attributes.apply {
            gravity = Gravity.CENTER
        }
        setCancelable(false)
        setCanceledOnTouchOutside(false)
        show()
    }
    binding.apply {
        information = mediaModel.name
        size = mediaModel.size.toSizeString()
        type = if (mediaModel.typeFile == MediaModel.IS_VIDEO) "Mp4" else mediaModel.path.substring(
            mediaModel.path.length - 4
        )
        date = mediaModel.getDate()
        path = mediaModel.path
        setCloseOnClick { _ ->
            dismiss()
        }
    }
}

fun Dialog.openDialogRecordLoading(callBack: () -> Unit) {
    val binding = DialogRecordLoadingBinding.inflate(layoutInflater)
    setContentView(binding.root)
    window?.apply {
        setLayout(
            WindowManager.LayoutParams.MATCH_PARENT,
            WindowManager.LayoutParams.MATCH_PARENT
        )
        setBackgroundDrawable(ColorDrawable(Color.TRANSPARENT))
        attributes.apply {
            gravity = Gravity.CENTER
        }
        setCancelable(false)
        setCanceledOnTouchOutside(false)
        show()
    }
    binding.apply {
        val max = 2000
        var isDone = false
        binding.apply {
            progressBar.max = max
            progressBar.progress = 0
            object : CountDownTimer(max.toLong(), 100) {
                override fun onTick(p0: Long) {
                    progressBar.progress = (max - p0).toInt()
                }

                override fun onFinish() {
                    isDone = true
                    progressBar.progress = max
                    tvTitle.setTextRes(com.example.common.R.string.done)
                    tvDesc.setTextRes(com.example.common.R.string.let_s_start_using)
                    btnOk.setBackgroundResource(R.drawable.bg_orange_radius_50)
                }
            }.start()
            space = "ADMOB_Native_popup"
            btnOk.setPreventDoubleClick {
                if (isDone) {
                    dismiss()
                    callBack.invoke()
                }
            }
        }
    }
}

fun Dialog.openDialogDelete(
    des: String? = context.getString(com.example.common.R.string.do_you_want_to_delete_this_video_this_action_cannot_be_undone),
    confirm: () -> Unit
) {
    val binding = DialogConfirmBinding.inflate(layoutInflater)
    setContentView(binding.root)
    window?.apply {
        setLayout(
            WindowManager.LayoutParams.MATCH_PARENT,
            WindowManager.LayoutParams.MATCH_PARENT
        )
        setBackgroundDrawable(ColorDrawable(Color.TRANSPARENT))
        attributes.apply {
            gravity = Gravity.CENTER
        }
        setCancelable(false)
        setCanceledOnTouchOutside(false)
        show()
    }
    binding.apply {
        title = context.getString(com.example.common.R.string.delete_question)
        desc = des ?: " "
        leftButtonTitle = context.getString(com.example.common.R.string.cancel)
        rightButtonTitle = context.getString(com.example.common.R.string.delete)
        setLeftButtonClick { _ ->
            dismiss()
        }
        setRightButtonClick { _ ->
            dismiss()
            confirm.invoke()
        }
    }
}

fun Dialog.openDialogCancelDelete(confirm: () -> Unit) {
    val binding = DialogConfirmBinding.inflate(layoutInflater)
    setContentView(binding.root)
    window?.apply {
        setLayout(
            WindowManager.LayoutParams.MATCH_PARENT,
            WindowManager.LayoutParams.MATCH_PARENT
        )
        setBackgroundDrawable(ColorDrawable(Color.TRANSPARENT))
        attributes.apply {
            gravity = Gravity.CENTER
        }
        setCancelable(false)
        setCanceledOnTouchOutside(false)
        show()
    }
    binding.apply {
        title = context.getString(com.example.common.R.string.cancel_editing)
        desc =
            context.getString(com.example.common.R.string.file_is_editing_do_you_want_to_cancel_and_go_back)
        leftButtonTitle = context.getString(com.example.common.R.string.no)
        rightButtonTitle = context.getString(com.example.common.R.string.yes)
        setLeftButtonClick { _ ->
            dismiss()
        }
        setRightButtonClick { _ ->
            dismiss()
            confirm.invoke()
        }
    }
}