package net.mayday.bridgetroll

import android.os.Bundle
import android.util.Log
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import net.mayday.bridgetroll.data.ApiSourceStatus
import net.mayday.bridgetroll.data.BridgeViewModel
import net.mayday.bridgetroll.ui.theme.BridgeTrollTheme

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            BridgeTrollTheme {
                Scaffold(modifier = Modifier.fillMaxSize()) { innerPadding ->
                    ShowBridgeState(modifier = Modifier.padding(innerPadding))
                }
            }
        }
    }

    @Composable
    fun ShowBridgeState(
        modifier: Modifier = Modifier,
        viewModel: BridgeViewModel = viewModel()
    ) {
        val uiState by viewModel.uiState.collectAsStateWithLifecycle()
        val bridgeList by viewModel.bridgeDetailsList.collectAsStateWithLifecycle()
        val statusList = if (android.os.Build.VERSION.SDK_INT >= android.os.Build.VERSION_CODES.O) {
            viewModel.furtherProcessing(bridgeList)
        } else emptyList()

        Column(modifier = modifier.padding(16.dp)) {
            // Display troubleshooting warning banner if Live API fails
            if (uiState.liveApiStatus is ApiSourceStatus.Error) {
                val errorMsg = (uiState.liveApiStatus as ApiSourceStatus.Error).errorMessage
                Text(
                    text = "⚠️ Live Web API Error: $errorMsg",
                    color = Color.Red,
                    style = MaterialTheme.typography.bodyMedium,
                    modifier = Modifier.padding(bottom = 8.dp)
                )
                Log.e(BridgeViewModel.TAG, "Live Web API Error: $errorMsg")
            }

            // Display troubleshooting warning banner if Official API fails
            if (uiState.officialApiStatus is ApiSourceStatus.Error) {
                val errorMsg = (uiState.officialApiStatus as ApiSourceStatus.Error).errorMessage
                Text(
                    text = "⚠️ Official Open Data API Error: $errorMsg",
                    color = Color.Red,
                    style = MaterialTheme.typography.bodyMedium,
                    modifier = Modifier.padding(bottom = 8.dp)
                )
                Log.e(BridgeViewModel.TAG, "Official Open Data API Error: $errorMsg")
            }

            statusList.forEach { bridge ->
                Log.d(BridgeViewModel.TAG, bridge.toString())
                Text(text = bridge.toString())
            }
        }
    }
}
