# Dispatch → Reduce → Effects: Quản lý trạng thái ứng dụng Mobile kiểu State Machine với Kotlin

## Vấn đề: ViewModel ngày càng phình to

Nếu bạn đã từng phát triển ứng dụng Android với MVVM, chắc hẳn bạn đã gặp qua tình huống này: một `ViewModel` ban đầu chỉ có vài chục dòng, dần dần phình to lên hàng trăm, thậm chí hàng nghìn dòng code. Business logic, navigation, analytics, timer, haptic feedback — tất cả dồn vào một chỗ.

```kotlin
// Một ViewModel "điển hình" sau 6 tháng phát triển
class CheckoutViewModel : ViewModel() {
    private val _isLoading = MutableStateFlow(false)
    private val _error = MutableStateFlow<String?>(null)
    private val _cartItems = MutableStateFlow<List<CartItem>>(emptyList())
    private val _promoApplied = MutableStateFlow(false)
    private val _paymentMethod = MutableStateFlow<PaymentMethod?>(null)
    private val _orderPlaced = MutableStateFlow(false)
    // ... 15 biến state khác

    fun applyPromo(code: String) {
        viewModelScope.launch {
            _isLoading.value = true
            try {
                val discount = promoRepository.validate(code)
                _promoApplied.value = true
                _cartItems.value = recalculate(_cartItems.value, discount)
                analyticsTracker.log("promo_applied")
                hapticFeedback.success()
            } catch (e: Exception) {
                _error.value = e.message
                hapticFeedback.error()
            } finally {
                _isLoading.value = false
            }
        }
    }
    // ... 30 hàm tương tự
}
```

Kết quả? Một "God ViewModel" — khó test, khó maintain, và mỗi khi sửa một chỗ thì lo phá vỡ chỗ khác.

Bài viết này giới thiệu một kiến trúc giải quyết vấn đề trên: **Dispatch → Reduce → Effects** — lấy cảm hứng từ Redux/Elm Architecture, nhưng được thiết kế cho Kotlin và Android ViewModel.

---

## Kiến trúc tổng quan

Toàn bộ hệ thống xoay quanh 4 khái niệm cốt lõi:

| Khái niệm | Vai trò | Ví dụ |
|-----------|---------|-------|
| **Action** | "Chuyện gì vừa xảy ra?" | User tap nút, timer hết, API trả về |
| **State** | "Trạng thái hiện tại là gì?" | Đang loading, đang chờ input, đã hoàn thành |
| **Side Effect** | "Cần làm gì mà không đổi state?" | Phát âm thanh, log analytics, hiển thị toast |
| **Async Operation** | "Cần gọi I/O gì và chờ kết quả?" | Gọi API, query database, xử lý file |

Luồng dữ liệu là **một chiều (unidirectional)**:

```
┌─────────────────────────────────────────────────────┐
│                                                     │
│  User tap / System event                            │
│        │                                            │
│        ▼                                            │
│  dispatch(Action)                                   │
│        │                                            │
│        ▼                                            │
│  StateMachine.reduce(currentState, action)          │
│        │                                            │
│        ├──→ newState       → cập nhật UI            │
│        ├──→ sideEffects[]  → fire-and-forget        │
│        └──→ asyncOp?       → thực thi I/O           │
│                                 │                   │
│                                 └──→ dispatch()     │
│                                      (kết quả)      │
└─────────────────────────────────────────────────────┘
```

Điểm mấu chốt: **mọi thay đổi trạng thái đều đi qua `dispatch → reduce → newState`**. Không có ngoại lệ.

---

## Bước 1: Định nghĩa State — nguồn sự thật duy nhất

Thay vì rải 10-15 biến `MutableStateFlow` khắp ViewModel, ta gom tất cả vào **một data class duy nhất**.

```kotlin
data class ScreenState(
    val phase: ScreenPhase,
    val data: ScreenData,
    val config: ScreenConfig = ScreenConfig.default,
) {
    companion object {
        val initial = ScreenState(
            phase = ScreenPhase.Idle,
            data = ScreenData.empty(),
        )
    }
}
```

`ScreenPhase` là sealed class mô tả máy trạng thái hữu hạn (FSM). Mỗi phase đại diện cho một trạng thái rõ ràng mà màn hình có thể ở:

```kotlin
sealed interface ScreenPhase {
    data object Idle : ScreenPhase
    data object Loading : ScreenPhase
    data class Active(val selectedItem: String?) : ScreenPhase
    data class Processing(val itemId: String, val progress: Float) : ScreenPhase
    data class Completed(val result: ResultData) : ScreenPhase
    data class Error(val message: String) : ScreenPhase
}
```

Lợi ích: nhìn vào `ScreenPhase` là biết ngay app đang ở trạng thái nào. Không cần kiểm tra tổ hợp nhiều biến boolean (`isLoading && !isError && hasData`).

---

## Bước 2: Định nghĩa Action — mô tả sự kiện

Action là sealed interface liệt kê **tất cả** sự kiện có thể xảy ra. Chia thành 3 nhóm:

```kotlin
sealed interface ScreenAction {

    // === User actions — từ UI ===
    data object Initialize : ScreenAction
    data class SelectItem(val itemId: String) : ScreenAction
    data class SubmitForm(val formData: FormData) : ScreenAction
    data object ConfirmAction : ScreenAction
    data object Cancel : ScreenAction

    // === System actions — từ hệ thống ===
    data object TimeOut : ScreenAction
    data object ConnectivityLost : ScreenAction

    // === Internal actions — kết quả từ async operations ===
    data class DataLoaded(val items: List<Item>) : ScreenAction
    data class SubmitSuccess(val result: ResultData) : ScreenAction
    data class SubmitFailed(val error: Throwable) : ScreenAction
}
```

