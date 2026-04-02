package com.volio.vn.boom_project.ui.home

import android.content.Context
import android.util.AttributeSet
import android.view.LayoutInflater
import android.widget.FrameLayout
import com.volio.vn.boom_project.R
import com.volio.vn.boom_project.databinding.LayoutHomeNavBinding
import com.volio.vn.boom_project.engine.record.StateRecord
import com.volio.vn.common.utils.setPreventDoubleClick

class CustomBottomNavigation @JvmOverloads constructor(
    context: Context, attrs: AttributeSet? = null, defStyleAttr: Int = 0
) : FrameLayout(context, attrs, defStyleAttr) {

    var videoClick: () -> Unit = {}
    var screenshotClick: () -> Unit = {}
    var startRecordClick: () -> Unit = {}
    var binding: LayoutHomeNavBinding =
        LayoutHomeNavBinding.inflate(LayoutInflater.from(context), this, true)

    init {
        binding.btnVideo.setPreventDoubleClick {
            videoClick.invoke()
        }
        binding.btnScreenshot.setPreventDoubleClick {
            screenshotClick.invoke()
        }
        binding.btnStartRecord.setPreventDoubleClick {
            startRecordClick.invoke()
        }
        binding.tvStartRecord.isSelected = true
    }

    fun setStatusRecord(stateRecord: StateRecord) {
        if (stateRecord == StateRecord.STOPPED) {
            binding.ivStartRecord.setImageResource(R.drawable.ic_start_record)
            binding.tvStartRecord.text = context.getString(com.example.common.R.string.start_recording)
            binding.tvStartRecord.isSelected = true
        } else {
            binding.ivStartRecord.setImageResource(R.drawable.ic_stop_fab)
        }
    }

    fun setEnableRecord(isEnable: Boolean) {
        binding.btnStartRecord.isEnabled = isEnable
    }

    fun setTimeRecord(timeRecording: String) {
        binding.tvStartRecord.text = timeRecording
    }

}