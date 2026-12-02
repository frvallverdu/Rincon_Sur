package cl.duoc.rinconsur.domain.validation

import org.junit.Assert.assertEquals
import org.junit.Test
import org.junit.Assert.assertNull

class ValidatorsTest {

    @Test
    fun validarNombre_nombreVacioDevuelveError(){
        val resultado = Validators.validarNombre("")

        assertEquals("Ingresa tu nombre", resultado)
    }

    @Test
    fun ValidarNombre_nombreCorrectoNoDevuelveError(){
        val resultado = Validators.validarNombre("Diego")

        assertNull(resultado)
    }

    @Test
    fun validarContrasena_vaciaDevuelveError() {
        val resultado = Validators.validarContrasena("")

        assertEquals("Ingresa tu contraseña", resultado)
    }

    @Test
    fun validarContrasena_correctaNoDevuelveError(){
        val resultado = Validators.validarContrasena("clave123")

        assertNull(resultado)
    }

    @Test
    fun validarEmail_vacioDevuelveError(){
        val resultado = Validators.validarEmail("")

        assertEquals("Ingresa tu correo", resultado)
    }

    @Test
    fun validarEmail_soloEspaciosDevuelveError(){
        val resultado = Validators.validarEmail(" ")

        assertEquals("Ingresa tu correo", resultado)
    }
}