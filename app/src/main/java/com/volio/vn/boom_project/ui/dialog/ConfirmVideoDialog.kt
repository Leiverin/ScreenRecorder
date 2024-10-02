package com.volio.vn.boom_project.ui.dialog

import com.volio.vn.boom_project.R
import com.volio.vn.boom_project.base.BaseDialog
import com.volio.vn.boom_project.databinding.DialogCancelEditingBinding
import com.volio.vn.common.utils.setPreventDoubleClick

class ConfirmVideoDialog : BaseDialog<DialogCancelEditingBinding>() {

    var onEventPositive: () -> Unit = {}

    override fun onViewReady() {
        initEvent()
    }

    private fun initEvent() {
        binding.btnOk.setPreventDoubleClick {
            onEventPositive.invoke()
            dismiss()
        }
        binding.btnCancel.setPreventDoubleClick {
            dismiss()
        }
    }

    override fun layoutRes(): Int = R.layout.dialog_cancel_editing

}