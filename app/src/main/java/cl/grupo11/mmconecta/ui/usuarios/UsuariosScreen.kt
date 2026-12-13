package cl.grupo11.mmconecta.ui.usuarios

import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material3.Card
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import cl.grupo11.mmconecta.network.UsuarioResumenBody
import cl.grupo11.mmconecta.viewmodel.UsuariosUiState

private val ROLES = listOf("ADMINISTRADOR", "INSTRUCTOR", "CLIENTE", "INVITADO")

// Pantalla de Gestión de usuarios: solo la ve el rol Administrador. Muestra
// todas las cuentas registradas y permite cambiarles el rol tocando un chip.
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun UsuariosScreen(
    state: UsuariosUiState,
    onBack: () -> Unit,
    onCambiarRol: (String, String) -> Unit,
    onReintentar: () -> Unit = {}
) {
    Scaffold(topBar = {
        TopAppBar(title = { Text("Gestión de usuarios") }, navigationIcon = {
            IconButton(onClick = onBack) {
                Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Volver")
            }
        })
    }) { padding ->
        if (state.cargando) {
            Box(
                modifier = Modifier.fillMaxSize().padding(padding),
                contentAlignment = Alignment.Center
            ) {
                CircularProgressIndicator()
            }
        } else {
            LazyColumn(
                modifier = Modifier.fillMaxSize().padding(padding),
                contentPadding = PaddingValues(24.dp),
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                state.mensaje?.let { mensaje ->
                    item {
                        Text(mensaje, color = MaterialTheme.colorScheme.error)
                        TextButton(onClick = onReintentar) { Text("Reintentar") }
                    }
                }
                if (state.usuarios.isEmpty() && state.mensaje == null) {
                    item { Text("No hay usuarios para mostrar.") }
                }
                items(state.usuarios, key = { it.username }) { usuario ->
                    UsuarioCard(usuario, onCambiarRol)
                }
            }
        }
    }
}

@Composable
private fun UsuarioCard(usuario: UsuarioResumenBody, onCambiarRol: (String, String) -> Unit) {
    Card(modifier = Modifier.fillMaxWidth(), shape = RoundedCornerShape(16.dp)) {
        Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Text(usuario.username, style = MaterialTheme.typography.titleMedium)
            Text(usuario.email, style = MaterialTheme.typography.bodyMedium)
            Text("Rol actual: ${usuario.rol}", style = MaterialTheme.typography.bodySmall)
            Row(
                modifier = Modifier.horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                ROLES.forEach { rol ->
                    FilterChip(
                        selected = rol == usuario.rol,
                        onClick = { onCambiarRol(usuario.username, rol) },
                        label = { Text(rol, style = MaterialTheme.typography.labelSmall) }
                    )
                }
            }
        }
    }
}
