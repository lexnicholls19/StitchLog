package com.lexnicholls.stitchlog

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.viewModels
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.ui.Modifier
import com.lexnicholls.stitchlog.ui.navigation.StitchLogNavHost
import com.lexnicholls.stitchlog.ui.theme.StitchLogTheme
import com.lexnicholls.stitchlog.ui.viewmodel.StitchLogViewModel

class MainActivity : ComponentActivity() {
    private val viewModel: StitchLogViewModel by viewModels()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            StitchLogTheme {
                Surface(
                    modifier = Modifier.fillMaxSize(),
                    color = MaterialTheme.colorScheme.background
                ) {
                    StitchLogNavHost(viewModel = viewModel)
                }
            }
        }
    }
}
