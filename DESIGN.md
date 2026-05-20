# Quotes Task App — Diseño funcional y técnico

Documento de diseño previo a la implementación. Define qué clases / componentes usaremos para cada responsabilidad, sin todavía escribir el código.

---

## 1. Descripción de la app

App mobile Android que:

1. Permite a un usuario registrarse / loguearse con **email + password** vía **Firebase Authentication**.
2. Una vez logueado, consume la API pública **API Ninjas — Quotes** (`https://api.api-ninjas.com/v1/quotes`) y muestra una frase random con su autor.
3. El usuario puede pedir una nueva frase (refresh) o **marcar la frase como favorita**.
4. Las favoritas se persisten localmente en **Room** y se muestran en una pantalla aparte. Funcionan offline.
5. El usuario puede desloguearse y borrar favoritas.

---

## 2. Stack tecnológico

| Capa | Tecnología | Rol |
|------|-----------|-----|
| UI | **Jetpack Compose** + Material 3 | Pantallas declarativas |
| Navegación | **Navigation Compose** (`NavHostController`, `NavGraph`) | Ruteo entre pantallas |
| Estado / lógica | **ViewModel** + `StateFlow` | Estado de UI sobreviviente a recomposiciones / rotación |
| Concurrencia | **Kotlin Coroutines** (`suspend`, `viewModelScope`, `Dispatchers.IO`) | Operaciones async sin bloquear UI |
| Red | **Retrofit** + Moshi / Gson + OkHttp Interceptor | Consumo HTTP de API Ninjas |
| Persistencia local | **Room** (`@Entity`, `@Dao`, `@Database`) | Guardar favoritas |
| Auth | **Firebase Authentication** (Email/Password) | Login / register |
| DI | **Hilt** (`@HiltAndroidApp`, `@Module`, `@Provides`, `@Inject`, `@HiltViewModel`) | Inyección de dependencias |

---

## 3. Arquitectura general

Patrón **MVVM** con tres capas claramente separadas:

```
┌──────────────────────────────────────────┐
│  UI  (Compose Screens + ViewModels)      │  ← observa StateFlow
├──────────────────────────────────────────┤
│  Domain  (Models + Repositories interfaz)│  ← reglas de negocio
├──────────────────────────────────────────┤
│  Data  (Retrofit API + Room DAO + Auth)  │  ← fuentes de datos
└──────────────────────────────────────────┘
```

Regla de dependencia: **UI → Domain → Data**. La capa UI nunca toca Retrofit ni Room directamente, todo pasa por un **Repository**.

---

## 4. Estructura de paquetes propuesta

```
com.example.simulacro/
├── SimulacroApp.kt              // @HiltAndroidApp
├── MainActivity.kt              // setContent { NavGraph() }
│
├── di/
│   ├── NetworkModule.kt         // provee Retrofit, OkHttp, QuotesApi
│   ├── DatabaseModule.kt        // provee Room DB + DAO
│   └── FirebaseModule.kt        // provee FirebaseAuth
│
├── data/
│   ├── remote/
│   │   ├── QuotesApi.kt         // interfaz Retrofit (suspend)
│   │   ├── dto/
│   │   │   └── QuoteDto.kt      // modelo de red (campos crudos de la API)
│   │   └── mapper/
│   │       └── QuoteMapper.kt   // QuoteDto → Quote (domain)
│   ├── local/
│   │   ├── QuotesDatabase.kt    // @Database
│   │   ├── dao/
│   │   │   └── FavoriteQuoteDao.kt
│   │   └── entity/
│   │       └── FavoriteQuoteEntity.kt
│   ├── auth/
│   │   └── FirebaseAuthDataSource.kt
│   └── repository/
│       ├── QuotesRepositoryImpl.kt
│       └── AuthRepositoryImpl.kt
│
├── domain/
│   ├── model/
│   │   └── Quote.kt             // modelo limpio de dominio
│   └── repository/
│       ├── QuotesRepository.kt  // interfaz
│       └── AuthRepository.kt    // interfaz
│
└── ui/
    ├── navigation/
    │   ├── NavGraph.kt          // NavHost + composable(route) { ... }
    │   └── Routes.kt            // sealed class con rutas
    ├── login/
    │   ├── LoginScreen.kt
    │   ├── LoginViewModel.kt
    │   └── LoginUiState.kt
    ├── register/
    │   ├── RegisterScreen.kt
    │   └── RegisterViewModel.kt
    ├── home/
    │   ├── HomeScreen.kt        // muestra la quote random
    │   ├── HomeViewModel.kt
    │   └── HomeUiState.kt
    ├── favorites/
    │   ├── FavoritesScreen.kt
    │   ├── FavoritesViewModel.kt
    │   └── FavoritesUiState.kt
    └── theme/                   // (ya existe — Color/Type/Theme)
```

