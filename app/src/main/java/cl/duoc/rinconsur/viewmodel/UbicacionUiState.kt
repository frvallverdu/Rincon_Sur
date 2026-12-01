package cl.duoc.rinconsur.viewmodel

/* Comentario general: Este modelo describe los estados y mensajes que puede mostrar la verificación de ubicación. */

import cl.duoc.rinconsur.model.ResultadoUbicacion

data class UbicacionUiState(
    val estaConsultando: Boolean = false,
    val resultado: ResultadoUbicacion? = null,
    val mensajeError: String? = null
)
