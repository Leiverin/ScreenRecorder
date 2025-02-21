package com.volio.vn.boom_project.ui.dialog

import com.volio.vn.boom_project.R
import com.volio.vn.boom_project.base.BaseDialog
import com.volio.vn.boom_project.databinding.DialogLoadingBinding

class LoadingDialog : BaseDialog<DialogLoadingBinding>() {

    override fun onViewReady() {
        setLayout()
    }


    override fun layoutRes(): Int = R.layout.dialog_loading

}