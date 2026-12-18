# Retail Bank – Android Coding Assessment

A simplified retail banking app: splash, mock login, account summary (JSONPlaceholder + mocked accounts),
bottom navigation and unit tests. Not a production banking app.

**Mock credentials:** `testuser` / `Password123`

## Features
| Task | Implementation |
|---|---|
| Splash | Android 12 SplashScreen API via `core-splashscreen` (works back to API 26). Branded vector logo, held briefly (≈0.8s) while `MainViewModel` resolves the start route, then a 300 ms fade into Login. |
| Login | Username/password fields, per-field required validation, error for bad credentials, password visibility toggle, IME "Done" submits. Mock auth only; password is never stored or logged. |
| Home | `GET /users` (first user = customer). Welcome, name, username, email, three mocked accounts (type, masked number, GBP balance). Loading indicator, error state with **Retry**, pull-to-refresh. |
| Bottom nav | Home, Payments (placeholder), Cards (placeholder), Profile. Selected tab highlighted. |

Bonus items included: logout (clears mock session and cached customer), pull to refresh, retry on error,
in-memory mock session, dark mode (follows system), accessibility (content descriptions, merged account
semantics, headings).

## Architecture
Clean Architecture with MVVM and unidirectional data flow.

```
presentation (ui/)   Compose screens + HiltViewModels exposing StateFlow<UiState>
domain/              models, repository interfaces, use cases (pure Kotlin, no Android deps)
data/                Retrofit UserApi + DTOs, repository implementations, mock data sources
di/                  Hilt modules
```

- **Dependencies point inward**: UI → domain ← data. ViewModels depend on use cases; use cases depend on
  repository interfaces, so everything is testable with fakes/mocks.
- **Errors** are modelled as `DomainResult<T>` / `DomainError` (NoConnection, Server, NoData, Unknown).
  The data layer translates exceptions (and rethrows `CancellationException`); the UI maps errors to strings.
- **Single source for the customer**: `CustomerRepositoryImpl` is a singleton with an in-memory cache guarded
  by a `Mutex`. Home and Profile both read from it, so tab switching never causes a second request.
  Pull-to-refresh/Retry pass `forceRefresh = true`.
- **Navigation**: two levels. A root `NavHost` (Login ↔ Main) and a nested tab `NavHost` inside `MainScreen`.
  Tabs use `popUpTo(start){saveState}`, `launchSingleTop`, `restoreState`, so tab state and ViewModels are
  retained rather than recreated. Back from another tab returns to Home, then exits. Login is popped on
  success; logout pops Main and clears ViewModels.
- **State**: `StateFlow` + `collectAsStateWithLifecycle`. Navigation after login is driven by state
  (`isLoggedIn`), so it survives rotation without one-shot event bugs.

## Libraries
Kotlin, Jetpack Compose (Material 3), Navigation Compose, Hilt, Retrofit + OkHttp +
kotlinx.serialization, Coroutines/StateFlow, core-splashscreen. Tests: JUnit4, MockK, coroutines-test.

Why these: Compose + Hilt + Retrofit are the mainstream, well-supported stack; kotlinx.serialization gives
null-safe parsing (no Gson reflection surprises); a thin `UserApi` interface makes the network trivially fakeable.

## Build & run
1. Android Studio Ladybug (2024.2) or newer, JDK 17.
2. Open the `RetailBank` folder and let Gradle sync (Gradle 8.9 is configured in
   `gradle/wrapper/gradle-wrapper.properties`; if `gradlew` is missing, Android Studio will use its own
   Gradle, or run `gradle wrapper`).
3. Run the `app` configuration on an emulator/device (API 26+). Internet access is required for Home.
4. Unit tests: `./gradlew test` (or run `app/src/test` in Android Studio).

## Tests
- `LoginUseCaseTest` – valid/invalid credentials, trimming, blank-field validation (MockK repository).
- `MockAuthRepositoryTest` – demo credentials, session start/clear.
- `CustomerRepositoryImplTest` – mapping of first user, caching/force refresh/clear, IOException, HTTP 500, empty list (fake `UserApi`).
- `HomeViewModelTest` – success state, failure then retry (MockK repository, test dispatcher).

## Known limitations / next steps
- Authentication is a hard-coded mock; a real app would use OAuth/OIDC with tokens in Keystore-backed
  storage, biometrics and certificate pinning.
- Session is in memory only (resets on process death) by design, since nothing sensitive may be persisted.
- Balances use `BigDecimal` and a UK locale formatter; accounts are mocked, no persistence layer (Room) or
  offline caching of the customer.
- Account details screen and UI tests (Compose test) are not implemented.
- Minification is disabled for simplicity; enable R8 and verify keep rules before release.
- The splash hold (≈0.8 s) is intentionally short to showcase the brand; it should be tied to real
  startup work in a production app.
- The project was authored without running a local Gradle build; if sync flags a version mismatch,
  adjust the versions in `gradle/libs.versions.toml`.
