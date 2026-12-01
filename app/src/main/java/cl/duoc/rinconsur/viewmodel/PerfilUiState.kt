package cl.duoc.rinconsur.viewmodel

/* Comentario general: Este modelo guarda la información del perfil que la pantalla necesita mostrar. */
import cl.duoc.rinconsur.model.PerfilUsuario

data class PerfilUiState (
    val estaCargando: Boolean = true,
    val perfil: PerfilUsuario? = null,
    val mensajeError: String? = null

)