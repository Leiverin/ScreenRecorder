package com.volio.vn.boom_project.ui.home

import android.annotation.SuppressLint
import android.content.Context
import android.view.LayoutInflater
import android.widget.PopupWindow
import android.widget.RelativeLayout
import androidx.fragment.app.viewModels
import com.volio.vn.boom_project.R
import com.volio.vn.boom_project.base.BaseFragment
import com.volio.vn.boom_project.databinding.FragmentHomeBinding
import com.volio.vn.boom_project.extension.askWriteStoragePermission
import com.volio.vn.boom_project.itemMedia
import com.volio.vn.boom_project.ui.view_model.MediaViewModel
import com.volio.vn.boom_project.utils.FileUtils
import com.volio.vn.common.utils.setPreventDoubleClick
import com.volio.vn.data.models.MediaModel
import dagger.hilt.android.AndroidEntryPoint


@AndroidEntryPoint
class HomeFragment : BaseFragment<FragmentHomeBinding, HomeNavigation>() {
    var popupWindow: PopupWindow? = null
    val viewModel: HomeViewModel by viewModels()
    val mediaViewModel: MediaViewModel by viewModels()
    override val navigation = HomeNavigation(this)

    override fun getLayoutId() = com.volio.vn.boom_project.R.layout.fragment_home

    override fun observersData() {
        viewModel.stateCurrent.observe(viewLifecycleOwner) {
        }
        mediaViewModel.listMedia.observe(viewLifecycleOwner) {
            binding.ercMedia.requestModelBuild()
        }
    }

    override fun initListener() {
        binding.bottomNav.apply {
            settingClick = {
                navigation.navToSetting()
            }
            tutorialClick = {
                showPopupMenu()
            }
            startRecordClick = {}
        }
        binding.btnVideo.setPreventDoubleClick {
            navigation.navToVideoRecorder()
        }
        binding.btnImages.setPreventDoubleClick {
            navigation.navToScreenShort()
        }
    }
    fun showPopupMenu(){
//        val popup = PopupMenu(requireContext(), binding.bottomNav)
//        popup.menuInflater.inflate(com.volio.vn.boom_project.R.menu.menu_image_popup, popup.menu)
//        popup.setOnMenuItemClickListener { true }
//        popup.show()
        popupWindow?.showAsDropDown(binding.bottomNav)
    }
    override fun onViewReady() {
        initData()
        initRcv()
        getPermission()
    }
    fun setPopup(){
        context?.let {
            val inflater = it.applicationContext.getSystemService(Context.LAYOUT_INFLATER_SERVICE) as LayoutInflater
            val view = inflater.inflate(R.layout.layout_countdown, null)

//            Start = view!!.findViewById(android.R.id.start_btn) as RelativeLayout
//            Pause = view!!.findViewById(android.R.id.pause_btn) as RelativeLayout
//            Stop = view!!.findViewById(android.R.id.stop_btn) as RelativeLayout

            popupWindow = PopupWindow(view, 300, RelativeLayout.LayoutParams.WRAP_CONTENT, true)
        }
    }

    private fun initRcv() {
        binding.ercMedia.withModels {
            mediaViewModel.listMedia.value?.forEach { mediaModel ->
                itemMedia {
                    id(mediaModel.id)
                    setPath(mediaModel.path)
                    isVideo(mediaModel.typeFile == MediaModel.VIDEO)
                    onClickListener { _ ->
                        if (mediaModel.typeFile == MediaModel.IS_VIDEO){
                            navigation.navToVideoRecorder()
                        }else{
                            navigation.navToScreenShort()
                        }
                    }
                }
            }
        }
    }

    fun getPermission() {
        if (mediaViewModel.permissionManager.hasReadStoragePermission()) {
            context?.let { mediaViewModel.getListMediaHome(it) }
        } else {
            askWriteStoragePermission {
                if (it.isAccepted) {
                    context?.let { mediaViewModel.getListMediaHome(it) }
                }
            }
        }
    }

    @SuppressLint("SetTextI18n")
    private fun initData() {
        binding.pgStorage.setProgress(FileUtils.getStoragePercent())
        binding.tvStorage.text = FileUtils.getStorateValue()
    }

    override fun screenName(): String = ""


}