package com.volio.vn.boom_project

import android.app.Application
import android.content.Context
import androidx.appcompat.app.AppCompatDelegate
import com.hjq.language.MultiLanguages
import com.tencent.mmkv.MMKV
import com.volio.vn.boom_project.engine.notifications.NotificationController
import com.volio.vn.boom_project.ui.MainActivity
import com.zxy.recovery.callback.RecoveryCallback
import com.zxy.recovery.core.Recovery
import dagger.hilt.android.HiltAndroidApp
import timber.log.Timber
import javax.inject.Inject


@HiltAndroidApp
class VolioApplication : Application() {

    @Inject
    lateinit var notificationController: NotificationController

    override fun onCreate() {
        super.onCreate()

        // Init MMKV - Key_value storage like SharePreferences
        // https://github.com/Tencent/MMKV/wiki/android_tutorial
        MMKV.initialize(this)
        foreSetLightMode()

        if (BuildConfig.DEBUG) {
            Timber.plant(Timber.DebugTree())
        }
        MultiLanguages.init(this)

        notificationController.createChannel()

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
}
