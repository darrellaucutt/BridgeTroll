package net.mayday.bridgetroll

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Scaffold
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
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
                    ShowBridgeState( modifier = Modifier.padding(innerPadding))
                }
            }
        }
    }

    @Composable
    fun ShowBridgeState(modifier: Modifier = Modifier,
                        viewModel: BridgeViewModel = viewModel() ) {
        val bridgeList by viewModel.bridgeDetailsList.collectAsStateWithLifecycle()
        val statusList =  viewModel.furtherProcessing( bridgeList)
        statusList.forEach { bridge ->
            println(bridge)
        }
//        bridgeList.forEach { bridge ->
//            println( bridge )
//        }

    }

}
