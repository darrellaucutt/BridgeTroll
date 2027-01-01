package net.mayday.bridgetroll

import android.os.Bundle
import android.util.Log
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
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
        val statusList by viewModel.bridgeStatusList.collectAsStateWithLifecycle()

        Column(modifier = modifier.padding(16.dp)) {
            statusList.forEach { bridge ->
                Log.d(BridgeViewModel.TAG, bridge.toString())
                Text(text = bridge.toString())
            }
        }
    }
}