Mở file `ScreenAction.kt` là biết **tất cả** sự kiện có thể xảy ra trên màn hình. Không cần lục tung cả ViewModel.

---

## Bước 3: Pure Reducer — trái tim của hệ thống

Đây là phần quan trọng nhất. Reducer là một **hàm thuần túy (pure function)**:

```
(State, Action) → ReduceResult(newState, sideEffects, asyncOp?)
```

```kotlin
data class ReduceResult(
    val state: ScreenState,
    val sideEffects: List<SideEffect>,
    val asyncOp: AsyncOp? = null,
)
```

Reducer **không có I/O, không có coroutines, không có side effects**. Nó chỉ nhận state + action → trả về kết quả. Điều này mang lại 2 lợi ích cực lớn:

1. **Test cực kỳ dễ**: không cần mock, không cần coroutine test — chỉ gọi hàm và assert
2. **Deterministic**: cùng input luôn cho cùng output

Ví dụ — xử lý submit form:

```kotlin
class ScreenStateMachine {

    fun reduce(state: ScreenState, action: ScreenAction): ReduceResult {
        return when (action) {
            is ScreenAction.SubmitForm -> handleSubmitForm(state, action)
            is ScreenAction.SubmitSuccess -> handleSubmitSuccess(state, action)
            is ScreenAction.SubmitFailed -> handleSubmitFailed(state, action)
            // ... các action khác
        }
    }

    private fun handleSubmitForm(
        state: ScreenState,
        action: ScreenAction.SubmitForm,
    ): ReduceResult {
        // Guard: chỉ xử lý khi đang Active
        if (state.phase !is ScreenPhase.Active) {
            return ReduceResult(state, emptyList())
        }

        return ReduceResult(
            state = state.copy(
                phase = ScreenPhase.Processing(
                    itemId = action.formData.id,
                    progress = 0f,
                )
            ),
            sideEffects = listOf(
                SideEffect.PlayHaptic(HapticType.SUBMIT),
                SideEffect.LogAnalytics("form_submitted"),
                SideEffect.PauseTimer,
            ),
            asyncOp = AsyncOp.SubmitToServer(action.formData),
        )
    }

    private fun handleSubmitSuccess(
        state: ScreenState,
        action: ScreenAction.SubmitSuccess,
    ): ReduceResult {
        return ReduceResult(
            state = state.copy(phase = ScreenPhase.Completed(action.result)),
            sideEffects = listOf(
                SideEffect.PlayHaptic(HapticType.SUCCESS),
                SideEffect.ShowToast("Thành công!"),
                SideEffect.LogAnalytics("form_success"),
                SideEffect.StopTimer,
            ),
        )
    }

    private fun handleSubmitFailed(
        state: ScreenState,
        action: ScreenAction.SubmitFailed,
    ): ReduceResult {
        return ReduceResult(
            state = state.copy(
                phase = ScreenPhase.Error(action.error.message ?: "Unknown error")
            ),
            sideEffects = listOf(
                SideEffect.PlayHaptic(HapticType.ERROR),
                SideEffect.LogAnalytics("form_error"),
                SideEffect.ResumeTimer,
            ),
        )
    }
}
```

Chú ý: reducer **không gọi API**, **không delay**, **không phát âm thanh**. Nó chỉ **mô tả** "state mới là gì" và "cần làm gì thêm". Việc thực thi để cho các tầng khác.

### Khi action quá nhiều: dùng handler map

Khi màn hình có 15-20+ loại action, `when` expression trở nên khổng lồ. Giải pháp: dùng **handler map**:

```kotlin
class ScreenStateMachine {

    private val handlers: Map<Class<out ScreenAction>, (ScreenState, ScreenAction) -> ReduceResult> = mapOf(
        ScreenAction.Initialize::class.java to { state, _ -> handleInitialize(state) },
        ScreenAction.SelectItem::class.java to { state, action ->
            handleSelectItem(state, action as ScreenAction.SelectItem)
        },
        ScreenAction.SubmitForm::class.java to { state, action ->
            handleSubmitForm(state, action as ScreenAction.SubmitForm)
        },
        // ... đăng ký tập trung, dễ scan
    )

    fun reduce(state: ScreenState, action: ScreenAction): ReduceResult {
        val handler = handlers[action::class.java]
            ?: error("Unhandled action: ${action::class.simpleName}")
        return handler(state, action)
    }
}
```

Ưu điểm: một chỗ duy nhất để thấy tất cả action → handler mapping. Thêm action mới mà quên đăng ký handler → crash ngay khi test, không lọt qua production.

---

## Bước 4: Side Effects — fire-and-forget

Side effects là những việc cần làm **không ảnh hưởng đến state**. Reducer trả về danh sách effects dưới dạng data class, và ViewModel đẩy chúng vào Channel để handler xử lý song song.

```kotlin
sealed interface SideEffect {
    // Timer
    data class StartTimer(val durationMs: Long) : SideEffect
    data object PauseTimer : SideEffect
    data object ResumeTimer : SideEffect
    data object StopTimer : SideEffect

    // Feedback
    data class PlayHaptic(val type: HapticType) : SideEffect
    data class ShowToast(val message: String) : SideEffect

    // Analytics
    data class LogAnalytics(val event: String, val params: Map<String, String> = emptyMap()) : SideEffect

    // Navigation
    data class Navigate(val route: String) : SideEffect
    data object NavigateBack : SideEffect

    // UI
    data class ShowOverlay(val overlay: OverlayType) : SideEffect
    data object DismissOverlay : SideEffect
}
```

Mỗi nhóm effect được xử lý bởi handler riêng:

