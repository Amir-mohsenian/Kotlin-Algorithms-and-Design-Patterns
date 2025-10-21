package com.example.flowlifecycle

import androidx.lifecycle.ViewModel
import kotlinx.coroutines.GlobalScope
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

/**
 * ViewModel that demonstrates improper Flow collection that can cause crashes
 * This is an example of what NOT to do
 */
class FlowCrashViewModel : ViewModel() {
    
    private val _counter = MutableStateFlow(0)
    val counter: StateFlow<Int> = _counter.asStateFlow()
    
    private val _isRunning = MutableStateFlow(false)
    val isRunning: StateFlow<Boolean> = _isRunning.asStateFlow()
    
    // This is WRONG - Flow collection without proper lifecycle management
    // This will cause crashes when the ViewModel is destroyed or when the UI is not active
    fun startImproperFlowCollection() {
        _isRunning.value = true
        
        // This is the problematic part - collecting Flow without lifecycle awareness
        // This will continue running even after the ViewModel is destroyed
        // and can cause crashes when trying to update UI that no longer exists
        kotlinx.coroutines.GlobalScope.launch {
            while (_isRunning.value) {
                delay(1000)
                _counter.value++
            }
        }
    }
    
    fun stopFlow() {
        _isRunning.value = false
    }
    
    fun resetCounter() {
        _counter.value = 0
    }
}