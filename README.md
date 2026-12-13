# MMConecta

Proyecto Android (Kotlin + Jetpack Compose, arquitectura MVVM) con backend propio en Spring Boot. Desarrollado para la asignatura DSY1105 (Desarrollo de Aplicaciones Móviles), caso Master Martini Chile SPA — actualmente en su versión de la Evaluación Final Transversal (EFT).

## 1. Nombre del proyecto

**MMConecta** — Grupo 11 (desarrollo individual desde la EP4 en adelante).

## 2. Integrantes

- Francisca Araceli Gómez Cancino

> El proyecto se desarrolla de forma individual desde la EP4 (autorizado por el docente tras la reasignación de grupos).

## 3. Funcionalidades

**Cuentas y roles**
- **Login** contra el backend propio, con 4 roles: Administrador, Instructor, Cliente e Invitado.
- **Registro** de cuenta nueva y **recuperación de contraseña**, con validación de campos y feedback visual.
- **Modo invitado** ("Explorar sin cuenta"): permite ver el catálogo sin crear cuenta, con funciones limitadas.
- **Gestión de usuarios** (solo rol Administrador): listar usuarios y cambiarles el rol.
- **Mi Perfil**: edición de nombre, correo (actualizado contra el backend real), rubro/negocio e intereses, con persistencia local.
- **Cerrar sesión**, que limpia el estado y vuelve al login.

**Catálogo y contenidos**
- **Catálogo** de contenidos propios (Panadería, Pastelería, Chocolatería) con filtro por categoría y pantalla de detalle.
- **Favoritos**: marcar/desmarcar, ver solo favoritos, persistencia local en el dispositivo.
- **Recetas de inspiración**: catálogo de recetas de postres consumido desde una API pública externa (TheMealDB), con imágenes cargadas de forma asíncrona (Coil) y buscador por nombre de receta — independiente del backend propio.

**Recursos nativos del dispositivo**
- **Foto de perfil** capturada con la cámara, con solicitud de permiso en tiempo de ejecución y manejo de los casos en que se rechaza o no hay cámara disponible.
- **Notificaciones locales** de contenido nuevo, con solicitud de permiso en tiempo de ejecución en Android 13+.

**Calidad**
- **Pruebas unitarias** en ambos lados:
  - Android: JUnit5 + Kotest + MockK + kotlinx-coroutines-test, cubriendo los 9 ViewModels y los 4 repositorios que hablan con una API (Login, Contenido, Usuarios, Recetas).
  - Backend: JUnit5 + Mockito, cubriendo `UsuarioService`, `CatalogoService` y `CatalogoController`.
- Evidencia de **herencia y polimorfismo** documentada en `docs/` (ver sección 7).

Más detalle de la arquitectura en [`docs/MMConecta_Documentacion_Tecnica_EP4.docx`](docs/MMConecta_Documentacion_Tecnica_EP4.docx) (documentación técnica original de EP4; las funcionalidades agregadas después se describen en este README).

## 4. Endpoints

### 4.1 Endpoints propios (backend Spring Boot — `MMConectaBackend/`)

URL base:
- Backend corriendo localmente: `http://localhost:8080`
- Desde el emulador de Android Studio: `http://10.0.2.2:8080/` (alias que usa el emulador para apuntar al computador anfitrión)

| Método | Ruta | Descripción |
|---|---|---|
| POST | `/api/usuarios/login` | `{ "username", "password" }` → `{ success, message, rol }` |
| POST | `/api/usuarios/registro` | `{ "username", "password", "email" }` → crea una cuenta con rol Cliente |
| POST | `/api/usuarios/recuperar` | `{ "username", "email", "nuevaPassword" }` → actualiza la contraseña si usuario y correo coinciden |
| PUT | `/api/usuarios/perfil` | `{ "username", "nuevoEmail" }` → actualiza el correo de la cuenta |
| GET | `/api/usuarios` | Lista todos los usuarios (sin contraseña) — solo para la pantalla de Gestión de usuarios |
| PUT | `/api/usuarios/{username}/rol` | `{ "rol" }` → cambia el rol de un usuario (solo Administrador) |
| GET | `/api/catalogo` | Lista todo el catálogo |
| GET | `/api/catalogo?categoria={categoria}` | Filtra por categoría (`Panaderia`, `Pasteleria`, `Chocolateria`) |
| GET | `/api/catalogo/{id}` | Detalle de un contenido por id |
| POST | `/api/catalogo` | Crea un contenido nuevo |
| PUT | `/api/catalogo/{id}` | Actualiza un contenido existente |
| DELETE | `/api/catalogo/{id}` | Elimina un contenido |

