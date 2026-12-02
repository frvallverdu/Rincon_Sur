package cl.duoc.rinconsur.data.repository
// Este repositorio realiza las llamadas de administración de usuarios y convierte las respuestas con error del servidor en excepciones que puede manejar el ViewModel.

import cl.duoc.rinconsur.data.remote.RetrofitClient
import cl.duoc.rinconsur.data.remote.api.AdminApiService
import cl.duoc.rinconsur.data.remote.dto.ActualizarUsuarioRequestDto
import cl.duoc.rinconsur.data.remote.dto.UsuarioAdminDto
import java.io.IOException
import retrofit2.HttpException

class AdminUsuariosRepository(
    private val adminApiService: AdminApiService = RetrofitClient.adminApiService
) {

    suspend fun listarUsuarios(): List<UsuarioAdminDto> {
        val response = adminApiService.listarUsuarios()
        if (!response.isSuccessful) throw HttpException(response)
        return response.body() ?: throw IOException("El servidor no devolvió la lista de usuarios")
    }

    suspend fun actualizarUsuario(
        id: Long,
        nombre: String,
        email: String,
        rol: String
    ) {
        val response = adminApiService.actualizarUsuario(
            id,
            ActualizarUsuarioRequestDto(nombre, email, rol)
        )
        if (!response.isSuccessful) throw HttpException(response)
    }

    suspend fun desactivarUsuario(id: Long) {
        val response = adminApiService.desactivarUsuario(id)
        if (!response.isSuccessful) throw HttpException(response)
    }

    suspend fun activarUsuario(id: Long) {
        val response = adminApiService.activarUsuario(id)
        if (!response.isSuccessful) throw HttpException(response)
    }

    suspend fun eliminarUsuario(id: Long) {
        val response = adminApiService.eliminarUsuario(id)
        if (!response.isSuccessful) throw HttpException(response)
    }
}
