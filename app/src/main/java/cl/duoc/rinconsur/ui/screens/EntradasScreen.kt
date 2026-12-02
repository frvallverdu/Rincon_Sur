package cl.duoc.rinconsur.ui.screens

/* Comentario general: Esta pantalla elige la versión del inicio que mejor se ajusta al tamaño disponible. */

import androidx.compose.runtime.Composable
import cl.duoc.rinconsur.ui.utils.obtenerWindowSizeClass
import androidx.compose.material3.windowsizeclass.WindowWidthSizeClass

@Composable
fun EntradasScreen(
    nombreUsuario: String = "",
    onNavegarAEntrada: (Int) -> Unit = {},
    onNavegarAResultados: () -> Unit = {},
    onNavegarAEditarIngresos: () -> Unit = {},
    onNavegarAPerfil: () -> Unit = {},
    esAdministrador: Boolean = false,
    onNavegarAAdministracion: () -> Unit = {},
    onCerrarSesion: () -> Unit = {}
) {
    val windowSizeClass = obtenerWindowSizeClass()

    when (windowSizeClass.widthSizeClass) {
        WindowWidthSizeClass.Compact -> EntradasScreenCompacta(
            nombreUsuario = nombreUsuario,
            onNavegarAEntrada = onNavegarAEntrada,
            onNavegarAResultados = onNavegarAResultados,
            onNavegarAEditarIngresos = onNavegarAEditarIngresos,
            onNavegarAPerfil = onNavegarAPerfil,
            esAdministrador = esAdministrador,
            onNavegarAAdministracion = onNavegarAAdministracion,
            onCerrarSesion = onCerrarSesion
        )
        WindowWidthSizeClass.Medium -> EntradasScreenMediana(
            nombreUsuario = nombreUsuario,
            onNavegarAEntrada = onNavegarAEntrada,
            esAdministrador = esAdministrador,
            onNavegarAAdministracion = onNavegarAAdministracion,
            onNavegarAResultados = onNavegarAResultados,
            onNavegarAEditarIngresos = onNavegarAEditarIngresos,
            onNavegarAPerfil = onNavegarAPerfil,
            onCerrarSesion = onCerrarSesion
        )
        WindowWidthSizeClass.Expanded -> EntradasScreenExpandida(
            nombreUsuario = nombreUsuario,
            onNavegarAEntrada = onNavegarAEntrada,
            esAdministrador = esAdministrador,
            onNavegarAAdministracion = onNavegarAAdministracion,
            onNavegarAResultados = onNavegarAResultados,
            onNavegarAEditarIngresos = onNavegarAEditarIngresos,
            onNavegarAPerfil = onNavegarAPerfil,
            onCerrarSesion = onCerrarSesion
        )
        else -> EntradasScreenCompacta(
            nombreUsuario = nombreUsuario,
            onNavegarAEntrada = onNavegarAEntrada,
            onNavegarAResultados = onNavegarAResultados,
            onNavegarAEditarIngresos = onNavegarAEditarIngresos,
            onNavegarAPerfil = onNavegarAPerfil,
            esAdministrador = esAdministrador,
            onNavegarAAdministracion = onNavegarAAdministracion,
            onCerrarSesion = onCerrarSesion
        )
    }
}
