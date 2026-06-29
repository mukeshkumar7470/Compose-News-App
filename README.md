# Compose News App

A modern Android news client built end-to-end with **Jetpack Compose**, **MVVM**, **Clean Architecture**, **Hilt**, **Room**, **Retrofit** and **NewsAPI.org**. This repo is also a living reference for the Q&A below.

## Stack

| Concern | Library |
|---|---|
| UI | Jetpack Compose, Material 3, Coil |
| State | StateFlow, `collectAsStateWithLifecycle` |
| DI | Hilt + KSP |
| Network | Retrofit, OkHttp, kotlinx.serialization |
| Persistence | Room |
| Async | Kotlin Coroutines + Flow |
| Navigation | Navigation Compose |
| Build | Gradle Version Catalogs (`libs.versions.toml`) |

## Architecture at a glance

```
presentation/  → Composables + ViewModels (Compose, MVVM, UDF)
domain/        → Pure Kotlin: Article, NewsRepository (interface), Use Cases
data/          → NewsRepositoryImpl, Retrofit + DTOs, Room + Entities, Mappers
di/            → Hilt modules: Network, Database, Repository
```

UI observes Room → Repository refreshes from NewsAPI → DB Flow emits → UI auto-updates (offline-first).

## Setup

1. Get a free key from <https://newsapi.org/>.
2. Open `local.properties` and set:

   ```properties
   NEWS_API_KEY=your_key_here
   ```

3. Sync Gradle and run the `app` configuration.

`local.properties` is gitignored; the key is exposed through `BuildConfig.NEWS_API_KEY` and added to every request by `ApiKeyInterceptor` as an `X-Api-Key` header.

---

# Android Architecture Interview Q&A (Step by Step)

A curated, beginner → advanced Q&A on **MVVM + Clean Architecture + Hilt + Jetpack Compose**, mapped to the architecture used in this app. Every answer follows the **What → Why → How** format.

## Contents

