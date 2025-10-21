package com.example.flowcollectiondemo

import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import kotlinx.coroutines.launch

/**
 * ✅ PROPER Flow Collection Example
 * This shows the correct way to collect Flows in Compose
 */
@Composable
fun ProperFlowCollection(viewModel: FlowDemoViewModel) {
    val scope = rememberCoroutineScope()
    var data by remember { mutableStateOf(0) }
    var networkData by remember { mutableStateOf("No data yet") }
    var nullableData by remember { mutableStateOf<String?>(null) }
    
    // Proper way to collect StateFlow
    val dataFlow by viewModel.getDataFlow().collectAsState()
    
    // Proper way to collect regular Flow with lifecycle awareness
    LaunchedEffect(Unit) {
        viewModel.getNetworkFlow().collect { networkResult ->
            networkData = networkResult
        }
    }
    
    // Proper way to collect nullable Flow with error handling
    LaunchedEffect(Unit) {
        viewModel.getNullableFlow().catch { exception ->
            // Handle exceptions properly
            println("Exception in nullable flow: ${exception.message}")
        }.collect { nullableResult ->
            nullableData = nullableResult
        }
    }
    
    Column(
        verticalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        Text("StateFlow data: $dataFlow")
        Text("Network data: $networkData")
        Text("Nullable data: ${nullableData ?: "null"}")
        
        Button(
            onClick = { viewModel.incrementData() }
        ) {
            Text("Increment StateFlow")
        }
    }
}

/**
 * ❌ IMPROPER Flow Collection Example
 * This demonstrates what NOT to do - it will cause crashes
 */
@Composable
fun ImproperFlowCollection(viewModel: FlowDemoViewModel) {
    var data by remember { mutableStateOf("No data") }
    
    // WRONG: This will cause crashes because the Flow is not cancelled
    // when the composable is removed from composition
    LaunchedEffect(Unit) {
        viewModel.getCrashFlow().collect { result ->
            data = result
        }
    }
    
    Text("Crash-prone data: $data")
}

/**
 * ⚠️ MANUAL Flow Collection (Memory Leak Example)
 * This shows manual collection that creates memory leaks
 */
@Composable
fun ManualFlowCollection(viewModel: FlowDemoViewModel) {
    var data by remember { mutableStateOf("No data") }
    val scope = rememberCoroutineScope()
    
    // WRONG: Manual collection without proper lifecycle management
    // This creates a memory leak because the job is not cancelled
    // when the composable is removed
    val job = scope.launch {
        viewModel.getNetworkFlow().collect { result ->
            data = result
        }
    }
    
    // The job should be cancelled when the composable is removed,
    // but this example doesn't do that, creating a memory leak
    
    Column(
        verticalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        Text("Manual collection data: $data")
        Text(
            text = "⚠️ This creates a memory leak!",
            color = MaterialTheme.colorScheme.error
        )
    }
}

/**
 * ✅ PROPER Manual Flow Collection
 * This shows how to properly handle manual collection
 */
@Composable
fun ProperManualFlowCollection(viewModel: FlowDemoViewModel) {
    var data by remember { mutableStateOf("No data") }
    val scope = rememberCoroutineScope()
    
    // CORRECT: Manual collection with proper lifecycle management
    LaunchedEffect(Unit) {
        val job = scope.launch {
            viewModel.getNetworkFlow().collect { result ->
                data = result
            }
        }
        
        // The job is automatically cancelled when LaunchedEffect
        // is removed from composition
    }
    
    Text("Proper manual collection data: $data")
}

/**
 * Example showing Flow collection with different lifecycle scopes
 */
@Composable
fun LifecycleAwareFlowCollection(viewModel: FlowDemoViewModel) {
    var data by remember { mutableStateOf("No data") }
    
    // This Flow will be collected when the composable enters composition
    // and automatically cancelled when it leaves composition
    LaunchedEffect(Unit) {
        viewModel.getNetworkFlow()
            .catch { exception ->
                // Handle exceptions gracefully
                data = "Error: ${exception.message}"
            }
            .collect { result ->
                data = result
            }
    }
    
    // This Flow will be collected only when the key changes
    // and cancelled when the key changes or composable is removed
    LaunchedEffect(data) {
        viewModel.getDataFlow().collect { result ->
            // This will only run when 'data' changes
        }
    }
    
    Text("Lifecycle-aware data: $data")
}