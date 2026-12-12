package dev.aslamhossin.samples.webcompose

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.PrimaryTabRow
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Tab
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier

private const val SAMPLE_DOCS_URL = "https://developer.android.com/jetpack/androidx/releases/web"

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        val recreationHint = if (savedInstanceState == null) 0 else 1
        setContent {
            MaterialTheme {
                WebComposeComparisonApp(recreatedFromBundleIncrement = recreationHint)
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun WebComposeComparisonApp(recreatedFromBundleIncrement: Int) {
    var selectedTab by rememberSaveable { mutableIntStateOf(0) }
    val totalRecreations = rememberSaveable { mutableIntStateOf(0) }
    if (recreatedFromBundleIncrement > 0) {
        totalRecreations.intValue = recreatedFromBundleIncrement
    }

    Scaffold(
        topBar = {
            TopAppBar(title = { Text("androidx.web-compose 1.0.0-alpha02") })
        },
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding),
        ) {
            PrimaryTabRow(selectedTabIndex = selectedTab) {
                Tab(
                    selected = selectedTab == 0,
                    onClick = { selectedTab = 0 },
                    text = { Text("Modern WebSurface") },
                )
                Tab(
                    selected = selectedTab == 1,
                    onClick = { selectedTab = 1 },
                    text = { Text("Legacy AndroidView") },
                )
            }

            if (selectedTab == 0) {
                ModernWebSurfaceScreen(
                    url = SAMPLE_DOCS_URL,
                    recreationCount = totalRecreations.intValue,
                    modifier = Modifier.fillMaxSize(),
                )
            } else {
                LegacyAndroidViewWebScreen(
                    url = SAMPLE_DOCS_URL,
                    modifier = Modifier.fillMaxSize(),
                )
            }
        }
    }
}
