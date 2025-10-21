package com.example.flowcollectiondemo

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.flowcollectiondemo.ui.theme.FlowCollectionDemoTheme

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            FlowCollectionDemoTheme {
                Surface(
                    modifier = Modifier.fillMaxSize(),
                    color = MaterialTheme.colorScheme.background
                ) {
                    FlowCollectionDemo()
                }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun FlowCollectionDemo() {
    val viewModel: FlowDemoViewModel = viewModel()
    
    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        Text(
            text = "Flow Collection Demo",
            style = MaterialTheme.typography.headlineMedium
        )
        
        Text(
            text = "This demo shows what happens when Flows are not properly collected in Compose lifecycle",
            style = MaterialTheme.typography.bodyMedium
        )
        
        // Proper Flow collection example
        Card(
            modifier = Modifier.fillMaxWidth(),
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.primaryContainer)
        ) {
            Column(
                modifier = Modifier.padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Text(
                    text = "✅ Proper Flow Collection",
                    style = MaterialTheme.typography.titleMedium
                )
                ProperFlowCollection(viewModel = viewModel)
            }
        }
        
        // Improper Flow collection example (will cause crash)
        Card(
            modifier = Modifier.fillMaxWidth(),
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.errorContainer)
        ) {
            Column(
                modifier = Modifier.padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Text(
                    text = "❌ Improper Flow Collection (Will Crash)",
                    style = MaterialTheme.typography.titleMedium
                )
                Text(
                    text = "This will cause a crash because the Flow is not properly collected in lifecycle",
                    style = MaterialTheme.typography.bodySmall
                )
                Button(
                    onClick = { 
                        // This will trigger the improper flow collection
                        viewModel.triggerImproperFlowCollection()
                    }
                ) {
                    Text("Trigger Crash")
                }
            }
        }
        
        // Manual Flow collection (also problematic)
        Card(
            modifier = Modifier.fillMaxWidth(),
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.secondaryContainer)
        ) {
            Column(
                modifier = Modifier.padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Text(
                    text = "⚠️ Manual Flow Collection (Memory Leak)",
                    style = MaterialTheme.typography.titleMedium
                )
                Text(
                    text = "This creates a memory leak because the Flow is not cancelled when the composable is removed",
                    style = MaterialTheme.typography.bodySmall
                )
                ManualFlowCollection(viewModel = viewModel)
            }
        }
        
        // Link to detailed crash demo
        Card(
            modifier = Modifier.fillMaxWidth(),
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant)
        ) {
            Column(
                modifier = Modifier.padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Text(
                    text = "🔍 Detailed Crash Demo",
                    style = MaterialTheme.typography.titleMedium
                )
                Text(
                    text = "For more detailed examples of Flow collection issues, check the CrashDemoActivity",
                    style = MaterialTheme.typography.bodySmall
                )
            }
        }
    }
}