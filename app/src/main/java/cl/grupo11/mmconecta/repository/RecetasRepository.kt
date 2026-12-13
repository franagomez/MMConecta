package cl.grupo11.mmconecta.repository

import cl.grupo11.mmconecta.network.MealApiClient
import cl.grupo11.mmconecta.network.MealApiService
import cl.grupo11.mmconecta.network.MealDetail
import cl.grupo11.mmconecta.network.MealSummary

interface RecetasRepository {
    suspend fun listarPostres(): List<MealSummary>
    suspend fun buscarDetalle(id: String): MealDetail?
    suspend fun buscarPorNombre(nombre: String): List<MealSummary>
}

/**
 * Implementación real: consume la API pública TheMealDB vía Retrofit.
 * Es independiente de nuestro propio backend (otro cliente, otra base URL),
 * tal como pide la pauta para la API externa.
 */
class RetrofitRecetasRepository(
    private val api: MealApiService = MealApiClient.api
) : RecetasRepository {

    override suspend fun listarPostres(): List<MealSummary> {
        return api.filtrarPorCategoria("Dessert").meals ?: emptyList()
    }

    override suspend fun buscarDetalle(id: String): MealDetail? {
        return api.buscarDetalle(id).meals?.firstOrNull()
    }

    override suspend fun buscarPorNombre(nombre: String): List<MealSummary> {
        return api.buscarPorNombre(nombre).meals ?: emptyList()
    }
}
