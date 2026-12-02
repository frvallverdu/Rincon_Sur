package cl.duoc.rinconsur.data.remote.api

/* Comentario general: Estas rutas describen las llamadas al servidor para consultar y registrar ingresos. */

import cl.duoc.rinconsur.data.remote.dto.IngresoDto
import cl.duoc.rinconsur.data.remote.dto.ActualizarIngresoRequestDto
import retrofit2.Response
import retrofit2.http.Body
import retrofit2.http.DELETE
import retrofit2.http.GET
import retrofit2.http.POST
import retrofit2.http.PUT
import retrofit2.http.Path

interface IngresoApiService {

    @GET("api/ingresos")
    suspend fun obtenerIngresos(): Response<List<IngresoDto>>

    @POST("api/ingresos")
    suspend fun registrarIngreso(@Body ingreso: IngresoDto): Response<IngresoDto>

    @PUT("api/ingresos/{id}")
    suspend fun actualizarIngreso(
        @Path("id") id: Long,
        @Body ingreso: ActualizarIngresoRequestDto
    ): Response<IngresoDto>

    @DELETE("api/ingresos/{id}")
    suspend fun eliminarIngreso(@Path("id") id: Long): Response<Unit>
}