Usuario sembrado automáticamente la primera vez que corre el backend: **admin / admin123** (rol Administrador), para poder probar sin registrarse antes.

### 4.2 Endpoint externo (TheMealDB — API pública, independiente del backend propio)

| Método | Ruta | Descripción |
|---|---|---|
| GET | `https://www.themealdb.com/api/json/v1/1/filter.php?c=Dessert` | Lista recetas de postres |
| GET | `https://www.themealdb.com/api/json/v1/1/lookup.php?i={id}` | Detalle de una receta (instrucciones, imagen, categoría, origen) |
| GET | `https://www.themealdb.com/api/json/v1/1/search.php?s={nombre}` | Busca recetas por nombre, desde el buscador de la pantalla |

## 5. Pasos para ejecutar

### Backend (Spring Boot)

1. Abrir una terminal dentro de la carpeta `MMConectaBackend/`.
2. Ejecutar:
   ```
   mvn spring-boot:run
   ```
3. El servicio queda escuchando en `http://localhost:8080` (usa una base de datos H2 en archivo, en `MMConectaBackend/data/`, así que los datos persisten entre ejecuciones).

### App Android

1. Abrir la carpeta raíz del proyecto en Android Studio.
2. Esperar a que sincronice Gradle (la primera vez puede demorar).
3. Con el backend ya corriendo (paso anterior), ejecutar la app (▶ Run) sobre un emulador o un dispositivo físico (API 26+).
4. Iniciar sesión con **admin / admin123** (o registrar una cuenta nueva), navegar el catálogo, filtrar por categoría, marcar favoritos, editar el perfil, tomar una foto de perfil, probar las notificaciones locales y revisar "Recetas de inspiración".

### Pruebas unitarias

**Android** — desde Android Studio: clic derecho sobre `app/src/test/java/.../viewmodel` (o `.../repository`) → **Run Tests**, o desde terminal:
```
./gradlew test
```

**Backend** — desde `MMConectaBackend/`:
```
mvn test
```

## 6. Código fuente

```
MMConecta_Grupo11/
├── app/                        → App Android (Kotlin, Jetpack Compose, MVVM)
│   └── src/main/java/cl/grupo11/mmconecta/
│       ├── model/              → Modelos de datos (LearningContent, UserProfile)
│       ├── network/            → Clientes Retrofit y contratos de API (propia y TheMealDB)
│       ├── repository/         → Interfaces + implementaciones (local y remota)
│       ├── viewmodel/          → Lógica de pantalla (MVVM)
│       └── ui/                 → Pantallas Compose
│   └── src/test/java/...       → Pruebas unitarias (JUnit5/Kotest/MockK)
├── MMConectaBackend/            → Backend Spring Boot (Java, Maven)
│   └── src/main/java/cl/mmconecta/backend/
│       ├── model/               → Entidades JPA y DTOs
│       ├── repository/          → Interfaces Spring Data JPA
│       ├── service/             → Lógica de negocio
│       └── controller/          → Endpoints REST
│   └── src/test/java/...        → Pruebas unitarias (JUnit5/Mockito)
├── keystore/                    → Keystore de release y plantilla de configuración
└── docs/                        → Documentación técnica y capturas
```

Repositorio en GitHub: **https://github.com/franagomez/MMConecta**

## 7. Evidencia de commits

El historial completo de commits (por fecha y por archivo) queda disponible directamente en GitHub: **https://github.com/franagomez/MMConecta/commits/main**. Al ser un proyecto individual desde la EP4, todos los commits corresponden al mismo autor; el historial muestra la progresión real del trabajo (base MVVM → persistencia/recursos nativos → login y roles → API externa → pruebas unitarias → evidencia de POO).

Evidencia adicional de herencia y polimorfismo (pilares de POO) usados en el proyecto, con archivo y línea exactos, en `docs/` (o directamente en el código: `viewmodel/FormularioCuentaViewModel.kt`, `repository/*.kt`, `MMConectaBackend/.../UsuarioRepository.java`).

## 8. APK firmado y keystore

- Keystore de release: `keystore/mmconecta-release.jks` (no se sube el `.properties` real con las contraseñas — solo `keystore/keystore.properties.example` como plantilla; el archivo real está excluido por `.gitignore`).
- La configuración de firma (`signingConfigs`) está declarada en `app/build.gradle.kts`, cargando las credenciales desde `keystore/keystore.properties` en tiempo de build — así que el APK de release se puede regenerar de forma reproducible con `./gradlew assembleRelease` (o desde Android Studio: **Build → Generate Signed Bundle / APK**).
- APK de release firmado, ya con todos los cambios de la EFT (roles, gestión de usuarios, recetas externas, pruebas unitarias, evidencia de POO): `app/release/app-release.apk`.
