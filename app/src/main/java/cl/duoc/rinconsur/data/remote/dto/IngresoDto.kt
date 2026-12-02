package cl.duoc.rinconsur.data.remote.dto

/* Comentario general: Este modelo representa los datos de un ingreso que se envían o reciben desde el servidor. */

data class IngresoDto(
    val id: Long? = null,
    val idLocal: String? = null,
    val numeroEntrada: Int,
    val tipoFlujo: String,
    val rangoEdad: String,
    val cantidadAcompanantes: Int = 0,
    val fechaHora: String
)
