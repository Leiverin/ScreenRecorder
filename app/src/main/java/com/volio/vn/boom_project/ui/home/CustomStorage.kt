package com.volio.vn.boom_project.ui.home

import android.content.Context
import android.util.AttributeSet
import android.view.LayoutInflater
import android.widget.FrameLayout
import androidx.constraintlayout.widget.ConstraintSet
import com.volio.vn.boom_project.R
import com.volio.vn.boom_project.databinding.LayoutStorageBinding

class CustomStorage @JvmOverloads constructor(
    context: Context, attrs: AttributeSet? = null, defStyleAttr: Int = 0
) : FrameLayout(context, attrs, defStyleAttr) {
    var binding: LayoutStorageBinding =
        LayoutStorageBinding.inflate(LayoutInflater.from(context), this, true)

    fun setProgress(progress: Float, storage: String) {
        val set = ConstraintSet()
        set.clone(binding.clout)
        set.constrainPercentHeight(R.id.viewProgress, 1f)
        set.constrainPercentWidth(R.id.viewProgress, progress)
        set.applyTo(binding.clout)
        binding.tvStorage.text = storage
    }
}