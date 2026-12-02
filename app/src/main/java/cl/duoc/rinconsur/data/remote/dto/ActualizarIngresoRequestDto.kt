package cl.duoc.rinconsur.data.remote.dto
// Este DTO contiene los datos modificados de un ingreso que se envían al backend.

data class ActualizarIngresoRequestDto(
    val numeroEntrada: Int,
    val tipoFlujo: String,
    val rangoEdad: String,
    val cantidadAcompanantes: Int,
    val fechaHora: String
)
