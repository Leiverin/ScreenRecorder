package com.volio.vn.boom_project.ui

import android.content.Context
import android.os.Bundle
import androidx.navigation.fragment.NavHostFragment
import com.hjq.language.MultiLanguages
import com.tencent.mmkv.MMKV
import com.volio.vn.boom_project.R
import com.volio.vn.boom_project.base.BaseActivity
import com.volio.vn.boom_project.databinding.ActivityMainBinding
import com.volio.vn.boom_project.extension.mimeType
import com.volio.vn.boom_project.ui.language.Language
import com.volio.vn.boom_project.utils.Constants
import com.volio.vn.boom_project.utils.FileUtils
import dagger.hilt.android.AndroidEntryPoint
import java.util.Locale

@AndroidEntryPoint
class MainActivity : BaseActivity<ActivityMainBinding>() {
    override fun layoutRes(): Int = R.layout.activity_main

    override fun initView() {
        wasDestroyMain = false
        try {
            val currentLang = MMKV.defaultMMKV().decodeParcelable(
                Language.LANGUAGE_KEY,
                Language.LanguageEntity::class.java,
                Language.languages[0]
            )
            MultiLanguages.setAppLanguage(this, Locale(currentLang!!.locale))// set language
        } catch (_: java.lang.Exception) {
        }
        intent.extras?.let {
            setUpNav()
        }
    }

    override fun observeData() {

    }

    private fun setUpNav(){
        val navHostFragment = supportFragmentManager.findFragmentById(R.id.nav_host_fragment) as NavHostFragment
        val inflater = navHostFragment.navController.navInflater
        val graph = inflater.inflate(R.navigation.main_nav)
        navController = navHostFragment.navController
        if (intent.extras != null){
            when(intent.extras!!.getString(Constants.EXTRA_ACTION_TO_CHANGE_SCREEN)){
                Constants.ACTION_TO_HOME -> {
                    navController.navigate(R.id.homeFragment)
                }
                Constants.ACTION_TO_SETTING -> {
                    navController.navigate(R.id.settingFragment)
                }
                Constants.ACTION_TO_DETAIL_VIDEO -> {
                    val path = intent.extras?.getString(Constants.EXTRA_PATH_TO_DETAIL)
                    moveToDetail(path)
                }
                else -> {
                    navController.navigate(R.id.splashFragment)
                }
            }
        }else{
            navController.navigate(R.id.splashFragment)
        }
        navController.setGraph(graph, intent.extras)
    }

    private fun moveToDetail(path: String?) {
        path?.let {
            if (!FileUtils.isImage(it.mimeType())) {
                navController.navigate(R.id.VideoPlayFragment, Bundle().apply {
                    putString(Constants.EXTRA_PATH_TO_DETAIL, path)
                }, null, null)
            }else{
                navController.navigate(R.id.imagePreviewFragment, Bundle().apply {
                    putString(Constants.EXTRA_PATH_TO_DETAIL, path)
                }, null, null)
            }
        }
    }

    override fun attachBaseContext(newBase: Context?) {
        kotlin.runCatching {
            super.attachBaseContext(MultiLanguages.attach(newBase))
        }
    }

    companion object {
        var wasDestroyMain = false
    }

    override fun onDestroy() {
        super.onDestroy()
        wasDestroyMain = true
    }

}
