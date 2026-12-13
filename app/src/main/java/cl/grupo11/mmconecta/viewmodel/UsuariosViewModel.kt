package cl.grupo11.mmconecta.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import cl.grupo11.mmconecta.network.UsuarioResumenBody
import cl.grupo11.mmconecta.repository.UsuariosRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class UsuariosUiState(
    val usuarios: List<UsuarioResumenBody> = emptyList(),
    val cargando: Boolean = true,
    val mensaje: String? = null
)

class UsuariosViewModel(private val repository: UsuariosRepository) : ViewModel() {

    private val _uiState = MutableStateFlow(UsuariosUiState())
    val uiState: StateFlow<UsuariosUiState> = _uiState

    init {
        cargar()
    }

    fun cargar() {
        viewModelScope.launch {
            _uiState.update { it.copy(cargando = true, mensaje = null) }
            try {
                val usuarios = repository.listar()
                _uiState.update { it.copy(usuarios = usuarios, cargando = false) }
            } catch (error: Exception) {
                _uiState.update {
                    it.copy(
                        cargando = false,
                        mensaje = "No pudimos cargar los usuarios. Revisa que el backend esté corriendo y vuelto a iniciar."
                    )
                }
            }
        }
    }

    fun cambiarRol(username: String, nuevoRol: String) {
        viewModelScope.launch {
            val resultado = repository.cambiarRol(username, nuevoRol)
            _uiState.update { it.copy(mensaje = resultado.mensaje) }
            if (resultado.exitoso) cargar()
        }
    }
}
