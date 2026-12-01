package cl.duoc.rinconsur.data.remote.dto

/* Comentario general: Este modelo contiene el correo y la contraseña que se envían al servidor al iniciar sesión. */

data class LoginRequestDto(
    val email: String,
    val contrasena: String
)
