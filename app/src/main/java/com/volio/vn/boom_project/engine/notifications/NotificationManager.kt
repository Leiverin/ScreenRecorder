package com.volio.vn.boom_project.engine.notifications

import android.annotation.SuppressLint
import android.app.Application
import android.app.Notification
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import android.content.res.Configuration
import android.os.Build
import android.os.Bundle
import android.view.View
import android.widget.RemoteViews
import androidx.annotation.IdRes
import androidx.core.app.NotificationCompat
import com.volio.vn.boom_project.R
import com.volio.vn.boom_project.engine.activities.CaptureScreenshotActivity
import com.volio.vn.boom_project.engine.record.StateRecord
import com.volio.vn.boom_project.extension.plusAction
import com.volio.vn.boom_project.utils.Constants
import java.security.AccessController.getContext
import javax.inject.Inject


class NotificationManager @Inject constructor(
    private val application: Application
): NotificationController {

    override fun createChannel() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            val serviceChannel = NotificationChannel(
                CHANNEL_ID,
                "ScreenRecorderChannel",
                NotificationManager.IMPORTANCE_DEFAULT
            )
            serviceChannel.enableVibration(false)
            serviceChannel.setSound(null,null)

            val manager = application.getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager?
            manager?.createNotificationChannel(serviceChannel)
        }
    }

    private fun toAppIntent(mainActivity: Class<*>, request: Int, bundle: Bundle? = null, multiTask: Boolean = false) = PendingIntent.getActivity(
        application,
        request,
        Intent(application, mainActivity).apply {
            flags = if (multiTask){
                Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_MULTIPLE_TASK
            }else{
                Intent.FLAG_ACTIVITY_NEW_TASK
            }
            bundle?.let {
                putExtras(bundle)
            }
        },
        PendingIntent.FLAG_CANCEL_CURRENT or PendingIntent.FLAG_IMMUTABLE
    )

    @SuppressLint("RemoteViewLayout")
    override fun createNotification(
        mainActivity: Class<*>,
        backgroundService: Class<*>,
        stateRecord: StateRecord?
    ): Notification {
        var isDarkMode = false
        val nightModeFlags: Int =
            application.resources.configuration.uiMode and
                    Configuration.UI_MODE_NIGHT_MASK
        when (nightModeFlags) {
            Configuration.UI_MODE_NIGHT_YES -> {
                isDarkMode = true
            }
            Configuration.UI_MODE_NIGHT_NO -> {
                isDarkMode = false
            }
        }

        // Normal notification
        val remoteViews = RemoteViews(
            application.packageName,
            if(isDarkMode) R.layout.layout_notification_dark else R.layout.layout_notification
        ).apply {
            setViewVisibility(R.id.btnRecord, stateRecord == StateRecord.STOPPED)
            setViewVisibility(R.id.btnScreenshot, stateRecord == StateRecord.STOPPED)
            setViewVisibility(R.id.btnStop, stateRecord != StateRecord.STOPPED)
            setViewVisibility(R.id.btnResume, stateRecord == StateRecord.PAUSED)
            setViewVisibility(R.id.btnPause, stateRecord == StateRecord.RECORDING)
            setViewVisibility(R.id.btnExitNormal, stateRecord == StateRecord.STOPPED)
            setViewVisibility(R.id.btnSetting, stateRecord == StateRecord.STOPPED)
            // Event
//            setOnClickPendingIntent(R.id.btnRecord, sendService(RECORD_REQUEST, backgroundService, Constants.ACTION_START_RECORDING))
            setOnClickPendingIntent(R.id.btnRecord, toAppIntent(CaptureScreenshotActivity::class.java, RECORD_REQUEST, Bundle().apply {
                putInt(Constants.EXTRA_ACTION_TO_SCREENSHOT, Constants.TYPE_RECORD_FROM_NOTIFICATION)
            }, true))
//            setOnClickPendingIntent(R.id.btnScreenshot, sendService(SCREENSHOT_REQUEST, backgroundService, Constants.ACTION_TAKE_SCREENSHOT))
            setOnClickPendingIntent(R.id.btnScreenshot, toAppIntent(CaptureScreenshotActivity::class.java, SCREENSHOT_REQUEST, Bundle().apply {
                putInt(Constants.EXTRA_ACTION_TO_SCREENSHOT, Constants.TYPE_FROM_NOTIFICATION)
            }, true))
            setOnClickPendingIntent(R.id.btnStop, sendService(STOP_REQUEST_NORMAL, backgroundService, Constants.ACTION_STOP_RECORDING))
            setOnClickPendingIntent(R.id.btnExitNormal, sendService(EXIT_REQUEST_LAYOUT_NORMAL, backgroundService, Constants.ACTION_EXIT_RECORDING))
            setOnClickPendingIntent(R.id.btnPause, sendService(PAUSE_REQUEST_NORMAL, backgroundService, Constants.ACTION_PAUSE))
            setOnClickPendingIntent(R.id.btnResume, sendService(RESUME_REQUEST_NORMAL, backgroundService, Constants.ACTION_RESUME))
            setOnClickPendingIntent(R.id.btnHome, sendService(GO_HOME_REQUEST_NORMAL, backgroundService, Constants.ACTION_TO_HOME))
            setOnClickPendingIntent(R.id.btnSetting, sendService(GO_SETTING_REQUEST_NORMAL, backgroundService, Constants.ACTION_TO_SETTING))
        }

        // Expand notification
        val remoteViewsExpanded = RemoteViews(
            application.packageName,
            if(isDarkMode) R.layout.layout_notification_expand_dark else R.layout.layout_notification_expand
        ).apply {
            setViewVisibility(R.id.btnRecord, stateRecord == StateRecord.STOPPED)
            setViewVisibility(R.id.btnScreenshot, stateRecord == StateRecord.STOPPED)
            setViewVisibility(R.id.btnStop, stateRecord != StateRecord.STOPPED)
            setViewVisibility(R.id.btnResume, stateRecord == StateRecord.PAUSED)
            setViewVisibility(R.id.btnPause, stateRecord == StateRecord.RECORDING)
            setViewVisibility(R.id.btnExitNormal, stateRecord == StateRecord.STOPPED)
            setViewVisibility(R.id.btnSetting, stateRecord == StateRecord.STOPPED)

//            setOnClickPendingIntent(R.id.btnRecord, sendService(RECORD_REQUEST_EXPANDED, backgroundService, Constants.ACTION_START_RECORDING))
            setOnClickPendingIntent(R.id.btnRecord, toAppIntent(CaptureScreenshotActivity::class.java, RECORD_REQUEST_EXPANDED, Bundle().apply {
                putInt(Constants.EXTRA_ACTION_TO_SCREENSHOT, Constants.TYPE_RECORD_FROM_NOTIFICATION)
            }, true))
            setOnClickPendingIntent(R.id.btnScreenshot, toAppIntent(CaptureScreenshotActivity::class.java, SCREENSHOT_REQUEST_EXPANDED, Bundle().apply {
                putInt(Constants.EXTRA_ACTION_TO_SCREENSHOT, Constants.TYPE_FROM_NOTIFICATION)
            }, true))
//            setOnClickPendingIntent(R.id.btnScreenshot, sendService(SCREENSHOT_REQUEST_EXPANDED, backgroundService, Constants.ACTION_TAKE_SCREENSHOT))
            setOnClickPendingIntent(R.id.btnStop, sendService(STOP_REQUEST_EXPAND, backgroundService, Constants.ACTION_STOP_RECORDING))
            setOnClickPendingIntent(R.id.btnExitNormal, sendService(EXIT_REQUEST_LAYOUT, backgroundService, Constants.ACTION_EXIT_RECORDING))
            setOnClickPendingIntent(R.id.btnPause, sendService(PAUSE_REQUEST_EXPAND, backgroundService, Constants.ACTION_PAUSE))
            setOnClickPendingIntent(R.id.btnResume, sendService(RESUME_REQUEST_EXPAND, backgroundService, Constants.ACTION_RESUME))
            setOnClickPendingIntent(R.id.btnHome, sendService(GO_HOME_REQUEST_EXPAND, backgroundService, Constants.ACTION_TO_HOME))
            setOnClickPendingIntent(R.id.btnSetting, sendService(GO_SETTING_REQUEST_EXPAND, backgroundService, Constants.ACTION_TO_SETTING))
        }

        return NotificationCompat.Builder(application, CHANNEL_ID)
            .apply {
                setSmallIcon(R.mipmap.ic_launcher)
                setContentIntent(toAppIntent(mainActivity, MAIN_ACTIVITY_REQUEST))
                setVibrate(null)
                setSound(null)
                setStyle(NotificationCompat.DecoratedCustomViewStyle())
                setCustomContentView(remoteViews)
                setCustomBigContentView(remoteViewsExpanded)
            }
            .build()
    }

    private fun sendService(
        requestCode: Int,
        backgroundService: Class<*>,
        action: String
    ) = PendingIntent.getService(
        application,
        requestCode,
        Intent(application, backgroundService).apply {
            this.action = application.packageName.plusAction(action)
        },
        PendingIntent.FLAG_CANCEL_CURRENT or PendingIntent.FLAG_IMMUTABLE
    )

    private fun sendBroadcast(
        code: Int,
        mAction: String,
        actionIntent: String
    ) = PendingIntent.getBroadcast(application, code, Intent(mAction).apply {
        putExtra(Constants.ACTION_FROM_BROADCAST, actionIntent)
    }, PendingIntent.FLAG_CANCEL_CURRENT or PendingIntent.FLAG_IMMUTABLE)


    private fun RemoteViews.onClickView(viewId: Int, request: Int, action: String){
        setOnClickPendingIntent(viewId, sendBroadcast(request,
            application.packageName.plusAction(Constants.ACTION_STATE_RECORD),
            action
        ))
    }

    fun RemoteViews.setViewVisibility(@IdRes viewId: Int, visible: Boolean) {
        setViewVisibility(viewId, if (visible) View.VISIBLE else View.GONE)
    }

    companion object{
        const val CHANNEL_ID = "ScreenRecorderChannel"
        private const val MAIN_ACTIVITY_REQUEST = 20
        private const val RECORD_REQUEST = 100
        private const val SCREENSHOT_REQUEST = 200
        // Normal
        private const val GO_HOME_REQUEST_NORMAL = 101
        private const val GO_SETTING_REQUEST_NORMAL = 102
        private const val EXIT_REQUEST_LAYOUT_NORMAL = 103
        private const val STOP_REQUEST_NORMAL = 104
        private const val PAUSE_REQUEST_NORMAL = 105
        private const val RESUME_REQUEST_NORMAL = 106
        // Expanded
        private const val STOP_REQUEST_EXPAND = 107
        private const val EXIT_REQUEST_LAYOUT = 108
        private const val PAUSE_REQUEST_EXPAND = 109
        private const val RESUME_REQUEST_EXPAND = 110
        private const val GO_HOME_REQUEST_EXPAND = 111
        private const val GO_SETTING_REQUEST_EXPAND = 112
        private const val RECORD_REQUEST_EXPANDED = 113
        private const val SCREENSHOT_REQUEST_EXPANDED = 114
    }

}