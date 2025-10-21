package com.example.flowlifecycle

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

/**
 * ViewModel that demonstrates proper Flow collection with lifecycle awareness
 * This is the CORRECT way to handle Flow collection
 */
class ProperFlowViewModel : ViewModel() {
    
    private val _counter = MutableStateFlow(0)
    val counter: StateFlow<Int> = _counter.asStateFlow()
    
    private val _isRunning = MutableStateFlow(false)
    val isRunning: StateFlow<Boolean> = _isRunning.asStateFlow()
    
    private var counterJob: Job? = null
    
    fun startProperFlowCollection() {
        _isRunning.value = true
        
        // This is CORRECT - using viewModelScope which is lifecycle-aware
        // The coroutine will be automatically cancelled when the ViewModel is destroyed
        counterJob = viewModelScope.launch {
            while (_isRunning.value) {
                delay(1000)
                _counter.value++
            }
        }
    }
    
    fun stopFlow() {
        _isRunning.value = false
        counterJob?.cancel()
        counterJob = null
    }
    
    fun resetCounter() {
        _counter.value = 0
    }
    
    // This is automatically called when the ViewModel is destroyed
    // All coroutines in viewModelScope will be cancelled
    override fun onCleared() {
        super.onCleared()
        counterJob?.cancel()
    }
}