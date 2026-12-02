package cl.duoc.rinconsur.navigation

/* Comentario general: Aquí se guardan los nombres y direcciones de las pantallas de navegación. */

sealed class Screen(val route: String) {
    data object Login : Screen("login")

    data object Registro : Screen("registro")
    data object Inicio : Screen("inicio")

    data object Resultados : Screen("resultados")

    data object Ubicacion : Screen("ubicacion")

    data object Perfil : Screen("perfil")

    data object EditarPerfil : Screen("editar-perfil")

    data object AdministrarUsuarios : Screen("administrar-usuarios")
    data object EditarIngresos : Screen("editar-ingresos")
    data class VerificarEntrada(
        val numeroEntrada: Int
    ) : Screen(ROUTE){
        fun buildRoute(): String = "verificar-entrada/$numeroEntrada"
        companion object {
            const val ROUTE = "verificar-entrada/{numeroEntrada}"
        }
    }

    data class Entrada(val numeroEntrada: Int) : Screen(ROUTE) {
        
        /**
         * Construye la URL final reemplazando el parámetro por el valor real.
         * Ejemplo: Screen.Entrada(2).buildRoute() produce "entrada/2"
         */
        fun buildRoute(): String = "entrada/$numeroEntrada"

        companion object {
            // Patrón de la ruta registrado en el NavHost para recibir el argumento entero
            const val ROUTE = "entrada/{numeroEntrada}"
        }
    }
}
