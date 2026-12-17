package com.example.globetravel

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.globetravel.ui.GlobeScreen
import com.example.globetravel.ui.theme.GlobeTheme
import com.example.globetravel.viewmodel.GlobeViewModel

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            GlobeTheme {
                val vm: GlobeViewModel = viewModel()
                GlobeScreen(vm)
            }
        }
    }
}
