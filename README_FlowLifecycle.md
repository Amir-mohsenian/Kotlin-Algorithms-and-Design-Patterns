# Flow Lifecycle Demo - Android Compose

This Android project demonstrates the importance of proper Flow collection in Android Compose applications and shows what happens when Flow is not properly managed in the lifecycle.

## Problem Demonstrated

The app shows two scenarios:

### ❌ Crash Scenario (Improper Flow Collection)
- Uses `GlobalScope.launch` instead of lifecycle-aware scope
- Flow continues running even after ViewModel is destroyed
- Can cause crashes when trying to update UI that no longer exists
- Demonstrates what **NOT** to do

### ✅ Proper Scenario (Correct Flow Collection)
- Uses `viewModelScope.launch` which is lifecycle-aware
- Flow is automatically cancelled when ViewModel is destroyed
- Safe for UI updates
- Demonstrates the **correct** approach

## Key Learning Points

1. **Never use GlobalScope** for UI-related coroutines
2. **Always use viewModelScope** for ViewModel coroutines
3. **Use collectAsStateWithLifecycle()** for Flow collection in Compose
4. **Proper lifecycle management** prevents memory leaks and crashes

## How to Test

1. Start the "Crash Scenario" flow
2. Navigate away from the app or rotate the device
3. Notice potential crashes or memory leaks
4. Compare with the "Proper Scenario" which handles lifecycle correctly

## Technical Details

- **Target SDK**: 34
- **Min SDK**: 24
- **Compose BOM**: 2023.10.01
- **Coroutines**: 1.7.3
- **Lifecycle**: 2.7.0

## Files Structure

```
src/main/kotlin/com/example/flowlifecycle/
├── MainActivity.kt              # Main Compose UI
├── FlowCrashViewModel.kt       # ❌ Improper Flow handling
└── ProperFlowViewModel.kt      # ✅ Proper Flow handling
```

This project serves as an educational example for Android developers working with Kotlin Flow and Compose.