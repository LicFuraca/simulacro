# Quotes Task App — Roadmap de aprendizaje

Plan de desarrollo bloque por bloque, pensado para estudiantes. Cada bloque termina con algo **ejecutable y visible**, introduce **un concepto nuevo a la vez** y se apoya en el anterior.

> **Cómo usar este documento**
> Cuando quieras avanzar, decí: *"ejecutemos el bloque N"* y se desarrolla el código de ese bloque siguiendo lo descrito acá. El `DESIGN.md` queda como referencia de "cómo va a quedar al final"; este archivo es el camino para llegar.

---

## Índice

1. [Setup + Hello Compose](#bloque-1--setup--hello-compose)
2. [Compose básico](#bloque-2--compose-básico)
3. [Scaffolding UI](#bloque-3--scaffolding-ui)
4. [Navegación](#bloque-4--navegación)
5. [ViewModel + StateFlow](#bloque-5--viewmodel--stateflow)
6. [Hilt (DI)](#bloque-6--hilt-di)
7. [Retrofit (API real)](#bloque-7--retrofit-api-real)
8. [Room (persistencia)](#bloque-8--room-persistencia)
9. [Repository pattern (refactor)](#bloque-9--repository-pattern-refactor)
10. [Firebase Auth](#bloque-10--firebase-auth)
11. [Pulido y entrega](#bloque-11--pulido-y-entrega)

---

## Principios del roadmap

1. **Cada bloque corre.** Run → algo nuevo se ve / funciona.
2. **Un concepto por bloque.** Si rompe algo, ya sabés dónde mirar.
3. **Datos fake antes que datos reales.** Aprender Compose sin pelearse con Retrofit.
4. **Refactors explícitos.** Hay bloques cuyo objetivo es *limpiar* lo del bloque anterior — el alumno ve el "por qué" del patrón, en vez de aplicarlo a ciegas.
5. **Lo abstracto al final.** DI, repositorios y arquitectura entran cuando ya duele no tenerlos.

---

## Bloque 1 — Setup + Hello Compose

### Objetivo
Confirmar que el entorno funciona y que entendés el ciclo Compose mínimo: una función `@Composable` que se renderiza en pantalla.

### Conceptos nuevos
- **`@Composable`**: función que describe UI; no devuelve `View`, sólo "emite" elementos.
- **`setContent { }`**: el puente entre la Activity tradicional y el árbol Compose.
- **`@Preview`**: anotación que muestra el composable en Android Studio sin correr la app.
- **`MaterialTheme`**: contenedor que provee colores, tipografía y formas a los componentes Material 3.

### Paso a paso
1. Abrir el proyecto, verificar que sincroniza Gradle sin errores.
2. Abrir `MainActivity.kt` y leer la estructura existente (`setContent { SimulacroTheme { ... } }`).
3. Reemplazar el `Greeting("Android")` por un `Text("Quotes App")` propio dentro de una función `QuotesAppScreen()` marcada con `@Composable`.
4. Agregar una función `@Preview` que muestre `QuotesAppScreen()` envuelto en `SimulacroTheme { ... }`.
5. Correr la app en emulador o dispositivo.

### Probalo
- En el dispositivo aparece "Quotes App" centrado o arriba a la izquierda.
- En Android Studio el panel "Split / Design" muestra el preview.

### Errores típicos
- **Preview no renderiza**: olvidaste envolver en `SimulacroTheme { ... }`. Sin theme, Material 3 explota.
- **Imports rotos**: confundir `androidx.compose.material` (1) con `androidx.compose.material3` (3). Este proyecto usa Material 3.

### Reflexión
- ¿Qué diferencia hay entre el `@Preview` y la app corriendo? ¿Cuál refleja mejor el resultado final?

---

## Bloque 2 — Compose básico

### Objetivo
Hacer un **contador** funcional usando los building blocks de Compose. No es parte del producto final; es un juguete didáctico para fijar **state + recomposición**.

### Conceptos nuevos
- **`Column` / `Row`**: layouts verticales/horizontales.
- **`Button`** con `onClick`.
- **`remember { mutableStateOf(...) }`**: cómo guardar estado entre recomposiciones.
- **`by` delegation**: azúcar sintáctico para no escribir `.value`.
- **Recomposición**: Compose vuelve a ejecutar la función cuando cambia un `State` leído dentro.

### Paso a paso
1. Crear una función `@Composable fun Counter()` que tenga:
   - Una `Column` centrada.
   - Un `Text` que muestre el contador.
   - Un `Button` que diga "+1".
2. Dentro de `Counter()`: `var count by remember { mutableStateOf(0) }`.
3. En `onClick` del botón: `count++`.
4. En `Text` mostrar `"$count"`.
5. Llamar a `Counter()` desde `MainActivity` reemplazando al composable del bloque 1.
6. Probar con y sin `remember` para ver qué pasa cuando lo sacás.

### Probalo
- Cada tap suma 1.
- Al rotar el dispositivo, el contador se resetea a 0 (esto es esperado — lo arreglamos en el bloque 5 con ViewModel).

### Errores típicos
- **No suma**: olvidaste `remember`, el valor se resetea en cada recomposición.
- **`val` en vez de `var`**: si usás `by`, necesita ser `var` para reasignar.
- **Error de import en `by`**: importar `androidx.compose.runtime.getValue` y `setValue`.

### Reflexión
- ¿Por qué al rotar se pierde el valor? ¿Tiene sentido que pase, o es un bug?
- ¿Cuántas veces se ejecuta `Counter()` si tocás el botón 3 veces?

---

## Bloque 3 — Scaffolding UI

### Objetivo
Armar el **layout visual definitivo** de la pantalla principal con datos hardcodeados. Nada de red ni navegación todavía: sólo UI bonita.

### Conceptos nuevos
- **`Scaffold`**: estructura base de pantalla Material (TopBar, BottomBar, FAB, contenido).
- **`TopAppBar`** (Material 3): barra superior con título y acciones.
- **`LazyColumn`** con `items(...)`: lista performante (sólo renderiza lo visible).
- **`Card`**: contenedor con elevación y forma.
- **`IconButton` + `Icon`**: botones de íconos (vector assets de Material).
- **Aplicar `MaterialTheme`** consistentemente (colores, tipografía).

### Paso a paso
1. Definir una `data class Quote(val text: String, val author: String, val category: String)` en un archivo aparte.
2. Crear una `val fakeQuotes = listOf(Quote(...), Quote(...), ...)` con 4-5 ejemplos.
3. Crear un composable `QuoteCard(quote: Quote, isFavorite: Boolean, onFavoriteClick: () -> Unit)`:
   - Un `Card` con padding interno.
   - Una `Column` con `Text(quote.text)`, `Text("— ${quote.author}")`.
   - Un `IconButton` con `Icons.Default.Favorite` o `FavoriteBorder` según `isFavorite`.
4. Crear `HomeScreen()`:
   - `Scaffold { padding -> ... }`.
   - Dentro: `TopAppBar(title = { Text("Quotes") })`.
   - Contenido: `LazyColumn` que itera `fakeQuotes` y por cada uno emite `QuoteCard`.
5. El `onFavoriteClick` por ahora puede ser `{ }` vacío — el estado real viene en el bloque 5.
6. Llamar `HomeScreen()` desde `MainActivity`.

### Probalo
- Ves la TopBar con título "Quotes".
- Lista scrolleable con 4-5 cards.
- Cada card tiene ícono de corazón (siempre vacío por ahora).

### Errores típicos
- **`Scaffold` no aplica padding**: olvidaste usar el `padding` que recibe la lambda del contenido.
- **`LazyColumn` mezclada con `Column` scrollable**: dos scrolls anidados rompen.
- **Imports de Material**: el proyecto es Material 3. Verificá que importás de `androidx.compose.material3.*`.

### Reflexión
- ¿Cuántas veces se recompone una `QuoteCard` al scrollear?
- ¿Qué pasaría con la performance si en vez de `LazyColumn` usás un `Column { fakeQuotes.forEach { ... } }`?

---

## Bloque 4 — Navegación

### Objetivo
Tener **3 pantallas vacías** y poder navegar entre ellas. Login → Home → Favorites.

### Conceptos nuevos
- **Navigation Compose**: librería oficial para ruteo declarativo.
- **`NavHostController`**: el "control remoto" de navegación. Se crea con `rememberNavController()`.
- **`NavHost`**: contenedor que sabe qué composable mostrar según la ruta actual.
- **`sealed class Routes`**: forma type-safe de declarar rutas (evita strings mágicos).
- **`navigate(route) { popUpTo(...) }`**: cómo manejar el back stack al navegar.

### Paso a paso
1. Agregar la dependencia `androidx.navigation:navigation-compose` en `app/build.gradle.kts`.
2. Crear `ui/navigation/Routes.kt` con `sealed class Routes(val route: String)` y los `object` Login, Home, Favorites.
3. Crear `ui/navigation/NavGraph.kt` con un composable `NavGraph()`:
   - `val navController = rememberNavController()`.
   - `NavHost(navController, startDestination = Routes.Login.route) { composable(Routes.Login.route) { ... } ... }`.
4. Crear pantallas placeholder `LoginScreen(onLoginClick: () -> Unit)`, `HomeScreen(onFavoritesClick, onLogoutClick)`, `FavoritesScreen(onBack)`. Cada una: un texto + uno o dos botones.
5. En `NavGraph` cablear los callbacks: el botón "ingresar" de Login llama `navController.navigate(Routes.Home.route) { popUpTo(Routes.Login.route) { inclusive = true } }`.
6. `MainActivity` ahora llama a `NavGraph()` en vez de a `HomeScreen()` directo.

### Probalo
- Abrís la app → Login.
- Tap "Ingresar" → Home (back físico no vuelve a Login: `popUpTo` lo sacó).
- Tap "Favoritos" → Favorites.
- Back vuelve a Home.

### Errores típicos
- **Olvidar `popUpTo`**: tras loguear, el back vuelve a Login. UX rota.
- **Strings sueltos**: usar `"login"` en vez de `Routes.Login.route` — fácil de typear mal.
- **Pasar `navController` a todos lados**: anti-pattern. Pasá lambdas (`onLoginClick = { ... }`).

### Reflexión
- ¿Por qué pasar lambdas en vez del `navController`?
- ¿Qué pasa si en vez de `popUpTo(Login) { inclusive = true }` ponés sólo `popUpTo(Login)`?

---

## Bloque 5 — ViewModel + StateFlow

### Objetivo
Mover la lista de quotes (todavía hardcodeada) **al ViewModel**, y hacer que el toggle de favorito **funcione en memoria**. La UI ya no guarda estado de negocio.

### Conceptos nuevos
- **`ViewModel`** (AndroidX): sobrevive a cambios de configuración.
- **`viewModelScope`**: scope de coroutines atado al ciclo de vida del ViewModel.
- **`MutableStateFlow` / `StateFlow`**: estado reactivo observable.
- **`data class UiState`**: representar todo el estado de una pantalla en un objeto inmutable.
- **`collectAsStateWithLifecycle`**: puente Flow → State respetando lifecycle.

### Paso a paso
1. Agregar deps `androidx.lifecycle:lifecycle-viewmodel-compose` y `lifecycle-runtime-compose`.
2. Crear `HomeUiState(val quotes: List<Quote>, val favoriteIds: Set<Int>)` (o usar `text` como clave única).
3. Crear `HomeViewModel : ViewModel()`:
   - `private val _uiState = MutableStateFlow(HomeUiState(quotes = fakeQuotes, favoriteIds = emptySet()))`.
   - `val uiState: StateFlow<HomeUiState> = _uiState.asStateFlow()`.
   - Función `toggleFavorite(quote: Quote)` que actualiza el set.
4. En `HomeScreen`: recibir `viewModel: HomeViewModel = viewModel()` (todavía sin Hilt).
5. `val state by viewModel.uiState.collectAsStateWithLifecycle()`.
6. Iterar `state.quotes` y pasar `isFavorite = state.favoriteIds.contains(...)` y `onFavoriteClick = { viewModel.toggleFavorite(it) }`.

### Probalo
- Tap ♡ cambia a ♥ y al revés.
- **Rotás el dispositivo y los favoritos siguen marcados** (¡diferencia con el contador del bloque 2!).

### Errores típicos
- **Exponer `MutableStateFlow` público**: cualquier composable podría escribirlo. Exponé `StateFlow` (read-only).
- **Olvidar `.asStateFlow()`**: detalle de estilo, no rompe pero no es idiomático.
- **Usar `collectAsState()` en vez de `collectAsStateWithLifecycle()`**: funciona pero consume recursos en background.

### Reflexión
- ¿Por qué `StateFlow` y no `LiveData`? (pista: Compose, multiplataforma, idiomático Kotlin).
- ¿Por qué un único `UiState` en vez de 3 `StateFlow` separados (uno por campo)?

---

## Bloque 6 — Hilt (DI)

### Objetivo
Cablear **inyección de dependencias** sin cambiar el comportamiento. Misma app, pero el `HomeViewModel` lo crea Hilt.

### Conceptos nuevos
- **`@HiltAndroidApp`**: marca la Application class para generar el contenedor DI raíz.
- **`@AndroidEntryPoint`**: marca Activities/Fragments para que reciban inyección.
- **`@HiltViewModel` + `@Inject constructor`**: ViewModels gestionados por Hilt.
- **`hiltViewModel()`** (Compose): obtener un ViewModel con sus dependencias inyectadas.

### Paso a paso
1. Agregar plugin `dagger.hilt.android.plugin` en `build.gradle.kts` (root y app) y `kotlin-kapt`.
2. Agregar deps `com.google.dagger:hilt-android` + `hilt-android-compiler` (kapt) + `androidx.hilt:hilt-navigation-compose`.
3. Crear `SimulacroApp : Application()` anotada con `@HiltAndroidApp`.
4. Declararla en `AndroidManifest.xml` (`android:name=".SimulacroApp"`).
5. Anotar `MainActivity` con `@AndroidEntryPoint`.
6. Anotar `HomeViewModel` con `@HiltViewModel` y agregar `@Inject constructor()` (vacío por ahora).
7. En `HomeScreen` cambiar `viewModel()` por `hiltViewModel()`.

### Probalo
- La app levanta y se comporta exactamente igual que el bloque 5.
- Pero ahora `HomeViewModel` lo construye Hilt — preparado para inyectar `Retrofit`, `Dao`, `Repository` en los próximos bloques.

### Errores típicos
- **`Application class is not Hilt entry point`**: olvidaste declarar `SimulacroApp` en el manifest.
- **`Hilt_SimulacroApp not found`**: olvidaste el plugin, o no compilaste con kapt.
- **`Cannot create an instance of class HomeViewModel`**: olvidaste `@HiltViewModel` o `@Inject constructor()`.

### Reflexión
- Si el comportamiento es idéntico, ¿qué ganamos? (pista: bloque 7).

---

## Bloque 7 — Retrofit (API real)

### Objetivo
Reemplazar la lista hardcodeada por **una llamada real a API Ninjas**. Botón "nueva frase" trae una quote del backend.

### Conceptos nuevos
- **`suspend`** funciones en Retrofit (sin `Call<T>`).
- **`OkHttp Interceptor`**: agregar headers (la API key) a cada request.
- **`DTO`** (Data Transfer Object): modelo que matchea exactamente el JSON.
- **`@Provides` / `@Module` / `@InstallIn(SingletonComponent)`** en Hilt: cómo proveer instancias que no podemos `@Inject constructor` (como `Retrofit`).
- **`BuildConfig`**: pasar secretos desde `local.properties` al código.

### Paso a paso
1. Conseguir una API key gratuita en [api-ninjas.com](https://api-ninjas.com).
2. En `local.properties` agregar `API_NINJAS_KEY=tu_key_acá`.
3. En `app/build.gradle.kts` exponerla vía `buildConfigField("String", "API_NINJAS_KEY", "\"${...}\"")` y habilitar `buildConfig = true`.
4. Agregar deps `retrofit2:retrofit` + `converter-moshi` (o gson) + `okhttp3:logging-interceptor`.
5. Agregar permiso `<uses-permission android:name="android.permission.INTERNET" />` en `AndroidManifest.xml`.
6. Crear `data/remote/dto/QuoteDto.kt`:
   ```kotlin
   data class QuoteDto(val quote: String, val author: String, val category: String)
   ```
7. Crear `data/remote/QuotesApi.kt`:
   ```kotlin
   interface QuotesApi {
       @GET("v1/quotes")
       suspend fun getRandomQuote(): List<QuoteDto>
   }
   ```
8. Crear `di/NetworkModule.kt` con providers para `OkHttpClient` (con interceptor que agrega `X-Api-Key`), `Retrofit` y `QuotesApi`.
9. Inyectar `QuotesApi` en `HomeViewModel`.
10. En `HomeUiState` agregar `isLoading`, `errorMessage`, `quotes` empieza vacía.
11. Función `loadNewQuote()` en `HomeViewModel`:
    - Setea `isLoading = true`.
    - Dentro de `viewModelScope.launch { try { ... } catch { ... } }`.
    - Agrega la quote al state.
12. En `HomeScreen` agregar un FAB o botón "Nueva frase" que dispare `loadNewQuote()`.

### Probalo
- Tap "Nueva frase" → loader → aparece una quote real.
- Sin internet → mensaje de error.

### Errores típicos
- **`SecurityException` / no conecta**: olvidaste el permiso `INTERNET`.
- **`401` o quote vacía**: API key mal pasada, revisá el interceptor.
- **`IllegalArgumentException: baseUrl must end in /`**: el `baseUrl` de Retrofit necesita `/` final.
- **`NetworkOnMainThreadException`**: pasa si llamás Retrofit no-`suspend`. Con `suspend` no debería ocurrir.

### Reflexión
- ¿Por qué tenemos `QuoteDto` separada de `Quote`? ¿Qué pasa si la API renombra "quote" a "text"?

---

## Bloque 8 — Room (persistencia)

### Objetivo
Marcar quotes como favoritas y que **persistan** al cerrar y volver a abrir la app.

### Conceptos nuevos
- **`@Entity`**: tabla SQLite declarada como `data class`.
- **`@Dao`**: interfaz con queries; Room genera la implementación.
- **`@Database`**: clase abstracta que enlaza entidades + DAOs.
- **`Flow` para lecturas / `suspend` para escrituras**: Room re-emite cambios automáticamente.
- **`OnConflictStrategy`** para evitar duplicados.

### Paso a paso
1. Agregar deps `androidx.room:room-runtime` + `room-ktx` + `room-compiler` (kapt).
2. Crear `data/local/entity/FavoriteQuoteEntity.kt`:
   ```kotlin
   @Entity(tableName = "favorite_quotes",
           indices = [Index(value = ["quote", "author"], unique = true)])
   data class FavoriteQuoteEntity(
       @PrimaryKey(autoGenerate = true) val id: Long = 0,
       val quote: String,
       val author: String,
       val category: String,
       val savedAt: Long = System.currentTimeMillis()
   )
   ```
3. Crear `data/local/dao/FavoriteQuoteDao.kt` con `observeAll(): Flow<List<...>>`, `insert(...)`, `deleteByContent(...)`.
4. Crear `data/local/QuotesDatabase.kt` (`@Database(entities=[...], version=1)`).
5. Crear `di/DatabaseModule.kt` con providers para `QuotesDatabase` y `FavoriteQuoteDao`.
6. Inyectar el `Dao` en `HomeViewModel`.
7. Cambiar `toggleFavorite(quote)` para insertar/borrar en Room según ya esté o no.
8. Combinar el `Flow` del DAO con el state de UI (con `combine` o reaccionando en `init`).
9. Crear `FavoritesViewModel` y `FavoritesScreen` que sólo observa el DAO y muestra la lista.

### Probalo
- Marcar 2-3 favoritas en Home.
- Cerrar la app por completo (desde recents).
- Reabrir → siguen marcadas.
- Ir a Favoritos → aparecen las mismas.

### Errores típicos
- **Olvidar kapt**: Room no genera código y todo explota en runtime.
- **Cambiar el `@Entity` sin subir `version`**: app crashea al abrir con DB previa. Para desarrollo: desinstalar app o usar `fallbackToDestructiveMigration()`.
- **Hacer `insert` fuera de coroutine**: el compilador no te deja (es `suspend`), pero confunde al inicio.

### Reflexión
- ¿Por qué las escrituras son `suspend` y las lecturas `Flow`?
- ¿Qué pasa cuando insertás una favorita: se recompone toda la lista o sólo el item nuevo?

---

## Bloque 9 — Repository pattern (refactor)

### Objetivo
**Limpiar la arquitectura**. El `HomeViewModel` ya no conoce ni a Retrofit ni a Room: habla con un `QuotesRepository`. Es un **refactor sin cambios visibles**, pero el código queda profesional.

### Conceptos nuevos
- **Repository pattern**: capa que abstrae las fuentes de datos.
- **`interface` en `domain/` + `class impl` en `data/`**: inversión de dependencias.
- **Mappers**: `QuoteDto → Quote`, `Quote ↔ FavoriteQuoteEntity`.
- **`@Binds`** en Hilt: cómo decirle a Hilt "cuando alguien pida `QuotesRepository`, dale `QuotesRepositoryImpl`".
- **`Result<T>`** o `sealed class Resource<T> { Success, Error, Loading }`: representar resultados de operaciones que pueden fallar.

### Paso a paso
1. Crear `domain/model/Quote.kt` (modelo limpio, sin anotaciones de Room ni serialización).
2. Crear `data/remote/mapper/QuoteMapper.kt` con `fun QuoteDto.toDomain(): Quote`.
3. Crear `data/local/mapper/FavoriteMapper.kt` con `Quote.toEntity()` y `FavoriteQuoteEntity.toDomain()`.
4. Crear `domain/repository/QuotesRepository.kt` (interface) con los métodos que necesita el ViewModel.
5. Crear `data/repository/QuotesRepositoryImpl.kt` que recibe `QuotesApi` + `FavoriteQuoteDao` por constructor.
6. Crear `di/RepositoryModule.kt` con `@Binds` (en módulo abstracto).
7. Refactorizar `HomeViewModel` y `FavoritesViewModel`: ahora reciben `QuotesRepository`, no `QuotesApi` ni `Dao`.
8. Correr la app: debe funcionar **idéntico** al bloque 8.

### Probalo
- Todo sigue funcionando: cargar quotes, marcar favoritas, ver favoritas, persistencia.
- Pero ahora el `HomeViewModel` tiene **una sola dependencia** (`QuotesRepository`) en vez de dos.

### Errores típicos
- **`@Binds` en `object`**: `@Binds` necesita `abstract class` o `interface` con función `abstract`. Hilt lo aclara en el error.
- **Ciclos de dependencia**: si el repo depende de algo que depende del repo, Hilt avisa.
- **Olvidar mapear**: devolver `QuoteDto` desde el repo "porque funciona" — derrota el propósito.

### Reflexión
- Mañana el cliente dice "cambiamos API Ninjas por Quotable". ¿Cuántos archivos tocás?
- ¿Qué pasaría si quisieras escribir un test del `HomeViewModel` sin levantar Retrofit?

---

## Bloque 10 — Firebase Auth

### Objetivo
**Login y registro reales** con email/password. Sesión persistente: si ya hay usuario logueado, la app abre directo en Home.

### Conceptos nuevos
- **Firebase Console**: crear proyecto, agregar app Android, descargar `google-services.json`.
- **`FirebaseAuth`**: API de auth.
- **`Task<T>` → `suspend`** con `kotlinx-coroutines-play-services` (`.await()`).
- **`AuthRepository`**: misma idea que en bloque 9, pero para auth.
- **Sesión persistente**: `auth.currentUser` no es null si ya hay sesión.

### Paso a paso
1. Crear proyecto en [Firebase Console](https://console.firebase.google.com).
2. Agregar app Android con el `applicationId` del proyecto (probablemente `com.example.simulacro`).
3. Descargar `google-services.json` y ponerlo en `app/`.
4. Habilitar **Authentication → Email/Password** en la consola.
5. Plugin `com.google.gms.google-services` en `build.gradle.kts` (root y app).
6. Deps: `firebase-bom`, `firebase-auth-ktx`, `kotlinx-coroutines-play-services`.
7. Crear `di/FirebaseModule.kt` que provee `FirebaseAuth.getInstance()` como singleton.
8. Crear `domain/repository/AuthRepository.kt` (interface) y `data/repository/AuthRepositoryImpl.kt`:
   - `suspend fun login(email, pass): Result<Unit>` → `auth.signInWithEmailAndPassword(...).await()`.
   - `suspend fun register(email, pass): Result<Unit>`.
   - `fun isLoggedIn(): Boolean = auth.currentUser != null`.
   - `fun logout()`.
9. `LoginViewModel`, `RegisterViewModel` con `@HiltViewModel`, exponiendo `UiState` con `email`, `password`, `isLoading`, `errorMessage`, `loginSuccess`.
10. `LoginScreen` y `RegisterScreen` reales con `TextField` (usar `rememberSaveable` para los campos), validaciones mínimas (password ≥ 6), botón con `isLoading`.
11. En `NavGraph`: decidir `startDestination` según `authRepository.isLoggedIn()`.
12. Botón logout en `HomeScreen` que llama `auth.logout()` y navega a Login con `popUpTo(Home) { inclusive = true }`.

### Probalo
- Registrar con email/password.
- Logout → vuelve a Login.
- Login con las mismas credenciales → entra.
- **Cerrar la app por completo y reabrir** → entra directo a Home sin pedir login.
- Login con password errónea → mensaje de error.

### Errores típicos
- **`DEFAULT_GOOGLE_PLAY_SERVICES_NOT_AVAILABLE`**: emulador sin Google Play Services. Usar emulador con Play Store o dispositivo real.
- **`API not enabled`**: olvidaste habilitar Email/Password en consola.
- **`google-services.json` faltante**: el plugin lo grita al sincronizar Gradle.
- **`applicationId` no coincide** con el registrado en Firebase: app no se autentica.

### Reflexión
- ¿Por qué la API key de Firebase **sí** se puede commitear y la de API Ninjas **no**?
- ¿Qué pasaría si llamás `auth.signInWithEmailAndPassword(...)` desde el main thread sin `.await()`?

---

## Bloque 11 — Pulido y entrega

### Objetivo
Llevar la app de **"funciona"** a **"se entrega"**: empty states, loaders, errores legibles, UX cuidada.

### Conceptos nuevos
- **Empty states**: qué mostrar cuando una lista está vacía.
- **`CircularProgressIndicator`**: loader oficial Material.
- **`SnackbarHostState`** + `LaunchedEffect`: mostrar mensajes one-shot.
- **`sealed class Resource<T>`** (opcional): unificar Loading/Success/Error.
- **Logout limpio**: borrar back stack al cerrar sesión.

### Paso a paso
1. En `FavoritesScreen`: si la lista está vacía, mostrar un ícono grande + texto "Todavía no guardaste favoritas".
2. En `HomeScreen`: mientras `isLoading`, mostrar `CircularProgressIndicator` en lugar del contenido (o sobre él).
3. En `HomeUiState` / `LoginUiState`: cuando hay `errorMessage`, lanzar un `Snackbar` desde un `LaunchedEffect(errorMessage)`.
4. Después de mostrar el error, limpiarlo (`viewModel.consumeError()`) para que no se repita en cada recomposición.
5. Validar inputs:
   - Login: email con formato (`PatternsCompat.EMAIL_ADDRESS`), password ≥ 6.
   - Register: confirm-password coincide.
   - Botón deshabilitado hasta que los inputs sean válidos.
6. Botón logout con `AlertDialog` de confirmación.
7. Verificar accesibilidad mínima: `contentDescription` en todos los `Icon` / `IconButton`.
8. Limpiar TODOs y código muerto.

### Probalo
- Modo avión + tap "Nueva frase" → Snackbar con error legible (no stacktrace).
- Sin favoritas → empty state.
- Loader visible al cargar.
- Logout pide confirmación.
- App rota sin perder estado.

### Errores típicos
- **Snackbar se repite en cada recomposición**: olvidaste consumir el error después de mostrarlo.
- **Empty state se ve mientras carga**: chequeá `isLoading` antes de decidir mostrar empty.
- **Loader bloquea toda la UI**: ponelo encima con `Box`, no lo uses como reemplazo total a menos que sea la carga inicial.

### Reflexión
- ¿Qué falta para "producción real"? (pista: tests, analytics, crashlytics, CI, ProGuard, firma de release).
- Si tuvieras que entregar mañana otra app similar, ¿qué reusarías de este código?

---

## Cierre

Al terminar el bloque 11, la app cumple con el enunciado: login Firebase, consumo de API Ninjas, persistencia con Room, navegación, MVVM con Hilt y Coroutines. Y, más importante, **cada concepto fue introducido en su momento**, no apilado en la primera clase.

Próximo paso recomendado: *"ejecutemos el bloque 1"* (o el bloque que corresponda al estado actual del proyecto).
