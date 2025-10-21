package com.example.flowcollectiondemo

import androidx.lifecycle.ViewModel
import kotlinx.coroutines.*
import kotlinx.coroutines.flow.*

class CrashDemoViewModel : ViewModel() {
    
    private val scope = CoroutineScope(Dispatchers.Main + SupervisorJob())
    
    // Flow that will cause crashes if not properly handled
    private val crashFlow = flow {
        var counter = 0
        while (true) {
            emit("Crash data: $counter")
            counter++
            delay(1000)
            
            // Simulate crash condition
            if (counter % 5 == 0) {
                throw RuntimeException("Simulated crash in Flow - counter: $counter")
            }
        }
    }
    
    // Flow that causes memory leaks if not properly cancelled
    private val memoryLeakFlow = flow {
        var counter = 0
        while (true) {
            emit("Memory leak data: $counter")
            counter++
            delay(500)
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
    fun startImproperCollection(onData: (String) -> Unit) {
        // WRONG: This will cause crashes because the Flow is not cancelled
        // when the composable is removed from composition
        scope.launch {
            try {
                crashFlow.collect { data ->
                    onData(data)
                }
            } catch (e: Exception) {
                onData("CRASH: ${e.message}")
            }
        }
    }
    
    // This method demonstrates memory leak
    fun startMemoryLeakCollection(onData: (String) -> Unit) {
        // WRONG: This creates a memory leak because the coroutine
        // is not cancelled when the composable is removed
        scope.launch {
            memoryLeakFlow.collect { data ->
                onData(data)
            }
        }
    }
    
    // This method demonstrates proper exception handling
    fun startExceptionProneCollection(
        onData: (String) -> Unit,
        onError: (Exception) -> Unit
    ) {
        scope.launch {
            crashFlow
                .catch { exception ->
                    onError(exception)
                }
                .collect { data ->
                    onData(data)
                }
        }
    }
    
    // This method provides a properly designed Flow
    fun getProperFlow(): Flow<String> = properFlow
    
    // Method to demonstrate what happens when you don't handle Flow cancellation
    fun demonstrateCancellationIssue() {
        scope.launch {
            val job = launch {
                while (true) {
                    println("This will keep running even after composable is removed!")
                    delay(1000)
                }
            }
            // The job is never cancelled, causing memory leak
        }
    }
    
    // Method to show proper cancellation
    fun demonstrateProperCancellation(): Job {
        return scope.launch {
            while (true) {
                println("This will be cancelled when the job is cancelled")
                delay(1000)
            }
        }
    }
    
    override fun onCleared() {
        super.onCleared()
        // This is important - cancel all coroutines when ViewModel is cleared
        scope.cancel()
    }
}