package cl.duoc.rinconsur.ui.screens

/* Comentario general: Esta pantalla elige la versión del inicio que mejor se ajusta al tamaño disponible. */

import androidx.compose.runtime.Composable
import cl.duoc.rinconsur.ui.utils.obtenerWindowSizeClass
import androidx.compose.material3.windowsizeclass.WindowWidthSizeClass

@Composable
fun HomeScreen(
    nombreUsuario: String = "",
    onNavegarAEntrada: (Int) -> Unit = {},
    onNavegarAResultados: () -> Unit = {},
    onNavegarAPerfil: () -> Unit = {},
    onCerrarSesion: () -> Unit = {}
) {
    val windowSizeClass = obtenerWindowSizeClass()

    when (windowSizeClass.widthSizeClass) {
        WindowWidthSizeClass.Compact -> HomeScreenCompacta(
            nombreUsuario = nombreUsuario,
            onNavegarAEntrada = onNavegarAEntrada,
            onNavegarAResultados = onNavegarAResultados,
            onNavegarAPerfil = onNavegarAPerfil,
            onCerrarSesion = onCerrarSesion
        )
        WindowWidthSizeClass.Medium -> HomeScreenMediana(
            nombreUsuario = nombreUsuario,
            onNavegarAEntrada = onNavegarAEntrada
        )
        WindowWidthSizeClass.Expanded -> HomeScreenExpandida(
            nombreUsuario = nombreUsuario,
            onNavegarAEntrada = onNavegarAEntrada
        )
        else -> HomeScreenCompacta(
            nombreUsuario = nombreUsuario,
            onNavegarAEntrada = onNavegarAEntrada,
            onNavegarAResultados = onNavegarAResultados,
            onNavegarAPerfil = onNavegarAPerfil,
            onCerrarSesion = onCerrarSesion
        )
    }
}
