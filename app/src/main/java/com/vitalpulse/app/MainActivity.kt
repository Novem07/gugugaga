package com.vitalpulse.app

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.viewModels
import androidx.compose.runtime.getValue
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.vitalpulse.app.ui.MainViewModel
import com.vitalpulse.app.ui.navigation.VitalPulseNavHost
import com.vitalpulse.app.ui.theme.VitalPulseTheme
import dagger.hilt.android.AndroidEntryPoint

@AndroidEntryPoint
class MainActivity : ComponentActivity() {

    private val mainViewModel: MainViewModel by viewModels()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()

        setContent {
            val appConfig by mainViewModel.appConfig.collectAsStateWithLifecycle()
            VitalPulseTheme(
                themeMode = appConfig.themeMode,
                language = appConfig.language
            ) {
                VitalPulseNavHost()
            }
        }
    }
}
