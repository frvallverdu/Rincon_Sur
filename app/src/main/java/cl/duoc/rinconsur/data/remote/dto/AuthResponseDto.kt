package cl.duoc.rinconsur.data.remote.dto

/* Comentario general: Este modelo representa los datos de cuenta que devuelve el servidor. */

data class AuthResponseDto(
    val token: String? = null,
    val id: Long = 0,
    val nombre: String = "",
    val email: String = "",
    val fotoPerfilUri: String? = null,
    val rol: String? = null,
    val activo: Boolean? = null
)
