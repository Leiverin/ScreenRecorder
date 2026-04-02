package com.volio.vn.boom_project.ui.setting.setting_video_quality

import androidx.fragment.app.viewModels
import com.volio.vn.boom_project.R
import com.volio.vn.boom_project.base.BaseFragment
import com.volio.vn.boom_project.databinding.FragmentSettingVideoQualityBinding
import com.volio.vn.boom_project.engine.record.RecordController
import com.volio.vn.boom_project.engine.record.StateRecord
import com.volio.vn.boom_project.extension.toast
import com.volio.vn.boom_project.itemVideoSettings
import com.volio.vn.boom_project.utils.DataUtils
import com.volio.vn.boom_project.utils.mmkv.MMKVUtils
import com.volio.vn.boom_project.utils.tracking.ScreenTracking
import com.volio.vn.common.utils.setBackPressListener
import com.volio.vn.common.utils.setPreventDoubleClick
import dagger.hilt.android.AndroidEntryPoint
import javax.inject.Inject

@AndroidEntryPoint
class SettingVideoQualityFragment :
    BaseFragment<FragmentSettingVideoQualityBinding, SettingVideoQualityNavigation>() {

    @Inject
    lateinit var recordController: RecordController

    private var fpsCurrent = MMKVUtils.fpsCurrent
    private var resolution = MMKVUtils.resolution
    private var bitRateCurrent = MMKVUtils.bitRate

    val viewModel: SettingVideoQualityViewModel by viewModels()

    override val navigation = SettingVideoQualityNavigation(this)

    override fun getLayoutId() = R.layout.fragment_setting_video_quality

    override fun observersData() {

    }

    override fun onViewReady() {
        initRvResolutions()
        initRvQuality()
        initRvFps()
        loadNative(
            binding.layoutAds,
            "ADMOB_Native_settingVideo",
            R.layout.layout_native_large,
            screenName()
        )
    }

    private fun initRvFps() {
        binding.rvFps.withModels {
            DataUtils.listFps().forEachIndexed { index, i ->
                itemVideoSettings {
                    id(index)
                    text(if (i == 0) context?.resources?.getString(com.example.common.R.string.auto) else i.toString())
                    isSelected(fpsCurrent == i)
                    onClick { _ ->
                        actionWithCondition {
                            fpsCurrent = i
                            binding.rvFps.requestModelBuild()
                        }
                    }
                }
            }
        }
    }

    private fun initRvQuality() {
        binding.rvQuality.withModels {
            DataUtils.listMbps(context).forEachIndexed { index, pair ->
                itemVideoSettings {
                    id(index)
                    text(pair.first)
                    isSelected(bitRateCurrent == pair.second)
                    onClick { _ ->
                        actionWithCondition {
                            bitRateCurrent = pair.second
                            binding.rvQuality.requestModelBuild()
                        }
                    }
                }
            }
        }
    }

    private fun initRvResolutions() {
        binding.rvResolution.withModels {
            DataUtils.listResolutions().forEachIndexed { index, pair ->
                itemVideoSettings {
                    id(index)
                    text(pair.first)
                    isSelected(resolution == pair.second)
                    onClick { _ ->
                        actionWithCondition {
                            resolution = pair.second
                            binding.rvResolution.requestModelBuild()
                        }
                    }
                }
            }
        }
    }

    override fun initListener() {
        setBackPressListener(binding.btnBack) {
            navigation.popBackStack()
        }
        binding.btnDone.setPreventDoubleClick {
            actionWithCondition {
                MMKVUtils.fpsCurrent = fpsCurrent
                MMKVUtils.resolution = resolution
                MMKVUtils.bitRate = bitRateCurrent
                context?.toast(com.example.common.R.string.set_up_successfully)
                navigation.popBackStack()
            }
        }
    }

    override fun screenName(): String = ScreenTracking.screenSettingVideo

    private fun actionWithCondition(action: () -> Unit) {
        if (recordController.stateRecord().value != StateRecord.STOPPED) {
            context?.toast(getString(com.example.common.R.string.cannot_adjust_settings_while_recording))
        } else {
            action.invoke()
        }
    }

}
