package cl.grupo11.mmconecta.viewmodel

import android.graphics.Bitmap
import cl.grupo11.mmconecta.repository.ProfilePhotoRepository
import io.kotest.matchers.shouldBe
import io.mockk.coEvery
import io.mockk.coVerify
import io.mockk.mockk
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.test.StandardTestDispatcher
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.runTest
import kotlinx.coroutines.test.setMain
import org.junit.jupiter.api.AfterEach
import org.junit.jupiter.api.BeforeEach
import org.junit.jupiter.api.Test

/**
 * Pruebas unitarias de ProfilePhotoViewModel (EFT - IE3.2.1), que respalda
 * la foto de perfil tomada con la cámara (uno de los recursos nativos).
 */
@OptIn(ExperimentalCoroutinesApi::class)
class ProfilePhotoViewModelTest {

    private val dispatcher = StandardTestDispatcher()

    @BeforeEach
    fun setUp() {
        Dispatchers.setMain(dispatcher)
    }

    @AfterEach
    fun tearDown() {
        Dispatchers.resetMain()
    }

    @Test
    fun `al iniciar carga la foto guardada`() = runTest {
        val repository = mockk<ProfilePhotoRepository>()
        val fotoGuardada = mockk<Bitmap>()
        coEvery { repository.load() } returns fotoGuardada

        val viewModel = ProfilePhotoViewModel(repository)
        dispatcher.scheduler.advanceUntilIdle()

        val state = viewModel.uiState.value
        state.busy shouldBe false
        state.photo shouldBe fotoGuardada
    }

    @Test
    fun `si falla la carga muestra mensaje de error`() = runTest {
        val repository = mockk<ProfilePhotoRepository>()
        coEvery { repository.load() } throws RuntimeException("sin acceso al archivo")

        val viewModel = ProfilePhotoViewModel(repository)
        dispatcher.scheduler.advanceUntilIdle()

        val state = viewModel.uiState.value
        state.busy shouldBe false
        state.isError shouldBe true
        state.message shouldBe "No pudimos cargar la imagen guardada."
    }

    @Test
    fun `cameraUnavailable muestra mensaje de error`() = runTest {
        val repository = mockk<ProfilePhotoRepository>()
        coEvery { repository.load() } returns null

        val viewModel = ProfilePhotoViewModel(repository)
        dispatcher.scheduler.advanceUntilIdle()

        viewModel.cameraUnavailable()

        val state = viewModel.uiState.value
        state.isError shouldBe true
        state.message shouldBe "No se pudo abrir la cámara. Comprueba que haya una aplicación de cámara disponible."
    }

    @Test
    fun `onCameraResult con foto nula conserva la anterior y avisa`() = runTest {
        val repository = mockk<ProfilePhotoRepository>()
        val fotoGuardada = mockk<Bitmap>()
        coEvery { repository.load() } returns fotoGuardada

        val viewModel = ProfilePhotoViewModel(repository)
        dispatcher.scheduler.advanceUntilIdle()

        viewModel.onCameraResult(null)

        val state = viewModel.uiState.value
        state.photo shouldBe fotoGuardada
        state.isError shouldBe false
        state.message shouldBe "No se recibió una imagen. Se conserva la anterior."
        coVerify(exactly = 0) { repository.save(any()) }
    }

    @Test
    fun `onCameraResult guarda la foto nueva`() = runTest {
        val repository = mockk<ProfilePhotoRepository>()
        val fotoNueva = mockk<Bitmap>()
        coEvery { repository.load() } returns null
        coEvery { repository.save(fotoNueva) } returns Unit

        val viewModel = ProfilePhotoViewModel(repository)
        dispatcher.scheduler.advanceUntilIdle()

        viewModel.onCameraResult(fotoNueva)
        dispatcher.scheduler.advanceUntilIdle()

        val state = viewModel.uiState.value
        state.photo shouldBe fotoNueva
        state.busy shouldBe false
        state.message shouldBe "Imagen guardada en este dispositivo."
        coVerify(exactly = 1) { repository.save(fotoNueva) }
    }

    @Test
    fun `si falla el guardado muestra error y conserva la foto anterior`() = runTest {
        val repository = mockk<ProfilePhotoRepository>()
        val fotoGuardada = mockk<Bitmap>()
        val fotoNueva = mockk<Bitmap>()
        coEvery { repository.load() } returns fotoGuardada
        coEvery { repository.save(fotoNueva) } throws RuntimeException("sin espacio")

        val viewModel = ProfilePhotoViewModel(repository)
        dispatcher.scheduler.advanceUntilIdle()

        viewModel.onCameraResult(fotoNueva)
        dispatcher.scheduler.advanceUntilIdle()

        val state = viewModel.uiState.value
        state.photo shouldBe fotoGuardada
        state.isError shouldBe true
        state.message shouldBe "No pudimos guardar la imagen. Se conserva la anterior; vuelve a intentarlo."
    }
}
