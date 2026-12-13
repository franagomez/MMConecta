package cl.grupo11.mmconecta.viewmodel

import androidx.lifecycle.viewModelScope
import cl.grupo11.mmconecta.repository.LoginRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class RegistroUiState(
    val username: String = "",
    val password: String = "",
    val email: String = "",
    val isLoading: Boolean = false,
    val errorMessage: String? = null,
    val registroExitoso: Boolean = false
)

// Hereda de FormularioCuentaViewModel (que a su vez hereda de ViewModel) en
// vez de heredar directo de ViewModel, para reusar usernameValido/
// passwordValida/emailValido sin repetir esa lógica aquí.
class RegistroViewModel(private val repository: LoginRepository) : FormularioCuentaViewModel() {

    private val _uiState = MutableStateFlow(RegistroUiState())
    val uiState: StateFlow<RegistroUiState> = _uiState

    fun changeUsername(value: String) {
        _uiState.update { it.copy(username = value, errorMessage = null) }
    }

    fun changePassword(value: String) {
        _uiState.update { it.copy(password = value, errorMessage = null) }
    }

    fun changeEmail(value: String) {
        _uiState.update { it.copy(email = value, errorMessage = null) }
    }

    fun registrar() {
        val current = _uiState.value
        if (!usernameValido(current.username) || !passwordValida(current.password) || !emailValido(current.email)) {
            _uiState.update { it.copy(errorMessage = "Completa usuario, contraseña (4+ caracteres) y correo") }
            return
        }
        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true, errorMessage = null) }
            val resultado = repository.registro(current.username, current.password, current.email)
            _uiState.update {
                if (resultado.exitoso) it.copy(isLoading = false, registroExitoso = true)
                else it.copy(isLoading = false, errorMessage = resultado.mensaje)
            }
        }
    }
}