```kotlin
fun interface SideEffectHandler {
    suspend fun handle(effect: SideEffect)
}

// Ví dụ: handler cho analytics
class AnalyticsSideEffectHandler(
    private val tracker: AnalyticsTracker,
) : SideEffectHandler {
    override suspend fun handle(effect: SideEffect) {
        if (effect is SideEffect.LogAnalytics) {
            tracker.log(effect.event, effect.params)
        }
        // Bỏ qua effect không liên quan
    }
}

// Ví dụ: handler cho haptic feedback
class HapticSideEffectHandler(
    private val hapticEngine: HapticEngine,
) : SideEffectHandler {
    override suspend fun handle(effect: SideEffect) {
        if (effect is SideEffect.PlayHaptic) {
            hapticEngine.play(effect.type)
        }
    }
}
```

Thiết kế này tuân thủ **Open/Closed Principle**: cần thêm push notification? Thêm `SideEffect.SendPush(...)` + một handler mới. Không sửa code cũ, không sợ regression.

---

## Bước 5: Async Operations — I/O có kiểm soát

Khác với side effects (fire-and-forget), async operations cần **kết quả trả về** để dispatch action tiếp theo. Mỗi lần reduce trả về **tối đa 1 async op** — đảm bảo luồng xử lý tuần tự, dễ debug.

```kotlin
sealed interface AsyncOp {
    data object LoadInitialData : AsyncOp
    data class SubmitToServer(val data: FormData) : AsyncOp
    data class UploadFile(val uri: String) : AsyncOp
    data class ValidateInput(val input: String) : AsyncOp
}
```

ViewModel thực thi async op rồi dispatch kết quả **ngược lại** vào vòng lặp:

```kotlin
private suspend fun executeAsyncOp(op: AsyncOp, dataSnapshot: ScreenData) {
    when (op) {
        is AsyncOp.LoadInitialData -> {
            val items = repository.loadItems()
            dispatch(ScreenAction.DataLoaded(items))
        }
        is AsyncOp.SubmitToServer -> {
            try {
                val result = apiService.submit(op.data)
                dispatch(ScreenAction.SubmitSuccess(result))
            } catch (e: Exception) {
                dispatch(ScreenAction.SubmitFailed(e))
            }
        }
        is AsyncOp.UploadFile -> {
            val url = storageService.upload(op.uri)
            dispatch(ScreenAction.FileUploaded(url))
        }
    }
}
```

### Tại sao tách riêng Side Effect và Async Op?

| | Side Effect | Async Operation |
|-|------------|-----------------|
| **Hướng** | Một chiều (fire-and-forget) | Hai chiều (gọi → chờ → dispatch kết quả) |
| **Ảnh hưởng state** | Không | Có (gián tiếp qua action mới) |
| **Số lượng/lần reduce** | Nhiều | Tối đa 1 |
| **Ví dụ** | Log analytics, phát sound | Gọi API, query database |

Tách rõ giúp bạn biết chính xác: "cái nào bắn xong quên" vs "cái nào cần chờ kết quả".

### Tại sao dùng `launch` chứ không phải `withContext` hay `async`?

Async op được thực thi bằng `launch`:

```kotlin
asyncOp?.let { op ->
    launch { executeAsyncOp(op, newState.data) }
}
```

Câu hỏi hiển nhiên: tại sao không `withContext(Dispatchers.IO)` hay `async`?

#### Trước hết: `withContext` có block dispatch không?

**Không.** `withContext(Dispatchers.IO)` không block Main thread. Nó suspend coroutine hiện tại, chuyển execution sang IO dispatcher, rồi resume khi xong. Main thread vẫn tự do.

Và vì mỗi lần gọi `dispatch()` đều tạo coroutine mới qua `viewModelScope.launch`, các dispatch khác **vẫn chạy bình thường** trong khi `withContext` đang suspend. UI không đóng băng.

Vậy nếu `withContext` không gây blocking — tại sao vẫn chọn `launch`?

#### Lý do 1: Dispatch function có contract rõ ràng — "reduce, update, fire, kick off, DONE"

Hãy nhìn vào dispatch như một transaction:

```kotlin
private fun dispatch(action: ScreenAction) {
    viewModelScope.launch(dispatchers.mainImmediate) {
        // Bước 1: Pure reduce — synchronous, deterministic
        val (newState, effects, asyncOp) = stateMachine.reduce(_state.value, action)

        // Bước 2: Update state — synchronous
        _state.value = newState

        // Bước 3: Fire side effects — synchronous (trySend)
        effects.forEach { _sideEffects.trySend(it) }

        // Bước 4: Kick off async — NON-BLOCKING
        asyncOp?.let { op ->
            launch { executeAsyncOp(op, newState.data) }
        }
        // Coroutine này KẾT THÚC tại đây.
    }
}
```

Dispatch function có contract: **nhận action → reduce → cập nhật state → fire effects → khởi chạy async nếu cần → xong.** Toàn bộ synchronous phần (bước 1-3) chạy atomically trên `mainImmediate`. Async op là "công việc phái sinh" — dispatch không sở hữu nó.

Nếu dùng `withContext`:

```kotlin
asyncOp?.let { op ->
    withContext(dispatchers.io) {
        executeAsyncOp(op, newState.data)  // 2-5 giây
    }
    // Coroutine cha vẫn sống, nhưng không làm gì ở đây
}
```

Coroutine của dispatch bị **giữ sống vô nghĩa** suốt 2-5 giây. Nó đã hoàn thành nhiệm vụ (reduce + update state + fire effects) nhưng vẫn bị treo chờ `withContext` return. `withContext` biến dispatch từ "transaction nhanh" thành "process dài hơi" — sai contract.

#### Lý do 2: `executeAsyncOp` gọi lại `dispatch()` — reentrancy

Đây là điểm kiến trúc quan trọng nhất. Async op **kết thúc bằng cách dispatch action mới**:

