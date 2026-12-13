package cl.grupo11.mmconecta.network

import cl.grupo11.mmconecta.model.LearningContent
import retrofit2.Response
import retrofit2.http.Body
import retrofit2.http.DELETE
import retrofit2.http.GET
import retrofit2.http.POST
import retrofit2.http.PUT
import retrofit2.http.Path
import retrofit2.http.Query

data class LoginRequestBody(val username: String, val password: String)
data class LoginResponseBody(val success: Boolean, val message: String, val rol: String? = null)
data class RegistroRequestBody(val username: String, val password: String, val email: String)
data class RecuperarRequestBody(val username: String, val email: String, val nuevaPassword: String)
data class EditarPerfilRequestBody(val username: String, val nuevoEmail: String)
data class UsuarioResumenBody(val username: String, val email: String, val rol: String)
data class CambiarRolRequestBody(val rol: String)

/**
 * Contrato de la API REST del backend MMConecta (Spring Boot).
 * Los campos de LearningContent (id, title, description, category, steps)
 * coinciden exactamente con el JSON que entrega el backend, asi que Gson
 * puede mapearlo directo sin necesitar un DTO aparte.
 */
interface ApiService {

    @GET("api/catalogo")
    suspend fun getCatalogo(@Query("categoria") categoria: String? = null): List<LearningContent>

    @GET("api/catalogo/{id}")
    suspend fun getContenido(@Path("id") id: String): LearningContent

    @POST("api/usuarios/login")
    suspend fun login(@Body request: LoginRequestBody): LoginResponseBody

    @POST("api/usuarios/registro")
    suspend fun registro(@Body request: RegistroRequestBody): LoginResponseBody

    @POST("api/usuarios/recuperar")
    suspend fun recuperarPassword(@Body request: RecuperarRequestBody): LoginResponseBody

    @PUT("api/usuarios/perfil")
    suspend fun editarPerfil(@Body request: EditarPerfilRequestBody): LoginResponseBody

    // --- Gestion de usuarios (solo Administrador) ---

    @GET("api/usuarios")
    suspend fun listarUsuarios(): List<UsuarioResumenBody>

    @PUT("api/usuarios/{username}/rol")
    suspend fun cambiarRol(@Path("username") username: String, @Body request: CambiarRolRequestBody): LoginResponseBody

    // --- CRUD del catalogo ---

    @POST("api/catalogo")
    suspend fun crearContenido(@Body contenido: LearningContent): LearningContent  //cuando agrego algo a catalogo

    @PUT("api/catalogo/{id}")
    suspend fun actualizarContenido(@Path("id") id: String, @Body contenido: LearningContent): LearningContent

    @DELETE("api/catalogo/{id}")
    suspend fun eliminarContenido(@Path("id") id: String): Response<Unit>
}
