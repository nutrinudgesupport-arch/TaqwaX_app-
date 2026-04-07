package com.taqwax.app

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.Surface
import androidx.compose.ui.Modifier
import androidx.core.splashscreen.SplashScreen.Companion.installSplashScreen
import com.taqwax.app.navigation.TaqwaXNavHost
import com.taqwax.app.ui.theme.TaqwaXTheme
import dagger.hilt.android.AndroidEntryPoint

@AndroidEntryPoint
class MainActivity : ComponentActivity() {

    private var keepSplashOn = true

    override fun onCreate(savedInstanceState: Bundle?) {
        val splashScreen = installSplashScreen()
        splashScreen.setKeepOnScreenCondition { keepSplashOn }

        enableEdgeToEdge()
        super.onCreate(savedInstanceState)

        setContent {
            TaqwaXTheme {
                Surface(
                    modifier = Modifier.fillMaxSize(),
                    color = TaqwaXTheme.colors.background
                ) {
                    TaqwaXNavHost(
                        onSplashFinished = { keepSplashOn = false }
                    )
                }
            }
        }
    }
}
