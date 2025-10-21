package com.example.flowcollectiondemo

import androidx.lifecycle.ViewModel
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.*

class FlowDemoViewModel : ViewModel() {
    
    // A Flow that emits data continuously
    private val _dataFlow = MutableStateFlow(0)
    val dataFlow: StateFlow<Int> = _dataFlow.asStateFlow()
    
    // A Flow that simulates network calls or heavy operations
    private val _networkFlow = flow {
        var counter = 0
        while (true) {
            emit("Network data: $counter")
            counter++
            delay(1000) // Simulate network delay
        }
    }
    
    // A Flow that can cause crashes if not properly handled
    private val _crashFlow = flow {
        var counter = 0
        while (true) {
            emit("Crash-prone data: $counter")
            counter++
            delay(500)
            
            // Simulate some condition that might cause issues
            if (counter % 10 == 0) {
                throw RuntimeException("Simulated crash in Flow - this happens when Flow is not properly collected!")
            }
        }
    }
    
    // A Flow that emits null values (can cause NPE if not handled)
    private val _nullableFlow = flow {
        var counter = 0
        while (true) {
            emit(if (counter % 3 == 0) null else "Valid data: $counter")
            counter++
            delay(800)
        }
    }
    
    fun startDataFlow() {
        // This simulates starting a background process
        // In real apps, this might be a repository call or network request
    }
    
    fun triggerImproperFlowCollection() {
        // This method demonstrates what happens when you collect a Flow
        // without proper lifecycle management
        try {
            // This is WRONG - collecting Flow without proper lifecycle management
            // This will cause crashes because the Flow continues running even after
            // the composable is removed from the composition
            _crashFlow.collect { data ->
                // This will crash the app because the Flow is not cancelled
                // when the composable is removed
                println("Collected: $data")
            }
        } catch (e: Exception) {
            println("Exception in improper flow collection: ${e.message}")
        }
    }
    
    fun getNetworkFlow(): Flow<String> = _networkFlow
    fun getCrashFlow(): Flow<String> = _crashFlow
    fun getNullableFlow(): Flow<String?> = _nullableFlow
    fun getDataFlow(): StateFlow<Int> = _dataFlow
    
    fun incrementData() {
        _dataFlow.value = _dataFlow.value + 1
    }
}