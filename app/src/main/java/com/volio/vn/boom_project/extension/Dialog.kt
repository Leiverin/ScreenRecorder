package com.volio.vn.boom_project.extension

import android.app.Dialog
import android.content.Context
import android.graphics.Color
import android.graphics.drawable.ColorDrawable
import android.util.Log
import android.view.Gravity
import android.view.LayoutInflater
import android.view.WindowManager
import com.volio.vn.boom_project.R
import com.volio.vn.boom_project.databinding.DialogResultCapturedBinding
import com.volio.vn.boom_project.ui.loadImage
import com.volio.vn.boom_project.utils.FileUtils

fun Dialog.showResultDialog(path: String){
    val binding = DialogResultCapturedBinding.inflate(layoutInflater)
    setContentView(binding.root)
    binding.imgResult.loadImage(url = path)
//    if (FileUtils)
    window?.setWindowAnimations(R.style.dialog_animation_fade)
    runCatching {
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
            showDialog()
        }
    }
}

fun Dialog?.dismissDialog(){
    runCatching {
        if(this?.isShowing == true){
            this.dismiss()
        }
    }.onFailure {
        Log.e("TAGGGG", "dismissDialog: ${it.message}", )
    }
}

fun Dialog?.showDialog(){
    runCatching {
        if (this != null && !isShowing){
            show()
        }
    }.onFailure {
        Log.e("TAGGGG", "showDialog: ${it.message}", )
    }
}