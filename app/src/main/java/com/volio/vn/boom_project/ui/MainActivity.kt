package com.volio.vn.boom_project.ui

import android.content.Context
import android.os.Bundle
import androidx.appcompat.app.AppCompatActivity
import androidx.navigation.NavController
import androidx.navigation.NavGraph
import androidx.navigation.fragment.NavHostFragment
import com.hjq.language.MultiLanguages
import com.tencent.mmkv.MMKV
import com.volio.vn.boom_project.R
import com.volio.vn.boom_project.ui.language.Language
import com.volio.vn.boom_project.utils.Constants
import dagger.hilt.android.AndroidEntryPoint
import java.util.Locale

@AndroidEntryPoint
class MainActivity : AppCompatActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_main)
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

    private fun setUpNav(){
        val navHostFragment = supportFragmentManager.findFragmentById(R.id.nav_host_fragment) as NavHostFragment
        val inflater = navHostFragment.navController.navInflater
        val graph = inflater.inflate(R.navigation.main_nav)
        val navController = navHostFragment.navController
        if (intent.extras != null){
            when(intent.extras!!.getString(Constants.EXTRA_ACTION_TO_CHANGE_SCREEN)){
                Constants.ACTION_TO_HOME -> {
                    navController.navigate(R.id.homeFragment)
                }
                Constants.ACTION_TO_SETTING -> {
                    navController.navigate(R.id.settingFragment)
                }
//                Constants.ACTION_TO_DETAIL_VIDEO -> {
//                    navController.navigate(R.id.VideoPlayFragment)
//                }
                else -> {
                    navController.navigate(R.id.splashFragment)
                }
            }
        }else{
            navController.navigate(R.id.splashFragment)
        }
        navController.setGraph(graph, intent.extras)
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
