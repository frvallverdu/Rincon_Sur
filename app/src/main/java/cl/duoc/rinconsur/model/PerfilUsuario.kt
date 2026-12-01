package cl.duoc.rinconsur.model

/* Comentario general: Este modelo representa los datos básicos que se muestran en el perfil. */

data class PerfilUsuario(
    val nombre: String,
    val email: String,
    val fotoPerfilUri: String?
)