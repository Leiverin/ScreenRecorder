package com.volio.vn.boom_project.ui

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.content.IntentFilter
import android.os.Bundle
import android.util.Log
import androidx.core.view.WindowCompat
import androidx.core.view.WindowInsetsCompat
import androidx.core.view.WindowInsetsControllerCompat
import androidx.navigation.NavGraph
import androidx.navigation.fragment.NavHostFragment
import com.admob.AdType
import com.admob.TAdCallback
import com.admob.ads.open.AdmobOpenResume
import com.hjq.language.MultiLanguages
import com.tencent.mmkv.MMKV
import com.volio.vn.boom_project.R
import com.volio.vn.boom_project.base.BaseActivity
import com.volio.vn.boom_project.databinding.ActivityMainBinding
import com.volio.vn.boom_project.extension.isUpsideDownCake
import com.volio.vn.boom_project.extension.mimeType
import com.volio.vn.boom_project.extension.plusAction
import com.volio.vn.boom_project.ui.language.Language
import com.volio.vn.boom_project.utils.Constants
import com.volio.vn.boom_project.utils.FileUtils
import com.volio.vn.boom_project.utils.mmkv.MMKVUtils
import com.volio.vn.data.models.MediaModel
import dagger.hilt.android.AndroidEntryPoint
import java.util.Locale

@AndroidEntryPoint
class MainActivity : BaseActivity<ActivityMainBinding>() {
    override fun layoutRes(): Int = R.layout.activity_main

    override fun initView() {
        wasStopMain = false
        try {
            val currentLang = MMKV.defaultMMKV().decodeParcelable(
                Language.LANGUAGE_KEY,
                Language.LanguageEntity::class.java,
                Language.languages[0]
            )
            MultiLanguages.setAppLanguage(this, Locale(currentLang!!.locale))// set language
        } catch (_: java.lang.Exception) {
        }
        setUpNav()
        if (!MMKVUtils.isPremium && !Constants.adResumeLoaded) {
            Log.d("TAGGGG", "initView: run main")
            AdmobOpenResume.load("ADMOB_AppOpenAds_Resume", object : TAdCallback {
                override fun onAdLoaded(adUnit: String, adType: AdType) {
                    super.onAdLoaded(adUnit, adType)
                    Constants.adResumeLoaded = true
                }
            })
        }
    }

    override fun observeData() {

    }

    private fun setUpNav() {
        val navHostFragment =
            supportFragmentManager.findFragmentById(R.id.nav_host_fragment) as NavHostFragment
        val inflater = navHostFragment.navController.navInflater
        val graph = inflater.inflate(R.navigation.main_nav)
        if (intent.extras != null) {
            when (intent.extras!!.getString(Constants.EXTRA_ACTION_TO_CHANGE_SCREEN)) {
                Constants.ACTION_TO_HOME -> {
                    graph.setStartDestination(R.id.homeFragment)
                }

                Constants.ACTION_TO_SETTING -> {
                    graph.setStartDestination(R.id.settingFragment)
                }

                Constants.ACTION_TO_DETAIL_VIDEO -> {
                    val path = intent.extras?.getString(Constants.EXTRA_PATH_TO_DETAIL)
                    moveToDetail(path, graph)
                }

                Constants.ACTION_TO_EDIT_VIDEO -> {
                    graph.setStartDestination(R.id.videoEditFragment)
                }

                Constants.ACTION_TO_EDIT_PHOTO -> {
                    graph.setStartDestination(R.id.imageEditFragment)
                }

                else -> {
                    graph.setStartDestination(R.id.splashFragment)
                }
            }
        } else {
            graph.setStartDestination(R.id.splashFragment)
        }
        navController = navHostFragment.navController
        navController.setGraph(graph, intent.extras)
    }

