package cl.duoc.rinconsur.data.remote.dto

/* Comentario general: Este modelo contiene los datos que se envían al servidor para crear una cuenta. */

data class RegistroRequestDto(
    val nombre: String,
    val email: String,
    val contrasena: String,
    val fotoPerfilUri: String? = null
)
