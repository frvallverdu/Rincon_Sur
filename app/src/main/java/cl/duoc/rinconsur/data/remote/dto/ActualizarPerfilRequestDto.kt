package cl.duoc.rinconsur.data.remote.dto

/* Comentario general: Este modelo contiene los datos del perfil que se envían al servidor al editarlo. */

data class ActualizarPerfilRequestDto(
    val nombre: String,
    val email: String,
    val fotoPerfilUri: String? = null
)
