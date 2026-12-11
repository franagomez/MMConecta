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
import cl.grupo11.mmconecta.viewmodel.ProfilePhotoViewModel
import cl.grupo11.mmconecta.viewmodel.NotificationsViewModel
import cl.grupo11.mmconecta.viewmodel.LoginViewModel
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import cl.grupo11.mmconecta.repository.LocalProfileRepository
import cl.grupo11.mmconecta.repository.LocalFavoritesRepository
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
import androidx.compose.runtime.getValue
import androidx.compose.runtime.setValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.activity.compose.BackHandler
import cl.grupo11.mmconecta.ui.login.LoginScreen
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
                    LoginScreen(
                        state = loginState,
                        onUsernameChange = loginViewModel::changeUsername,
                        onPasswordChange = loginViewModel::changePassword,
                        onLoginClick = loginViewModel::login
                    )
                } else {
                    val homeViewModel: HomeViewModel = viewModel(factory = viewModelFactory {
                        initializer { HomeViewModel(LocalFavoritesRepository(applicationContext), RetrofitContentRepository()) }
                    })
                    val profileViewModel: ProfileViewModel = viewModel(factory = viewModelFactory {
                        initializer { ProfileViewModel(LocalProfileRepository(applicationContext)) }
                    })
                    val photoViewModel: ProfilePhotoViewModel = viewModel(factory = viewModelFactory {
                        initializer { ProfilePhotoViewModel(LocalProfilePhotoRepository(filesDir)) }
                    })
                    val notificationsViewModel: NotificationsViewModel = viewModel(factory = viewModelFactory {
                        initializer { NotificationsViewModel(SystemContentNotifier(applicationContext)) }
                    })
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
                    val state by homeViewModel.uiState.collectAsStateWithLifecycle()
                    var selectedId by rememberSaveable { mutableStateOf<String?>(null) }
                    val selectedContent = state.allContents.find { it.id == selectedId }
                    val windowSizeClass = obtenerWindowSizeClass()
                    val isWideScreen = windowSizeClass.widthSizeClass != WindowWidthSizeClass.Compact
                    BackHandler(enabled = showProfile || selectedContent != null) {
                        if (showProfile) showProfile = false else selectedId = null
                    }
                    val currentScreen = when {
                        showProfile -> "profile"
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
                        when (screen) {
                            "profile" -> ProfileScreen(profileState, profileViewModel::changeName, profileViewModel::changeEmail,
                                profileViewModel::selectBusiness, profileViewModel::toggleInterest,
                                profileViewModel::save, onBack = { showProfile = false },
                                photoState = photoState,
                                onTakePhoto = {
                                    cameraPermissionLauncher.launch(Manifest.permission.CAMERA)
                                })
                            "detail" -> selectedContent?.let { content ->
                                ContentDetailScreen(
                                    content,
                                    onBack = { selectedId = null },
                                    onUpdate = { actualizado -> homeViewModel.updateContent(actualizado) },
                                    onDelete = {
                                        homeViewModel.deleteContent(content.id)
                                        selectedId = null
                                    }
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
                                isWideScreen = isWideScreen)
                        }
                    }
                }
            }
        }
    }
}
