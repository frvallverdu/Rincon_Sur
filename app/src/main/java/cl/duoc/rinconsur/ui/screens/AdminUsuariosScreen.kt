package cl.duoc.rinconsur.ui.screens
// Esta pantalla está destinada a la administración de cuentas y presenta las acciones permitidas para gestionar usuarios.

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
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import cl.duoc.rinconsur.data.remote.dto.UsuarioAdminDto
import cl.duoc.rinconsur.viewmodel.AdminUsuariosViewModel

@Composable
@OptIn(ExperimentalMaterial3Api::class)
fun AdminUsuariosScreen(
    onVolver: () -> Unit,
    viewModel: AdminUsuariosViewModel = viewModel()
) {
    val estado by viewModel.uiState.collectAsStateWithLifecycle()
    var usuarioEditando by remember { mutableStateOf<UsuarioAdminDto?>(null) }
    var usuarioDesactivando by remember { mutableStateOf<UsuarioAdminDto?>(null) }
    var usuarioEliminando by remember { mutableStateOf<UsuarioAdminDto?>(null) }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Administrar usuarios") },
                navigationIcon = {
                    TextButton(onClick = onVolver) {
                        Text("Volver")
                    }
                }
            )
        }
    ) { innerPadding ->
        when {
            estado.estaCargando && estado.usuarios.isEmpty() -> {
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(innerPadding),
                    contentAlignment = Alignment.Center
                ) {
                    CircularProgressIndicator()
                }
            }

            else -> {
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
                                "Cuentas registradas",
                                style = MaterialTheme.typography.headlineSmall,
                                fontWeight = FontWeight.Bold
                            )
                            Text(
                                "Puedes editar los datos, cambiar el rol o desactivar una cuenta.",
                                style = MaterialTheme.typography.bodyMedium
                            )
                            estado.error?.let {
                                Text(it, color = MaterialTheme.colorScheme.error)
                            }
                            estado.mensaje?.let {
                                Text(it, color = MaterialTheme.colorScheme.primary)
                            }
                            if (estado.usuarios.isEmpty() && !estado.estaCargando) {
                                Text("No hay usuarios para mostrar.")
                            }
                            if (estado.estaCargando && estado.usuarios.isNotEmpty()) {
                                CircularProgressIndicator(modifier = Modifier.align(Alignment.CenterHorizontally))
                            }
                            if (estado.error != null) {
                                OutlinedButton(onClick = viewModel::cargarUsuarios) {
                                    Text("Reintentar")
                                }
                            }
                        }
                    }

                    items(estado.usuarios, key = { it.id }) { usuario ->
                        UsuarioAdminCard(
                            usuario = usuario,
                            habilitado = !estado.operacionEnCurso,
                            onEditar = { usuarioEditando = usuario },
                            onDesactivar = { usuarioDesactivando = usuario },
                            onActivar = { viewModel.activarUsuario(usuario.id) },
                            onEliminar = { usuarioEliminando = usuario }
                        )
                    }
                }
            }
        }
    }

    usuarioEditando?.let { usuario ->
        EditarUsuarioDialog(
            usuario = usuario,
            guardando = estado.operacionEnCurso,
            onCerrar = { usuarioEditando = null },
            onGuardar = { nombre, email, rol ->
                viewModel.actualizarUsuario(usuario.id, nombre, email, rol)
                usuarioEditando = null
            }
        )
    }

    usuarioDesactivando?.let { usuario ->
        ConfirmarAccionDialog(
            titulo = "Desactivar cuenta",
            mensaje = "${usuario.nombre} ya no podrá iniciar sesión. Su registro se conservará.",
            textoConfirmar = "Desactivar",
            habilitado = !estado.operacionEnCurso,
            onCerrar = { usuarioDesactivando = null },
            onConfirmar = {
                viewModel.desactivarUsuario(usuario.id)
                usuarioDesactivando = null
            }
        )
    }

    usuarioEliminando?.let { usuario ->
        ConfirmarAccionDialog(
            titulo = "Eliminar cuenta definitivamente",
            mensaje = "Se borrará la cuenta de ${usuario.nombre} de la base de datos. Esta acción no se puede deshacer.",
            textoConfirmar = "Eliminar definitivamente",
            habilitado = !estado.operacionEnCurso,
            onCerrar = { usuarioEliminando = null },
            onConfirmar = {
                viewModel.eliminarUsuario(usuario.id)
                usuarioEliminando = null
            }
        )
    }
}

