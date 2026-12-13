package cl.grupo11.mmconecta.viewmodel

import cl.grupo11.mmconecta.network.UsuarioResumenBody
import cl.grupo11.mmconecta.repository.ResultadoCuenta
import cl.grupo11.mmconecta.repository.UsuariosRepository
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
 * Pruebas unitarias de UsuariosViewModel (EFT - IE3.2.1), que respalda la
 * pantalla "Gestionar usuarios" (solo Administrador).
 */
@OptIn(ExperimentalCoroutinesApi::class)
class UsuariosViewModelTest {

    private val dispatcher = StandardTestDispatcher()

    private val sampleUsuarios = listOf(
        UsuarioResumenBody("admin", "admin@mail.com", "ADMINISTRADOR"),
        UsuarioResumenBody("francisca", "f@mail.com", "CLIENTE")
    )

    @BeforeEach
    fun setUp() {
        Dispatchers.setMain(dispatcher)
    }

    @AfterEach
    fun tearDown() {
        Dispatchers.resetMain()
    }

    @Test
    fun `al iniciar carga la lista de usuarios`() = runTest {
        val repository = mockk<UsuariosRepository>()
        coEvery { repository.listar() } returns sampleUsuarios

        val viewModel = UsuariosViewModel(repository)
        dispatcher.scheduler.advanceUntilIdle()

        val state = viewModel.uiState.value
        state.cargando shouldBe false
        state.usuarios shouldBe sampleUsuarios
        state.mensaje shouldBe null
    }

    @Test
    fun `si falla la carga muestra un mensaje de error`() = runTest {
        val repository = mockk<UsuariosRepository>()
        coEvery { repository.listar() } throws RuntimeException("sin conexión")

        val viewModel = UsuariosViewModel(repository)
        dispatcher.scheduler.advanceUntilIdle()

        val state = viewModel.uiState.value
        state.cargando shouldBe false
        state.usuarios shouldBe emptyList()
        state.mensaje shouldBe "No pudimos cargar los usuarios. Revisa que el backend esté corriendo y vuelto a iniciar."
    }

    @Test
    fun `cambiarRol exitoso vuelve a cargar la lista`() = runTest {
        val repository = mockk<UsuariosRepository>()
        coEvery { repository.listar() } returns sampleUsuarios
        coEvery { repository.cambiarRol("francisca", "INSTRUCTOR") } returns ResultadoCuenta(true, "Rol actualizado")

        val viewModel = UsuariosViewModel(repository)
        dispatcher.scheduler.advanceUntilIdle()

        viewModel.cambiarRol("francisca", "INSTRUCTOR")
        dispatcher.scheduler.advanceUntilIdle()

        // cargar() resetea el mensaje a null apenas empieza (para limpiar un
        // error previo) y la recarga exitosa no lo vuelve a escribir, asi que
        // termina en null; lo que importa es que la lista quedo actualizada.
        viewModel.uiState.value.mensaje shouldBe null
        viewModel.uiState.value.usuarios shouldBe sampleUsuarios
        coVerify(exactly = 1) { repository.cambiarRol("francisca", "INSTRUCTOR") }
        coVerify(exactly = 2) { repository.listar() }
    }

    @Test
    fun `cambiarRol fallido muestra el mensaje y no vuelve a cargar`() = runTest {
        val repository = mockk<UsuariosRepository>()
        coEvery { repository.listar() } returns sampleUsuarios
        coEvery { repository.cambiarRol("francisca", "ROL_INVALIDO") } returns
            ResultadoCuenta(false, "Rol inválido")

        val viewModel = UsuariosViewModel(repository)
        dispatcher.scheduler.advanceUntilIdle()

        viewModel.cambiarRol("francisca", "ROL_INVALIDO")
        dispatcher.scheduler.advanceUntilIdle()

        viewModel.uiState.value.mensaje shouldBe "Rol inválido"
        coVerify(exactly = 1) { repository.listar() }
    }
}
