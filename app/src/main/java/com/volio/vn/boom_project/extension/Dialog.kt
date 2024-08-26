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
import com.volio.vn.common.utils.setPreventDoubleClick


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