---

## 5. Navegación

- **`NavHostController`**: instancia única creada con `rememberNavController()` en `MainActivity` y pasada al `NavHost`.
- **`NavGraph`**: composable que declara el `NavHost(startDestination = Routes.Login.route)` con un `composable(route) { ... }` por pantalla.
- **`Routes`**: `sealed class` con las rutas como `object` para evitar strings sueltos.

```
sealed class Routes(val route: String) {
    object Login     : Routes("login")
    object Register  : Routes("register")
    object Home      : Routes("home")
    object Favorites : Routes("favorites")
}
```

Reglas de navegación:

| Desde | Acción | Destino | Comportamiento |
|-------|--------|---------|----------------|
| Login | Login OK | Home | `popUpTo(Login) { inclusive = true }` para que no vuelva con back |
| Login | "Crear cuenta" | Register | normal push |
| Register | Registro OK | Home | `popUpTo(Login) { inclusive = true }` |
| Home | Tap "Favoritos" | Favorites | normal push |
| Home | Logout | Login | `popUpTo(Home) { inclusive = true }` |

---

## 6. Autenticación (Firebase)

- **`FirebaseAuth.getInstance()`** se provee vía Hilt (`FirebaseModule`).
- **`FirebaseAuthDataSource`** envuelve `signInWithEmailAndPassword` / `createUserWithEmailAndPassword` con `await()` de `kotlinx-coroutines-play-services` → función `suspend`.
- **`AuthRepository`** expone:
  ```
  suspend fun login(email: String, password: String): Result<Unit>
  suspend fun register(email: String, password: String): Result<Unit>
  fun isLoggedIn(): Boolean
  fun logout()
  ```
- **`LoginViewModel` / `RegisterViewModel`** exponen un `StateFlow<LoginUiState>` con:
  - `email`, `password`, `isLoading`, `errorMessage`, `loginSuccess`.
- Validaciones mínimas (lado cliente): email no vacío, password ≥ 6 caracteres.

**Decisión de arranque**: en `MainActivity` o en el `NavGraph` se chequea `auth.currentUser`; si existe, `startDestination = Home`, si no, `Login`.

---

## 7. Consumo de la API (Retrofit)

### 7.1 DTO

Modelo de red **separado** del modelo de dominio para no atar la UI a los nombres de la API.

```
data class QuoteDto(
    val quote: String,
    val author: String,
    val category: String
)
```

### 7.2 Interfaz Retrofit

Todas las funciones son **`suspend`** (las llama una coroutine, devuelven el resultado directo en vez de un `Call<T>`).

```
interface QuotesApi {
    @GET("v1/quotes")
    suspend fun getRandomQuote(
        @Query("category") category: String? = null
    ): List<QuoteDto>
}
```

### 7.3 Headers / API key

La API Ninjas exige el header `X-Api-Key`. Se inyecta con un **`Interceptor` de OkHttp** provisto desde `NetworkModule`. La key se guarda en `local.properties` y se expone vía `BuildConfig` (no commitear la key).

### 7.4 Mapper

`QuoteMapper.kt` convierte `QuoteDto` → `Quote` (dominio). Mantiene la capa de dominio limpia de detalles de red.

### 7.5 Manejo de errores

El repositorio devuelve `Result<Quote>` (o un `sealed class Resource<T> { Success, Error, Loading }`). El ViewModel mapea el `Throwable` a un `errorMessage` legible.

---

## 8. Persistencia local (Room)

### 8.1 Entity

```
@Entity(tableName = "favorite_quotes")
data class FavoriteQuoteEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val quote: String,
    val author: String,
    val category: String,
    val savedAt: Long = System.currentTimeMillis()
)
```

Clave única para evitar duplicados: índice `unique` sobre `(quote, author)`.

