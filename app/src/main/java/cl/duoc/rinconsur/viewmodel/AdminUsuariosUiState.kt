package cl.duoc.rinconsur.viewmodel

import cl.duoc.rinconsur.data.remote.dto.UsuarioAdminDto

data class AdminUsuariosUiState(
    val usuarios: List<UsuarioAdminDto> = emptyList(),
    val estaCargando: Boolean = true,
    val operacionEnCurso: Boolean = false,
    val mensaje: String? = null,
    val error: String? = null
)
