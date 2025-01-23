package com.volio.vn.boom_project

import android.app.Application
import android.content.Context
import android.os.Bundle
import android.os.PowerManager
import android.widget.Toast
import androidx.appcompat.app.AppCompatDelegate
import androidx.lifecycle.DefaultLifecycleObserver
import androidx.lifecycle.LifecycleOwner
import androidx.lifecycle.ProcessLifecycleOwner
import com.admob.AdType
import com.admob.Ads
import com.admob.TAdCallback
import com.admob.ads.AdsSDK
import com.admob.isEnable
import com.google.android.gms.ads.LoadAdError
import com.google.android.gms.ads.MobileAds
import com.google.android.gms.ads.RequestConfiguration
import com.google.firebase.FirebaseApp
import com.google.firebase.ktx.Firebase
import com.google.firebase.remoteconfig.ktx.remoteConfig
import com.google.firebase.remoteconfig.ktx.remoteConfigSettings
import com.google.gson.Gson
import com.hjq.language.MultiLanguages
import com.tencent.mmkv.MMKV
import com.volio.vn.boom_project.engine.activities.CaptureScreenshotActivity
import com.volio.vn.boom_project.engine.activities.CapturedScreenActivity
import com.volio.vn.boom_project.engine.activities.PermissionActivity
import com.volio.vn.boom_project.engine.notifications.NotificationController
import com.volio.vn.boom_project.ui.MainActivity
import com.volio.vn.boom_project.ui.language.Language
import com.volio.vn.boom_project.ui.splash.SplashFragment
import com.volio.vn.boom_project.utils.Constants
import com.volio.vn.boom_project.utils.mmkv.MMKVUtils
import com.volio.vn.boom_project.utils.tracking.ScreenTracking
import com.volio.vn.boom_project.utils.tracking.Tracking
import com.zxy.recovery.callback.RecoveryCallback
import com.zxy.recovery.core.Recovery
import dagger.hilt.android.HiltAndroidApp
import timber.log.Timber
import java.lang.Exception
import java.util.Locale
import javax.inject.Inject


@HiltAndroidApp
class VolioApplication : Application() {

    companion object{
        var inBackground: Boolean = false
    }

    @Inject
    lateinit var notificationController: NotificationController

    override fun onCreate() {
        super.onCreate()

        // Init MMKV - Key_value storage like SharePreferences
        // https://github.com/Tencent/MMKV/wiki/android_tutorial
        MMKV.initialize(this)
        foreSetLightMode()
        FirebaseApp.initializeApp(this)
        if (BuildConfig.DEBUG) {
            Timber.plant(Timber.DebugTree())
        }
        MultiLanguages.init(this)

        notificationController.createChannel()
        if (MMKVUtils.firstOpen){
            try {
                val currentLang = MMKV.defaultMMKV().decodeParcelable(
                    Language.LANGUAGE_KEY,
                    Language.LanguageEntity::class.java,
                    Language.languages[0]
                )?: Language.languages[0]
                MultiLanguages.setAppLanguage(this, Locale(currentLang.locale))// set language
            } catch (_: Exception) {
            }
        }
        ProcessLifecycleOwner.get().lifecycle.addObserver(AppLifecycleListener())
        Recovery.getInstance()
            .debug(BuildConfig.DEBUG)
            .recoverInBackground(false)
            .recoverStack(true)
            .mainPage(MainActivity::class.java)
            .recoverEnabled(true)
            .callback(object : RecoveryCallback {
                override fun stackTrace(stackTrace: String?) {
                    Timber.e(stackTrace)
                }

                override fun cause(cause: String?) {
                    Timber.e(cause)
                }

                override fun exception(
                    throwExceptionType: String?,
                    throwClassName: String?,
                    throwMethodName: String?,
                    throwLineNumber: Int
                ) {
                    Timber.e(throwExceptionType, throwClassName, throwMethodName, throwLineNumber)
                }

                override fun throwable(throwable: Throwable?) {
                    Timber.e(throwable)
                }
            })
            .silent(false, Recovery.SilentMode.RECOVER_ACTIVITY_STACK)
            .init(this)
        configAds()
        getRemoteData()
    }

