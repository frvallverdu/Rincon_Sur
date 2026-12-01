package cl.duoc.rinconsur.data.remote.dto

data class RegistroRequestDto(
    val nombre: String,
    val email: String,
    val contrasena: String,
    val fotoPerfilUri: String? = null
)
