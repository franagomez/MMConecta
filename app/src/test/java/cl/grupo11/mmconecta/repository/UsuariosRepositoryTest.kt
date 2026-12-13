package cl.grupo11.mmconecta.repository

import cl.grupo11.mmconecta.network.ApiService
import cl.grupo11.mmconecta.network.CambiarRolRequestBody
import cl.grupo11.mmconecta.network.LoginResponseBody
import cl.grupo11.mmconecta.network.UsuarioResumenBody
import io.kotest.assertions.throwables.shouldThrow
import io.kotest.matchers.shouldBe
import io.mockk.coEvery
import io.mockk.mockk
import kotlinx.coroutines.test.runTest
import org.junit.jupiter.api.Test

/**
 * Pruebas unitarias de RetrofitUsuariosRepository (EFT - IE3.2.1), que
 * respalda la pantalla "Gestionar usuarios" (solo Administrador).
 */
class UsuariosRepositoryTest {

    @Test
    fun `listar devuelve los usuarios del backend`() = runTest {
        val api = mockk<ApiService>()
        val usuarios = listOf(UsuarioResumenBody("admin", "admin@mail.com", "ADMINISTRADOR"))
        coEvery { api.listarUsuarios() } returns usuarios

        val repository = RetrofitUsuariosRepository(api)

        repository.listar() shouldBe usuarios
    }

    @Test
    fun `listar propaga el error para que la pantalla lo muestre`() = runTest {
        val api = mockk<ApiService>()
        coEvery { api.listarUsuarios() } throws RuntimeException("sin conexión")

        val repository = RetrofitUsuariosRepository(api)

        shouldThrow<RuntimeException> { repository.listar() }
    }

    @Test
    fun `cambiarRol exitoso devuelve el mensaje del backend`() = runTest {
        val api = mockk<ApiService>()
        coEvery { api.cambiarRol("francisca", CambiarRolRequestBody("INSTRUCTOR")) } returns
            LoginResponseBody(success = true, message = "Rol actualizado")

        val repository = RetrofitUsuariosRepository(api)
        val resultado = repository.cambiarRol("francisca", "INSTRUCTOR")

        resultado.exitoso shouldBe true
        resultado.mensaje shouldBe "Rol actualizado"
    }

    @Test
    fun `si el backend no responde cambiarRol devuelve un mensaje generico`() = runTest {
        val api = mockk<ApiService>()
        coEvery { api.cambiarRol(any(), any()) } throws RuntimeException("sin conexión")

        val repository = RetrofitUsuariosRepository(api)
        val resultado = repository.cambiarRol("francisca", "INSTRUCTOR")

        resultado.exitoso shouldBe false
        resultado.mensaje shouldBe "No pudimos conectar con el servidor"
    }
}