```kotlin
private suspend fun executeAsyncOp(op: AsyncOp, data: ScreenData) {
    when (op) {
        is AsyncOp.SubmitToServer -> {
            val result = apiService.submit(op.data)
            dispatch(ScreenAction.SubmitSuccess(result))  // ← gọi lại dispatch()
        }
    }
}
```

Với `launch`, khi `executeAsyncOp` gọi `dispatch(SubmitSuccess)`, coroutine ban đầu (dispatch `SubmitForm`) **đã kết thúc**. Không có parent-child relationship nào giữa hai dispatch calls. Clean.

Với `withContext`, khi `executeAsyncOp` gọi `dispatch(SubmitSuccess)` bên trong, coroutine ban đầu **vẫn đang sống** — đang suspend chờ `withContext` return. Ta có một coroutine tree:

```
dispatch(SubmitForm) coroutine [SUSPENDED — chờ withContext]
  └── withContext(IO)
        └── executeAsyncOp()
              └── dispatch(SubmitSuccess) [NEW coroutine]
                    └── reduce → update state → fire effects
```

Coroutine gốc suspend ở đó, chẳng làm gì, chỉ chờ `withContext` return `Unit`. Nếu coroutine gốc bị cancel (ví dụ ViewModel bị clear), `withContext` bị cancel theo → `executeAsyncOp` bị cancel → `dispatch(SubmitSuccess)` **không bao giờ được gọi**. State bị kẹt ở `Processing` vĩnh viễn.

Với `launch`, coroutine con chạy trong `viewModelScope` — lifecycle gắn với ViewModel, không gắn với coroutine cha. Cancel coroutine dispatch cũ không ảnh hưởng async op đang chạy.

#### Lý do 3: Error propagation — ai chịu trách nhiệm xử lý lỗi?

Trong kiến trúc này, async op **tự xử lý lỗi** và dispatch error action:

```kotlin
is AsyncOp.SubmitToServer -> {
    try {
        val result = apiService.submit(op.data)
        dispatch(ScreenAction.SubmitSuccess(result))
    } catch (e: Exception) {
        dispatch(ScreenAction.SubmitFailed(e))  // lỗi → action → reducer xử lý
    }
}
```

Lỗi đi qua vòng lặp: exception → catch → dispatch error action → reducer chuyển state → UI hiển thị lỗi. **Dispatch function không biết và không cần biết về lỗi.**

Với `withContext`: nếu exception không được catch bên trong `executeAsyncOp`, nó **propagate lên coroutine cha** (dispatch). Dispatch function phải thêm try-catch — nhưng dispatch không có context để xử lý lỗi business logic. Nó chỉ biết "reduce → update state → fire effects". Buộc dispatch xử lý lỗi là **vi phạm separation of concerns**.

Với `launch`: exception bị confine trong child coroutine. Nếu uncaught, `CoroutineExceptionHandler` của `viewModelScope` xử lý — không lan sang dispatch function. Nhưng trong thực tế, `executeAsyncOp` luôn catch và dispatch error action, nên exception không bao giờ uncaught.

#### Lý do 4: Cancelability — cancel async op mà không ảnh hưởng dispatch

```kotlin
private var currentAsyncJob: Job? = null

asyncOp?.let { op ->
    currentAsyncJob?.cancel()  // cancel op cũ nếu có
    currentAsyncJob = launch { executeAsyncOp(op, newState.data) }
}
```

`launch` trả về `Job` — bạn lưu lại và cancel khi cần (user bấm Cancel, submit lại, hay navigate away). Async op bị cancel, dispatch function không bị ảnh hưởng vì nó đã kết thúc từ lâu.

Với `withContext`, bạn không có `Job` riêng cho async op. Muốn cancel thì phải cancel coroutine cha — nhưng coroutine cha là dispatch, cancel nó có thể ảnh hưởng state update nếu timing không may.

#### Tại sao không dùng `async`?

`async` tạo `Deferred<T>` — thiết kế cho trường hợp cần **giá trị trả về** rồi `await`.

Trong kiến trúc này, async op không trả về giá trị. Nó dispatch action khi hoàn thành — kết quả đi qua vòng lặp `dispatch → reduce`, không qua return value.

- `async` + `await` = giống `withContext`, cùng vấn đề đã phân tích ở trên
- `async` không `await` = giống `launch`, nhưng tạo `Deferred<Unit>` thừa. IDE/linter cảnh báo "unused Deferred". Người đọc code sẽ tìm `await()` mà không thấy — gây confusion

#### Tổng kết

| Tiêu chí | `launch` | `withContext` | `async` |
|----------|----------|---------------|---------|
| Dispatch contract | ✅ Kết thúc ngay sau kick off | ❌ Suspend đến khi async xong | Tùy có await không |
| Reentrancy | ✅ Coroutine cha đã xong khi async dispatch lại | ❌ Coroutine cha vẫn suspend | Tương tự withContext |
| Error isolation | ✅ Lỗi ở coroutine con | ❌ Lỗi propagate lên dispatch | Tương tự withContext |
| Cancelability | ✅ Cancel riêng via Job | ❌ Phải cancel cả dispatch | Có Deferred nhưng thừa |
| Return value | N/A (không cần) | N/A | Deferred<Unit> — thừa |
| Semantic | ✅ "Khởi chạy việc độc lập" | ❌ "Tôi cần kết quả trước khi tiếp tục" | ❌ "Tôi cần return value" |

`launch` phản ánh đúng ý định kiến trúc: **"dispatch function khởi chạy async op như một coroutine độc lập. Async op tự chịu trách nhiệm xử lý kết quả/lỗi và dispatch action khi hoàn thành. Dispatch function không sở hữu, không chờ, không xử lý lỗi cho async op."**

