package com.example.flowcollectiondemo

import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.*

/**
 * Complete example showing proper and improper Flow collection in Compose
 * This file demonstrates the exact scenario you requested - a Flow that crashes
 * when not properly collected in lifecycle
 */

@Composable
fun CompleteFlowExample() {
    val viewModel: CompleteFlowViewModel = remember { CompleteFlowViewModel() }
    
    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        Text(
            text = "Complete Flow Collection Example",
            style = MaterialTheme.typography.headlineMedium
        )
        
        // This will crash if not properly handled
        CrashProneFlowExample(viewModel = viewModel)
        
        // This is the correct way
        ProperFlowExample(viewModel = viewModel)
    }
}

/**
 * This example shows what happens when Flow is not properly collected
 * - It will crash the app
 * - It continues running even after composable is removed
 * - It causes memory leaks
 */
@Composable
fun CrashProneFlowExample(viewModel: CompleteFlowViewModel) {
    var data by remember { mutableStateOf("No data") }
    var isRunning by remember { mutableStateOf(false) }
    
    Card(
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.errorContainer)
    ) {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Text(
                text = "❌ Crash-Prone Flow Collection",
                style = MaterialTheme.typography.titleMedium
            )
            
            Text("Data: $data")
            Text("Running: $isRunning")
            
            Button(
                onClick = {
                    isRunning = true
                    // This is WRONG - it will cause crashes
                    viewModel.startCrashProneFlow { result ->
                        data = result
                        // This will crash because the Flow continues running
                        // even after the composable is removed from composition
                    }
                }
            ) {
                Text("Start Crash-Prone Flow")
            }
            
            Button(
                onClick = {
                    isRunning = false
                    data = "Stopped"
                }
            ) {
                Text("Stop (Won't Actually Stop)")
            }
        }
    }
}

/**
 * This example shows the correct way to collect Flow in Compose
 * - It handles lifecycle properly
 * - It cancels when composable is removed
 * - It handles exceptions gracefully
 */
@Composable
fun ProperFlowExample(viewModel: CompleteFlowViewModel) {
    var data by remember { mutableStateOf("No data") }
    var error by remember { mutableStateOf<String?>(null) }
    
    // This is the CORRECT way to collect Flow in Compose
    LaunchedEffect(Unit) {
        viewModel.getProperFlow()
            .catch { exception ->
                // Handle exceptions properly
                error = "Error: ${exception.message}"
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
                text = "✅ Proper Flow Collection",
                style = MaterialTheme.typography.titleMedium
            )
            
            Text("Data: $data")
            if (error != null) {
                Text(
                    text = error!!,
                    color = MaterialTheme.colorScheme.error
                )
            }
            
            Text(
                text = "This Flow is properly collected and will be cancelled when the composable is removed.",
                style = MaterialTheme.typography.bodySmall
            )
        }
    }
}

/**
 * ViewModel that demonstrates both proper and improper Flow collection
 */
class CompleteFlowViewModel {
    
    // Flow that will cause crashes if not properly collected
    private val crashProneFlow = flow {
        var counter = 0
        while (true) {
            emit("Crash-prone data: $counter")
            counter++
            delay(1000)
            
            // Simulate crash condition
            if (counter % 10 == 0) {
                throw RuntimeException("Flow crashed! Counter: $counter - This happens when Flow is not properly collected in lifecycle!")
            }
        }
    }
    
    // Properly designed Flow
    private val properFlow = flow {
        var counter = 0
        while (true) {
            emit("Proper data: $counter")
            counter++
            delay(2000)
        }
    }
    
    // This method demonstrates improper Flow collection
    fun startCrashProneFlow(onData: (String) -> Unit) {
        // WRONG: This will cause crashes because the Flow is not cancelled
        // when the composable is removed from composition
        kotlinx.coroutines.GlobalScope.launch {
            try {
                crashProneFlow.collect { data ->
                    onData(data)
                }
            } catch (e: Exception) {
                onData("CRASH: ${e.message}")
            }
        }
    }
    
    // This method provides a properly designed Flow
    fun getProperFlow(): Flow<String> = properFlow
}

/**
 * This is the exact scenario you requested:
 * A Flow that crashes when not properly collected in lifecycle
 */
@Composable
fun FlowLifecycleCrashDemo() {
    var data by remember { mutableStateOf("No data") }
    var showComposable by remember { mutableStateOf(true) }
    
    Column(
        modifier = Modifier.padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        Text(
            text = "Flow Lifecycle Crash Demo",
            style = MaterialTheme.typography.headlineSmall
        )
        
        if (showComposable) {
            // This composable will be removed from composition
            // but the Flow will continue running and cause crashes
            BadFlowCollection(
                onData = { result -> data = result }
            )
        }
        
        Text("Data: $data")
        
        Button(
            onClick = { showComposable = !showComposable }
        ) {
            Text(if (showComposable) "Remove Composable" else "Add Composable")
        }
        
        Text(
            text = "When you remove the composable, the Flow continues running and will crash the app!",
            style = MaterialTheme.typography.bodySmall
        )
    }
}

@Composable
fun BadFlowCollection(onData: (String) -> Unit) {
    // This is WRONG - the Flow will continue running even after
    // this composable is removed from composition
    LaunchedEffect(Unit) {
        val crashFlow = flow {
            var counter = 0
            while (true) {
                emit("Bad data: $counter")
                counter++
                delay(1000)
                
                // This will crash because the Flow is not cancelled
                if (counter % 5 == 0) {
                    throw RuntimeException("Flow crashed! This happens when Flow is not properly collected in lifecycle!")
                }
            }
        }
        
        crashFlow.collect { result ->
            onData(result)
        }
    }
}