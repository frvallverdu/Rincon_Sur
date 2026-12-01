package cl.duoc.rinconsur.viewmodel

/* Comentario general: Estos estados indican si la aplicación está leyendo la sesión, si hay una sesión activa o si falta iniciar sesión. */

sealed interface EstadoSesion{
    data object Cargando : EstadoSesion
    data object SinSesion : EstadoSesion
    data object ConSesion : EstadoSesion
    data object Error : EstadoSesion
}