Nói cách khác: `launch` biến async op thành một **actor độc lập** trong hệ thống — đúng với triết lý fire-and-dispatch-back của kiến trúc Dispatch → Reduce → Effects.

### Không cần lock — `mainImmediate` chính là mutex

Câu hỏi tự nhiên khi nhìn vào dispatch: "nhiều dispatch chạy đồng thời, đọc/ghi `_state.value` mà không có `Mutex` — race condition?"

**Không.** Và đây là lý do:

```kotlin
private fun dispatch(action: ScreenAction) {
    viewModelScope.launch(dispatchers.mainImmediate) {  // ← key: mainImmediate
        val (newState, effects, asyncOp) = stateMachine.reduce(_state.value, action)
        _state.value = newState
        // ...
    }
}
```

`Dispatchers.Main` trên Android là **single-threaded dispatcher** — gắn với Main/UI thread. Mọi coroutine dispatched lên Main đều được xử lý **tuần tự, từng cái một**. Không bao giờ có hai coroutine chạy song song trên Main thread.

```
T=0ms    dispatch(SubmitForm)     → launch trên Main
T=0ms    dispatch(TimeOut)        → launch trên Main (queued)

Main thread xử lý:
  [1] reduce(state, SubmitForm) → _state.value = newState₁ → fire effects → kick async
  [2] reduce(newState₁, TimeOut) → _state.value = newState₂ → fire effects
       ↑ đọc newState₁ — giá trị mới nhất, vì [1] đã hoàn thành
```

Dispatch [2] luôn **thấy state mà dispatch [1] đã ghi**. Không có interleaving, không có partial write. Main dispatcher đóng vai trò như một **serial queue** — hay nói cách khác, **Main dispatcher chính là lock**.

Nếu dùng `Mutex` thay thế:

```kotlin
// ❌ Không cần thiết — và thực tế còn tệ hơn
private val mutex = Mutex()

private fun dispatch(action: ScreenAction) {
    viewModelScope.launch {  // không chỉ định dispatcher
        mutex.withLock {
            val (newState, effects, asyncOp) = stateMachine.reduce(_state.value, action)
            _state.value = newState
            // ...
        }
    }
}
```

`Mutex` thêm overhead mà không giải quyết vấn đề gì — vì `mainImmediate` đã serialized sẵn. Tệ hơn, nếu không chỉ định dispatcher, coroutine có thể chạy trên `Dispatchers.Default` (multi-threaded) → reduce và state update chạy off Main thread → UI observation bị race condition thật.

**Tóm lại**: `mainImmediate` đảm bảo 3 tính chất:
1. **Serialization** — mọi dispatch xử lý tuần tự, không interleave
2. **Happens-before** — dispatch N đọc state mà dispatch N-1 đã ghi
3. **Main-thread affinity** — `_state.value = newState` xảy ra trên Main → Compose observe an toàn

Đây là pattern **single-writer principle**: chỉ có một thread được phép ghi state. Các consumer (UI, StateFlow collectors) đọc state từ bất kỳ thread nào — `StateFlow` đảm bảo thread-safe read.

### Snapshot vs latest state — tại sao truyền state cũ cho async op?

Async op nhận **snapshot** của state tại thời điểm dispatch, không đọc `_state.value` bên trong coroutine:

```kotlin
asyncOp?.let { op ->
    launch { executeAsyncOp(op, newState.data) }  // snapshot tại T=0
}
```

Một staff engineer có thể hỏi: "State có thể đã thay đổi 5 lần trong khi async op chạy. Tại sao không đọc `_state.value` để lấy latest?"

#### Trả lời: vì snapshot đảm bảo **causal consistency**

Reducer quyết định chạy async op dựa trên state tại thời điểm reduce. Async op phải làm việc với **đúng state đó** — state mà reducer đã "nhìn thấy" khi ra quyết định.

Ví dụ cụ thể — game quiz, user submit đáp án "A":

```
T=0ms   reduce(state₀, SubmitAnswer("A"))
        → state₀.currentQuestion = Question(id=5, correctAnswer="B")
        → asyncOp = ProcessAnswer("A")
        → launch { processAnswer("A", state₀.session) }  // snapshot: question #5

T=50ms  reduce(state₁, TimeOut)  // timer hết giữa lúc async chạy
        → state₁.currentQuestion = Question(id=5, ...)
        → ... (bỏ qua vì đã Answered)

T=100ms Giả sử state thay đổi vì overlay dismiss, question index++
        → state₂.currentQuestion = Question(id=6, correctAnswer="C")
```

Nếu `processAnswer` đọc `_state.value.session` tại T=100ms, nó sẽ thấy **question #6** — nhưng user submit đáp án cho **question #5**. Kết quả: check đáp án "A" against question #6 → sai hoàn toàn.

Snapshot đảm bảo: async op xử lý đáp án "A" với question #5 — đúng question mà reducer đã dùng để ra quyết định tạo `ProcessAnswer`.

#### "Nhưng snapshot cũng stale mà?"

Đúng. State có thể thay đổi trong khi async op chạy. Nhưng **staleness ở hai chỗ khác nhau có ý nghĩa khác nhau**:

| Chỗ đọc state | Ý nghĩa | Rủi ro nếu stale |
|---------------|---------|-------------------|
| **Trong reduce** (đọc `_state.value`) | State để ra quyết định | Không stale — Main dispatcher serialized |
| **Trong async op** (nhận snapshot) | Data để thực thi I/O | Stale có kiểm soát — reducer guard khi kết quả trả về |
| **Trong async op** (đọc `_state.value`) | Data "mới nhất" | ❌ **Stale không kiểm soát** — đọc từ thread khác, timing không deterministic |

