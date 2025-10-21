# Android Compose Flow Collection Demo

این پروژه یک سناریوی کامل از مشکلات جمع‌آوری Flow در Android Compose را نشان می‌دهد که می‌تواند باعث کرش یا memory leak شود.

## مشکلات رایج Flow Collection در Compose

### 1. ❌ جمع‌آوری نادرست Flow (Crashes)

```kotlin
// WRONG - این باعث کرش می‌شود
@Composable
fun BadExample() {
    var data by remember { mutableStateOf("") }
    
    // این Flow هرگز cancel نمی‌شود و باعث کرش می‌شود
    LaunchedEffect(Unit) {
        viewModel.getCrashFlow().collect { result ->
            data = result // این ممکن است بعد از حذف composable اجرا شود
        }
    }
}
```

### 2. ⚠️ Memory Leak از Manual Collection

```kotlin
// WRONG - این باعث memory leak می‌شود
@Composable
fun MemoryLeakExample() {
    val scope = rememberCoroutineScope()
    var data by remember { mutableStateOf("") }
    
    // این coroutine هرگز cancel نمی‌شود
    val job = scope.launch {
        viewModel.getFlow().collect { result ->
            data = result
        }
    }
}
```

### 3. ✅ جمع‌آوری صحیح Flow

```kotlin
// CORRECT - این روش صحیح است
@Composable
fun GoodExample() {
    var data by remember { mutableStateOf("") }
    
    // LaunchedEffect به صورت خودکار Flow را cancel می‌کند
    LaunchedEffect(Unit) {
        viewModel.getFlow()
            .catch { exception ->
                // مدیریت exception ها
                println("Error: ${exception.message}")
            }
            .collect { result ->
                data = result
            }
    }
}
```

## فایل‌های مهم پروژه

- `MainActivity.kt` - صفحه اصلی با مثال‌های مختلف
- `FlowDemoViewModel.kt` - ViewModel با Flow های مختلف
- `FlowCollectionExamples.kt` - مثال‌های مختلف جمع‌آوری Flow
- `CrashDemoActivity.kt` - سناریوهای کرش
- `CrashDemoViewModel.kt` - ViewModel برای تست کرش

## نحوه اجرا

1. پروژه را در Android Studio باز کنید
2. Gradle sync را اجرا کنید
3. اپ را روی دستگاه یا emulator اجرا کنید
4. دکمه "Trigger Crash" را فشار دهید تا کرش را ببینید

## نکات مهم

- همیشه از `LaunchedEffect` برای جمع‌آوری Flow استفاده کنید
- از `catch` برای مدیریت exception ها استفاده کنید
- هرگز Flow را بدون lifecycle management جمع‌آوری نکنید
- از `collectAsState()` برای StateFlow استفاده کنید

## مشکلات رایج

1. **کرش هنگام حذف Composable**: Flow ادامه می‌یابد حتی بعد از حذف
2. **Memory Leak**: Coroutine ها cancel نمی‌شوند
3. **Exception Handling**: Exception ها مدیریت نمی‌شوند
4. **Lifecycle Issues**: Flow ها با lifecycle همگام نیستند