package com.volio.utils

//import com.instacart.library.truetime.TrueTime
import com.instacart.truetime.time.TrueTimeImpl

object TrueTimerUtils {
    private val trueTime = TrueTimeImpl()
    fun syncTime() {
        trueTime.sync()
    }

    fun currentTimeMillis(): Long {
        return trueTime.now().time
    }
}