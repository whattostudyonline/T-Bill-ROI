package com.example

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.runtime.getValue
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.ads.AdMobManager
import com.example.ui.TBillApp
import com.example.ui.TBillViewModel
import com.example.ui.theme.TBillRoiTheme

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        AdMobManager.initialize(this)

        setContent {
            val viewModel: TBillViewModel = viewModel()
            val darkOverride by viewModel.darkThemeOverride.collectAsStateWithLifecycle()
            val systemDark = isSystemInDarkTheme()
            val useDarkTheme = darkOverride ?: systemDark

            TBillRoiTheme(darkTheme = useDarkTheme) {
                TBillApp(
                    viewModel = viewModel,
                    isDarkTheme = useDarkTheme
                )
            }
        }
    }
}
