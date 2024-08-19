package com.volio.vn.boom_project.engine.notifications

import android.annotation.SuppressLint
import android.app.Application
import android.app.Notification
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import android.os.Build
import android.os.Bundle
import android.view.View
import android.widget.RemoteViews
import androidx.annotation.IdRes
import androidx.core.app.NotificationCompat
import com.volio.vn.boom_project.R
import com.volio.vn.boom_project.engine.record.StateRecord
import com.volio.vn.boom_project.extension.plusAction
import com.volio.vn.boom_project.utils.Constants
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

    private fun toAppIntent(mainActivity: Class<*>, bundle: Bundle? = null) = PendingIntent.getActivity(
        application,
        MAIN_ACTIVITY_REQUEST,
        Intent(application, mainActivity).apply {
            flags = Intent.FLAG_ACTIVITY_NEW_TASK
        },
        PendingIntent.FLAG_CANCEL_CURRENT or PendingIntent.FLAG_IMMUTABLE
    )

    @SuppressLint("RemoteViewLayout")
    override fun createNotification(
        mainActivity: Class<*>,
        backgroundService: Class<*>,
        stateRecord: StateRecord?
    ): Notification {

        val recordIntent = PendingIntent.getService(
            application,
            RECORD_REQUEST,
            Intent(application, backgroundService).apply {
                this.action = application.packageName.plusAction(Constants.ACTION_START_RECORDING)
            },
            PendingIntent.FLAG_CANCEL_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )

        val screenshotIntent = PendingIntent.getService(
            application,
            SCREENSHOT_REQUEST,
            Intent(application, backgroundService).apply {
                this.action = application.packageName.plusAction(Constants.ACTION_TAKE_SCREENSHOT)
            },
            PendingIntent.FLAG_CANCEL_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )


        // Normal notification
        val remoteViews = RemoteViews(
            application.packageName,
            R.layout.layout_notification
        ).apply {
            setViewVisibility(R.id.btnRecord, stateRecord == StateRecord.STOPPED)
            setViewVisibility(R.id.btnStop, stateRecord == StateRecord.RECORDING)
            setViewVisibility(R.id.btnResume, stateRecord == StateRecord.PAUSED)
            setViewVisibility(R.id.btnPause, stateRecord == StateRecord.RECORDING)
            setViewVisibility(R.id.btnExit, stateRecord == StateRecord.STOPPED)
            // Event
            setOnClickPendingIntent(R.id.btnRecord, recordIntent)
            setOnClickPendingIntent(R.id.btnScreenshot, screenshotIntent)
            onClickView(R.id.btnStop, STOP_REQUEST_NORMAL, Constants.ACTION_STOP)
            onClickView(R.id.btnExitNormal, EXIT_REQUEST_LAYOUT_NORMAL, Constants.ACTION_EXIT)
            onClickView(R.id.btnPause, PAUSE_REQUEST_NORMAL, Constants.ACTION_PAUSE)
            onClickView(R.id.btnResume, RESUME_REQUEST_NORMAL, Constants.ACTION_RESUME)
            onClickView(R.id.btnHome, GO_HOME_REQUEST_NORMAL, Constants.ACTION_TO_HOME)
            onClickView(R.id.btnSetting, GO_SETTING_REQUEST_NORMAL, Constants.ACTION_TO_SETTING)
        }

        // Expand notification
        val remoteViewsExpanded = RemoteViews(
            application.packageName,
            R.layout.layout_notification_expand
        ).apply {
//            setTextViewText(R.id.notification_text, contentText)
//            setOnClickPendingIntent(R.id.btnRecord, recordIntent)
//            setViewVisibility(R.id.btnRecord, stateRecord == TypestateRecord.STOP)
//            setViewVisibility(R.id.btnStop, stateRecord == TypestateRecord.START)
//            setViewVisibility(R.id.btnResume, stateRecord == TypestateRecord.PAUSE)
//            setViewVisibility(R.id.btnPause, stateRecord == TypestateRecord.START)
//            setViewVisibility(R.id.btnExit, stateRecord == TypestateRecord.STOP)
//            setOnClickPendingIntent(R.id.btnScreenshot, screenshotIntent)
//            onClickView(R.id.btnStop, STOP_REQUEST, Constants.ACTION_STOP)
//            onClickView(R.id.btnExit, EXIT_REQUEST, Constants.ACTION_EXIT)
//            onClickView(R.id.btnPause, PAUSE_REQUEST, Constants.ACTION_PAUSE)
//            onClickView(R.id.btnResume, RESUME_REQUEST, Constants.ACTION_RESUME)
//            onClickView(R.id.btnHome, GO_HOME_REQUEST, Constants.ACTION_TO_HOME)
//            onClickView(R.id.btnSetting, GO_SETTING_REQUEST, Constants.ACTION_TO_SETTING)
        }

        return NotificationCompat.Builder(application, CHANNEL_ID)
            .apply {
                setSmallIcon(R.mipmap.ic_launcher)
                setContentIntent(toAppIntent(mainActivity))
                setVibrate(null)
                setSound(null)
                setStyle(NotificationCompat.DecoratedCustomViewStyle())
                setCustomContentView(remoteViews)
                setCustomBigContentView(remoteViewsExpanded)
            }
            .build()
    }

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
        private const val GO_HOME_REQUEST_NORMAL = 101
        private const val GO_SETTING_REQUEST_NORMAL = 102
        private const val EXIT_REQUEST_LAYOUT_NORMAL = 103
        private const val STOP_REQUEST_NORMAL = 104
        private const val PAUSE_REQUEST_NORMAL = 105
        private const val RESUME_REQUEST_NORMAL = 106
    }

}