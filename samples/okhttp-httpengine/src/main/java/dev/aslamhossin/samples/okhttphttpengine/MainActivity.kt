package dev.aslamhossin.samples.okhttphttpengine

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
        val client = HttpEngineClientFactory.create(context = applicationContext)
        setContent {
            MaterialTheme {
                Column(
                    modifier = Modifier.fillMaxSize().padding(24.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    Text(
                        text = "OkHttp HttpEngine 1.0.0-alpha01",
                        style = MaterialTheme.typography.titleLarge,
                    )
                    Text(
                        text = "Interceptors wired: ${client.interceptors.size}",
                        style = MaterialTheme.typography.bodyMedium,
                    )
                }
            }
        }
    }
}
