package cl.duoc.rinconsur.viewmodel

/* Comentario general: Este modelo reúne los datos y mensajes que se muestran en las pantallas de inicio de sesión y registro. */

data class AuthUiState(
    val nombre: String = "",
    val email: String = "",
    val contrasena: String = "",
    val errorNombre: String? = null,
    val errorEmail: String? = null,
    val errorContrasena: String? = null,
    val estaCargando: Boolean = false,
    val mensaje: String? = null,
    val registroCompletado: Boolean = false
)
