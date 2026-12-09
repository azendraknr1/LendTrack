package com.lavita03.lendtrack

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import com.lavita03.lendtrack.navigation.NavGraph
import com.lavita03.lendtrack.ui.theme.LendTrackTheme

/** Titik awal aplikasi. setContent menampilkan UI Compose. */
class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            LendTrackTheme {
                NavGraph()
            }
        }
    }
}