Snapshot stale nhưng **deterministic**: bạn biết chính xác nó là state tại thời điểm nào (thời điểm reduce). `_state.value` đọc từ IO thread stale theo cách **non-deterministic**: phụ thuộc vào timing của thread scheduling, không thể reproduce trong test.

#### "Vậy khi async op trả về kết quả dựa trên state cũ thì sao?"

Reducer xử lý. Khi async op dispatch result action, reducer kiểm tra **state hiện tại** (thông qua guard):

```kotlin
private fun handleSubmitSuccess(state: ScreenState, action: ScreenAction.SubmitSuccess): ReduceResult {
    // Guard: chỉ xử lý khi đang Processing
    if (state.phase !is ScreenPhase.Processing) {
        return ReduceResult(state, emptyList())  // state đã thay đổi → bỏ qua
    }
    // state vẫn Processing → áp dụng kết quả
    return ReduceResult(state.copy(phase = ScreenPhase.Completed(action.result)), ...)
}
```

Đây là mô hình **optimistic execution + pessimistic acceptance**:
- **Optimistic execution**: async op chạy ngay với snapshot, không chờ lock, không kiểm tra gì
- **Pessimistic acceptance**: khi kết quả trả về, reducer kiểm tra state hiện tại trước khi chấp nhận

Mô hình này quen thuộc trong distributed systems (compare-and-swap, optimistic concurrency control). Reducer đóng vai trò như "validator" — chỉ accept kết quả khi state vẫn hợp lệ.

#### Tổng kết data flow

```
dispatch(SubmitForm)
    │
    ├─ reduce trên Main thread
    │   ├─ đọc _state.value         ← LATEST, guaranteed bởi Main dispatcher
    │   ├─ tính newState
    │   └─ trả về asyncOp
    │
    ├─ _state.value = newState      ← ghi trên Main, atomic
    │
    └─ launch {
         executeAsyncOp(op, newState.data)   ← SNAPSHOT, causal consistency
              │
              └─ dispatch(SubmitSuccess)
                    │
                    └─ reduce trên Main thread
                        ├─ đọc _state.value   ← LATEST tại thời điểm này
                        ├─ guard check         ← reject nếu state đã thay đổi
                        └─ tính newState
       }
```

**State luôn được đọc latest khi reduce** (Main dispatcher serialized). **State được snapshot khi truyền cho async op** (causal consistency). **Kết quả async được validate khi trả về** (reducer guard). Ba lớp bảo vệ, không cần lock.

---

## Bước 6: ViewModel — chỉ là orchestrator

Khi tất cả logic đã được tách ra, ViewModel trở nên cực kỳ mỏng:

```kotlin
class MyViewModel(
    private val stateMachine: ScreenStateMachine,
    private val asyncExecutor: AsyncOpExecutor,
    private val dispatchers: AppDispatchers,
) : ViewModel() {

    // === State ===
    private val _state = MutableStateFlow(ScreenState.initial)
    private val _sideEffects = Channel<SideEffect>(Channel.BUFFERED)

    // === Side effect handlers ===
    private val sideEffectHandlers: List<SideEffectHandler> = listOf(
        TimerSideEffectHandler(onTimeout = { dispatch(ScreenAction.TimeOut) }),
        HapticSideEffectHandler(hapticEngine),
        AnalyticsSideEffectHandler(analyticsTracker),
        NavigationSideEffectHandler(navigator),
    )

    init { startSideEffectLoop() }

    // === Core dispatch loop ===
    private fun dispatch(action: ScreenAction) {
        viewModelScope.launch(dispatchers.mainImmediate) {
            // 1. Pure reduce
            val (newState, effects, asyncOp) = stateMachine.reduce(_state.value, action)
            _state.value = newState

            // 2. Fire-and-forget side effects
            effects.forEach { _sideEffects.trySend(it) }

            // 3. Async operation (nếu có)
            asyncOp?.let { op ->
                launch { executeAsyncOp(op, newState.data) }
            }
        }
    }

    // === Side effect loop ===
    private fun startSideEffectLoop() {
        viewModelScope.launch {
            for (effect in _sideEffects) {
                sideEffectHandlers.forEach { handler ->
                    launch { handler.handle(effect) }
                }
            }
        }
    }

    // === UI StateFlows ===
    val uiState: StateFlow<UiState> = _state
        .map { it.toUiState() }
        .distinctUntilChanged()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), UiState.empty)

    // === Public API cho UI ===
    fun onSubmit(data: FormData) = dispatch(ScreenAction.SubmitForm(data))
    fun onCancel() = dispatch(ScreenAction.Cancel)
    fun onItemSelected(id: String) = dispatch(ScreenAction.SelectItem(id))

    override fun onCleared() {
        super.onCleared()
        _sideEffects.close()
    }
}
```

ViewModel không biết "khi submit thì cần pause timer". Không biết "khi thành công thì phát sound gì". Tất cả logic đó nằm trong reducer và handlers. ViewModel chỉ **nối dây**.

---

## Tại sao kiến trúc này tốt hơn?

### 1. Testability — test reducer không cần mock

```kotlin
@Test
fun `submit form khi đang Active thì chuyển sang Processing`() {
    val state = ScreenState(phase = ScreenPhase.Active(selectedItem = "item-1"), ...)
    val result = stateMachine.reduce(state, ScreenAction.SubmitForm(formData))

    // Assert state
    assertThat(result.state.phase).isInstanceOf(ScreenPhase.Processing::class.java)

    // Assert side effects
    assertThat(result.sideEffects).contains(SideEffect.PauseTimer)
    assertThat(result.sideEffects).contains(SideEffect.LogAnalytics("form_submitted"))

    // Assert async op
    assertThat(result.asyncOp).isEqualTo(AsyncOp.SubmitToServer(formData))
}

@Test
fun `submit form khi đang Loading thì bỏ qua`() {
    val state = ScreenState(phase = ScreenPhase.Loading, ...)
    val result = stateMachine.reduce(state, ScreenAction.SubmitForm(formData))

    assertThat(result.state).isEqualTo(state)  // không đổi
    assertThat(result.sideEffects).isEmpty()
    assertThat(result.asyncOp).isNull()
}
```