    private fun getRemoteData() {
        Firebase.remoteConfig.apply {
            setConfigSettingsAsync(remoteConfigSettings { minimumFetchIntervalInSeconds = 0 })
            setDefaultsAsync(R.xml.remote_config_defaults)
            fetchAndActivate().addOnCompleteListener { task ->
                if (task.isSuccessful) {
                    runCatching {
                        val data = getString("ads_config")
                        val ads = Gson().fromJson(data, Ads::class.java)
                        val nativeCollapse = ads.listAdsChild.find { it.spaceName == "ADMOB_Native_collab-home" }
                        if (nativeCollapse != null){
                            Constants.nativeCollapseId = if (nativeCollapse.isEnable()) nativeCollapse.adsId else ""
                        }
                        MMKVUtils.timeGapNativeCollapse = getLong(Constants.TIME_GAP_NATIVE_COLLAPSE)
                        MMKVUtils.enableNativeCollapse = getBoolean(Constants.ENABLE_NATIVE_COLLAPSE)
                        MMKVUtils.enableFavouriteScreen = getBoolean(Constants.ENABLE_FAVOURITE_SCREEN)
                        MMKVUtils.enableNewLanguageScreen = getBoolean(Constants.ENABLE_NEW_LANGUAGE_SCREEN)
                    }
                }
            }
        }
    }

    private fun isIgnoringBatteryOptimizations(context: Context): Boolean {
        val powerManager = context.getSystemService(Context.POWER_SERVICE) as PowerManager
        return powerManager.isIgnoringBatteryOptimizations(context.packageName)
    }

    override fun attachBaseContext(newBase: Context?) {
        kotlin.runCatching {
            super.attachBaseContext(MultiLanguages.attach(newBase))
        }
    }

    private fun foreSetLightMode(){
        kotlin.runCatching {
            if(AppCompatDelegate.getDefaultNightMode() != AppCompatDelegate.MODE_NIGHT_NO){
                AppCompatDelegate.setDefaultNightMode(AppCompatDelegate.MODE_NIGHT_NO)
            }
        }
    }

    private fun configAds() {
        AdsSDK.init(this,"admod_id.json", "ads_config", false)
            .setAdCallback(adCallback)
            .enableAppsflyer("4Ti9yuyaVb6BJMoy25gWUP")
            .setIgnoreAdResume(SplashFragment::class.java, PermissionActivity::class.java, CapturedScreenActivity::class.java, CaptureScreenshotActivity::class.java)
            .setAutoTrackingPaidValueInSdk(false)

        val testDeviceIds = listOf("8F804E0906B3F375A5B4CA05F4B60884")
        val configuration = RequestConfiguration.Builder().setTestDeviceIds(testDeviceIds).build()
        MobileAds.setRequestConfiguration(configuration)
    }

    private val adCallback = object : TAdCallback {
        override fun onAdClicked(adUnit: String, adType: AdType) {
            if (BuildConfig.DEBUG){
                Toast.makeText(
                    this@VolioApplication,
                    adUnit,
                    Toast.LENGTH_SHORT
                ).show()
            }
            // Log AdClick inside AdSdk
        }

        override fun onAdClosed(adUnit: String, adType: AdType) {
        }

        override fun onAdDismissedFullScreenContent(adUnit: String, adType: AdType) {
        }

        override fun onAdShowedFullScreenContent(adUnit: String, adType: AdType) {
        }

        override fun onAdFailedToShowFullScreenContent(error : String, adUnit: String, adType: AdType) {
            toastDebug("  onAdFailedToShowFullScreenContent($adUnit, $adType)")
        }

        override fun onAdFailedToLoad(adUnit: String, adType: AdType, error: LoadAdError) {
            toastDebug("  onAdFailedToLoad($adUnit, $adType)")
        }

        override fun onAdImpression(adUnit: String, adType: AdType) {
        }

        override fun onAdLoaded(adUnit: String, adType: AdType) {
            toastDebug("  onAdLoaded($adUnit, $adType)")
        }

        override fun onAdOpened(adUnit: String, adType: AdType) {
        }

        override fun onPaidValueListener(bundle: Bundle) {
            super.onPaidValueListener(bundle)
            val type = bundle.getString("ad_type")
            val id = bundle.getString("ad_unit_id")

            if (type == "OpenApp" && id == "ca-app-pub-8541569573502186/6290983396"){
                Tracking.logPairValueOpen(ScreenTracking.currentScreen, ScreenTracking.currentScreen, bundle)
            }
        }
    }

    private fun toastDebug(text: CharSequence) {
        if (BuildConfig.DEBUG) {
            Toast.makeText(this@VolioApplication, text, Toast.LENGTH_SHORT).show()
        }
    }

}

class AppLifecycleListener : DefaultLifecycleObserver {

    override fun onStart(owner: LifecycleOwner) {
        VolioApplication.inBackground = false
    }

    override fun onStop(owner: LifecycleOwner) {
        Tracking.logEvent("in_background")
        VolioApplication.inBackground = true
    }
}
