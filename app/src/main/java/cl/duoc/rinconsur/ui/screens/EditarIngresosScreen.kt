package cl.duoc.rinconsur.ui.screens
// Esta pantalla permite escoger una puerta y corregir o eliminar un ingreso que ya fue registrado.

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.ArrowDropDown
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ElevatedButton
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import cl.duoc.rinconsur.data.local.database.entity.IngresoEntity
import cl.duoc.rinconsur.viewmodel.IngresoViewModel

private val tiposFlujo = listOf("Cliente", "Transeúnte")
private val rangosEdad = listOf(
    "18 - 30 años",
    "31 - 40 años",
    "41 - 60 años",
    "Más de 60 años"
)

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun EditarIngresosScreen(
    viewModel: IngresoViewModel,
    onVolver: () -> Unit
) {
    val ingresos by viewModel.ingresos.collectAsStateWithLifecycle(initialValue = emptyList())
    val mensaje by viewModel.mensajeGestion.collectAsStateWithLifecycle()
    var entradaSeleccionada by remember { mutableIntStateOf(0) }
    var ingresoEditando by remember { mutableStateOf<IngresoEntity?>(null) }
    var ingresoEliminando by remember { mutableStateOf<IngresoEntity?>(null) }

    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    Text(
                        if (entradaSeleccionada == 0) "Editar ingresos"
                        else "Entrada $entradaSeleccionada"
                    )
                },
                navigationIcon = {
                    IconButton(
                        onClick = {
                            if (entradaSeleccionada == 0) onVolver()
                            else entradaSeleccionada = 0
                        }
                    ) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Volver")
                    }
                }
            )
        }
    ) { innerPadding ->
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding),
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            item {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text(
                        if (entradaSeleccionada == 0) "Selecciona una entrada"
                        else "Ingresos de la entrada $entradaSeleccionada",
                        style = MaterialTheme.typography.headlineSmall,
                        fontWeight = FontWeight.Bold
                    )
                    Text(
                        if (entradaSeleccionada == 0) {
                            "Elige una de las cuatro entradas para ver y corregir sus registros."
                        } else {
                            "Puedes corregir o eliminar sus registros. Los cambios se guardan en este dispositivo y se sincronizan cuando haya conexión."
                        },
                        style = MaterialTheme.typography.bodyMedium
                    )
                    mensaje?.let { Text(it, color = MaterialTheme.colorScheme.primary) }
                }
            }

            if (entradaSeleccionada == 0) {
                items((1..4).toList().chunked(2)) { fila ->
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        fila.forEach { numeroEntrada ->
                            val cantidadIngresos = ingresos.count {
                                it.numeroEntrada == numeroEntrada
                            }
                            ElevatedButton(
                                onClick = { entradaSeleccionada = numeroEntrada },
                                modifier = Modifier
                                    .weight(1f)
                                    .height(96.dp)
                            ) {
                                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                    Text(
                                        "Entrada $numeroEntrada",
                                        style = MaterialTheme.typography.titleMedium
                                    )
                                    Text(
                                        "$cantidadIngresos ${if (cantidadIngresos == 1) "ingreso" else "ingresos"}",
                                        style = MaterialTheme.typography.bodySmall
                                    )
                                }
                            }
                        }
                    }
                }
            } else {
                val ingresosEntrada = ingresos.filter {
                    it.numeroEntrada == entradaSeleccionada
                }
                if (ingresosEntrada.isEmpty()) {
                    item {
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(vertical = 40.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            Text("No hay ingresos registrados en esta entrada.")
                        }
                    }
                }
                items(ingresosEntrada, key = { it.idLocal }) { ingreso ->
                    IngresoEditableCard(
                        ingreso = ingreso,
                        onEditar = { ingresoEditando = ingreso },
                        onEliminar = { ingresoEliminando = ingreso }
                    )
                }
            }
        }
    }

    ingresoEditando?.let { ingreso ->
        EditarIngresoDialog(
            ingreso = ingreso,
            onCerrar = { ingresoEditando = null },
            onGuardar = { puerta, flujo, edad, acompanantes ->
                viewModel.actualizarIngreso(
                    idLocal = ingreso.idLocal,
                    numeroEntrada = puerta,
                    tipoFlujo = flujo,
                    rangoEdad = edad,
                    cantidadAcompanantes = acompanantes
                )
                ingresoEditando = null
            }
        )
    }

    ingresoEliminando?.let { ingreso ->
        AlertDialog(
            onDismissRequest = { ingresoEliminando = null },
            title = { Text("Eliminar ingreso") },
            text = {
                Text("Se eliminará este registro de la lista y del servidor cuando haya conexión.")
            },
            confirmButton = {
                TextButton(
                    onClick = {
                        viewModel.eliminarIngreso(ingreso.idLocal)
                        ingresoEliminando = null
                    }
                ) {
                    Text("Eliminar", color = MaterialTheme.colorScheme.error)
                }
            },
            dismissButton = {
                TextButton(onClick = { ingresoEliminando = null }) {
                    Text("Cancelar")
                }
            }
        )
    }
}

