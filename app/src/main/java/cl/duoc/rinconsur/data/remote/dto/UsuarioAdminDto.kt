package cl.duoc.rinconsur.data.remote.dto
// Este DTO contiene los datos de usuario que el backend entrega a la pantalla de administración.

data class UsuarioAdminDto(
    val id: Long,
    val nombre: String,
    val email: String,
    val rol: String,
    val activo: Boolean
)
