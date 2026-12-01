package com.tajmat.receiver

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.Surface
import androidx.compose.ui.Modifier
import com.tajmat.receiver.ui.navigation.NavGraph
import com.tajmat.receiver.ui.theme.TajMatTheme
import dagger.hilt.android.AndroidEntryPoint

@AndroidEntryPoint
class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            TajMatTheme {
                Surface(modifier = Modifier.fillMaxSize()) { NavGraph() }
            }
        }
    }
}
