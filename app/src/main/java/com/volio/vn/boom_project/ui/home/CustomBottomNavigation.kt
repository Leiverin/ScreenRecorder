package com.volio.vn.boom_project.ui.home

import android.content.Context
import android.util.AttributeSet
import android.view.LayoutInflater
import android.widget.FrameLayout
import com.volio.vn.boom_project.databinding.LayoutHomeNavBinding
import com.volio.vn.common.utils.setPreventDoubleClick

class CustomBottomNavigation @JvmOverloads constructor(
    context: Context, attrs: AttributeSet? = null, defStyleAttr: Int = 0
) : FrameLayout(context, attrs, defStyleAttr) {
    var settingClick: () -> Unit = {}
    var tutorialClick: () -> Unit = {}
    var startRecordClick: () -> Unit = {}
    var binding: LayoutHomeNavBinding =
        LayoutHomeNavBinding.inflate(LayoutInflater.from(context), this, true)

    init {
        binding.btnSetting.setPreventDoubleClick {
            settingClick.invoke()
        }
        binding.btnTutorial.setPreventDoubleClick {
            tutorialClick.invoke()
        }
        binding.btnStartRecord.setPreventDoubleClick {
            startRecordClick.invoke()
        }
    }
}