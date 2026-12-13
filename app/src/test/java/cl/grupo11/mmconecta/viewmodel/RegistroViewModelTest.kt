package cl.grupo11.mmconecta.viewmodel

import cl.grupo11.mmconecta.repository.LoginRepository
import cl.grupo11.mmconecta.repository.ResultadoCuenta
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
 * Pruebas unitarias de RegistroViewModel (EFT - IE3.2.1).
 */
@OptIn(ExperimentalCoroutinesApi::class)
class RegistroViewModelTest {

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
    fun `registro exitoso deja registroExitoso en true`() = runTest {
        val repository = mockk<LoginRepository>()
        coEvery { repository.registro("francisca", "1234", "f@mail.com") } returns
            ResultadoCuenta(true, "Cuenta creada")

        val viewModel = RegistroViewModel(repository)
        viewModel.changeUsername("francisca")
        viewModel.changePassword("1234")
        viewModel.changeEmail("f@mail.com")
        viewModel.registrar()
        dispatcher.scheduler.advanceUntilIdle()

        val state = viewModel.uiState.value
        state.registroExitoso shouldBe true
        state.isLoading shouldBe false
        state.errorMessage shouldBe null
    }

    @Test
    fun `registro fallido muestra el mensaje del repositorio`() = runTest {
        val repository = mockk<LoginRepository>()
        coEvery { repository.registro(any(), any(), any()) } returns
            ResultadoCuenta(false, "El usuario ya existe")

        val viewModel = RegistroViewModel(repository)
        viewModel.changeUsername("francisca")
        viewModel.changePassword("1234")
        viewModel.changeEmail("f@mail.com")
        viewModel.registrar()
        dispatcher.scheduler.advanceUntilIdle()

        val state = viewModel.uiState.value
        state.registroExitoso shouldBe false
        state.errorMessage shouldBe "El usuario ya existe"
    }

    @Test
    fun `contrasena muy corta no llama al repositorio`() = runTest {
        val repository = mockk<LoginRepository>()

        val viewModel = RegistroViewModel(repository)
        viewModel.changeUsername("francisca")
        viewModel.changePassword("123")
        viewModel.changeEmail("f@mail.com")
        viewModel.registrar()
        dispatcher.scheduler.advanceUntilIdle()

        viewModel.uiState.value.errorMessage shouldBe "Completa usuario, contraseña (4+ caracteres) y correo"
        coVerify(exactly = 0) { repository.registro(any(), any(), any()) }
    }
}
