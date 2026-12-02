package cl.duoc.rinconsur.data.remote.dto

data class UsuarioAdminDto(
    val id: Long,
    val nombre: String,
    val email: String,
    val rol: String,
    val activo: Boolean
)
