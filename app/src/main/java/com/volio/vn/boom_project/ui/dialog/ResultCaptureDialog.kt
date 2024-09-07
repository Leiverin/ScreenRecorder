package com.volio.vn.boom_project.ui.dialog

import android.media.MediaMetadataRetriever
import android.os.Handler
import androidx.fragment.app.FragmentManager
import com.volio.vn.boom_project.R
import com.volio.vn.boom_project.base.BaseDialog
import com.volio.vn.boom_project.databinding.DialogResultCapturedBinding
import com.volio.vn.boom_project.extension.beGone
import com.volio.vn.boom_project.extension.getFormattedDuration
import com.volio.vn.boom_project.extension.mimeType
import com.volio.vn.boom_project.extension.toTimeString
import com.volio.vn.boom_project.ui.loadImage
import com.volio.vn.boom_project.utils.FileUtils
import com.volio.vn.common.utils.setPreventDoubleClick
import kotlinx.coroutines.CoroutineExceptionHandler
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

class ResultCaptureDialog (
    private val fragmentManager: FragmentManager,
): BaseDialog<DialogResultCapturedBinding>() {

    private var path: String = ""

    var onEventResultCapturedListener: IOnResultCapturedListener? = null

    override fun onViewReady() {
        initData()
        initEvents()
        loadBannerLarge(binding.layoutAds, "ADMOB_Banner_Finish")
    }

    fun setPath(path: String) {
        this.path = path
    }

    private fun initEvents() {
        binding.btnHome.setPreventDoubleClick {
            dismissDialog()
            onEventResultCapturedListener?.onMoveToHome()
        }
        binding.btnCut.setPreventDoubleClick {
            dismissDialog()
            onEventResultCapturedListener?.onMoveToCut()
        }
        binding.btnEditImage.setPreventDoubleClick {
            dismissDialog()
            onEventResultCapturedListener?.onMoveToEdit()
        }
        binding.btnDelete.setPreventDoubleClick {
            onEventResultCapturedListener?.onDelete()
        }
        binding.btnShare.setPreventDoubleClick {
            onEventResultCapturedListener?.onShare()
        }
        binding.btnClose.setPreventDoubleClick {
            dismissDialog()
            onEventResultCapturedListener?.onClose()
        }
        binding.imgResult.setPreventDoubleClick {
            dismissDialog()
            onEventResultCapturedListener?.onMoveToDetail()
        }
    }

    private fun initData() {
        binding.imgResult.loadImage(url = path)
        if (FileUtils.isImage(path.mimeType())){
            binding.tvTitle.text = context?.resources?.getString(R.string.screenshot_saved)
            binding.tvTitle.isSelected = true
            binding.btnCut.beGone()
            binding.tvDuration.beGone()
            binding.imgPlay.beGone()
        }else{
            binding.btnEditImage.beGone()
            binding.imgScreenShot.beGone()
            getDurationOfVideo()
        }
    }

    private fun getDurationOfVideo() {
        CoroutineScope(Dispatchers.IO + CoroutineExceptionHandler { _, throwable -> }).launch {
            val retriever = MediaMetadataRetriever()
            runCatching {
                retriever.setDataSource(path)
                val duration = retriever.extractMetadata(MediaMetadataRetriever.METADATA_KEY_DURATION)
                withContext(Dispatchers.Main){
                    binding.tvDuration.text = ((duration?.toLongOrNull() ?: 1L) / 1000L).getFormattedDuration(true)
                }
            }
            retriever.release()
        }
    }

    override fun layoutRes(): Int = R.layout.dialog_result_captured

    fun showDialog(){
        if (!this.isAdded){ show(fragmentManager, this::class.java.name) }
    }

    fun dismissDialog(){
        if (this.isAdded) dismiss()
    }

    interface IOnResultCapturedListener{
        fun onClose()
        fun onMoveToHome()
        fun onMoveToEdit()
        fun onMoveToCut()
        fun onDelete()
        fun onShare()
        fun onMoveToDetail()
    }
}