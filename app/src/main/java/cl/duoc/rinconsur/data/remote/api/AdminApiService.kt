package cl.duoc.rinconsur.data.remote.api
// Esta interfaz declara las rutas HTTP que usa el administrador para listar y gestionar cuentas.

import cl.duoc.rinconsur.data.remote.dto.ActualizarUsuarioRequestDto
import cl.duoc.rinconsur.data.remote.dto.UsuarioAdminDto
import retrofit2.Response
import retrofit2.http.Body
import retrofit2.http.DELETE
import retrofit2.http.GET
import retrofit2.http.PATCH
import retrofit2.http.PUT
import retrofit2.http.Path

interface AdminApiService {

    @GET("api/admin/usuarios")
    suspend fun listarUsuarios(): Response<List<UsuarioAdminDto>>

    @PUT("api/admin/usuarios/{id}")
    suspend fun actualizarUsuario(
        @Path("id") id: Long,
        @Body solicitud: ActualizarUsuarioRequestDto
    ): Response<UsuarioAdminDto>

    @PATCH("api/admin/usuarios/{id}/desactivar")
    suspend fun desactivarUsuario(@Path("id") id: Long): Response<Unit>

    @PATCH("api/admin/usuarios/{id}/activar")
    suspend fun activarUsuario(@Path("id") id: Long): Response<Unit>

    @DELETE("api/admin/usuarios/{id}")
    suspend fun eliminarUsuario(@Path("id") id: Long): Response<Unit>
}
