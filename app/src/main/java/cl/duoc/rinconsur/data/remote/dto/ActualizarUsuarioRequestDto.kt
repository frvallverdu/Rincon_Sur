package cl.duoc.rinconsur.data.remote.dto
// Este DTO contiene los datos editables que un administrador envía al backend para actualizar una cuenta.

data class ActualizarUsuarioRequestDto(
    val nombre: String,
    val email: String,
    val rol: String
)
