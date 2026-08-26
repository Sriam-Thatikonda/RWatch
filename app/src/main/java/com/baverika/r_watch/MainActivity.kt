package com.baverika.r_watch

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import com.baverika.r_watch.ui.navigation.RWatchApp
import com.baverika.r_watch.ui.theme.RWatchTheme

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            RWatchTheme {
                RWatchApp()
            }
        }
    }
}
