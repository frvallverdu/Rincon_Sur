package cl.duoc.rinconsur.data.repository

/* Comentario general: Este repositorio envía las acciones de cuenta al monolito y conserva en DataStore solo los datos mínimos de la sesión. */

import cl.duoc.rinconsur.data.local.storage.UserSessionPrefs
import cl.duoc.rinconsur.data.local.storage.SesionPersistida
import cl.duoc.rinconsur.data.remote.RetrofitClient
import cl.duoc.rinconsur.data.remote.api.AuthApiService
import cl.duoc.rinconsur.data.remote.dto.LoginRequestDto
import cl.duoc.rinconsur.data.remote.dto.ActualizarPerfilRequestDto
import cl.duoc.rinconsur.data.remote.dto.RegistroRequestDto
import cl.duoc.rinconsur.model.PerfilUsuario
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.CancellationException
import java.io.IOException
import java.util.Locale

sealed interface ResultadoRegistro {
    data object Exito : ResultadoRegistro
    data object CorreoExistente : ResultadoRegistro
}

sealed interface ResultadoLogin {
    data object Exito : ResultadoLogin
    data object CredencialesIncorrectas : ResultadoLogin
}

sealed interface ResultadoEdicionPerfil {
    data object Exito : ResultadoEdicionPerfil
    data object CorreoExistente : ResultadoEdicionPerfil
    data object UsuarioNoEncontrado : ResultadoEdicionPerfil
}

/**
 * El monolito es la fuente de verdad. DataStore solo conserva la sesión y los datos
 * mínimos del perfil para mantener la interfaz mientras está abierta.
 */
class UserRepository(
    private val userPreferences: UserSessionPrefs,
    private val authApiService: AuthApiService = RetrofitClient.authApiService
) {
    val isLoggedIn: Flow<Boolean> = userPreferences.isLoggedIn
    val nombreUsuario: Flow<String> = userPreferences.nombreUsuario
    val rolUsuario: Flow<String?> = userPreferences.rolUsuario
    val token: Flow<String?> = userPreferences.token
    val sesionPersistida: Flow<SesionPersistida> = userPreferences.sesionPersistida

    val perfilUsuario: Flow<PerfilUsuario?> = combine(
        userPreferences.nombreUsuario,
        userPreferences.emailUsuario,
        userPreferences.fotoPerfilUri
    ) { nombre, email, foto ->
        if (email.isBlank()) null else PerfilUsuario(nombre, email, foto)
    }

    suspend fun registrarUsuario(
        nombre: String,
        email: String,
        contrasena: String,
        fotoPerfilUri: String? = null
    ): ResultadoRegistro {
        val emailNormalizado = email.trim().lowercase(Locale.ROOT)
        val response = try {
            authApiService.registrar(
                RegistroRequestDto(
                    nombre = nombre.trim(),
                    email = emailNormalizado,
                    contrasena = contrasena,
                    fotoPerfilUri = fotoPerfilUri
                )
            )
        } catch (error: CancellationException) {
            throw error
        } catch (error: Exception) {
            throw IOException("No fue posible conectar con el servidor", error)
        }
        if (response.code() == 409) return ResultadoRegistro.CorreoExistente
        val usuario = response.body()?.toPerfil(emailNormalizado, nombre.trim(), fotoPerfilUri)
        if (!response.isSuccessful || usuario == null) {
            throw IOException("El servidor rechazó el registro (HTTP ${response.code()})")
        }
        return ResultadoRegistro.Exito
    }

    // El backend valida las credenciales; la app nunca compara ni guarda la contraseña localmente.
    suspend fun iniciarSesion(
        email: String,
        contrasena: String
    ): ResultadoLogin {
        val emailNormalizado = email.trim().lowercase(Locale.ROOT)
        val response = try {
            authApiService.login(
                LoginRequestDto(
                    email = emailNormalizado,
                    contrasena = contrasena
                )
            )
        } catch (error: CancellationException) {
            throw error
        } catch (error: Exception) {
            throw IOException("No fue posible conectar con el servidor", error)
        }
        if (response.code() == 401 || response.code() == 403) {
            return ResultadoLogin.CredencialesIncorrectas
        }
        val respuesta = response.body()
        val usuario = respuesta?.toPerfil(emailNormalizado, "")
        // No abrimos la sesión si faltan el token o un rol reconocido por la aplicación.
        val token = respuesta?.token?.takeIf { it.isNotBlank() }
        val rol = respuesta?.rol?.uppercase()?.takeIf {
            it == "ADMIN" || it == "TRABAJADOR"
        }
        if (!response.isSuccessful || usuario == null || token == null || rol == null) {
            throw IOException("El servidor rechazó el inicio de sesión o no devolvió un token (HTTP ${response.code()})")
        }
        // Se guarda el token junto con el perfil para que Retrofit pueda autenticar las siguientes solicitudes.
        userPreferences.guardarSesion(
            email = usuario.email,
            nombre = usuario.nombre,
            fotoPerfilUri = usuario.fotoPerfilUri,
            token = token,
            rol = rol
        )

        return ResultadoLogin.Exito
    }

    suspend fun actualizarPerfil(
        nombre: String,
        email: String,
        fotoPerfilUri: String?
    ): ResultadoEdicionPerfil {
        val emailSesion = userPreferences.emailUsuario.first()
        if (emailSesion.isBlank()) return ResultadoEdicionPerfil.UsuarioNoEncontrado
        val emailNormalizado = email.trim().lowercase(Locale.ROOT)
        val response = try {
            authApiService.actualizarPerfil(
                ActualizarPerfilRequestDto(
                    nombre = nombre.trim(),
                    email = emailNormalizado
                )
            )
        } catch (error: CancellationException) {
            throw error
        } catch (error: Exception) {
            throw IOException("No fue posible conectar con el servidor", error)
        }
        if (response.code() == 409) return ResultadoEdicionPerfil.CorreoExistente
        if (response.code() == 404) return ResultadoEdicionPerfil.UsuarioNoEncontrado
        val respuesta = response.body()
        val tokenActualizado = respuesta?.token?.takeIf { it.isNotBlank() }
        val rolActualizado = respuesta?.rol ?: userPreferences.rolUsuario.first()
        if (!response.isSuccessful || respuesta == null || tokenActualizado == null || rolActualizado.isNullOrBlank()) {
            throw IOException("El servidor rechazó la actualización (HTTP ${response.code()})")
        }
        val usuarioActualizado = respuesta.toPerfil(emailNormalizado, nombre.trim(), fotoPerfilUri)
        // Se guarda el token junto con el perfil para que Retrofit pueda autenticar las siguientes solicitudes.
        userPreferences.guardarSesion(
            email = usuarioActualizado.email,
            nombre = usuarioActualizado.nombre,
            fotoPerfilUri = usuarioActualizado.fotoPerfilUri,
            token = tokenActualizado,
            rol = rolActualizado
        )

        return ResultadoEdicionPerfil.Exito
    }

    suspend fun cerrarSesion() {
        userPreferences.cerrarSesion()
    }

    private fun cl.duoc.rinconsur.data.remote.dto.AuthResponseDto.toPerfil(
        emailFallback: String,
        nombreFallback: String,
        fotoFallback: String? = null
    ) = PerfilUsuario(
        nombre = nombre.ifBlank { nombreFallback },
        email = email.ifBlank { emailFallback },
        fotoPerfilUri = fotoPerfilUri ?: fotoFallback
    )
}
