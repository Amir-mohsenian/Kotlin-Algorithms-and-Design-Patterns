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
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.*

/**
 * This Activity demonstrates various Flow collection scenarios in Compose
 * that can cause crashes or memory leaks
 */
class CrashDemoActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            FlowCollectionDemoTheme {
                Surface(
                    modifier = Modifier.fillMaxSize(),
                    color = MaterialTheme.colorScheme.background
                ) {
                    CrashDemoScreen()
                }
            }
        }
    }
}

@Composable
fun CrashDemoScreen() {
    val viewModel: CrashDemoViewModel = viewModel()
    
    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        Text(
            text = "Flow Collection Crash Demo",
            style = MaterialTheme.typography.headlineMedium
        )
        
        // Scenario 1: Improper Flow collection that will crash
        CrashScenario1(viewModel = viewModel)
        
        // Scenario 2: Memory leak from manual collection
        MemoryLeakScenario(viewModel = viewModel)
        
        // Scenario 3: Exception handling in Flow
        ExceptionHandlingScenario(viewModel = viewModel)
        
        // Scenario 4: Proper Flow collection for comparison
        ProperCollectionScenario(viewModel = viewModel)
    }
}

/**
 * Scenario 1: This will cause a crash because the Flow is not properly cancelled
 */
@Composable
fun CrashScenario1(viewModel: CrashDemoViewModel) {
    var data by remember { mutableStateOf("No data") }
    var isCollecting by remember { mutableStateOf(false) }
    
    Card(
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.errorContainer)
    ) {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Text(
                text = "❌ Scenario 1: Improper Flow Collection",
                style = MaterialTheme.typography.titleMedium
            )
            
            Text("Data: $data")
            Text("Collecting: $isCollecting")
            
            Button(
                onClick = {
                    // This is WRONG - it will cause a crash
                    isCollecting = true
                    viewModel.startImproperCollection { result ->
                        data = result
                        // This will crash because the Flow continues running
                        // even after the composable is removed
                    }
                }
            ) {
                Text("Start Improper Collection (Will Crash)")
            }
            
            Button(
                onClick = {
                    isCollecting = false
                    data = "Stopped"
                }
            ) {
                Text("Stop Collection")
            }
        }
    }
}

/**
 * Scenario 2: Memory leak from manual coroutine collection
 */
@Composable
fun MemoryLeakScenario(viewModel: CrashDemoViewModel) {
    var data by remember { mutableStateOf("No data") }
    var leakCount by remember { mutableStateOf(0) }
    
    Card(
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.secondaryContainer)
    ) {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Text(
                text = "⚠️ Scenario 2: Memory Leak",
                style = MaterialTheme.typography.titleMedium
            )
            
            Text("Data: $data")
            Text("Leak count: $leakCount")
            
            Button(
                onClick = {
                    // This creates a memory leak because the coroutine
                    // is not cancelled when the composable is removed
                    viewModel.startMemoryLeakCollection { result ->
                        data = result
                        leakCount++
                    }
                }
            ) {
                Text("Start Memory Leak Collection")
            }
        }
    }
}

/**
 * Scenario 3: Exception handling in Flow
 */
@Composable
fun ExceptionHandlingScenario(viewModel: CrashDemoViewModel) {
    var data by remember { mutableStateOf("No data") }
    var error by remember { mutableStateOf<String?>(null) }
    
    Card(
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.tertiaryContainer)
    ) {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Text(
                text = "💥 Scenario 3: Exception Handling",
                style = MaterialTheme.typography.titleMedium
            )
            
            Text("Data: $data")
            if (error != null) {
                Text(
                    text = "Error: $error",
                    color = MaterialTheme.colorScheme.error
                )
            }
            
            Button(
                onClick = {
                    error = null
                    // This will handle exceptions properly
                    viewModel.startExceptionProneCollection(
                        onData = { result -> data = result },
                        onError = { exception -> error = exception.message }
                    )
                }
            ) {
                Text("Start Exception-Prone Collection")
            }
        }
    }
}

/**
 * Scenario 4: Proper Flow collection
 */
@Composable
fun ProperCollectionScenario(viewModel: CrashDemoViewModel) {
    var data by remember { mutableStateOf("No data") }
    
    // Proper way to collect Flow with lifecycle awareness
    LaunchedEffect(Unit) {
        viewModel.getProperFlow()
            .catch { exception ->
                // Handle exceptions properly
                println("Exception in proper flow: ${exception.message}")
            }
            .collect { result ->
                data = result
            }
    }
    
    Card(
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.primaryContainer)
    ) {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Text(
                text = "✅ Scenario 4: Proper Collection",
                style = MaterialTheme.typography.titleMedium
            )
            
            Text("Data: $data")
            Text("This Flow is properly collected and will be cancelled when the composable is removed.")
        }
    }
}