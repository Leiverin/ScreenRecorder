package com.volio.vn.boom_project.engine.di

import android.app.Application
import com.volio.vn.boom_project.engine.notifications.NotificationController
import com.volio.vn.boom_project.engine.notifications.NotificationManager
import com.volio.vn.boom_project.engine.overlay.OverlayController
import com.volio.vn.boom_project.engine.overlay.OverlayManager
import com.volio.vn.boom_project.engine.record.RecordController
import com.volio.vn.boom_project.engine.record.RecordManager
import com.volio.vn.boom_project.engine.services.RecordServiceController
import com.volio.vn.boom_project.engine.services.ServiceManager
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
object RecordModule {

    @Singleton
    @Provides
    fun provideServiceManager(application: Application): RecordServiceController = ServiceManager(application)

    @Provides
    @Singleton
    fun provideRecordManager(application: Application): RecordController = RecordManager(application)

    @Provides
    @Singleton
    fun provideOverlayManager(application: Application): OverlayController = OverlayManager(application)

    @Singleton
    @Provides
    fun provideNotificationManager(application: Application): NotificationController = NotificationManager(application)

}