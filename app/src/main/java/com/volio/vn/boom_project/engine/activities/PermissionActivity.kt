package com.volio.vn.boom_project.engine.activities

import android.content.Intent
import android.os.Bundle
import androidx.activity.result.contract.ActivityResultContracts
import androidx.appcompat.app.AppCompatActivity

class PermissionActivity : AppCompatActivity() {

    private val launchPer = registerForActivityResult(ActivityResultContracts.RequestMultiplePermissions()){
        if (it.values.all { granted -> granted }) {
            // All permissions granted

        } else {
            // At least one permission denied

        }
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
    }

}