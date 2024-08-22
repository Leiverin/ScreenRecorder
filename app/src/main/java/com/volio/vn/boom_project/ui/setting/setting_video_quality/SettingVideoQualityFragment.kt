package com.volio.vn.boom_project.ui.setting.setting_video_quality

import androidx.fragment.app.viewModels
import com.volio.vn.boom_project.R
import com.volio.vn.boom_project.base.BaseFragment
import com.volio.vn.boom_project.databinding.FragmentSettingVideoQualityBinding
import com.volio.vn.boom_project.itemVideoSettings
import com.volio.vn.boom_project.utils.DataUtils
import com.volio.vn.boom_project.utils.mmkv.MMKVUtils
import com.volio.vn.common.utils.setBackPressListener
import com.volio.vn.common.utils.setPreventDoubleClick
import dagger.hilt.android.AndroidEntryPoint

@AndroidEntryPoint
class SettingVideoQualityFragment : BaseFragment<FragmentSettingVideoQualityBinding, SettingVideoQualityNavigation>() {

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
    }

    private fun initRvFps() {
        binding.rvFps.withModels {
            DataUtils.listFps().forEachIndexed { index, i ->
                itemVideoSettings {
                    id(index)
                    text(if (i == 0) context?.resources?.getString(R.string.auto) else i.toString())
                    isSelected(fpsCurrent == i)
                    onClick{ _ ->
                        fpsCurrent = i
                        binding.rvFps.requestModelBuild()
                    }
                }
            }
        }
    }

    private fun initRvQuality() {
        binding.rvQuality.withModels {
            DataUtils.listMbps().forEachIndexed { index, pair ->
                itemVideoSettings {
                    id(index)
                    text(pair.first)
                    isSelected(bitRateCurrent == pair.second)
                    onClick{ _ ->
                        bitRateCurrent = pair.second
                        binding.rvQuality.requestModelBuild()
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
                    onClick{ _ ->
                        resolution = pair.second
                        binding.rvResolution.requestModelBuild()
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
            MMKVUtils.fpsCurrent = fpsCurrent
            MMKVUtils.resolution = resolution
            MMKVUtils.bitRate = bitRateCurrent
            navigation.popBackStack()
        }
    }

    override fun screenName(): String = ""
}
