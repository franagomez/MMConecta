package cl.grupo11.mmconecta.repository

import cl.grupo11.mmconecta.network.ApiService
import cl.grupo11.mmconecta.network.EditarPerfilRequestBody
import cl.grupo11.mmconecta.network.LoginRequestBody
import cl.grupo11.mmconecta.network.LoginResponseBody
import cl.grupo11.mmconecta.network.RecuperarRequestBody
import cl.grupo11.mmconecta.network.RegistroRequestBody
import io.kotest.matchers.shouldBe
import io.mockk.coEvery
import io.mockk.mockk
import kotlinx.coroutines.test.runTest
import org.junit.jupiter.api.Test

/**
 * Pruebas unitarias de RetrofitLoginRepository (EFT - IE3.2.1), mockeando
 * ApiService para no depender de un backend real.
 */
class LoginRepositoryTest {

    @Test
    fun `login exitoso devuelve el rol que entrega el backend`() = runTest {
        val api = mockk<ApiService>()
        coEvery { api.login(LoginRequestBody("admin", "admin123")) } returns
            LoginResponseBody(success = true, message = "ok", rol = "ADMINISTRADOR")

        val repository = RetrofitLoginRepository(api)
        val resultado = repository.login("admin", "admin123")

        resultado.exitoso shouldBe true
        resultado.rol shouldBe "ADMINISTRADOR"
    }

    @Test
    fun `login con credenciales incorrectas devuelve exitoso en false`() = runTest {
        val api = mockk<ApiService>()
        coEvery { api.login(any()) } returns LoginResponseBody(success = false, message = "mal", rol = null)

        val repository = RetrofitLoginRepository(api)
        val resultado = repository.login("admin", "incorrecta")

        resultado.exitoso shouldBe false
        resultado.rol shouldBe null
    }

    @Test
    fun `si el backend no responde el login no lanza excepcion`() = runTest {
        val api = mockk<ApiService>()
        coEvery { api.login(any()) } throws RuntimeException("sin conexión")

        val repository = RetrofitLoginRepository(api)
        val resultado = repository.login("admin", "admin123")

        resultado.exitoso shouldBe false
    }

    @Test
    fun `registro exitoso devuelve el mensaje del backend`() = runTest {
        val api = mockk<ApiService>()
        coEvery { api.registro(RegistroRequestBody("francisca", "1234", "f@mail.com")) } returns
            LoginResponseBody(success = true, message = "Cuenta creada")

        val repository = RetrofitLoginRepository(api)
        val resultado = repository.registro("francisca", "1234", "f@mail.com")

        resultado.exitoso shouldBe true
        resultado.mensaje shouldBe "Cuenta creada"
    }

    @Test
    fun `si el backend no responde el registro devuelve un mensaje generico`() = runTest {
        val api = mockk<ApiService>()
        coEvery { api.registro(any()) } throws RuntimeException("sin conexión")

        val repository = RetrofitLoginRepository(api)
        val resultado = repository.registro("francisca", "1234", "f@mail.com")

        resultado.exitoso shouldBe false
        resultado.mensaje shouldBe "No pudimos conectar con el servidor"
    }

    @Test
    fun `recuperarPassword exitoso devuelve el mensaje del backend`() = runTest {
        val api = mockk<ApiService>()
        coEvery { api.recuperarPassword(RecuperarRequestBody("francisca", "f@mail.com", "nueva1234")) } returns
            LoginResponseBody(success = true, message = "Contraseña actualizada")

        val repository = RetrofitLoginRepository(api)
        val resultado = repository.recuperarPassword("francisca", "f@mail.com", "nueva1234")

        resultado.exitoso shouldBe true
        resultado.mensaje shouldBe "Contraseña actualizada"
    }

    @Test
    fun `editarPerfil exitoso devuelve el mensaje del backend`() = runTest {
        val api = mockk<ApiService>()
        coEvery { api.editarPerfil(EditarPerfilRequestBody("francisca", "nueva@mail.com")) } returns
            LoginResponseBody(success = true, message = "Correo actualizado")

        val repository = RetrofitLoginRepository(api)
        val resultado = repository.editarPerfil("francisca", "nueva@mail.com")

        resultado.exitoso shouldBe true
        resultado.mensaje shouldBe "Correo actualizado"
    }
}
