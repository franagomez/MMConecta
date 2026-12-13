package cl.grupo11.mmconecta.viewmodel

import androidx.lifecycle.ViewModel

/**
 * Clase base para los ViewModel de formularios de cuenta (registro, recuperar
 * contraseña, etc.). Agrupa las validaciones de texto que varios formularios
 * repiten, para no copiar y pegar el mismo código de validación en cada uno.
 *
 * Esta es herencia "propia" del proyecto, entre clases nuestras (no de un
 * framework externo como ViewModel o JpaRepository): esta clase hereda de
 * ViewModel, y a su vez RegistroViewModel y RecuperarViewModel heredan de
 * esta clase, quedando con dos niveles de herencia:
 * ViewModel -> FormularioCuentaViewModel -> RegistroViewModel / RecuperarViewModel.
 */
abstract class FormularioCuentaViewModel : ViewModel() {

    // Un nombre de usuario es válido si no está vacío.
    protected fun usernameValido(username: String): Boolean = username.isNotBlank()

    // Validación de correo por defecto: que no esté vacío. Se declara "open"
    // para que una subclase pueda exigir una regla más estricta sin tocar
    // esta clase — eso es polimorfismo: el mismo método, con comportamiento
    // distinto según quién lo herede y lo sobrescriba (override).
    protected open fun emailValido(email: String): Boolean = email.isNotBlank()

    // Una contraseña es válida si tiene al menos el largo mínimo pedido.
    protected fun passwordValida(password: String, minimo: Int = 4): Boolean =
        password.length >= minimo
}
