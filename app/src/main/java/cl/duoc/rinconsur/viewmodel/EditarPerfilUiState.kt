package cl.duoc.rinconsur.viewmodel

/* Comentario general: Este modelo guarda los campos y mensajes del formulario para editar el perfil. */


data class EditarPerfilUiState(
    val nombre: String = "",
    val email: String = "",
    val fotoPerfilUri: String? = null,
    val errorNombre: String? = null,
    val errorEmail: String? = null,
    val estaCargando: Boolean = true,
    val estaGuardando: Boolean = false,
    val mensajeError: String? = null,
    val guardadoCompletado: Boolean =false
)
