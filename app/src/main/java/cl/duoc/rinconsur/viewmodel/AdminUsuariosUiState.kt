package cl.duoc.rinconsur.viewmodel
// Este estado reúne la lista de usuarios, el indicador de carga y los mensajes que se muestran en la administración.

import cl.duoc.rinconsur.data.remote.dto.UsuarioAdminDto

data class AdminUsuariosUiState(
    val usuarios: List<UsuarioAdminDto> = emptyList(),
    val estaCargando: Boolean = true,
    val operacionEnCurso: Boolean = false,
    val mensaje: String? = null,
    val error: String? = null
)
