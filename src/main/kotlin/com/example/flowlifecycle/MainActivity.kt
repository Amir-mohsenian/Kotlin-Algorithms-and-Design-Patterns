package com.example.flowlifecycle

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.viewModels
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle

class MainActivity : ComponentActivity() {
    
    private val crashViewModel: FlowCrashViewModel by viewModels()
    private val properViewModel: ProperFlowViewModel by viewModels()
    
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            MaterialTheme {
                Surface(
                    modifier = Modifier.fillMaxSize(),
                    color = MaterialTheme.colorScheme.background
                ) {
                    FlowLifecycleDemo(
                        crashViewModel = crashViewModel,
                        properViewModel = properViewModel
                    )
                }
            }
        }
    }
}

@Composable
fun FlowLifecycleDemo(
    crashViewModel: FlowCrashViewModel,
    properViewModel: ProperFlowViewModel
) {
    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        item {
            Text(
                text = "Flow Lifecycle Demo",
                style = MaterialTheme.typography.headlineMedium,
                fontWeight = FontWeight.Bold,
                textAlign = TextAlign.Center,
                modifier = Modifier.fillMaxWidth()
            )
        }
        
        item {
            Card(
                modifier = Modifier.fillMaxWidth(),
                colors = CardDefaults.cardColors(containerColor = Color(0xFFFFEBEE))
            ) {
                Column(
                    modifier = Modifier.padding(16.dp)
                ) {
                    Text(
                        text = "⚠️ CRASH SCENARIO",
                        style = MaterialTheme.typography.headlineSmall,
                        color = Color.Red,
                        fontWeight = FontWeight.Bold
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                    Text(
                        text = "This demonstrates improper Flow collection that can cause crashes:",
                        style = MaterialTheme.typography.bodyMedium
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                    Text(
                        text = "• Uses GlobalScope (not lifecycle-aware)\n" +
                                "• Continues running after ViewModel destruction\n" +
                                "• Can cause crashes when updating destroyed UI",
                        style = MaterialTheme.typography.bodySmall,
                        color = Color.Red
                    )
                }
            }
        }
        
        item {
            CrashScenarioCard(crashViewModel = crashViewModel)
        }
        
        item {
            Card(
                modifier = Modifier.fillMaxWidth(),
                colors = CardDefaults.cardColors(containerColor = Color(0xFFE8F5E8))
            ) {
                Column(
                    modifier = Modifier.padding(16.dp)
                ) {
                    Text(
                        text = "✅ PROPER SCENARIO",
                        style = MaterialTheme.typography.headlineSmall,
                        color = Color(0xFF2E7D32),
                        fontWeight = FontWeight.Bold
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                    Text(
                        text = "This demonstrates proper Flow collection:",
                        style = MaterialTheme.typography.bodyMedium
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                    Text(
                        text = "• Uses viewModelScope (lifecycle-aware)\n" +
                                "• Automatically cancelled when ViewModel is destroyed\n" +
                                "• Safe for UI updates",
                        style = MaterialTheme.typography.bodySmall,
                        color = Color(0xFF2E7D32)
                    )
                }
            }
        }
        
        item {
            ProperScenarioCard(properViewModel = properViewModel)
        }
    }
}

@Composable
fun CrashScenarioCard(crashViewModel: FlowCrashViewModel) {
    val counter by crashViewModel.counter.collectAsStateWithLifecycle()
    val isRunning by crashViewModel.isRunning.collectAsStateWithLifecycle()
    
    Card(
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(
            modifier = Modifier.padding(16.dp)
        ) {
            Text(
                text = "Crash Scenario (Improper Flow Collection)",
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold
            )
            Spacer(modifier = Modifier.height(16.dp))
            
            Text(
                text = "Counter: $counter",
                style = MaterialTheme.typography.headlineSmall,
                modifier = Modifier.fillMaxWidth(),
                textAlign = TextAlign.Center
            )
            
            Spacer(modifier = Modifier.height(8.dp))
            
            Text(
                text = if (isRunning) "Status: Running" else "Status: Stopped",
                style = MaterialTheme.typography.bodyMedium,
                color = if (isRunning) Color.Red else Color.Gray,
                modifier = Modifier.fillMaxWidth(),
                textAlign = TextAlign.Center
            )
            
            Spacer(modifier = Modifier.height(16.dp))
            
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Button(
                    onClick = { crashViewModel.startImproperFlowCollection() },
                    enabled = !isRunning,
                    modifier = Modifier.weight(1f)
                ) {
                    Text("Start Flow")
                }
                
                Button(
                    onClick = { crashViewModel.stopFlow() },
                    enabled = isRunning,
                    modifier = Modifier.weight(1f)
                ) {
                    Text("Stop Flow")
                }
            }
            
            Spacer(modifier = Modifier.height(8.dp))
            
            Button(
                onClick = { crashViewModel.resetCounter() },
                modifier = Modifier.fillMaxWidth()
            ) {
                Text("Reset Counter")
            }
        }
    }
}

@Composable
fun ProperScenarioCard(properViewModel: ProperFlowViewModel) {
    val counter by properViewModel.counter.collectAsStateWithLifecycle()
    val isRunning by properViewModel.isRunning.collectAsStateWithLifecycle()
    
    Card(
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(
            modifier = Modifier.padding(16.dp)
        ) {
            Text(
                text = "Proper Flow Collection",
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold
            )
            Spacer(modifier = Modifier.height(16.dp))
            
            Text(
                text = "Counter: $counter",
                style = MaterialTheme.typography.headlineSmall,
                modifier = Modifier.fillMaxWidth(),
                textAlign = TextAlign.Center
            )
            
            Spacer(modifier = Modifier.height(8.dp))
            
            Text(
                text = if (isRunning) "Status: Running" else "Status: Stopped",
                style = MaterialTheme.typography.bodyMedium,
                color = if (isRunning) Color(0xFF2E7D32) else Color.Gray,
                modifier = Modifier.fillMaxWidth(),
                textAlign = TextAlign.Center
            )
            
            Spacer(modifier = Modifier.height(16.dp))
            
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Button(
                    onClick = { properViewModel.startProperFlowCollection() },
                    enabled = !isRunning,
                    modifier = Modifier.weight(1f)
                ) {
                    Text("Start Flow")
                }
                
                Button(
                    onClick = { properViewModel.stopFlow() },
                    enabled = isRunning,
                    modifier = Modifier.weight(1f)
                ) {
                    Text("Stop Flow")
                }
            }
            
            Spacer(modifier = Modifier.height(8.dp))
            
            Button(
                onClick = { properViewModel.resetCounter() },
                modifier = Modifier.fillMaxWidth()
            ) {
                Text("Reset Counter")
            }
        }
    }
}