### 8.2 DAO

Operaciones de escritura `suspend`, lecturas como `Flow` para que la UI reaccione automáticamente.

```
@Dao
interface FavoriteQuoteDao {
    @Query("SELECT * FROM favorite_quotes ORDER BY savedAt DESC")
    fun observeAll(): Flow<List<FavoriteQuoteEntity>>

    @Insert(onConflict = OnConflictStrategy.IGNORE)
    suspend fun insert(entity: FavoriteQuoteEntity)

    @Delete
    suspend fun delete(entity: FavoriteQuoteEntity)

    @Query("DELETE FROM favorite_quotes WHERE quote = :q AND author = :a")
    suspend fun deleteByContent(q: String, a: String)
}
```

### 8.3 Database

```
@Database(entities = [FavoriteQuoteEntity::class], version = 1)
abstract class QuotesDatabase : RoomDatabase() {
    abstract fun favoriteQuoteDao(): FavoriteQuoteDao
}
```

Provista por Hilt en `DatabaseModule` como singleton.

---

## 9. Repositorios (Domain)

### 9.1 `QuotesRepository`

```
interface QuotesRepository {
    suspend fun fetchRandomQuote(): Result<Quote>            // remoto
    fun observeFavorites(): Flow<List<Quote>>                // local
    suspend fun saveFavorite(quote: Quote)                   // local
    suspend fun removeFavorite(quote: Quote)                 // local
    suspend fun isFavorite(quote: Quote): Boolean
}
```

`QuotesRepositoryImpl` recibe `QuotesApi` y `FavoriteQuoteDao` por constructor (`@Inject`), llama al mapper y devuelve modelos de dominio.

### 9.2 `AuthRepository`

Ya descrita en sección 6.

---

## 10. Inyección de dependencias (Hilt)

| Módulo | Provee | Scope |
|--------|--------|-------|
| `NetworkModule` | `OkHttpClient` (con interceptor de API key), `Retrofit`, `QuotesApi` | `@Singleton` |
| `DatabaseModule` | `QuotesDatabase`, `FavoriteQuoteDao` | `@Singleton` |
| `FirebaseModule` | `FirebaseAuth` | `@Singleton` |
| `RepositoryModule` | binds `QuotesRepository`/`AuthRepository` a sus impl | `@Singleton` |

- `SimulacroApp` anotada con `@HiltAndroidApp`.
- `MainActivity` con `@AndroidEntryPoint`.
- ViewModels con `@HiltViewModel` y `@Inject constructor(...)`.
- En Compose se obtienen con `hiltViewModel()`.

---

## 11. Concurrencia

- Todas las funciones de red y de Room son **`suspend`** o devuelven `Flow`.
- Los ViewModels las llaman dentro de **`viewModelScope.launch { ... }`**.
- No se usa `GlobalScope` ni `runBlocking`.
- Las operaciones pesadas en Retrofit ya corren fuera del main thread (Retrofit + OkHttp). Si hace falta forzar, se envuelve con `withContext(Dispatchers.IO)`.

---

## 12. Estado de UI

Cada ViewModel expone **un único `StateFlow<XxxUiState>`** con una `data class` inmutable:

```
data class HomeUiState(
    val isLoading: Boolean = false,
    val quote: Quote? = null,
    val isFavorite: Boolean = false,
    val errorMessage: String? = null
)
```

La pantalla hace `val state by viewModel.uiState.collectAsStateWithLifecycle()` y renderiza según el estado. Los eventos one-shot (ej. navegar tras login) van por un `SharedFlow` o un campo `navigateTo` en el state que se limpia luego.

---

## 13. Pantallas — comportamiento esperado

### 13.1 LoginScreen
- Campos: email (`TextField`), password (`TextField` con `PasswordVisualTransformation`).
- Botón **Ingresar** (deshabilitado mientras `isLoading`).
- Link **"¿No tenés cuenta? Registrate"** → navega a Register.
- Si login OK → navega a Home limpiando back stack.
- Si error → muestra `Snackbar` o texto rojo bajo el form.

### 13.2 RegisterScreen
- Campos: email, password, confirmación de password.
- Validación: passwords coinciden, password ≥ 6.
- Botón **Crear cuenta** → llama a Firebase, si OK navega a Home.

