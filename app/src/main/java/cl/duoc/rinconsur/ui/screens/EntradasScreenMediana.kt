package cl.duoc.rinconsur.ui.screens

/* Comentario general: Esta es la versión del inicio para pantallas de tamaño mediano. */

import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.MoreVert
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.unit.dp
import cl.duoc.rinconsur.R

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun EntradasScreenMediana(
    nombreUsuario: String = "",
    onNavegarAEntrada: (Int) -> Unit = {},
    esAdministrador: Boolean = false,
    onNavegarAAdministracion: () -> Unit = {},
    onNavegarAResultados: () -> Unit = {},
    onNavegarAEditarIngresos: () -> Unit = {},
    onNavegarAPerfil: () -> Unit = {},
    onCerrarSesion: () -> Unit = {}
) {
    var menuExpanded by remember { mutableStateOf(false) }

    Box(modifier = Modifier.fillMaxSize()) {

        // Imagen de fondo
        Image(
            painter = painterResource(id = R.drawable.fondo),
            contentDescription = null,
            modifier = Modifier.fillMaxSize(),
            contentScale = ContentScale.Crop
        )

        Scaffold(
            containerColor = Color.Transparent,
            topBar = {
                CenterAlignedTopAppBar(
                    colors = TopAppBarDefaults.topAppBarColors(
                        containerColor = MaterialTheme.colorScheme.primaryContainer,
                        titleContentColor = MaterialTheme.colorScheme.primary
                    ),
                    title = { Text("Tienda Departamental Rincon Sur") },
                    actions = {
                        IconButton(onClick = { menuExpanded = true }) {
                            Icon(Icons.Default.MoreVert, contentDescription = "Menú")
                        }
                        DropdownMenu(
                            expanded = menuExpanded,
                            onDismissRequest = { menuExpanded = false }
                        ) {
                            DropdownMenuItem(
                                text = { Text("Editar ingresos") },
                                onClick = {
                                    menuExpanded = false
                                    onNavegarAEditarIngresos()
                                }
                            )
                            DropdownMenuItem(
                                text = { Text("Ver resultados") },
                                onClick = {
                                    menuExpanded = false
                                    onNavegarAResultados()
                                }
                            )
                            if (esAdministrador) {
                                DropdownMenuItem(
                                    text = { Text("Administrar usuarios") },
                                    onClick = {
                                        menuExpanded = false
                                        onNavegarAAdministracion()
                                    }
                                )
                            }
                            DropdownMenuItem(
                                text = { Text("Ver mi perfil") },
                                onClick = {
                                    menuExpanded = false
                                    onNavegarAPerfil()
                                }
                            )
                            DropdownMenuItem(
                                text = { Text("Cerrar sesión") },
                                onClick = {
                                    menuExpanded = false
                                    onCerrarSesion()
                                }
                            )
                        }
                    }
                )
            }
        ) { innerPadding ->
            Card(
                modifier = Modifier
                    .padding(innerPadding)
                    .padding(24.dp)
                    .fillMaxWidth(),
                colors = CardDefaults.cardColors(
                    containerColor = Color.White.copy(alpha = 0.85f)
                )
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(24.dp),
                    verticalArrangement = Arrangement.spacedBy(16.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Text(
                        text = nombreUsuario.trim().takeIf { it.isNotEmpty() }?.let { "¡Hola, $it!" } ?: "¡Bienvenido!",
                        style = MaterialTheme.typography.headlineLarge
                    )

                    Text(
                        text = "Seleccione la Entrada",
                        style = MaterialTheme.typography.titleLarge
                    )

                    Row(
                        horizontalArrangement = Arrangement.spacedBy(12.dp),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        ElevatedButton(
                            onClick = { onNavegarAEntrada(1) },
                            modifier = Modifier.weight(1f)
                        ) {
                            Text("Entrada 1")
                        }
                        ElevatedButton(
                            onClick = { onNavegarAEntrada(2) },
                            modifier = Modifier.weight(1f)
                        ) {
                            Text("Entrada 2")
                        }
                        ElevatedButton(
                            onClick = { onNavegarAEntrada(3) },
                            modifier = Modifier.weight(1f)
                        ) {
                            Text("Entrada 3")
                        }
                        ElevatedButton(
                            onClick = { onNavegarAEntrada(4) },
                            modifier = Modifier.weight(1f)
                        ) {
                            Text("Entrada 4")
                        }
                    }

                    // Logo más grande
                    Image(
                        painter = painterResource(id = R.drawable.logo),
                        contentDescription = "Logo Rincón Sur",
                        modifier = Modifier
                            .size(220.dp)
                            .clip(RoundedCornerShape(16.dp))
                            .alpha(0.1f),
                        contentScale = ContentScale.Fit
                    )
                }
            }
        }
    }
}
