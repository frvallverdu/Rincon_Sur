package cl.duoc.rinconsur.data.remote.dto

data class IngresoDto(
    val id: Long? = null,
    val numeroEntrada: Int,
    val tipoFlujo: String,
    val rangoEdad: String,
    val cantidadAcompanantes: Int = 0,
    val fechaHora: String
)