    private fun moveToDetail(path: String?, navGraph: NavGraph? = null) {
        if (navGraph != null) {
            path?.let {
                if (FileUtils.isImage(it.mimeType()))
                    navGraph.setStartDestination(R.id.imagePreviewFragment)
                else
                    navGraph.setStartDestination(R.id.videoPreviewFragment)
            }
            return
        }
        path?.let {
            FileUtils.getInfoPath(this, it) { mediaModel ->
                if (mediaModel != null) {
                    if (mediaModel.typeFile == MediaModel.VIDEO) {
                        navController.navigate(R.id.videoPreviewFragment, Bundle().apply {
                            putParcelable(Constants.EXTRA_MEDIA_MODEL_TO_PREVIEW, mediaModel)
                        }, null, null)
                    } else {
                        navController.navigate(R.id.imagePreviewFragment, Bundle().apply {
                            putParcelable(Constants.EXTRA_MEDIA_MODEL_TO_PREVIEW, mediaModel)
                        }, null, null)
                    }
                }
            }
        }
    }

    override fun attachBaseContext(newBase: Context?) {
        kotlin.runCatching {
            super.attachBaseContext(MultiLanguages.attach(newBase))
        }
    }

    override fun onStart() {
        super.onStart()
        wasStopMain = false
        if (isUpsideDownCake()) {
            registerReceiver(
                receiver,
                IntentFilter(packageName.plusAction(Constants.ACTION_CHANGE_SCREEN_BROADCAST)),
                RECEIVER_EXPORTED
            )
        } else {
            registerReceiver(
                receiver,
                IntentFilter(packageName.plusAction(Constants.ACTION_CHANGE_SCREEN_BROADCAST))
            )
        }
    }

    override fun onStop() {
        super.onStop()
        wasStopMain = true
        unregisterReceiver(receiver)
    }

    override fun onResume() {
        super.onResume()
        hideSystemNavigation()
    }

    override fun onWindowFocusChanged(hasFocus: Boolean) {
        super.onWindowFocusChanged(hasFocus)
        hideSystemNavigation()
    }

    private fun hideSystemNavigation() {
        this.let { act ->
            WindowCompat.getInsetsController(act.window, binding.root).let {
                it.hide(WindowInsetsCompat.Type.navigationBars())
                it.hide(WindowInsetsCompat.Type.statusBars())
                it.systemBarsBehavior =
                    WindowInsetsControllerCompat.BEHAVIOR_SHOW_TRANSIENT_BARS_BY_SWIPE
            }
        }
    }

    private val receiver = object : BroadcastReceiver() {
        override fun onReceive(context: Context, intent: Intent) {
            val navHostFragment =
                supportFragmentManager.findFragmentById(R.id.nav_host_fragment) as NavHostFragment
            navController = navHostFragment.navController
            val currentDestinationId = navController.currentDestination?.id
            when (intent.extras?.getString(Constants.EXTRA_ACTION_TO_CHANGE_SCREEN)) {
                Constants.ACTION_TO_SETTING -> {
                    if (currentDestinationId != R.id.settingFragment) {
                        navController.navigate(R.id.settingFragment)
                    }
                }

                Constants.ACTION_TO_HOME -> {
                    if (currentDestinationId != R.id.homeFragment) {
                        navController.navigate(R.id.homeFragment)
                    }
                }

                Constants.ACTION_TO_DETAIL_VIDEO -> {
                    val path = intent.extras?.getString(Constants.EXTRA_PATH_TO_DETAIL)
                    path?.let {
                        moveToDetail(path)
                    }
                }

                Constants.ACTION_TO_EDIT_VIDEO -> {
                    val path = intent.extras?.getString(Constants.EXTRA_PATH_TO_DETAIL)
                    navController.navigate(R.id.videoEditFragment, Bundle().apply {
                        putString(Constants.EXTRA_PATH_TO_EDIT, path)
                    }, null, null)
                }

                Constants.ACTION_TO_EDIT_PHOTO -> {
                    val path = intent.extras?.getString(Constants.EXTRA_PATH_TO_DETAIL)
                    navController.navigate(R.id.imageEditFragment, Bundle().apply {
                        putString(Constants.EXTRA_PATH_TO_EDIT, path)
                    }, null, null)
                }
            }
        }
    }

    companion object {
        var wasStopMain = false
    }
}
