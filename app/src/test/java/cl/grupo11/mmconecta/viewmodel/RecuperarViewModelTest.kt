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
 * Pruebas unitarias de RecuperarViewModel (EFT - IE3.2.1).
 */
@OptIn(ExperimentalCoroutinesApi::class)
class RecuperarViewModelTest {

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
    fun `recuperacion exitosa deja recuperacionExitosa en true`() = runTest {
        val repository = mockk<LoginRepository>()
        coEvery { repository.recuperarPassword("francisca", "f@mail.com", "nueva1234") } returns
            ResultadoCuenta(true, "Contraseña actualizada")

        val viewModel = RecuperarViewModel(repository)
        viewModel.changeUsername("francisca")
        viewModel.changeEmail("f@mail.com")
        viewModel.changeNuevaPassword("nueva1234")
        viewModel.recuperar()
        dispatcher.scheduler.advanceUntilIdle()

        val state = viewModel.uiState.value
        state.recuperacionExitosa shouldBe true
        state.errorMessage shouldBe null
    }

    @Test
    fun `recuperacion fallida muestra el mensaje del repositorio`() = runTest {
        val repository = mockk<LoginRepository>()
        coEvery { repository.recuperarPassword(any(), any(), any()) } returns
            ResultadoCuenta(false, "Usuario y correo no coinciden")

        val viewModel = RecuperarViewModel(repository)
        viewModel.changeUsername("francisca")
        viewModel.changeEmail("otro@mail.com")
        viewModel.changeNuevaPassword("nueva1234")
        viewModel.recuperar()
        dispatcher.scheduler.advanceUntilIdle()

        viewModel.uiState.value.recuperacionExitosa shouldBe false
        viewModel.uiState.value.errorMessage shouldBe "Usuario y correo no coinciden"
    }

    @Test
    fun `campos incompletos no llaman al repositorio`() = runTest {
        val repository = mockk<LoginRepository>()

        val viewModel = RecuperarViewModel(repository)
        viewModel.changeUsername("francisca")
        viewModel.recuperar()
        dispatcher.scheduler.advanceUntilIdle()

        viewModel.uiState.value.errorMessage shouldBe "Completa usuario, correo y una contraseña nueva (4+ caracteres)"
        coVerify(exactly = 0) { repository.recuperarPassword(any(), any(), any()) }
    }
}
