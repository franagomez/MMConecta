package cl.grupo11.mmconecta.network

import retrofit2.http.GET
import retrofit2.http.Query

// Modelos que reflejan la forma del JSON que entrega TheMealDB.
// Son distintos de los modelos del propio backend (ApiService.kt) a propósito:
// esta es la API externa de la pauta, no nuestro microservicio.

data class MealSummary(
    val idMeal: String,
    val strMeal: String,
    val strMealThumb: String?
)

data class MealListResponse(
    val meals: List<MealSummary>?
)

data class MealDetail(
    val idMeal: String,
    val strMeal: String,
    val strInstructions: String?,
    val strMealThumb: String?,
    val strCategory: String?,
    val strArea: String?
)

data class MealDetailResponse(
    val meals: List<MealDetail>?
)

interface MealApiService {

    // Lista recetas de una categoría (usamos "Dessert", la que más se relaciona
    // con panadería/pastelería/chocolatería de nuestro propio catálogo).
    @GET("api/json/v1/1/filter.php")
    suspend fun filtrarPorCategoria(@Query("c") categoria: String): MealListResponse

    // Trae el detalle completo (instrucciones, imagen, etc.) de una receta por id.
    @GET("api/json/v1/1/lookup.php")
    suspend fun buscarDetalle(@Query("i") id: String): MealDetailResponse

    // Busca recetas por nombre (ej: "Chocolate"), sin importar la categoría.
    @GET("api/json/v1/1/search.php")
    suspend fun buscarPorNombre(@Query("s") nombre: String): MealListResponse
}
