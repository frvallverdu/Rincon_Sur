package cl.duoc.rinconsur.data.remote.api

/* Comentario general: Estas rutas describen las llamadas al servidor para registrar, iniciar sesión y actualizar el perfil. */

import cl.duoc.rinconsur.data.remote.dto.AuthResponseDto
import cl.duoc.rinconsur.data.remote.dto.ActualizarPerfilRequestDto
import cl.duoc.rinconsur.data.remote.dto.LoginRequestDto
import cl.duoc.rinconsur.data.remote.dto.RegistroRequestDto
import retrofit2.Response
import retrofit2.http.Body
import retrofit2.http.GET
import retrofit2.http.POST
import retrofit2.http.PUT
import retrofit2.http.Query

interface AuthApiService {

    @POST("api/auth/login")
    suspend fun login(@Body request: LoginRequestDto): Response<AuthResponseDto>

    @POST("api/auth/registro")
    suspend fun registrar(@Body request: RegistroRequestDto): Response<AuthResponseDto>

    @GET("api/auth/perfil")
    suspend fun obtenerPerfil(@Query("email") email: String): Response<AuthResponseDto>

    @PUT("api/auth/perfil")
    suspend fun actualizarPerfil(@Body request: ActualizarPerfilRequestDto): Response<AuthResponseDto>
}
