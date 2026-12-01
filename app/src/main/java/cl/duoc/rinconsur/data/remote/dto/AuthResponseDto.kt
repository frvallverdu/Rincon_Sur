package cl.duoc.rinconsur.data.remote.dto

data class AuthResponseDto(
    val token: String? = null,
    val id: Long = 0,
    val nombre: String = "",
    val email: String = "",
    val fotoPerfilUri: String? = null
)
