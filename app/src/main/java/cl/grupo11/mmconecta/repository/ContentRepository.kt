package cl.grupo11.mmconecta.repository

import cl.grupo11.mmconecta.model.LearningContent
import cl.grupo11.mmconecta.network.ApiClient
import cl.grupo11.mmconecta.network.ApiService

interface ContentRepository {
    suspend fun getContents(): List<LearningContent>
    suspend fun addContent(content: LearningContent): LearningContent
    suspend fun updateContent(content: LearningContent): LearningContent
    suspend fun deleteContent(id: String)
}

/**
 * Datos ficticios en memoria, usados como respaldo si el backend no esta
 * disponible .
 */
class DemoContentRepository : ContentRepository {
    private val demoContents = mutableListOf(
        LearningContent("1", "Primeros pasos en chocolatería", "Chocolatería",
            "Conoce técnicas básicas para comenzar a trabajar con chocolate.",
            listOf("Identifica el tipo de chocolate y revisa las instrucciones del fabricante.", "Prepara utensilios limpios y secos antes de comenzar.", "Registra el resultado de una prueba pequeña para comparar textura y acabado.")),
        LearningContent("2", "Ideas para tu vitrina", "Pastelería",
            "Explora ideas de presentación para tu emprendimiento.",
            listOf("Selecciona una familia de productos para destacar.", "Distribuye las piezas dejando espacio para reconocer cada producto.", "Prepara etiquetas legibles con nombre y precio para una vitrina de demostración.")),
        LearningContent("3", "Introducción a las masas", "Panadería",
            "Descubre conceptos básicos para preparar tus primeras masas.",
            listOf("Lee la receta completa y organiza los ingredientes.", "Pesa cada ingrediente y registra las cantidades utilizadas.", "Sigue los tiempos de la receta y anota los cambios para una próxima prueba."))
    )

    override suspend fun getContents() = demoContents.toList()

    override suspend fun addContent(content: LearningContent): LearningContent {
        demoContents.add(content)
        return content
    }

    override suspend fun updateContent(content: LearningContent): LearningContent {
        val index = demoContents.indexOfFirst { it.id == content.id }
        if (index >= 0) demoContents[index] = content
        return content
    }

    override suspend fun deleteContent(id: String) {
        demoContents.removeAll { it.id == id }
    }
}

/**
 * consume el catalogo desde el backend
 * Spring Boot vía Retrofit. Reemplaza a DemoContentRepository sin que el
 * HomeViewModel necesite cambiar (misma interfaz ContentRepository).
 */
class RetrofitContentRepository(
    private val api: ApiService = ApiClient.api
) : ContentRepository {
    override suspend fun getContents(): List<LearningContent> = api.getCatalogo()

    override suspend fun addContent(content: LearningContent): LearningContent = api.crearContenido(content)// solo reenvía el contenido a ApiService, que manda el POST al backend

    override suspend fun updateContent(content: LearningContent): LearningContent =
        api.actualizarContenido(content.id, content)

    override suspend fun deleteContent(id: String) {
        api.eliminarContenido(id)
    }
}
