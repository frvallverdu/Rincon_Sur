package cl.duoc.rinconsur.data.remote.api

/* Comentario general: Estas rutas describen las llamadas al servidor para consultar y registrar ingresos. */

import cl.duoc.rinconsur.data.remote.dto.IngresoDto
import retrofit2.Response
import retrofit2.http.Body
import retrofit2.http.GET
import retrofit2.http.POST

interface IngresoApiService {

    @GET("api/ingresos")
    suspend fun obtenerIngresos(): Response<List<IngresoDto>>

    @POST("api/ingresos")
    suspend fun registrarIngreso(@Body ingreso: IngresoDto): Response<IngresoDto>
}
