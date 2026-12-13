package cl.grupo11.mmconecta.repository

import cl.grupo11.mmconecta.network.ApiClient
import cl.grupo11.mmconecta.network.ApiService
import cl.grupo11.mmconecta.network.EditarPerfilRequestBody
import cl.grupo11.mmconecta.network.LoginRequestBody
import cl.grupo11.mmconecta.network.LoginResponseBody
import cl.grupo11.mmconecta.network.RecuperarRequestBody
import cl.grupo11.mmconecta.network.RegistroRequestBody
import com.google.gson.Gson
import kotlinx.coroutines.delay
import retrofit2.HttpException

// Resultado generico de una operacion de cuenta (registro, recuperar, etc.):
// dice si salio bien y trae el mensaje para mostrarle a la persona.
data class ResultadoCuenta(val exitoso: Boolean, val mensaje: String)

// Resultado del login: si salio bien, y con que rol entro (Administrador,
// Vendedor, Cliente o Invitado). El rol es lo que despues decide si la
// pantalla muestra o esconde los botones de crear/editar/eliminar.
data class ResultadoLogin(val exitoso: Boolean, val rol: String? = null)

interface LoginRepository {
    suspend fun login(username: String, password: String): ResultadoLogin
    suspend fun registro(username: String, password: String, email: String): ResultadoCuenta
    suspend fun recuperarPassword(username: String, email: String, nuevaPassword: String): ResultadoCuenta
    suspend fun editarPerfil(username: String, nuevoEmail: String): ResultadoCuenta
}

/**
 * Validación local de login (sin backend). Se deja como respaldo por si el
 * backend no está disponible.
 */
class LocalLoginRepository : LoginRepository {
    override suspend fun login(username: String, password: String): ResultadoLogin {
        delay(600) // simula latencia de red
        val exitoso = username.isNotBlank() && password.length >= 4
        return ResultadoLogin(exitoso = exitoso, rol = if (exitoso) "CLIENTE" else null)
    }

    override suspend fun registro(username: String, password: String, email: String): ResultadoCuenta {
        delay(600)
        return ResultadoCuenta(true, "Cuenta creada (modo local)")
    }

    override suspend fun recuperarPassword(username: String, email: String, nuevaPassword: String): ResultadoCuenta {
        delay(600)
        return ResultadoCuenta(true, "Contraseña actualizada (modo local)")
    }

    override suspend fun editarPerfil(username: String, nuevoEmail: String): ResultadoCuenta {
        delay(600)
        return ResultadoCuenta(true, "Perfil actualizado (modo local)")
    }
}

/**
 * Valida las credenciales y gestiona la cuenta contra el backend Spring Boot
 * vía Retrofit. Si el backend no responde, se trata como fallo en vez de
 * crashear la app.
 */
class RetrofitLoginRepository(
    private val api: ApiService = ApiClient.api
) : LoginRepository {

    private val gson = Gson()

    override suspend fun login(username: String, password: String): ResultadoLogin {
        return try {
            val respuesta = api.login(LoginRequestBody(username, password))
            ResultadoLogin(exitoso = respuesta.success, rol = respuesta.rol)
        } catch (error: Exception) {
            ResultadoLogin(exitoso = false)
        }
    }

    override suspend fun registro(username: String, password: String, email: String): ResultadoCuenta {
        return try {
            val respuesta = api.registro(RegistroRequestBody(username, password, email))
            ResultadoCuenta(respuesta.success, respuesta.message)
        } catch (error: Exception) {
            ResultadoCuenta(false, mensajeDeError(error))
        }
    }

    override suspend fun recuperarPassword(username: String, email: String, nuevaPassword: String): ResultadoCuenta {
        return try {
            val respuesta = api.recuperarPassword(RecuperarRequestBody(username, email, nuevaPassword))
            ResultadoCuenta(respuesta.success, respuesta.message)
        } catch (error: Exception) {
            ResultadoCuenta(false, mensajeDeError(error))
        }
    }

    override suspend fun editarPerfil(username: String, nuevoEmail: String): ResultadoCuenta {
        return try {
            val respuesta = api.editarPerfil(EditarPerfilRequestBody(username, nuevoEmail))
            ResultadoCuenta(respuesta.success, respuesta.message)
        } catch (error: Exception) {
            ResultadoCuenta(false, mensajeDeError(error))
        }
    }

    // Cuando el backend responde con un error (ej: usuario ya existe), Retrofit
    // lo convierte en una excepcion HttpException que no trae el mensaje
    // directo; hay que sacarlo a mano del cuerpo de la respuesta de error.
    private fun mensajeDeError(error: Exception): String {
        if (error is HttpException) {
            val cuerpoError = error.response()?.errorBody()?.string()
            if (cuerpoError != null) {
                return try {
                    gson.fromJson(cuerpoError, LoginResponseBody::class.java).message
                } catch (parseError: Exception) {
                    "Ocurrio un error inesperado"
                }
            }
        }
        return "No pudimos conectar con el servidor"
    }
}