Không cần `advanceUntilIdle()`, `Turbine`, hay `TestDispatcher`. Chỉ là input → output. Test chạy trong milliseconds.

### 2. Traceability — debug bằng log

Thêm một dòng log trong `dispatch`:

```kotlin
Log.d(TAG, "dispatch: ${action::class.simpleName}")
```

Là có full audit trail:

```
dispatch: Initialize
dispatch: DataLoaded
dispatch: SelectItem
dispatch: SubmitForm
dispatch: SubmitSuccess        ← hoặc SubmitFailed
dispatch: Navigate
```

Khi user report bug, bạn biết **chính xác** chuỗi action nào đã xảy ra. Không cần đoán.

### 3. Separation of Concerns

| Component | Biết gì | Không biết gì |
|-----------|---------|---------------|
| **StateMachine** | Business rules, state transitions | Timer, UI, network, sound |
| **SideEffectHandlers** | Cách phát sound, log analytics, navigate | Business logic, khi nào cần phát |
| **AsyncOpExecutor** | Cách gọi API, query DB | Khi nào nên gọi, state hiện tại |
| **ViewModel** | Cách nối các phần lại | Chi tiết bên trong mỗi phần |

### 4. Extensibility — thêm feature không sợ regression

Thêm tính năng mới = 4 bước cố định:

1. Thêm `ScreenAction.NewAction` vào sealed interface
2. Thêm handler trong `StateMachine`
3. (Nếu cần I/O) Thêm `AsyncOp.NewOp` + xử lý trong executor
4. (Nếu cần fire-and-forget) Thêm `SideEffect.NewEffect` + handler

Không sửa code cũ. Timer handler không biết feature mới tồn tại. Analytics handler vẫn chạy bình thường.

---

## So sánh với các cách tiếp cận khác

| Tiêu chí | ViewModel truyền thống | MVI (Model-View-Intent) | Dispatch-Reduce-Effects |
|----------|----------------------|------------------------|------------------------|
| State | Nhiều `StateFlow` rải rác | Một `State` duy nhất | Một `State` duy nhất |
| Business logic | Trong ViewModel | Trong ViewModel/Reducer | Trong **pure** reducer (không coroutine) |
| Side effects | Gọi trực tiếp | Thường trộn trong reducer | **Tách riêng** thành data class + handler |
| Async I/O | Trong ViewModel | Trong ViewModel | **Tách riêng** thành AsyncOp + executor |
| Testability | Cần mock nhiều | Khá hơn nhưng vẫn cần coroutine test | Reducer test **không cần mock/coroutine** |
| Debugging | Breakpoint khắp nơi | Tốt hơn | `dispatch` log = full audit trail |
| Boilerplate | Thấp | Trung bình | Cao hơn (nhiều sealed class) |

---

## Khi nào nên dùng?

**Phù hợp khi:**
- Màn hình có **nhiều trạng thái phức tạp** — game, checkout flow, form wizard, chat
- Có **nhiều side effects** cần phối hợp — timer, sound, analytics, overlay, navigation
- Cần **test business logic** mà không phụ thuộc Android framework
- Team cần **trace bug** dễ dàng

**Overkill khi:**
- Màn hình đơn giản — hiển thị list, profile, settings
- Ít hoặc không có side effects
- Prototype / MVP cần ship nhanh

---

## Open Concerns: Race Condition với Async Operations chạy lâu

Kiến trúc này có một điểm yếu cần lưu ý: **khi async operation chạy lâu, state có thể đã thay đổi trước khi kết quả trả về**.

### Vấn đề

Xét kịch bản sau:

```
T=0ms   dispatch(SubmitForm)     → state = Processing, asyncOp = SubmitToServer
T=50ms  dispatch(Cancel)         → state = Idle          ← user bấm Cancel
T=3000ms  API trả về             → dispatch(SubmitSuccess) 
          → reducer nhận state=Idle + action=SubmitSuccess → ???
```

Async op được launch tại T=0 với snapshot data tại thời điểm đó. Nhưng khi nó hoàn thành ở T=3000ms, state đã chuyển sang `Idle` — user đã cancel. Nếu reducer không có guard, `SubmitSuccess` có thể đẩy state sang `Completed` trong khi user đang ở một màn hình hoàn toàn khác.

### Vấn đề sâu hơn: nhiều async op chồng chéo

```
T=0ms    dispatch(SubmitForm(dataA))  → launch async #1
T=100ms  dispatch(Cancel)             → state = Idle
T=200ms  dispatch(SubmitForm(dataB))  → launch async #2
T=3000ms async #1 hoàn thành          → dispatch(SubmitSuccess(resultA))  ← stale!
T=3500ms async #2 hoàn thành          → dispatch(SubmitSuccess(resultB))  ← đúng
```

Async #1 trả về kết quả của `dataA`, nhưng user đã submit `dataB`. Nếu reducer chấp nhận cả hai, state sẽ bị overwrite 2 lần — lần đầu với data sai.

### Các chiến lược xử lý

**Chiến lược 1: Guard trong reducer (đơn giản nhất)**

Reducer kiểm tra phase trước khi xử lý action. Nếu state không hợp lệ → bỏ qua.

