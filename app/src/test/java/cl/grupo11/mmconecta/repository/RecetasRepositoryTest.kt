package cl.grupo11.mmconecta.repository

import cl.grupo11.mmconecta.network.MealApiService
import cl.grupo11.mmconecta.network.MealDetail
import cl.grupo11.mmconecta.network.MealDetailResponse
import cl.grupo11.mmconecta.network.MealListResponse
import cl.grupo11.mmconecta.network.MealSummary
import io.kotest.matchers.shouldBe
import io.mockk.coEvery
import io.mockk.mockk
import kotlinx.coroutines.test.runTest
import org.junit.jupiter.api.Test

/**
 * Pruebas unitarias de RetrofitRecetasRepository (EFT - IE3.1.3 / IE3.2.1):
 * consumo de la API externa pública TheMealDB.
 */
class RecetasRepositoryTest {

    @Test
    fun `listarPostres devuelve las recetas de la categoria Dessert`() = runTest {
        val api = mockk<MealApiService>()
        val recetas = listOf(MealSummary("1", "Apple Pie", "https://example.com/apple.jpg"))
        coEvery { api.filtrarPorCategoria("Dessert") } returns MealListResponse(recetas)

        val repository = RetrofitRecetasRepository(api)

        repository.listarPostres() shouldBe recetas
    }

    @Test
    fun `listarPostres devuelve lista vacia si la API no trae recetas`() = runTest {
        val api = mockk<MealApiService>()
        coEvery { api.filtrarPorCategoria("Dessert") } returns MealListResponse(null)

        val repository = RetrofitRecetasRepository(api)

        repository.listarPostres() shouldBe emptyList()
    }

    @Test
    fun `buscarDetalle devuelve el detalle de la receta`() = runTest {
        val api = mockk<MealApiService>()
        val detalle = MealDetail("1", "Apple Pie", "Instrucciones...", "https://example.com/apple.jpg", "Dessert", "American")
        coEvery { api.buscarDetalle("1") } returns MealDetailResponse(listOf(detalle))

        val repository = RetrofitRecetasRepository(api)

        repository.buscarDetalle("1") shouldBe detalle
    }

    @Test
    fun `buscarDetalle devuelve null si la API no encuentra la receta`() = runTest {
        val api = mockk<MealApiService>()
        coEvery { api.buscarDetalle("999") } returns MealDetailResponse(null)

        val repository = RetrofitRecetasRepository(api)

        repository.buscarDetalle("999") shouldBe null
    }

    @Test
    fun `buscarPorNombre devuelve las recetas que encuentra la API`() = runTest {
        val api = mockk<MealApiService>()
        val recetas = listOf(MealSummary("1", "Chocolate Cake", "https://example.com/choco.jpg"))
        coEvery { api.buscarPorNombre("Chocolate") } returns MealListResponse(recetas)

        val repository = RetrofitRecetasRepository(api)

        repository.buscarPorNombre("Chocolate") shouldBe recetas
    }

    @Test
    fun `buscarPorNombre devuelve lista vacia si no hay coincidencias`() = runTest {
        val api = mockk<MealApiService>()
        coEvery { api.buscarPorNombre("xyz123") } returns MealListResponse(null)

        val repository = RetrofitRecetasRepository(api)

        repository.buscarPorNombre("xyz123") shouldBe emptyList()
    }
}
