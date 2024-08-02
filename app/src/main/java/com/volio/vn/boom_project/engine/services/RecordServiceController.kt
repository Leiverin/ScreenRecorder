package com.volio.vn.boom_project.engine.services

interface RecordServiceController {

    fun startService()

    fun startForegroundService()

    fun startRecording(isReal: Boolean)

    fun startScreenShot()

    fun startEnableFab(isVisible: Boolean)

    fun stopRecording(stopService: Boolean)

}