```kotlin
private fun handleSubmitSuccess(
    state: ScreenState,
    action: ScreenAction.SubmitSuccess,
): ReduceResult {
    // Guard: chỉ xử lý khi đang Processing
    if (state.phase !is ScreenPhase.Processing) {
        return ReduceResult(state, emptyList())  // bỏ qua
    }
    return ReduceResult(
        state = state.copy(phase = ScreenPhase.Completed(action.result)),
        sideEffects = listOf(SideEffect.PlayHaptic(HapticType.SUCCESS)),
    )
}
```

Ưu điểm: đơn giản, không cần thay đổi kiến trúc. Nhược điểm: async op vẫn chạy tốn resource dù kết quả bị bỏ.

**Chiến lược 2: Cancel async op khi state thay đổi**

Lưu `Job` của async op và cancel khi dispatch action mới yêu cầu async op khác:

```kotlin
private var currentAsyncJob: Job? = null

private fun dispatch(action: ScreenAction) {
    viewModelScope.launch(dispatchers.mainImmediate) {
        val (newState, effects, asyncOp) = stateMachine.reduce(_state.value, action)
        _state.value = newState
        effects.forEach { _sideEffects.trySend(it) }

        asyncOp?.let { op ->
            currentAsyncJob?.cancel()  // cancel op cũ
            currentAsyncJob = launch { executeAsyncOp(op, newState.data) }
        }
    }
}
```

Ưu điểm: tiết kiệm resource, không có stale results. Nhược điểm: cần đảm bảo async executor handle `CancellationException` đúng cách. Và chỉ phù hợp khi **tối đa 1 async op chạy cùng lúc** — nếu cần parallel ops, cần quản lý phức tạp hơn.

**Chiến lược 3: Request ID / Generation counter**

Gắn ID cho mỗi async request. Khi kết quả trả về, so sánh ID:

```kotlin
data class ScreenState(
    val phase: ScreenPhase,
    val data: ScreenData,
    val asyncGeneration: Long = 0,  // tăng mỗi lần dispatch async op
)

// Trong reducer:
private fun handleSubmitForm(state: ScreenState, action: ScreenAction.SubmitForm): ReduceResult {
    val nextGen = state.asyncGeneration + 1
    return ReduceResult(
        state = state.copy(
            phase = ScreenPhase.Processing(...),
            asyncGeneration = nextGen,
        ),
        asyncOp = AsyncOp.SubmitToServer(action.formData, generation = nextGen),
    )
}

// Trong executor:
is AsyncOp.SubmitToServer -> {
    val result = apiService.submit(op.data)
    dispatch(ScreenAction.SubmitSuccess(result, generation = op.generation))
}

// Trong reducer khi nhận kết quả:
private fun handleSubmitSuccess(state: ScreenState, action: ScreenAction.SubmitSuccess): ReduceResult {
    if (action.generation != state.asyncGeneration) {
        return ReduceResult(state, emptyList())  // stale result, bỏ qua
    }
    // ... xử lý bình thường
}
```

Ưu điểm: chính xác nhất, handle được parallel ops. Nhược điểm: thêm boilerplate, mỗi async action phải mang theo generation.

### Khuyến nghị

| Độ phức tạp | Chiến lược |
|-------------|-----------|
| Đơn giản (1 async op tại một thời điểm) | Guard trong reducer |
| Trung bình (user có thể cancel/retry) | Cancel Job + guard |
| Phức tạp (parallel ops, real-time) | Generation counter |

Trong thực tế, **guard trong reducer** là đủ cho 80% trường hợp. Reducer đã kiểm tra phase trước khi xử lý — nếu user đã cancel và state chuyển sang `Idle`, thì `SubmitSuccess` đến sẽ bị bỏ qua tự nhiên. Chỉ khi bạn có nhiều async op cùng loại chạy song song (ví dụ: upload nhiều file) thì mới cần generation counter.

Điểm quan trọng: **dù chọn chiến lược nào, reducer vẫn phải có guard**. Guard là tuyến phòng thủ cuối cùng — nếu quên cancel Job hoặc generation bị lệch, guard vẫn bảo vệ state khỏi transition không hợp lệ.

---

## Kết luận

Pattern **Dispatch → Reduce → Effects** biến ViewModel từ một "God object" thành một orchestrator mỏng. Business logic nằm trong pure reducer — dễ test, dễ đọc, dễ debug. Side effects được mô tả bằng data class và xử lý độc lập. Async operations có luồng kiểm soát rõ ràng.

Trade-off chính là boilerplate (nhiều sealed class) và cần cẩn thận với race condition của async operations chạy lâu. Nhưng khi màn hình đủ phức tạp, cái giá đó rẻ hơn rất nhiều so với việc debug một God ViewModel 1000 dòng lúc 2 giờ sáng.

Cấu trúc file gợi ý:

```
feature/checkout/
├── domain/
│   ├── CheckoutState.kt          // State + Phase
│   ├── CheckoutAction.kt         // Sealed interface actions
│   ├── CheckoutSideEffect.kt     // Sealed interface effects
│   ├── CheckoutAsyncOp.kt        // Sealed interface async ops
│   ├── CheckoutStateMachine.kt   // Pure reducer
│   ├── CheckoutAsyncExecutor.kt  // Async I/O executor
│   ├── ReduceResult.kt           // (State, Effects, AsyncOp?)
│   └── handler/
│       ├── TimerHandler.kt
│       ├── AnalyticsHandler.kt
│       ├── HapticHandler.kt
│       └── NavigationHandler.kt
├── viewmodel/
│   └── CheckoutViewModel.kt      // Thin orchestrator (~80 lines)
└── screen/
    └── CheckoutScreen.kt         // Compose UI
```

Mỗi file nhỏ, rõ ràng, single responsibility. Bạn có thể mở bất kỳ file nào và hiểu nó làm gì trong 30 giây.
