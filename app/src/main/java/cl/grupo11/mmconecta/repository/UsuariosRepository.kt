package cl.grupo11.mmconecta.repository

import cl.grupo11.mmconecta.network.ApiClient
import cl.grupo11.mmconecta.network.ApiService
import cl.grupo11.mmconecta.network.CambiarRolRequestBody
import cl.grupo11.mmconecta.network.UsuarioResumenBody

interface UsuariosRepository {
    suspend fun listar(): List<UsuarioResumenBody>
    suspend fun cambiarRol(username: String, nuevoRol: String): ResultadoCuenta
}

/**
 * Lista y cambia el rol de los usuarios contra el backend. Solo lo usa la
 * pantalla de Gestión de usuarios, que a su vez solo ve el rol Administrador.
 */
class RetrofitUsuariosRepository(
    private val api: ApiService = ApiClient.api
) : UsuariosRepository {

    // Ojo: aqui NO se atrapa el error (a diferencia de login/registro/recuperar),
    // para que la pantalla pueda mostrar un mensaje si la carga falla, en vez
    // de quedar en blanco sin explicar nada.
    override suspend fun listar(): List<UsuarioResumenBody> {
        return api.listarUsuarios()
    }

    override suspend fun cambiarRol(username: String, nuevoRol: String): ResultadoCuenta {
        return try {
            val respuesta = api.cambiarRol(username, CambiarRolRequestBody(nuevoRol))
            ResultadoCuenta(respuesta.success, respuesta.message)
        } catch (error: Exception) {
            ResultadoCuenta(false, "No pudimos conectar con el servidor")
        }
    }
}
