package com.volio.vn.boom_project.ui.dialog

import com.volio.vn.boom_project.R
import com.volio.vn.boom_project.base.BaseDialog
import com.volio.vn.boom_project.databinding.DialogRequestOverlayPermissionBinding
import com.volio.vn.common.utils.setPreventDoubleClick

class PermissionDialog : BaseDialog<DialogRequestOverlayPermissionBinding>() {

    var onActionAllowPer: () -> Unit = {}
    var onCanceled: () -> Unit = {}

    override fun onViewReady() {
        setLayout(0.7f)
        initEvents()
    }

    private fun initEvents() {
        binding.btnAllow.setPreventDoubleClick {
            onActionAllowPer.invoke()
        }
        binding.btnCancel.setPreventDoubleClick {
            onCanceled.invoke()
        }
    }

    override fun layoutRes(): Int = R.layout.dialog_request_overlay_permission

}