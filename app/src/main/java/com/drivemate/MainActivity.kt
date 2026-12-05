package com.drivemate

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.lifecycle.lifecycleScope
import com.drivemate.startup.DashboardLauncher
import com.drivemate.startup.StartupSource
import com.drivemate.ui.DriveMateRoot
import com.drivemate.ui.theme.DriveMateTheme
import kotlinx.coroutines.launch

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        DashboardLauncher.cancel(this)
        setContent { DriveMateTheme { DriveMateRoot() } }
    }

    override fun onResume() {
        super.onResume()
        val app = application as DriveMateApp
        lifecycleScope.launch { app.startupManager.onEvent(StartupSource.APP_RESUME) }
    }
}
