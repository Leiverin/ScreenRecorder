package com.volio.vn.boom_project.utils.popup

import android.content.Context
import android.view.LayoutInflater
import android.view.View
import android.widget.PopupWindow
import androidx.constraintlayout.widget.ConstraintLayout
import com.volio.vn.boom_project.R
import com.volio.vn.boom_project.databinding.LayoutPopupMenuBinding
import com.volio.vn.boom_project.ui.visibleOrInvisible
import com.volio.vn.common.utils.setPreventDoubleClick

fun PopupWindow.openPopup(
    context: Context, view: View, isVideo: Boolean,
    infoClick: () -> Unit,
    editClick: () -> Unit,
    deleteClick: () -> Unit,
    shareClick: () -> Unit,
) {
    val inflater =
        context.applicationContext.getSystemService(Context.LAYOUT_INFLATER_SERVICE) as LayoutInflater
    val popupBinding = LayoutPopupMenuBinding.inflate(inflater)
    popupBinding.btnTrim.visibleOrInvisible(isVideo)
    popupBinding.btnEdit.visibleOrInvisible(!isVideo)
    popupBinding.btnInfo.setPreventDoubleClick {
        infoClick.invoke()
        dismiss()
    }
    popupBinding.btnEdit.setPreventDoubleClick {
        editClick.invoke()
        dismiss()
    }
    popupBinding.btnTrim.setPreventDoubleClick {
        editClick.invoke()
        dismiss()
    }
    popupBinding.btnDelete.setPreventDoubleClick {
        deleteClick.invoke()
        dismiss()
    }
    popupBinding.btnShare.setPreventDoubleClick {
        shareClick.invoke()
        dismiss()
    }
    val h = context.resources.getDimensionPixelSize(com.admob.ads.R.dimen._216sdp)
    this.width = ConstraintLayout.LayoutParams.WRAP_CONTENT
    this.height = h
    this.contentView = popupBinding.root
    this.isFocusable = true
    this.showAsDropDown(view)
}