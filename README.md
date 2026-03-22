# KeepFocused

An Android application that helps users maintain focus during study or work sessions by detecting environmental distractions (noise and motion) in real time.

## Architecture

The project follows **Clean Architecture** with a multi-module structure and **MVI** (Model-View-Intent) for the presentation layer.

### Module dependency graph

```
:app → :data:di → :data → :domain
```

| Module | Responsibility |
|---|---|
| **`:domain`** | Pure Kotlin module. Contains business entities (`Session`, `DistractionType`, `Result`), detector/notifier/repository interfaces, and use cases. Zero Android dependencies — only `javax.inject` and `kotlinx-coroutines-core`. |
| **`:data`** | Android library. Implements domain interfaces with platform APIs: `MediaRecorder` (noise), `SensorManager` (motion), `NotificationManager` (alerts), and `Retrofit` (network). |
| **`:data:di`** | Android library. Hosts the Hilt `@Module` that binds abstractions to implementations and provides the Retrofit instance. Exists so `:app` can depend on it without directly knowing `:data` internals. |
| **`:app`** | Android application. Contains the Compose UI (`SessionScreen`), `SessionViewModel` (MVI), `MainActivity`, and Hilt `@AndroidEntryPoint` wiring. |

### Presentation pattern — MVI

The session feature uses a unidirectional data flow:

- **`SessionIntent`** — sealed interface with `Start` / `Stop` actions.
- **`SessionUiState`** — immutable data class exposed via `StateFlow` holding `isLoading`, `isSessionActive`, `noiseCount`, `motionCount`, and `elapsedSeconds`.
- **`SessionEvent`** — one-shot side effects (`Toast`) delivered via `SharedFlow`.
- **`SessionViewModel`** — receives intents, orchestrates use cases, and updates state.

### Use cases

| Use case | Role |
|---|---|
| `StartDistractionDetectionUseCase` | Starts both noise and motion detectors; wraps with `try/catch` returning `Result<Unit>`. |
| `StopDistractionDetectionUseCase` | Stops both detectors with the same error-handling pattern. |
| `MonitorDistractionUseCase` | Combines noise and motion `Flow`s, filters values above thresholds, applies `sample(300)` and `throttleFirst(10s)` to control emission rate. |
| `NotifyDistractionUseCase` | Delegates to `DistractionNotifier` to show a system notification. |
| `SaveSessionUseCase` | Validates the session has no pre-existing id, then persists via the repository. |

### Dependency injection

Dagger Hilt with `@Binds` for interface-to-implementation mappings (`NoiseDetector`, `MotionDetector`, `DistractionNotifier`, `SessionRepository`) and `@Provides` for the Retrofit `RestClient`. Detectors are `@Singleton` scoped to ensure a single instance manages the hardware resource throughout the session lifecycle.

---

## How native resource handling was approached

| Resource | Implementation | Lifecycle management |
|---|---|---|
| **Microphone** (`MediaRecorder`) | `NoiseDetectorImp` — records to a temp file in `cacheDir`, polls `maxAmplitude` every 500ms, and converts to decibels. | `startListening()` creates and prepares the recorder; `stopListening()` stops, releases, and deletes the temp file. The `@Singleton` scope prevents multiple recorder instances. |
| **Accelerometer** (`SensorManager`) | `MotionDetectorImp` — registers a `SensorEventListener` inside a `callbackFlow`, computes motion magnitude minus gravity. | `awaitClose` in the `callbackFlow` unregisters the listener. `stopListening()` also explicitly unregisters and nullifies references. |
| **Notifications** (`NotificationManager`) | `DistractionNotifierImp` — creates a high-importance `NotificationChannel` on init, then posts notifications keyed by `DistractionType.ordinal`. | Channel creation is idempotent. No persistent resources to release. |
| **Permissions** | `RECORD_AUDIO` and `POST_NOTIFICATIONS` (API 33+) are requested at launch via `ActivityResultContracts.RequestMultiplePermissions`. | Requested once per screen composition in a `LaunchedEffect(Unit)`. |
| **Session lifecycle** | A `LifecycleEventObserver` in `SessionScreen` stops the active session on `ON_STOP`, ensuring detectors are released when the app goes to background. | Observer is added/removed via `DisposableEffect`. |

---

## How testability was ensured

- **Domain module has zero Android dependencies.** All platform behavior is abstracted behind interfaces (`NoiseDetector`, `MotionDetector`, `DistractionNotifier`, `SessionRepository`), making use cases trivially unit-testable with MockK fakes.
- **Detector flows are injectable.** `MonitorDistractionUseCase` receives detector interfaces, so tests substitute `MutableSharedFlow<Int>` to emit controlled values.
- **Turbine for Flow testing.** The `MonitorDistractionUseCase` test suite uses Turbine's `test {}` extension to assert emissions and verify the `filter`/`throttleFirst` pipeline.
- **`kotlinx-coroutines-test`** provides `runTest` with a virtual-time dispatcher for deterministic coroutine tests.
- **`SessionScreen` is stateless.** It receives `SessionUiState` and an `onIntent` lambda — no ViewModel coupling — so it could be tested via Compose UI tests with synthetic state.
- **`SessionViewModel` uses constructor injection** for all use cases, making it straightforward to test with mocks.

