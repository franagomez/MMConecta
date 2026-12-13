package cl.grupo11.mmconecta

import android.Manifest
import android.os.Build
import android.os.Bundle
import android.content.ActivityNotFoundException
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import cl.grupo11.mmconecta.repository.LocalProfilePhotoRepository
import cl.grupo11.mmconecta.repository.SystemContentNotifier
import cl.grupo11.mmconecta.repository.RetrofitLoginRepository
import cl.grupo11.mmconecta.repository.RetrofitContentRepository
import cl.grupo11.mmconecta.repository.RetrofitRecetasRepository
import cl.grupo11.mmconecta.viewmodel.ProfilePhotoViewModel
import cl.grupo11.mmconecta.viewmodel.NotificationsViewModel
import cl.grupo11.mmconecta.viewmodel.LoginViewModel
import cl.grupo11.mmconecta.viewmodel.RegistroViewModel
import cl.grupo11.mmconecta.viewmodel.RecuperarViewModel
import cl.grupo11.mmconecta.viewmodel.UsuariosViewModel
import cl.grupo11.mmconecta.viewmodel.RecetasViewModel
import cl.grupo11.mmconecta.repository.RetrofitUsuariosRepository
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import cl.grupo11.mmconecta.repository.LocalProfileRepository
import cl.grupo11.mmconecta.repository.RoomFavoritesRepository
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.scaleOut
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.slideOutHorizontally
import androidx.compose.animation.togetherWith
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.material3.windowsizeclass.WindowWidthSizeClass
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.setValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.activity.compose.BackHandler
import cl.grupo11.mmconecta.ui.login.LoginScreen
import cl.grupo11.mmconecta.ui.registro.RegistroScreen
import cl.grupo11.mmconecta.ui.recuperar.RecuperarScreen
import cl.grupo11.mmconecta.ui.usuarios.UsuariosScreen
import cl.grupo11.mmconecta.ui.recetas.RecetasScreen
import cl.grupo11.mmconecta.ui.profile.ProfileScreen
import cl.grupo11.mmconecta.viewmodel.ProfileViewModel
import cl.grupo11.mmconecta.ui.detail.ContentDetailScreen
import cl.grupo11.mmconecta.ui.home.HomeScreen
import cl.grupo11.mmconecta.ui.utils.obtenerWindowSizeClass
import cl.grupo11.mmconecta.viewmodel.HomeViewModel
import cl.grupo11.mmconecta.ui.theme.MMConectaTheme

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            MMConectaTheme {
                val loginViewModel: LoginViewModel = viewModel(factory = viewModelFactory {
                    initializer { LoginViewModel(RetrofitLoginRepository()) }
                })
                val loginState by loginViewModel.uiState.collectAsStateWithLifecycle()

                if (!loginState.isLoggedIn) {
                    val registroViewModel: RegistroViewModel = viewModel(factory = viewModelFactory {
                        initializer { RegistroViewModel(RetrofitLoginRepository()) }
                    })
                    val recuperarViewModel: RecuperarViewModel = viewModel(factory = viewModelFactory {
                        initializer { RecuperarViewModel(RetrofitLoginRepository()) }
                    })
                    val registroState by registroViewModel.uiState.collectAsStateWithLifecycle()
                    val recuperarState by recuperarViewModel.uiState.collectAsStateWithLifecycle()
                    var pantallaAuth by rememberSaveable { mutableStateOf("login") }

                    // Cuando el registro o la recuperacion de contraseña terminan bien,
                    // volvemos a la pantalla de login para que inicien sesion con sus datos.
                    LaunchedEffect(registroState.registroExitoso) {
                        if (registroState.registroExitoso) pantallaAuth = "login"
                    }
                    LaunchedEffect(recuperarState.recuperacionExitosa) {
                        if (recuperarState.recuperacionExitosa) pantallaAuth = "login"
                    }

                    when (pantallaAuth) {
                        "registro" -> RegistroScreen(
                            state = registroState,
                            onUsernameChange = registroViewModel::changeUsername,
                            onPasswordChange = registroViewModel::changePassword,
                            onEmailChange = registroViewModel::changeEmail,
                            onRegistrarClick = registroViewModel::registrar,
                            onVolverClick = { pantallaAuth = "login" }
                        )
                        "recuperar" -> RecuperarScreen(
                            state = recuperarState,
                            onUsernameChange = recuperarViewModel::changeUsername,
                            onEmailChange = recuperarViewModel::changeEmail,
                            onNuevaPasswordChange = recuperarViewModel::changeNuevaPassword,
                            onRecuperarClick = recuperarViewModel::recuperar,
                            onVolverClick = { pantallaAuth = "login" }
                        )
                        else -> LoginScreen(
                            state = loginState,
                            onUsernameChange = loginViewModel::changeUsername,
                            onPasswordChange = loginViewModel::changePassword,
                            onLoginClick = loginViewModel::login,
                            onRegistroClick = { pantallaAuth = "registro" },
                            onRecuperarClick = { pantallaAuth = "recuperar" },
                            onInvitadoClick = loginViewModel::entrarComoInvitado
                        )
                    }
                } else {
                    // Solo Administrador e Instructor pueden crear, editar o eliminar
                    // contenido del catálogo; Cliente e Invitado solo pueden verlo.
                    val puedeGestionarCatalogo = loginState.rol == "ADMINISTRADOR" || loginState.rol == "INSTRUCTOR"
                    // Invitado explora sin cuenta, por eso no guarda favoritos (quedan
                    // asociados a una cuenta real).
                    val puedeGuardarFavoritos = loginState.rol != "INVITADO"
                    // Solo Administrador ve y gestiona la lista de usuarios y sus roles.
                    val puedeGestionarUsuarios = loginState.rol == "ADMINISTRADOR"
                    val usuariosViewModel: UsuariosViewModel = viewModel(factory = viewModelFactory {
                        initializer { UsuariosViewModel(RetrofitUsuariosRepository()) }
                    })
                    val usuariosState by usuariosViewModel.uiState.collectAsStateWithLifecycle()
                    // key = "home_<username>": sin esto, si se cierra sesión y se entra
                    // con OTRA cuenta en la misma ejecución de la app (sin matar el
                    // proceso), Compose reutiliza la MISMA instancia de HomeViewModel
                    // (con el username de la primera cuenta ya "quemado" adentro) en vez
                    // de crear una nueva — por eso los favoritos se veían mezclados entre
                    // cuentas aunque RoomFavoritesRepository ya filtraba por username.
                    val homeViewModel: HomeViewModel = viewModel(
                        key = "home_${loginState.username.ifBlank { "invitado" }}",
                        factory = viewModelFactory {
                            initializer {
                                HomeViewModel(
                                    RoomFavoritesRepository(
                                        applicationContext,
                                        username = loginState.username.ifBlank { "invitado" }
                                    ),
                                    RetrofitContentRepository()
                                )
                            }
                        }
                    )
                    // Nombre/negocio/intereses se guardan en este dispositivo, pero
                    // separados por cuenta (cada username tiene su propia preferencia).
                    // Mismo motivo del "key" que en homeViewModel: sin él, cambiar de
                    // cuenta sin reiniciar la app reutilizaba el ProfileViewModel de la
                    // cuenta anterior.
                    val profileViewModel: ProfileViewModel = viewModel(
                        key = "profile_${loginState.username.ifBlank { "invitado" }}",
                        factory = viewModelFactory {
                            initializer {
                                ProfileViewModel(
                                    repository = LocalProfileRepository(
                                        applicationContext,
                                        preferencesName = "profile_${loginState.username.ifBlank { "invitado" }}"
                                    ),
                                    username = loginState.username,
                                    loginRepository = RetrofitLoginRepository()
                                )
                            }
                        }
                    )
                    val photoViewModel: ProfilePhotoViewModel = viewModel(factory = viewModelFactory {
                        initializer { ProfilePhotoViewModel(LocalProfilePhotoRepository(filesDir)) }
                    })
                    val notificationsViewModel: NotificationsViewModel = viewModel(factory = viewModelFactory {
                        initializer { NotificationsViewModel(SystemContentNotifier(applicationContext)) }
                    })
                    // Recetas de inspiración: consume la API externa pública TheMealDB
                    // (pauta IE3.1.3), independiente del catálogo propio y sus microservicios.
                    val recetasViewModel: RecetasViewModel = viewModel(factory = viewModelFactory {
                        initializer { RecetasViewModel(RetrofitRecetasRepository()) }
                    })
                    val recetasState by recetasViewModel.uiState.collectAsStateWithLifecycle()
                    val photoState by photoViewModel.uiState.collectAsStateWithLifecycle()
                    val cameraLauncher = rememberLauncherForActivityResult(ActivityResultContracts.TakePicturePreview()) {
                        photoViewModel.onCameraResult(it)
                    }
                    val cameraPermissionLauncher = rememberLauncherForActivityResult(
                        ActivityResultContracts.RequestPermission()
                    ) { granted ->
                        if (granted) {
                            try {
                                cameraLauncher.launch(null)
                            } catch (error: ActivityNotFoundException) {
                                photoViewModel.cameraUnavailable()
                            } catch (error: SecurityException) {
                                photoViewModel.cameraUnavailable()
                            }
                        } else {
                            photoViewModel.cameraUnavailable()
                        }
                    }
                    val notificationPermissionLauncher = rememberLauncherForActivityResult(
                        ActivityResultContracts.RequestPermission()
                    ) { granted ->
                        if (granted) notificationsViewModel.sendTestNotification()
                        else notificationsViewModel.permissionDenied()
                    }
                    val notificationsState by notificationsViewModel.uiState.collectAsStateWithLifecycle()
                    val profileState by profileViewModel.uiState.collectAsStateWithLifecycle()
                    var showProfile by rememberSaveable { mutableStateOf(false) }
                    var showUsuarios by rememberSaveable { mutableStateOf(false) }
                    var showRecetas by rememberSaveable { mutableStateOf(false) }
                    val state by homeViewModel.uiState.collectAsStateWithLifecycle()
                    var selectedId by rememberSaveable { mutableStateOf<String?>(null) }
                    val selectedContent = state.allContents.find { it.id == selectedId }
                    val windowSizeClass = obtenerWindowSizeClass()
                    val isWideScreen = windowSizeClass.widthSizeClass != WindowWidthSizeClass.Compact
                    BackHandler(enabled = showProfile || showUsuarios || showRecetas || selectedContent != null) {
                        when {
                            showProfile -> showProfile = false
                            showUsuarios -> showUsuarios = false
                            showRecetas -> showRecetas = false
                            else -> selectedId = null
                        }
                    }
                    val currentScreen = when {
                        showProfile -> "profile"
                        showUsuarios -> "usuarios"
                        showRecetas -> "recetas"
                        selectedContent != null -> "detail"
                        else -> "home"
                    }
                    AnimatedContent(
                        targetState = currentScreen,
                        label = "screen-transition",
                        transitionSpec = {
                            (
                                scaleIn(
                                    initialScale = 0.9f,
                                    animationSpec = spring(
                                        dampingRatio = Spring.DampingRatioMediumBouncy,
                                        stiffness = Spring.StiffnessLow
                                    )
                                ) + fadeIn(animationSpec = tween(300)) +
                                    slideInHorizontally(animationSpec = tween(350)) { width -> width / 4 }
                            ) togetherWith (
                                scaleOut(
                                    targetScale = 1.06f,
                                    animationSpec = tween(220)
                                ) + fadeOut(animationSpec = tween(220)) +
                                    slideOutHorizontally(animationSpec = tween(250)) { width -> -width / 4 }
                            )
                        }
                    ) { screen ->
                        // Misma acción que usa el botón "Cerrar sesión" de HomeScreen: se
                        // reutiliza aquí para que Mi Perfil también pueda cerrar sesión.
                        val cerrarSesionYLimpiarNavegacion: () -> Unit = {
                            showProfile = false
                            showUsuarios = false
                            showRecetas = false
                            selectedId = null
                            loginViewModel.cerrarSesion()
                        }
                        when (screen) {
                            "profile" -> ProfileScreen(profileState, profileViewModel::changeName, profileViewModel::changeEmail,
                                profileViewModel::selectBusiness, profileViewModel::toggleInterest,
                                profileViewModel::save, onBack = { showProfile = false },
                                photoState = photoState,
                                onTakePhoto = {
                                    cameraPermissionLauncher.launch(Manifest.permission.CAMERA)
                                },
                                onCerrarSesion = cerrarSesionYLimpiarNavegacion)
                            "usuarios" -> UsuariosScreen(
                                state = usuariosState,
                                onBack = { showUsuarios = false },
                                onCambiarRol = usuariosViewModel::cambiarRol,
                                onReintentar = usuariosViewModel::cargar
                            )
                            "recetas" -> RecetasScreen(
                                state = recetasState,
                                onBack = { showRecetas = false },
                                onRecetaSelected = recetasViewModel::verDetalle,
                                onReintentar = recetasViewModel::reintentar,
                                onCerrarDetalle = recetasViewModel::cerrarDetalle,
                                onBusquedaChange = recetasViewModel::cambiarBusqueda,
                                onBuscar = recetasViewModel::buscar
                            )
                            "detail" -> selectedContent?.let { content ->
                                ContentDetailScreen(
                                    content,
                                    onBack = { selectedId = null },
                                    onUpdate = { actualizado -> homeViewModel.updateContent(actualizado) },
                                    onDelete = {
                                        homeViewModel.deleteContent(content.id)
                                        selectedId = null
                                    },
                                    puedeGestionarCatalogo = puedeGestionarCatalogo
                                )
                            }
                            else -> HomeScreen(state, homeViewModel::selectCategory,
                                onContentSelected = { selectedId = it }, onProfileSelected = { showProfile = true },
                                onFavoriteSelected = homeViewModel::toggleFavorite,
                                onFavoritesFilterChanged = homeViewModel::showFavorites,
                                onRetryFavorites = homeViewModel::loadFavorites,
                                onRetryContents = homeViewModel::retryContents,
                                notificationsState = notificationsState,
                                onSendNotification = {
                                    if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
                                        notificationPermissionLauncher.launch(Manifest.permission.POST_NOTIFICATIONS)
                                    } else {
                                        notificationsViewModel.sendTestNotification()
                                    }
                                },
                                onAddContent = homeViewModel::addContent,
                                puedeGestionarCatalogo = puedeGestionarCatalogo,
                                puedeGuardarFavoritos = puedeGuardarFavoritos,
                                puedeGestionarUsuarios = puedeGestionarUsuarios,
                                onUsuariosSelected = { showUsuarios = true },
                                onRecetasSelected = { showRecetas = true },
                                isWideScreen = isWideScreen)
                        }
                    }
                }
            }
        }
    }
}
