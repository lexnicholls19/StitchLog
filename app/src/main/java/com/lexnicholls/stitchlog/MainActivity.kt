package com.lexnicholls.stitchlog

import android.content.Intent
import android.net.Uri
import android.os.Build
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.viewModels
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.ui.Modifier
import com.lexnicholls.stitchlog.ui.navigation.StitchLogNavHost
import com.lexnicholls.stitchlog.ui.theme.StitchLogTheme
import com.lexnicholls.stitchlog.ui.viewmodel.StitchLogViewModel

data class SharedContent(
    val text: String? = null,
    val imageUri: Uri? = null
)

class MainActivity : ComponentActivity() {
    private val viewModel: StitchLogViewModel by viewModels()
    private val sharedContentState = mutableStateOf<SharedContent?>(null)

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        handleIntent(intent)

        setContent {
            StitchLogTheme {
                Surface(
                    modifier = Modifier.fillMaxSize(),
                    color = MaterialTheme.colorScheme.background
                ) {
                    val sharedContent by sharedContentState
                    StitchLogNavHost(
                        viewModel = viewModel,
                        sharedContent = sharedContent,
                        onClearSharedContent = { sharedContentState.value = null }
                    )
                }
            }
        }
    }

    override fun onNewIntent(intent: Intent) {
        super.onNewIntent(intent)
        setIntent(intent)
        handleIntent(intent)
    }

    private fun handleIntent(intent: Intent?) {
        if (intent == null) return
        if (intent.action == Intent.ACTION_SEND) {
            val type = intent.type ?: return
            if (type.startsWith("text/")) {
                val sharedText = intent.getStringExtra(Intent.EXTRA_TEXT)
                if (!sharedText.isNullOrBlank()) {
                    sharedContentState.value = SharedContent(text = sharedText)
                }
            } else if (type.startsWith("image/")) {
                val imageUri = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
                    intent.getParcelableExtra(Intent.EXTRA_STREAM, Uri::class.java)
                } else {
                    @Suppress("DEPRECATION")
                    intent.getParcelableExtra<Uri>(Intent.EXTRA_STREAM)
                }
                if (imageUri != null) {
                    sharedContentState.value = SharedContent(imageUri = imageUri)
                }
            }
        }
    }
}