### 13.3 HomeScreen
- Al entrar: dispara `fetchRandomQuote()`.
- Muestra: quote, autor, categoría (chip).
- Botón **Nueva frase** (refresh).
- Botón **♡ / ♥** (toggle favorito según `isFavorite`).
- Botón **Ver favoritas** → navega a Favorites.
- IconButton **Logout** en el `TopAppBar`.
- Estados: loading (spinner), error (mensaje + botón reintentar), success (frase).

### 13.4 FavoritesScreen
- `LazyColumn` con todas las favoritas observando el `Flow` del DAO.
- Cada item: quote, autor, botón eliminar.
- Empty state si la lista está vacía: ilustración + texto "Todavía no guardaste favoritas".

---

## 14. Modelo de dominio

```
data class Quote(
    val text: String,
    val author: String,
    val category: String
)
```

Se usa en toda la capa UI / Domain. Conversiones:
- `QuoteDto.toDomain()` — desde la red.
- `FavoriteQuoteEntity.toDomain()` y `Quote.toEntity()` — hacia/desde Room.

---

## 15. Permisos y configuración

`AndroidManifest.xml`:
- `<uses-permission android:name="android.permission.INTERNET" />`
- Application apunta a `SimulacroApp` (`android:name=".SimulacroApp"`).

`build.gradle.kts (app)`:
- Plugins: `kotlin-android`, `kotlin-kapt`, `dagger.hilt.android.plugin`, `com.google.gms.google-services`.
- `buildFeatures { compose = true; buildConfig = true }`.
- `BuildConfig.API_NINJAS_KEY` desde `local.properties`.
- Dependencias: Compose BOM, navigation-compose, retrofit + converter, okhttp-logging-interceptor, room (runtime/ktx/compiler), hilt (android/compiler/navigation-compose), firebase-bom + firebase-auth-ktx, coroutines, lifecycle-viewmodel-compose, lifecycle-runtime-compose.

`google-services.json` en `app/` (no commitear si el repo es público).

---

## 16. Plan de implementación (orden sugerido)

1. **Setup de Gradle**: agregar plugins, dependencias, `BuildConfig` para la API key.
2. **`SimulacroApp` + Hilt**: clase Application con `@HiltAndroidApp`, MainActivity con `@AndroidEntryPoint`.
3. **Firebase**: agregar `google-services.json`, habilitar Email/Password en consola, crear `FirebaseModule`.
4. **Navegación esqueleto**: `Routes`, `NavGraph` con pantallas vacías (Login/Register/Home/Favorites).
5. **Auth**: `AuthRepository` + ViewModels + LoginScreen + RegisterScreen. Probar login real.
6. **Capa de red**: `QuoteDto`, `QuotesApi`, `NetworkModule` con interceptor. Probar con un log temporal.
7. **Capa local**: `FavoriteQuoteEntity`, `FavoriteQuoteDao`, `QuotesDatabase`, `DatabaseModule`.
8. **`QuotesRepository`**: combinar remoto + local, exponer `Quote` de dominio.
9. **HomeScreen + HomeViewModel**: fetch + favorito toggle.
10. **FavoritesScreen + FavoritesViewModel**: listado + eliminar.
11. **Pulido**: empty states, manejo de errores, logout, validaciones de formularios.
12. **Pruebas manuales**: caso offline (Room sigue funcionando), caso sin internet (mensaje de error en Home), login con credenciales inválidas.

---

## 17. Consideraciones académicas

- **Justificación de cada librería del enunciado**:
  - *Compose*: UI declarativa, menos boilerplate que XML.
  - *Navigation*: ruteo type-safe entre pantallas en Compose.
  - *Retrofit*: estándar de facto para REST en Android, soporta `suspend` nativo.
  - *Room*: ORM oficial sobre SQLite, integración directa con Coroutines/Flow.
  - *Firebase Auth*: gestión de usuarios sin levantar backend propio.
  - *Hilt*: DI oficial recomendada por Google sobre Dagger.
  - *Coroutines*: concurrencia estructurada, evita callbacks.
  - *ViewModel*: estado que sobrevive cambios de configuración.
- **Patrón MVVM + Repository** explicado en el README final.
- **Separación DTO / Entity / Domain** justificada como buena práctica para que cambios en la API no rompan la UI.