@Composable
private fun UsuarioAdminCard(
    usuario: UsuarioAdminDto,
    habilitado: Boolean,
    onEditar: () -> Unit,
    onDesactivar: () -> Unit,
    onActivar: () -> Unit,
    onEliminar: () -> Unit
) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(18.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant)
    ) {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            Text(usuario.nombre, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.SemiBold)
            Text(usuario.email, style = MaterialTheme.typography.bodyMedium)
            Text("Rol: ${usuario.rol} · ${if (usuario.activo) "Activo" else "Inactivo"}")
            Spacer(Modifier.height(2.dp))
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                TextButton(onClick = onEditar, enabled = habilitado) {
                    Text("Editar")
                }
                if (usuario.activo) {
                    TextButton(onClick = onDesactivar, enabled = habilitado) {
                        Text("Desactivar")
                    }
                } else {
                    TextButton(onClick = onActivar, enabled = habilitado) {
                        Text("Activar")
                    }
                }
                TextButton(onClick = onEliminar, enabled = habilitado) {
                    Text("Eliminar")
                }
            }
        }
    }
}

@Composable
private fun EditarUsuarioDialog(
    usuario: UsuarioAdminDto,
    guardando: Boolean,
    onCerrar: () -> Unit,
    onGuardar: (String, String, String) -> Unit
) {
    var nombre by remember(usuario.id) { mutableStateOf(usuario.nombre) }
    var email by remember(usuario.id) { mutableStateOf(usuario.email) }
    var rol by remember(usuario.id) { mutableStateOf(usuario.rol) }

    AlertDialog(
        onDismissRequest = { if (!guardando) onCerrar() },
        title = { Text("Editar usuario") },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                OutlinedTextField(
                    value = nombre,
                    onValueChange = { nombre = it },
                    label = { Text("Nombre") },
                    singleLine = true
                )
                OutlinedTextField(
                    value = email,
                    onValueChange = { email = it },
                    label = { Text("Correo") },
                    singleLine = true
                )
                Text("Rol: $rol")
                OutlinedButton(
                    onClick = {
                        rol = if (rol == "ADMIN") "TRABAJADOR" else "ADMIN"
                    }
                ) {
                    Text("Cambiar rol")
                }
            }
        },
        confirmButton = {
            Button(
                onClick = { onGuardar(nombre, email, rol) },
                enabled = !guardando && nombre.isNotBlank() && email.isNotBlank()
            ) {
                Text(if (guardando) "Guardando…" else "Guardar")
            }
        },
        dismissButton = {
            TextButton(onClick = onCerrar, enabled = !guardando) {
                Text("Cancelar")
            }
        }
    )
}

@Composable
private fun ConfirmarAccionDialog(
    titulo: String,
    mensaje: String,
    textoConfirmar: String,
    habilitado: Boolean,
    onCerrar: () -> Unit,
    onConfirmar: () -> Unit
) {
    AlertDialog(
        onDismissRequest = onCerrar,
        title = { Text(titulo) },
        text = { Text(mensaje) },
        confirmButton = {
            TextButton(onClick = onConfirmar, enabled = habilitado) {
                Text(textoConfirmar)
            }
        },
        dismissButton = {
            TextButton(onClick = onCerrar, enabled = habilitado) {
                Text("Cancelar")
            }
        }
    )
}
