package cl.duoc.rinconsur.model

/* Comentario general: Este modelo contiene el resultado de comparar la ubicación del teléfono con el lugar esperado. */

data class ResultadoUbicacion(
    val distanciaMetros: Float,
    val estaDentroDelRadio: Boolean,
    val precisionMetros: Float
)
