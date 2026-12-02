package cl.duoc.rinconsur.data.remote.dto

data class ActualizarIngresoRequestDto(
    val numeroEntrada: Int,
    val tipoFlujo: String,
    val rangoEdad: String,
    val cantidadAcompanantes: Int,
    val fechaHora: String
)
