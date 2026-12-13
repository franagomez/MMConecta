package cl.grupo11.mmconecta.viewmodel

import cl.grupo11.mmconecta.network.MealDetail
import cl.grupo11.mmconecta.network.MealSummary
import cl.grupo11.mmconecta.repository.RecetasRepository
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
 * Pruebas unitarias de RecetasViewModel (EFT - IE3.2.1), que respalda
 * "Recetas de inspiración" (consumo de la API externa TheMealDB, IE3.1.3).
 */
@OptIn(ExperimentalCoroutinesApi::class)
class RecetasViewModelTest {

    private val dispatcher = StandardTestDispatcher()

    private val sampleRecetas = listOf(
        MealSummary("1", "Apple Pie", "https://example.com/apple.jpg"),
        MealSummary("2", "Chocolate Cake", "https://example.com/choco.jpg")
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
    fun `al iniciar carga la lista de recetas`() = runTest {
        val repository = mockk<RecetasRepository>()
        coEvery { repository.listarPostres() } returns sampleRecetas

        val viewModel = RecetasViewModel(repository)
        dispatcher.scheduler.advanceUntilIdle()

        val state = viewModel.uiState.value
        state.cargando shouldBe false
        state.recetas shouldBe sampleRecetas
        state.error shouldBe null
    }

    @Test
    fun `si falla la carga muestra un mensaje de error`() = runTest {
        val repository = mockk<RecetasRepository>()
        coEvery { repository.listarPostres() } throws RuntimeException("sin conexión")

        val viewModel = RecetasViewModel(repository)
        dispatcher.scheduler.advanceUntilIdle()

        val state = viewModel.uiState.value
        state.cargando shouldBe false
        state.recetas shouldBe emptyList()
        state.error shouldBe "No pudimos cargar las recetas. Revisa tu conexión e intenta de nuevo."
    }

    @Test
    fun `verDetalle carga el detalle de una receta`() = runTest {
        val repository = mockk<RecetasRepository>()
        val detalle = MealDetail("1", "Apple Pie", "Instrucciones...", "https://example.com/apple.jpg", "Dessert", "American")
        coEvery { repository.listarPostres() } returns sampleRecetas
        coEvery { repository.buscarDetalle("1") } returns detalle

        val viewModel = RecetasViewModel(repository)
        dispatcher.scheduler.advanceUntilIdle()

        viewModel.verDetalle("1")
        dispatcher.scheduler.advanceUntilIdle()

        val state = viewModel.uiState.value
        state.detalle shouldBe detalle
        state.detalleCargando shouldBe false
    }

    @Test
    fun `si falla el detalle muestra un mensaje de error`() = runTest {
        val repository = mockk<RecetasRepository>()
        coEvery { repository.listarPostres() } returns sampleRecetas
        coEvery { repository.buscarDetalle("1") } throws RuntimeException("sin conexión")

        val viewModel = RecetasViewModel(repository)
        dispatcher.scheduler.advanceUntilIdle()

        viewModel.verDetalle("1")
        dispatcher.scheduler.advanceUntilIdle()

        val state = viewModel.uiState.value
        state.detalle shouldBe null
        state.detalleError shouldBe "No pudimos cargar el detalle de la receta."
    }

    @Test
    fun `buscar con un termino no vacio muestra los resultados de la busqueda`() = runTest {
        val repository = mockk<RecetasRepository>()
        val resultados = listOf(MealSummary("3", "Chocolate Cake", "https://example.com/choco.jpg"))
        coEvery { repository.listarPostres() } returns sampleRecetas
        coEvery { repository.buscarPorNombre("Chocolate") } returns resultados

        val viewModel = RecetasViewModel(repository)
        dispatcher.scheduler.advanceUntilIdle()

        viewModel.cambiarBusqueda("Chocolate")
        viewModel.buscar()
        dispatcher.scheduler.advanceUntilIdle()

        val state = viewModel.uiState.value
        state.recetas shouldBe resultados
        state.cargando shouldBe false
        state.error shouldBe null
    }

    @Test
    fun `buscar con el campo vacio vuelve a cargar el listado por defecto`() = runTest {
        val repository = mockk<RecetasRepository>()
        coEvery { repository.listarPostres() } returns sampleRecetas

        val viewModel = RecetasViewModel(repository)
        dispatcher.scheduler.advanceUntilIdle()

        viewModel.cambiarBusqueda("   ")
        viewModel.buscar()
        dispatcher.scheduler.advanceUntilIdle()

        viewModel.uiState.value.recetas shouldBe sampleRecetas
        coVerify(exactly = 0) { repository.buscarPorNombre(any()) }
    }

    @Test
    fun `si falla la busqueda muestra un mensaje de error`() = runTest {
        val repository = mockk<RecetasRepository>()
        coEvery { repository.listarPostres() } returns sampleRecetas
        coEvery { repository.buscarPorNombre("Chocolate") } throws RuntimeException("sin conexión")

        val viewModel = RecetasViewModel(repository)
        dispatcher.scheduler.advanceUntilIdle()

        viewModel.cambiarBusqueda("Chocolate")
        viewModel.buscar()
        dispatcher.scheduler.advanceUntilIdle()

        val state = viewModel.uiState.value
        state.cargando shouldBe false
        state.error shouldBe "No pudimos buscar la receta. Revisa tu conexión e intenta de nuevo."
    }

    @Test
    fun `reintentar vuelve a buscar si hay un termino escrito`() = runTest {
        val repository = mockk<RecetasRepository>()
        val resultados = listOf(MealSummary("3", "Chocolate Cake", "https://example.com/choco.jpg"))
        coEvery { repository.listarPostres() } returns sampleRecetas
        coEvery { repository.buscarPorNombre("Chocolate") } returns resultados

        val viewModel = RecetasViewModel(repository)
        dispatcher.scheduler.advanceUntilIdle()
        viewModel.cambiarBusqueda("Chocolate")

        viewModel.reintentar()
        dispatcher.scheduler.advanceUntilIdle()

        viewModel.uiState.value.recetas shouldBe resultados
        coVerify(exactly = 1) { repository.buscarPorNombre("Chocolate") }
    }

    @Test
    fun `cerrarDetalle limpia el detalle mostrado`() = runTest {
        val repository = mockk<RecetasRepository>()
        val detalle = MealDetail("1", "Apple Pie", "Instrucciones...", "https://example.com/apple.jpg", "Dessert", "American")
        coEvery { repository.listarPostres() } returns sampleRecetas
        coEvery { repository.buscarDetalle("1") } returns detalle

        val viewModel = RecetasViewModel(repository)
        dispatcher.scheduler.advanceUntilIdle()
        viewModel.verDetalle("1")
        dispatcher.scheduler.advanceUntilIdle()

        viewModel.cerrarDetalle()

        viewModel.uiState.value.detalle shouldBe null
    }
}
