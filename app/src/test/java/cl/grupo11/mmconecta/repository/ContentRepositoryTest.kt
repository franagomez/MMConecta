package cl.grupo11.mmconecta.repository

import cl.grupo11.mmconecta.model.LearningContent
import cl.grupo11.mmconecta.network.ApiService
import io.kotest.matchers.shouldBe
import io.mockk.coEvery
import io.mockk.coVerify
import io.mockk.mockk
import kotlinx.coroutines.test.runTest
import org.junit.jupiter.api.Test
import retrofit2.Response

/**
 * Pruebas unitarias de ContentRepository (EFT - IE3.2.1): el catálogo propio
 * (RetrofitContentRepository contra el backend, y el respaldo DemoContentRepository).
 */
class ContentRepositoryTest {

    private val contenido = LearningContent("1", "Introducción a las masas", "Panadería", "desc 1")

    @Test
    fun `getContents devuelve lo que entrega el backend`() = runTest {
        val api = mockk<ApiService>()
        coEvery { api.getCatalogo(null) } returns listOf(contenido)

        val repository = RetrofitContentRepository(api)

        repository.getContents() shouldBe listOf(contenido)
    }

    @Test
    fun `addContent reenvia el contenido al backend`() = runTest {
        val api = mockk<ApiService>()
        coEvery { api.crearContenido(contenido) } returns contenido

        val repository = RetrofitContentRepository(api)
        val resultado = repository.addContent(contenido)

        resultado shouldBe contenido
        coVerify(exactly = 1) { api.crearContenido(contenido) }
    }

    @Test
    fun `updateContent llama al backend con el id correcto`() = runTest {
        val api = mockk<ApiService>()
        val actualizado = contenido.copy(title = "Nuevo título")
        coEvery { api.actualizarContenido("1", actualizado) } returns actualizado

        val repository = RetrofitContentRepository(api)
        val resultado = repository.updateContent(actualizado)

        resultado shouldBe actualizado
        coVerify(exactly = 1) { api.actualizarContenido("1", actualizado) }
    }

    @Test
    fun `deleteContent llama al backend con el id`() = runTest {
        val api = mockk<ApiService>()
        coEvery { api.eliminarContenido("1") } returns mockk<Response<Unit>>()

        val repository = RetrofitContentRepository(api)
        repository.deleteContent("1")

        coVerify(exactly = 1) { api.eliminarContenido("1") }
    }

    @Test
    fun `DemoContentRepository agrega, actualiza y elimina en memoria`() = runTest {
        val repository = DemoContentRepository()
        val tamanoInicial = repository.getContents().size

        val nuevo = LearningContent("nuevo", "Receta de prueba", "Pastelería", "desc")
        repository.addContent(nuevo)
        repository.getContents().size shouldBe tamanoInicial + 1

        val actualizado = nuevo.copy(title = "Receta editada")
        repository.updateContent(actualizado)
        repository.getContents().first { it.id == "nuevo" }.title shouldBe "Receta editada"

        repository.deleteContent("nuevo")
        repository.getContents().size shouldBe tamanoInicial
    }
}
