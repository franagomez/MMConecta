package cl.grupo11.mmconecta.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import cl.grupo11.mmconecta.network.MealDetail
import cl.grupo11.mmconecta.network.MealSummary
import cl.grupo11.mmconecta.repository.RecetasRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class RecetasUiState(
    val recetas: List<MealSummary> = emptyList(),
    val cargando: Boolean = true,
    val error: String? = null,
    val busqueda: String = "",
    val detalle: MealDetail? = null,
    val detalleCargando: Boolean = false,
    val detalleError: String? = null
)

/**
 * ViewModel para la pantalla "Recetas de inspiración", que consume la API
 * externa pública TheMealDB (pauta IE3.1.3). Solo muestra contenido de
 * inspiración: no toca el catálogo propio ni los favoritos.
 */
class RecetasViewModel(private val repository: RecetasRepository) : ViewModel() {

    private val _uiState = MutableStateFlow(RecetasUiState())
    val uiState: StateFlow<RecetasUiState> = _uiState

    init {
        cargar()
    }

    fun cargar() {
        viewModelScope.launch {
            _uiState.update { it.copy(cargando = true, error = null) }
            try {
                val recetas = repository.listarPostres()
                _uiState.update { it.copy(recetas = recetas, cargando = false) }
            } catch (e: Exception) {
                _uiState.update {
                    it.copy(
                        cargando = false,
                        error = "No pudimos cargar las recetas. Revisa tu conexión e intenta de nuevo."
                    )
                }
            }
        }
    }

    // Guarda lo que la persona va escribiendo en el buscador, sin disparar
    // la búsqueda todavía (eso lo hace buscar(), al tocar la lupa o Enter).
    fun cambiarBusqueda(texto: String) {
        _uiState.update { it.copy(busqueda = texto) }
    }

    // Busca recetas por nombre. Si el campo de búsqueda quedó vacío, vuelve
    // a mostrar el listado por defecto (postres) en vez de buscar "" en la API.
    fun buscar() {
        val termino = _uiState.value.busqueda.trim()
        if (termino.isBlank()) {
            cargar()
            return
        }
        viewModelScope.launch {
            _uiState.update { it.copy(cargando = true, error = null) }
            try {
                val resultados = repository.buscarPorNombre(termino)
                _uiState.update { it.copy(recetas = resultados, cargando = false) }
            } catch (e: Exception) {
                _uiState.update {
                    it.copy(
                        cargando = false,
                        error = "No pudimos buscar la receta. Revisa tu conexión e intenta de nuevo."
                    )
                }
            }
        }
    }

    // Repite la última acción que falló: si hay algo escrito en el buscador,
    // reintenta la búsqueda; si no, reintenta cargar el listado por defecto.
    fun reintentar() {
        if (_uiState.value.busqueda.isBlank()) cargar() else buscar()
    }

    fun verDetalle(id: String) {
        viewModelScope.launch {
            _uiState.update { it.copy(detalleCargando = true, detalleError = null) }
            try {
                val detalle = repository.buscarDetalle(id)
                _uiState.update { it.copy(detalle = detalle, detalleCargando = false) }
            } catch (e: Exception) {
                _uiState.update {
                    it.copy(detalleCargando = false, detalleError = "No pudimos cargar el detalle de la receta.")
                }
            }
        }
    }

    fun cerrarDetalle() {
        _uiState.update { it.copy(detalle = null, detalleError = null) }
    }
}