- [Level 1 — Foundations](#level-1--foundations)
- [Level 2 — Jetpack Compose + MVVM](#level-2--jetpack-compose--mvvm)
- [Level 3 — Repository & Data Layer](#level-3--repository--data-layer)
- [Level 4 — Clean Architecture](#level-4--clean-architecture)
- [Level 5 — Dependency Injection (Hilt)](#level-5--dependency-injection-hilt)
- [Level 6 — State Management & Concurrency](#level-6--state-management--concurrency)
- [Level 7 — Navigation & Architecture in UI](#level-7--navigation--architecture-in-ui)
- [Level 8 — Testing](#level-8--testing)
- [Level 9 — Real-World Implementation Details](#level-9--real-world-implementation-details)
- [Level 10 — Advanced](#level-10--advanced)
- [Bonus — Behavioral Questions](#bonus--behavioral-questions)

---

## Level 1 — Foundations

### Q1. What is architecture in Android?

**What?**
Architecture is the **pattern of organization** that decides where each piece of code lives — UI, business logic, data — and how they talk to each other.

**Why?**
- Makes apps **testable** (you can test logic without launching Activity)
- Makes apps **changeable** (swap Retrofit for Ktor without touching UI)
- Makes apps **scalable** (multiple teams can work in parallel)
- Avoids the **God Activity** anti-pattern

**How?**
The 3 most common layers:

```
UI Layer       → Composables + ViewModels (what user sees)
Domain Layer   → Use Cases + Entities (business rules)
Data Layer     → Repositories + API + DB (where data lives)
```

Each layer has **one job**. Arrows point inward — UI knows Domain, Data implements Domain interfaces.

---

### Q2. What is MVVM?

**What?**
**M**odel–**V**iew–**V**iew**M**odel — a UI architecture where:
- **Model** = data (entities)
- **View** = what the user sees (Composables)
- **ViewModel** = the brain that holds state and survives configuration changes

**Why?**
- ViewModel survives rotation (Activity recreation)
- View is "stateless" — easy to preview and test
- One-way data flow: events go up, state flows down

**How?**

```kotlin
class CounterViewModel : ViewModel() {
    private val _state = MutableStateFlow(0)
    val state: StateFlow<Int> = _state.asStateFlow()

    fun onTap() { _state.update { it + 1 } }
}

@Composable
fun CounterScreen(vm: CounterViewModel = viewModel()) {
    val count by vm.state.collectAsStateWithLifecycle()
    Button(onClick = vm::onTap) { Text("$count") }
}
```

Interview one-liner: **"View asks ViewModel for state, ViewModel exposes StateFlow, View recomposes when state changes."**

---

### Q3. What is Unidirectional Data Flow (UDF)?

**What?**
A pattern where **state flows down** from ViewModel to UI, and **events flow up** from UI to ViewModel. One direction at a time.

**Why?**
- Single source of truth (no conflicting updates)
- Easy to debug (state changes are traceable)
- Recomposition is predictable

**How?**

```
User taps button → UI calls vm.onClick() → vm.update(newState) → StateFlow emits → UI recomposes
```

In `FeedScreen.kt`: tap a country chip → `viewModel.onCountrySelected(IN)` → state updates → screen rerenders.

---

## Level 2 — Jetpack Compose + MVVM

### Q4. What is `StateFlow` vs `LiveData`?

**What?**
Both are **observable state holders**. `LiveData` is Android-bound; `StateFlow` is Kotlin coroutine-based.

**Why use StateFlow?**
- Works in pure Kotlin modules (Domain layer can use it)
- Has `.value` accessor
- Always has a value (no null first emission)
- Better operators (`map`, `combine`, `stateIn`, `flatMapLatest`)
- Better Compose integration

**How?**

```kotlin
private val _uiState = MutableStateFlow(FeedUiState())
val uiState: StateFlow<FeedUiState> = _uiState.asStateFlow()
```

Always expose **read-only** `StateFlow` outside the ViewModel. Use `_uiState.update { ... }` to mutate inside.

---

### Q5. Why use a single `UiState` data class instead of multiple `LiveData<X>`?

**What?**
One immutable `data class` that holds **all** UI state for a screen.

**Why?**
- **Atomic updates** — can't have inconsistent intermediate states
- **Easy to preview** with `@Preview(state = FeedUiState(isLoading = true))`
- **Easy to log** — print the whole state
- Recomposition only triggers if `equals()` differs

**How?**

```kotlin
data class FeedUiState(
    val articles: List<Article> = emptyList(),
    val isLoading: Boolean = false,
    val error: String? = null,
    val selectedCountry: NewsCountry = NewsCountry.US
)
```

Mutate via `.copy()`:

```kotlin
_uiState.update { it.copy(isLoading = true, error = null) }
```

---

### Q6. Persistent state vs one-shot events?

**What?**
- **Persistent state** = always re-emitted on subscription (loading flag, list, error text)
- **One-shot events** = consumed once (Snackbar, navigation, toast)

**Why?**
If you put a Snackbar message in `StateFlow`, rotating the screen would show it again. Bad.

**How?**

| Use | Holder |
|-----|--------|
| `isLoading`, `articles`, `error` | `StateFlow<UiState>` |
| `ShowSnackbar`, `NavigateBack` | `Channel<Event>.receiveAsFlow()` |

---

## Level 3 — Repository & Data Layer

### Q7. What is the Repository pattern?

**What?**
A class that's the **single source of truth** for a feature's data. It decides whether to fetch from network, cache, or memory.

**Why?**
- ViewModel doesn't need to know **where** data comes from
- Easy to swap implementations (test fake, mock, real)
- Centralizes caching and refresh logic

**How?**
`NewsRepositoryImpl` exposes:
- `observeArticles(): Flow<List<Article>>` — UI subscribes to DB
- `refreshArticles(...)` — pulls from network into DB
- `toggleBookmark(id)` — updates DB

The **DB is the source of truth**; network just refreshes the cache.

---

### Q8. Why put the Repository **interface** in Domain and the **implementation** in Data?

**What?**
Dependency Inversion Principle (the "D" in SOLID).

**Why?**
- Domain stays pure Kotlin (no Retrofit, no Room)
- You can run Domain unit tests on JVM in milliseconds
- Implementation can be swapped without touching Domain

**How?**

```kotlin
interface NewsRepository { fun observeArticles(): Flow<List<Article>> }

class NewsRepositoryImpl @Inject constructor(...) : NewsRepository { ... }

@Binds abstract fun bind(impl: NewsRepositoryImpl): NewsRepository
```

Hilt's `@Binds` glues them at runtime.

---

### Q9. DTO vs Entity vs Domain model — why three?

**What?**

| Type | Layer | Shape |
|------|-------|-------|
| **DTO** | Data — Remote | Matches API JSON exactly (`@Serializable`) |
| **Entity** | Data — Local | Matches Room schema (`@Entity`) |
| **Domain model** | Domain | What the rest of the app cares about |

**Why?**
- API can change without breaking UI (just update DTO + mapper)
- DB schema can change without breaking UI
- UI never sees `urlToImage: String?` — only `imageUrl`

**How?**

```kotlin
fun ArticleDto.toEntity(): ArticleEntity? = ...
fun ArticleEntity.toDomain(): Article = ...
```

Repository handles all conversions internally.

---

## Level 4 — Clean Architecture

### Q10. What is Clean Architecture?

**What?**
Layered code where **dependencies point inward** — outer layers depend on inner layers, never the reverse.

**Why?**
- Inner layers (Domain) stay framework-free
- Testable in isolation
- Replaceable outer layers (UI / DB / API)

**How?**

```
Presentation (Compose + ViewModel) → depends on Domain
Domain        (UseCases + Entities) → depends on nothing
Data          (Repo + API + DB)     → depends on Domain (to implement interfaces)
```

---

### Q11. What is a Use Case?

**What?**
A class with **one job** — one action the app can perform.

**Why?**
- ViewModel doesn't bloat with business rules
- Reusable across ViewModels
- Testable in pure Kotlin

**How?**

```kotlin
class SearchArticlesUseCase @Inject constructor(
    private val repo: NewsRepository
) {
    suspend operator fun invoke(query: String): Result<Unit> {
        val trimmed = query.trim()
        return if (trimmed.isEmpty())
            Result.failure(IllegalArgumentException("Query cannot be empty"))
        else
            repo.searchArticles(trimmed)
    }
}
```

`operator fun invoke` lets you call it like a function: `searchArticles("Tesla")`.

---

### Q12. When should you NOT use Use Cases?

**What?**
Simple CRUD screens where the Use Case is just `repo.x()` — no validation, no combining.

**Why?**
Adding a Use Case there is just boilerplate.

**How?**
- Use a Use Case when there's logic (validation, combining sources, transformations)
- Skip it when the body is literally one line of `repo.something()`
- Or apply a project-wide rule: "always use Use Cases" for consistency (preferred in large teams)

---

## Level 5 — Dependency Injection (Hilt)

### Q13. What is Dependency Injection?

**What?**
A pattern where a class doesn't **create** its dependencies — they're **passed in** from outside.

**Why?**
- Easy to swap fakes in tests
- Clear which deps a class needs (visible in constructor)
- No singletons / `Object.getInstance()` everywhere

**How?**

```kotlin
class FeedVM @Inject constructor(private val repo: NewsRepository)
```

---

### Q14. What is Hilt and what does it do?

**What?**
Google's official DI library on top of Dagger. Auto-generates the wiring code.

**Why?**
- Less boilerplate than raw Dagger
- Built-in scopes for Android (`@Singleton`, `@ActivityScoped`)
- First-class ViewModel support (`@HiltViewModel`)
- Easy testing with `@TestInstallIn`

**How?**

```kotlin
@HiltAndroidApp class ComposeNewsApp : Application()
@AndroidEntryPoint class MainActivity : ComponentActivity()
@HiltViewModel class FeedViewModel @Inject constructor(...)

@Module @InstallIn(SingletonComponent::class)
object NetworkModule {
    @Provides @Singleton fun provideRetrofit(): Retrofit = ...
}
```

---

### Q15. `@Provides` vs `@Binds`?

**What?**

| Annotation | Use when |
|------------|----------|
| `@Provides` | You need to **construct** an instance (Retrofit, OkHttp, Room) |
| `@Binds` | You're **mapping** an interface to its implementation |

**Why?**
`@Binds` is more efficient — Hilt generates less code (no method call at all).

**How?**

```kotlin
@Provides fun provideRetrofit(): Retrofit = Retrofit.Builder()...build()

@Binds abstract fun bindNewsRepository(impl: NewsRepositoryImpl): NewsRepository
```

`@Binds` only works in **abstract classes**, not `object`.

---

### Q16. What are Hilt scopes?

| Scope | Lifetime | Use for |
|-------|----------|---------|
| `@Singleton` | App lifetime | Retrofit, Room, Repositories |
| `@ActivityRetainedScoped` | Survives rotation | Cross-VM shared state |
| `@ViewModelScoped` | Per ViewModel | Per-feature helpers |
| `@ActivityScoped` | Per Activity | Activity-only utils |

**Rule of thumb:** unscoped (default) means a new instance every injection. Scope only when needed.

---

## Level 6 — State Management & Concurrency

### Q17. What is `viewModelScope`?

**What?**
A `CoroutineScope` tied to the ViewModel's lifecycle. Coroutines launched in it are cancelled when the ViewModel is cleared.

**Why?**
- No memory leaks
- No need to manage scope manually

**How?**

```kotlin
fun refresh() {
    viewModelScope.launch { refreshUseCase() }
}
```

Under the hood: `CoroutineScope(SupervisorJob() + Dispatchers.Main.immediate)`.

---

### Q18. Why use `stateIn()` for repositories that return Flows?

**What?**
Converts a cold `Flow` into a hot `StateFlow` that shares between subscribers.

**Why?**
- Avoids re-running the upstream Flow on every rotation
- Keeps the value cached for late subscribers

**How?**

```kotlin
val uiState: StateFlow<BookmarksUiState> = getBookmarks()
    .map { BookmarksUiState(articles = it, isLoading = false) }
    .stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5_000),
        initialValue = BookmarksUiState(isLoading = true)
    )
```

`WhileSubscribed(5_000)` keeps the Flow alive for 5 seconds after the UI unsubscribes — survives short rotations.

---

### Q19. What does `collectAsStateWithLifecycle()` do?

**What?**
Collects a `Flow` only while the screen is **STARTED** (visible). Pauses when the screen is in background.

**Why?**
- Saves battery (no work when user can't see results)
- Avoids leaks
- Replaces `collectAsState()` which collects even in background

**How?**

```kotlin
val state by viewModel.uiState.collectAsStateWithLifecycle()
```

Requires `androidx.lifecycle:lifecycle-runtime-compose`.

---

## Level 7 — Navigation & Architecture in UI

### Q20. How to pass arguments through Navigation Compose?

**What?**
Use route parameters with `{}` placeholders + `navArgument` declarations.

**Why?**
- Type-safe via `SavedStateHandle`
- Survives process death
- Works with deep links

**How?**

```kotlin
const val DETAIL = "detail/{articleId}"
fun detail(id: String) = "detail/${URLEncoder.encode(id, "UTF-8")}"

class ArticleDetailViewModel @Inject constructor(
    savedStateHandle: SavedStateHandle
) : ViewModel() {
    private val articleId: String = checkNotNull(savedStateHandle["articleId"])
}
```

Why URL encode? Article IDs are URLs (`https://...`) — slashes would break route matching.

---

### Q21. `LaunchedEffect` vs `rememberCoroutineScope`?

**What?**
Both run coroutines from Composables.

| Use | When |
|-----|------|
| `LaunchedEffect(key)` | Side effect that should run when `key` changes / first composition |
| `rememberCoroutineScope()` | Coroutine triggered by a callback (button click, etc.) |

**How?**

```kotlin
LaunchedEffect(state.error) {
    state.error?.let { snackbar.showSnackbar(it) }
}

val scope = rememberCoroutineScope()
Button(onClick = { scope.launch { ... } }) { ... }
```

In Compose, **never** put coroutines in callbacks without a proper scope.

---

## Level 8 — Testing

### Q22. How to test a ViewModel?

**What?**
Inject fake Use Cases, drive inputs, assert state.

**Why?**
- Fast (no Android needed)
- Tests business logic, not Compose rendering

**How?**

```kotlin
@Test
fun `refresh failure shows error`() = runTest {
    val fakeRefresh: RefreshArticlesUseCase = mockk {
        coEvery { invoke(any(), any()) } returns Result.failure(IOException("network"))
    }
    val vm = FeedViewModel(fakeGet, fakeRefresh, fakeSearch, fakeToggle)

    vm.refresh()
    advanceUntilIdle()

    assertEquals("network", vm.uiState.value.error)
}
```

Use `kotlinx-coroutines-test` for `runTest` and `advanceUntilIdle()`.

---

### Q23. How to test a Use Case?

**What?**
Pure JVM unit test with a fake Repository.

**Why?**
Domain has no Android dependencies — tests run in milliseconds.

**How?**

```kotlin
@Test
fun `search rejects empty query`() = runTest {
    val useCase = SearchArticlesUseCase(FakeRepo())
    val result = useCase("   ")
    assertTrue(result.isFailure)
    assertTrue(result.exceptionOrNull() is IllegalArgumentException)
}
```

---

## Level 9 — Real-World Implementation Details

### Q24. How to handle "no data after switching filter"?

**What?**
Don't replace the entire UI with an EmptyView — keep filter controls visible so the user can recover.

**Why?**
If country chips disappear when India returns 0 articles, the user has no way to switch back.

**How?**
Structure the screen as **fixed header + swappable body**:

```kotlin
Column {
    SearchBar()
    CountryChips()
    CategoryChips()
    Box(Modifier.weight(1f)) {
        when {
            isLoading -> LoadingView()
            error != null -> ErrorView()
            articles.isEmpty() -> EmptyView()
            else -> LazyColumn { ... }
        }
    }
}
```

This is the fix applied to `FeedScreen.kt`.

---

### Q25. How to preserve user state during refresh (bookmarks)?

**What?**
On refresh, don't blindly delete all rows — keep bookmarked ones.

**Why?**
Otherwise users lose bookmarks every time data refreshes.

**How?**

```kotlin
@Transaction
suspend fun refresh(newItems: List<ArticleEntity>) {
    clearNonBookmarked()
    insertIgnoreAll(newItems)
}
```

The `@Transaction` annotation makes both operations atomic.

---

### Q26. How to securely store an API key?

**What?**
Keep the key out of source control, away from logs, and obfuscated in release builds.

**Why?**
A key hardcoded in Kotlin ends up in your APK, decompilable in 30 seconds.

**How?**

1. Add to `local.properties` (gitignored)
2. Read in `build.gradle.kts` → expose as `BuildConfig.NEWS_API_KEY`
3. Inject via Hilt with `@Named("newsApiKey")`
4. Add via `OkHttp Interceptor` as `X-Api-Key` header (not URL query — stays out of logs)
5. For production: also use **R8** to strip strings, or move to a **backend proxy**

```kotlin
class ApiKeyInterceptor @Inject constructor(
    @Named("newsApiKey") private val apiKey: String
) : Interceptor {
    override fun intercept(chain: Interceptor.Chain): Response {
        val req = chain.request().newBuilder()
            .addHeader("X-Api-Key", apiKey)
            .build()
        return chain.proceed(req)
    }
}
```

---

### Q27. Why use OkHttp Interceptors instead of Retrofit `@Header`?

**What?**
Interceptors run for **every** request automatically.

**Why?**
- No repetition (`@Header` on every endpoint = boilerplate)
- Easier to swap (test interceptor injection)
- Can also do logging, retries, auth refresh in one place

**How?**

```kotlin
OkHttpClient.Builder()
    .addInterceptor(apiKeyInterceptor)
    .addInterceptor(loggingInterceptor)
    .build()
```

---

## Level 10 — Advanced

### Q28. What is offline-first architecture?

**What?**
The UI always reads from the **local DB** — never directly from the network.

**Why?**
- App works without internet
- No "flash of loading" — cached data shows instantly
- Network is just a refresh mechanism

**How?**

```kotlin
override fun observeArticles(): Flow<List<Article>> =
    dao.observeAll().map { ... }

override suspend fun refreshArticles(...) = runCatching {
    val response = api.getTopHeadlines(...)
    dao.refresh(response.toEntities())
}
```

UI never calls `api.x()` — only `dao.observeX()`.

---

### Q29. What is Modularization in Android?

**What?**
Splitting the app into Gradle modules (`:feature:login`, `:core:network`, etc.).

**Why?**
- Faster builds (parallel + incremental)
- Enforced boundaries (a feature can't access internals of another)
- Reusable across apps
- Team scaling

**How?**
Typical structure:

```
:app                          ← entry point, navigation
:feature:feed, :feature:detail, :feature:bookmarks
:core:domain (pure Kotlin)
:core:data, :core:network, :core:database
:core:ui, :core:designsystem
```

---

### Q30. Which SOLID principle is most violated in Android?

**What?**
**S**ingle Responsibility Principle.

**Why?**
God Activities/ViewModels with login + profile + cart + checkout all in one file.

**How to fix?**
- Split by **feature** (not by type — don't put all Activities in one package)
- Split by **layer** (UI / Domain / Data)
- One Use Case = one job
- One ViewModel per screen

---

## Bonus — Behavioral Questions

### Q31. "Walk me through how you'd build a News feed app."

Use the **5-layer pitch**:

1. **Project setup** — Compose + Hilt + Coroutines + Room + Retrofit + Coil
2. **Architecture** — 3 layers (UI / Domain / Data) with clear boundaries
3. **Data flow** — UI observes Room → Repository refreshes from NewsAPI → DB Flow emits → UI auto-updates
4. **State** — single `UiState` data class per screen, `StateFlow` exposed
5. **Quality** — unit tests for Use Cases & ViewModels, integration tests for Repository

Mention trade-offs: "I'd skip a `:domain` module for a 3-screen app, but introduce it once we have 3+ teams."

---

### Q32. "What would you improve in your News app?"

- **Paging 3** for infinite scroll instead of fixed 50 articles
- **WorkManager** for background sync
- **MVI** if state churn becomes a problem (sealed `Intent` + reducer)
- **Type-safe Compose Navigation** with `@Serializable` routes
- **Backend proxy** to hide API key entirely
- **Convention plugins** (`build-logic`) when modularizing

---

## License

Educational / personal-use sample project.
