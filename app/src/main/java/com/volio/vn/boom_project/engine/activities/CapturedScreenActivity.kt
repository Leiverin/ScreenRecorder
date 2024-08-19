package com.volio.vn.boom_project.engine.activities

import android.os.Bundle
import androidx.appcompat.app.AppCompatActivity
import com.volio.vn.boom_project.utils.Constants

class CapturedScreenActivity: AppCompatActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        getDataResult()
    }

    private fun getDataResult() {
        intent.extras?.let {
            val data = it.getString(Constants.EXTRA_PATH_TO_RESULT)
        }
    }


}