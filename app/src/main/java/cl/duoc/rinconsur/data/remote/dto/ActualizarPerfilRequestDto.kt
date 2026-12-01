package cl.duoc.rinconsur.data.remote.dto

data class ActualizarPerfilRequestDto(
    val nombre: String,
    val email: String,
    val fotoPerfilUri: String? = null
)
