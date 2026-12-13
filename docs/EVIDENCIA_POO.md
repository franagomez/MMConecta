# EFT MMConecta — Evidencia de POO (para la defensa)

Repaso de dónde viven los 4 pilares de POO en el proyecto real (app Android `MMConecta_Grupo11` + backend `MMConectaBackend`), con archivo y línea exactos para poder mostrarlos en la defensa sin tener que buscarlos ahí mismo.

## Herencia

- **Android — todos los ViewModel heredan de `ViewModel` (androidx.lifecycle):**
  `viewmodel/LoginViewModel.kt:20` → `class LoginViewModel(...) : ViewModel()`
  `viewmodel/HomeViewModel.kt:28` → `class HomeViewModel(...) : ViewModel()`
  Lo mismo en `UsuariosViewModel`, `ProfileViewModel`, `ProfilePhotoViewModel`, `NotificationsViewModel`, `RecetasViewModel`. Los ViewModel son subclases de una clase base de Android que les da `viewModelScope` y el ciclo de vida ya hechos — eso es herencia real, no solo una interfaz.

- **Backend — los repositorios heredan de `JpaRepository`:**
  `repository/UsuarioRepository.java:8` → `public interface UsuarioRepository extends JpaRepository<Usuario, String>`
  `repository/CatalogoRepository.java:20` → `public interface CatalogoRepository extends JpaRepository<Contenido, String>`
  Al extender `JpaRepository<T, ID>`, estas interfaces heredan gratis `save()`, `findById()`, `findAll()`, `deleteById()`, `count()`, etc., sin escribir una línea de SQL.

- **Herencia propia (entre clases tuyas, no de un framework) — agregada para la defensa:**
  `viewmodel/FormularioCuentaViewModel.kt` es una clase base abstracta (`abstract class FormularioCuentaViewModel : ViewModel()`) que agrupa las validaciones repetidas de usuario/correo/contraseña. `RegistroViewModel` y `RecuperarViewModel` ahora heredan de ella (`: FormularioCuentaViewModel()`) en vez de heredar directo de `ViewModel`, quedando con dos niveles de herencia:
  `ViewModel → FormularioCuentaViewModel → RegistroViewModel / RecuperarViewModel`.
  Esto es útil para mostrar herencia "clásica" entre código 100% propio, no solo de un framework externo.

## Polimorfismo

- **Repositorios intercambiables sin tocar el ViewModel** (el ejemplo más fuerte): `HomeViewModel` recibe un `ContentRepository` (la interfaz) y puede funcionar con `DemoContentRepository` (datos en memoria) o `RetrofitContentRepository` (datos reales del backend) sin cambiar ni una línea del ViewModel — `repository/ContentRepository.kt:7-67`. Mismo patrón en `LoginRepository.kt` (`LocalLoginRepository` vs `RetrofitLoginRepository`, líneas 34 y 62).
- **Override de un método heredado (polimorfismo en tiempo de ejecución), entre clases propias:** `FormularioCuentaViewModel.emailValido(email)` está marcado `open` y por defecto solo exige que el correo no esté vacío. `RecuperarViewModel` lo sobrescribe (`override fun emailValido(...)`) para exigir además que tenga `"@"`, mientras que `RegistroViewModel` se queda con la validación heredada tal cual. Mismo método, dos comportamientos distintos según la subclase — este es el ejemplo más directo de polimorfismo con herencia propia que tiene el proyecto.
- **Sobrecarga de constructores** (polimorfismo en tiempo de compilación): `model/LoginResponse.java` tiene dos constructores — uno con `(success, message)` (línea 12) y otro con `(success, message, rol)` (línea 17) — mismo nombre, distinta firma.
- **Spring Data JPA implementa la interfaz en tiempo de ejecución:** `UsuarioRepository` y `CatalogoRepository` son solo interfaces — Spring genera una implementación real por detrás según el nombre de los métodos (`findByCategoryIgnoreCase`, `findByUsername`). Es polimorfismo porque el código (`CatalogoService`) solo conoce la interfaz, nunca la clase concreta que Spring crea.

## Abstracción

- Interfaces que esconden el "cómo" y solo muestran el "qué": `LoginRepository`, `ContentRepository`, `UsuariosRepository`, `RecetasRepository`, `ProfileRepository`, `ProfilePhotoRepository`, `FavoritesRepository`, `ContentNotifier` (todas en `app/.../repository/`). Cada ViewModel programa contra la interfaz, no contra la implementación.
- `CatalogoRepository`/`UsuarioRepository` en el backend: la interfaz no tiene ni una línea de código, Spring se encarga del resto.
- `FormularioCuentaViewModel` también es abstracta (`abstract class`) — no se puede instanciar directo, solo a través de sus subclases.

## Encapsulación

- Clases `@Entity` del backend (`Usuario.java`, `Contenido.java`): campos `private`, acceso solo por getters/setters (ej. `Usuario.java:16-77`).
- `HomeViewModel.kt`: `private val mutableState = MutableStateFlow(...)` expuesto afuera solo como `val uiState = mutableState.asStateFlow()` (línea 33-34) — la pantalla puede leer el estado pero no puede modificarlo directo, solo a través de las funciones públicas del ViewModel (`selectCategory`, `toggleFavorite`, etc.).
- Repositorios con datos sensibles ocultos: `RetrofitLoginRepository` guarda `private val gson = Gson()` y `private fun mensajeDeError(...)` como detalles internos que nadie afuera necesita ver.
- `FormularioCuentaViewModel`: sus validaciones (`usernameValido`, `emailValido`, `passwordValida`) son `protected`, visibles solo para sus propias subclases, no para el resto de la app.

## Resumen rápido para la defensa

Si preguntan "¿dónde está la herencia?": `ViewModel` (Android), `JpaRepository` (backend), y — como ejemplo 100% propio — `FormularioCuentaViewModel → RegistroViewModel/RecuperarViewModel`.
Si preguntan "¿dónde está el polimorfismo?": el cambio de `DemoContentRepository` a `RetrofitContentRepository` sin tocar `HomeViewModel`; o el override de `emailValido` en `RecuperarViewModel`.
Si preguntan "¿dónde está la abstracción?": las interfaces en `repository/`, y la clase `abstract` `FormularioCuentaViewModel`.
Si preguntan "¿dónde está la encapsulación?": los `private`/`protected` + getters/setters, y los `MutableStateFlow` privados expuestos como `StateFlow` de solo lectura.
