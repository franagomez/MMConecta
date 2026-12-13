package cl.grupo11.mmconecta.ui.recetas

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material.icons.filled.Clear
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.unit.dp
import cl.grupo11.mmconecta.network.MealDetail
import cl.grupo11.mmconecta.network.MealSummary
import cl.grupo11.mmconecta.viewmodel.RecetasUiState
import coil.compose.AsyncImage

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun RecetasScreen(
    state: RecetasUiState,
    onBack: () -> Unit,
    onRecetaSelected: (String) -> Unit,
    onReintentar: () -> Unit,
    onCerrarDetalle: () -> Unit,
    onBusquedaChange: (String) -> Unit,
    onBuscar: () -> Unit
) {
    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Recetas de inspiración") },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(Icons.Filled.ArrowBack, contentDescription = "Volver")
                    }
                }
            )
        }
    ) { padding ->
        Column(modifier = Modifier.fillMaxSize().padding(padding)) {
            Text(
                "Ideas de postres desde TheMealDB, una API pública externa, para " +
                    "inspirarte en tus propias creaciones de pastelería y chocolatería.",
                style = MaterialTheme.typography.bodyMedium,
                modifier = Modifier.padding(horizontal = 24.dp, vertical = 12.dp)
            )
            OutlinedTextField(
                value = state.busqueda,
                onValueChange = onBusquedaChange,
                modifier = Modifier.fillMaxWidth().padding(horizontal = 24.dp),
                placeholder = { Text("Buscar receta por nombre (ej: Chocolate)") },
                singleLine = true,
                leadingIcon = { Icon(Icons.Filled.Search, contentDescription = null) },
                trailingIcon = {
                    if (state.busqueda.isNotEmpty()) {
                        IconButton(onClick = {
                            onBusquedaChange("")
                            onBuscar()
                        }) {
                            Icon(Icons.Filled.Clear, contentDescription = "Limpiar búsqueda")
                        }
                    }
                },
                keyboardOptions = KeyboardOptions(imeAction = ImeAction.Search),
                keyboardActions = KeyboardActions(onSearch = { onBuscar() })
            )
            Spacer(Modifier.height(8.dp))
            if (state.cargando) {
                LinearProgressIndicator(Modifier.fillMaxWidth())
            }
            if (!state.cargando && state.error != null) {
                Column(modifier = Modifier.padding(24.dp)) {
                    Text(state.error, color = MaterialTheme.colorScheme.error)
                    TextButton(onClick = onReintentar) { Text("Reintentar") }
                }
            }
            if (!state.cargando && state.error == null && state.recetas.isEmpty()) {
                Text(
                    "No encontramos recetas por ahora.",
                    modifier = Modifier.padding(24.dp)
                )
            }
            LazyColumn(
                contentPadding = PaddingValues(24.dp),
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                items(state.recetas, key = { it.idMeal }) { receta ->
                    RecetaCard(receta, onClick = { onRecetaSelected(receta.idMeal) })
                }
            }
        }
    }

    if (state.detalleCargando || state.detalle != null || state.detalleError != null) {
        RecetaDetalleDialog(
            detalle = state.detalle,
            cargando = state.detalleCargando,
            error = state.detalleError,
            onDismiss = onCerrarDetalle
        )
    }
}

@Composable
private fun RecetaCard(receta: MealSummary, onClick: () -> Unit) {
    Card(onClick = onClick, shape = RoundedCornerShape(20.dp)) {
        Column {
            AsyncImage(
                model = receta.strMealThumb,
                contentDescription = receta.strMeal,
                contentScale = ContentScale.Crop,
                modifier = Modifier.fillMaxWidth().height(160.dp)
            )
            Text(
                receta.strMeal,
                style = MaterialTheme.typography.titleMedium,
                modifier = Modifier.padding(16.dp)
            )
        }
    }
}

@Composable
private fun RecetaDetalleDialog(
    detalle: MealDetail?,
    cargando: Boolean,
    error: String?,
    onDismiss: () -> Unit
) {
    AlertDialog(
        onDismissRequest = onDismiss,
        confirmButton = {
            TextButton(onClick = onDismiss) { Text("Cerrar") }
        },
        title = { Text(detalle?.strMeal ?: "Receta") },
        text = {
            Column(
                modifier = Modifier.verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                if (cargando) {
                    LinearProgressIndicator(Modifier.fillMaxWidth())
                }
                error?.let { Text(it, color = MaterialTheme.colorScheme.error) }
                detalle?.let {
                    AsyncImage(
                        model = it.strMealThumb,
                        contentDescription = it.strMeal,
                        contentScale = ContentScale.Crop,
                        modifier = Modifier.fillMaxWidth().height(180.dp)
                    )
                    val origen = listOfNotNull(it.strCategory, it.strArea).joinToString(" · ")
                    if (origen.isNotBlank()) {
                        Text(origen, style = MaterialTheme.typography.labelLarge)
                    }
                    Text(it.strInstructions ?: "Sin instrucciones disponibles.")
                }
            }
        }
    )
}