### Current test coverage

Unit tests exist for `MonitorDistractionUseCase` covering:
- Noise/motion threshold detection and filtering
- Priority (noise over motion when both exceed thresholds)
- Boundary values (exactly at threshold, below threshold)
- `throttleFirst` suppression of rapid emissions

---

## Trade-offs made

| Decision | Trade-off |
|---|---|
| **`MediaRecorder` writes to a temp file** | `MediaRecorder` requires an output file — `/dev/null` crashes on many devices. A temp file in `cacheDir` works reliably but briefly writes audio data to disk. The file is deleted on `stopListening()`. |
| **`System.currentTimeMillis()` in `throttleFirst`** | Simple and doesn't require injecting a clock, but it cannot be controlled in unit tests — only the first emission per throttle window is testable. A `TimeSource`-based approach would improve testability. |
| **`sample(300)` before `throttleFirst(10s)`** | Reduces CPU-intensive downstream processing from high-frequency sensor events, but means brief spikes shorter than 300ms may be missed. Acceptable for the distraction detection use case. |
| **Single-activity, single-screen** | Keeps the scope focused but means navigation (e.g., session history) would need to be added later. |
| **Noise threshold at 70 dB** | A fixed constant — not calibrated per device or environment. Good enough for a prototype; a real product would need adaptive thresholds or user calibration. |
| **In-memory session list in repository** | `SessionRepositoryImp` keeps a `mutableListOf<Session>()` alongside the network call. This list is unused and lost on process death. The network call is the actual persistence mechanism. |

---

## What was intentionally deprioritized

- **Foreground Service**: The session runs tied to the Activity lifecycle. Moving to a `ForegroundService` was deferred to keep scope manageable, but it means sessions stop when the app is backgrounded.
- **Local persistence (Room)**: Room is declared as a dependency but not used. Session data is only sent to the backend via Retrofit. Offline-first support was out of scope.
- **Navigation**: There is no navigation framework. The app has a single screen — session history or settings screens were not implemented.
- **Error UI**: Errors surface as Toasts. A proper inline error state or Snackbar with retry was deprioritized.
- **UI tests**: Only domain-layer unit tests were written. Compose UI tests and integration tests were not included.
- **Sensor calibration**: Noise/motion thresholds are hardcoded constants, not adaptive to the device or environment.
- **ViewModel `onCleared` cleanup**: Not implemented; the session relies on the lifecycle observer in the UI layer to stop detectors.

---

## What would be improved with more time

- **Foreground Service with notification**: Run detection in a `ForegroundService` so sessions survive app backgrounding and process death. The existing `LifecycleEventObserver` stop-on-background would become optional.
- **Offline-first with Room**: Store sessions locally and sync to the backend. Use Room (already in dependencies) with a `SyncManager` or WorkManager periodic sync.
- **Inject a `Clock` / `TimeSource`** into `throttleFirst` to make the throttle window fully testable with virtual time.
- **Adaptive thresholds**: Let users calibrate noise/motion sensitivity, or auto-calibrate by sampling the environment baseline for a few seconds before the session starts.
- **Compose Navigation**: Add a session history screen showing past sessions pulled from Room, with charts/statistics.
- **Broader test coverage**: Add unit tests for `SessionViewModel`, `SaveSessionUseCase`, `StartDistractionDetectionUseCase`, and `StopDistractionDetectionUseCase`. Add Compose UI tests for `SessionScreen`.
- **Permission handling UX**: Show rationale dialogs when permissions are denied, and guide the user to Settings if permanently denied.
- **ProGuard / R8**: Enable minification for release builds.
- **CI/CD**: GitHub Actions pipeline for lint, test, and APK build.

---

## How this feature would scale in a production environment

### Backend & data

- Replace the placeholder base URL (`https://mybackend.com/`) with a real API. Add authentication headers via an OkHttp interceptor.
- Implement **offline-first** with Room as the source of truth and WorkManager for reliable background sync. Sessions saved locally would be queued and uploaded when connectivity is available.
- Add **retry and exponential backoff** for failed network calls.

### Detection reliability

- Move detection to a **Foreground Service** decoupled from the Activity lifecycle. This enables sessions that survive configuration changes, backgrounding, and even partial process death (with `START_STICKY`).
- Use **sensor batching** (`SensorManager.registerListener` with `maxReportLatencyUs`) to reduce wake-ups and improve battery life on supported devices.
- Introduce an **adaptive threshold engine** that samples baseline noise/motion for a calibration period, then sets thresholds relative to the environment.

### Architecture

- Add a **Navigation component** for multi-screen flows (history, settings, onboarding).
- Extract the session feature into a **feature module** (`:feature:session`) to support parallel development and dynamic delivery.
- Introduce **modularized DI** (one Hilt module per feature) to reduce recompilation scope.
- Add **UI state persistence** via `SavedStateHandle` so ViewModel state survives process death.

### Observability

- Add **crash reporting** (Firebase Crashlytics) and **analytics** to track session completion rates and distraction frequency.
- Log detection events with timestamps for post-session analysis and user insights.

### Testing

- Expand to **integration tests** with Hilt test modules swapping real detectors for fakes.
- Add **Compose screenshot tests** for visual regression.
- Enforce minimum code coverage thresholds in CI.