@Composable
private fun IngresoEditableCard(
    ingreso: IngresoEntity,
    onEditar: () -> Unit,
    onEliminar: () -> Unit
) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(18.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant)
    ) {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(5.dp)
        ) {
            Text(
                ingreso.tipoFlujo,
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.SemiBold
            )
            Text("Edad: ${ingreso.rangoEdad}")
            Text("Acompañantes: ${ingreso.cantidadAcompanantes}")
            Text("Fecha: ${ingreso.fechaHoraIso.replace('T', ' ')}")
            Text(
                if (ingreso.sincronizado) "Sincronizado" else "Pendiente de sincronización",
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                style = MaterialTheme.typography.labelMedium
            )
            Spacer(Modifier.height(2.dp))
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                TextButton(onClick = onEditar) { Text("Editar") }
                TextButton(onClick = onEliminar) {
                    Text("Eliminar", color = MaterialTheme.colorScheme.error)
                }
            }
        }
    }
}

@Composable
private fun EditarIngresoDialog(
    ingreso: IngresoEntity,
    onCerrar: () -> Unit,
    onGuardar: (Int, String, String, Int) -> Unit
) {
    var puerta by remember(ingreso.idLocal) { mutableStateOf(ingreso.numeroEntrada.toString()) }
    var tipo by remember(ingreso.idLocal) { mutableStateOf(ingreso.tipoFlujo) }
    var edad by remember(ingreso.idLocal) { mutableStateOf(ingreso.rangoEdad) }
    var acompanantes by remember(ingreso.idLocal) {
        mutableStateOf(ingreso.cantidadAcompanantes.toString())
    }
    val numeroPuerta = puerta.toIntOrNull()
    val numeroAcompanantes = acompanantes.toIntOrNull()
    val formularioValido = numeroPuerta != null && numeroPuerta in 1..4 &&
        numeroAcompanantes != null && numeroAcompanantes >= 0

    AlertDialog(
        onDismissRequest = onCerrar,
        title = { Text("Corregir ingreso") },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                OutlinedTextField(
                    value = puerta,
                    onValueChange = { puerta = it.filter(Char::isDigit).take(1) },
                    label = { Text("Puerta (1 a 4)") },
                    singleLine = true,
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number)
                )
                SelectorIngreso(
                    titulo = "Tipo de flujo",
                    valor = tipo,
                    opciones = tiposFlujo,
                    alSeleccionar = { tipo = it }
                )
                SelectorIngreso(
                    titulo = "Rango de edad",
                    valor = edad,
                    opciones = rangosEdad,
                    alSeleccionar = { edad = it }
                )
                OutlinedTextField(
                    value = acompanantes,
                    onValueChange = { acompanantes = it.filter(Char::isDigit).take(3) },
                    label = { Text("Acompañantes") },
                    singleLine = true,
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number)
                )
            }
        },
        confirmButton = {
            Button(
                enabled = formularioValido,
                onClick = {
                    onGuardar(
                        requireNotNull(numeroPuerta),
                        tipo,
                        edad,
                        requireNotNull(numeroAcompanantes)
                    )
                }
            ) {
                Text("Guardar cambios")
            }
        },
        dismissButton = {
            TextButton(onClick = onCerrar) { Text("Cancelar") }
        }
    )
}

@Composable
private fun SelectorIngreso(
    titulo: String,
    valor: String,
    opciones: List<String>,
    alSeleccionar: (String) -> Unit
) {
    var expandido by remember { mutableStateOf(false) }
    Box(modifier = Modifier.fillMaxWidth()) {
        OutlinedButton(
            onClick = { expandido = true },
            modifier = Modifier.fillMaxWidth()
        ) {
            Text("$titulo: $valor", modifier = Modifier.weight(1f))
            Icon(Icons.Default.ArrowDropDown, contentDescription = "Mostrar opciones")
        }
        DropdownMenu(
            expanded = expandido,
            onDismissRequest = { expandido = false }
        ) {
            opciones.forEach { opcion ->
                DropdownMenuItem(
                    text = { Text(opcion) },
                    onClick = {
                        alSeleccionar(opcion)
                        expandido = false
                    }
                )
            }
        }
    }
}
