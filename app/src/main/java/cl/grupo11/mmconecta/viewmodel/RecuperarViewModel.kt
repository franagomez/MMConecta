package cl.grupo11.mmconecta.viewmodel

import androidx.lifecycle.viewModelScope
import cl.grupo11.mmconecta.repository.LoginRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class RecuperarUiState(
    val username: String = "",
    val email: String = "",
    val nuevaPassword: String = "",
    val isLoading: Boolean = false,
    val errorMessage: String? = null,
    val recuperacionExitosa: Boolean = false
)

// Igual que RegistroViewModel, hereda de FormularioCuentaViewModel en vez de
// ViewModel directo, para reusar las validaciones comunes.
class RecuperarViewModel(private val repository: LoginRepository) : FormularioCuentaViewModel() {

    private val _uiState = MutableStateFlow(RecuperarUiState())
    val uiState: StateFlow<RecuperarUiState> = _uiState

    fun changeUsername(value: String) {
        _uiState.update { it.copy(username = value, errorMessage = null) }
    }

    fun changeEmail(value: String) {
        _uiState.update { it.copy(email = value, errorMessage = null) }
    }

    fun changeNuevaPassword(value: String) {
        _uiState.update { it.copy(nuevaPassword = value, errorMessage = null) }
    }

    // Sobrescribe (override) la validación de correo heredada: aquí sí se
    // exige que tenga "@", porque para recuperar la contraseña es más
    // importante estar seguras de que el correo tiene forma de correo.
    // El formulario de registro (RegistroViewModel) se queda con la validación
    // por defecto (solo "no vacío"). Mismo método heredado, comportamiento
    // distinto en cada subclase: eso es polimorfismo.
    override fun emailValido(email: String): Boolean = email.isNotBlank() && email.contains("@")

    fun recuperar() {
        val current = _uiState.value
        if (!usernameValido(current.username) || !emailValido(current.email) || !passwordValida(current.nuevaPassword)) {
            _uiState.update { it.copy(errorMessage = "Completa usuario, correo y una contraseña nueva (4+ caracteres)") }
            return
        }
        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true, errorMessage = null) }
            val resultado = repository.recuperarPassword(current.username, current.email, current.nuevaPassword)
            _uiState.update {
                if (resultado.exitoso) it.copy(isLoading = false, recuperacionExitosa = true)
                else it.copy(isLoading = false, errorMessage = resultado.mensaje)
            }
        }
    }
}
