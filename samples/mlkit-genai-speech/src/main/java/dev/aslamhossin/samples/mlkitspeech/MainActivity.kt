package dev.aslamhossin.samples.mlkitspeech

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            MaterialTheme {
                Column(
                    modifier = Modifier.fillMaxSize().padding(24.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    Text(
                        text = "ML Kit genai-speech-recognition 1.0.0-beta1",
                        style = MaterialTheme.typography.titleLarge,
                    )
                    Text(
                        text = "On-device streaming ASR via AICore and ParcelFileDescriptor.",
                        style = MaterialTheme.typography.bodyMedium,
                    )
                }
            }
        }
    }
}
