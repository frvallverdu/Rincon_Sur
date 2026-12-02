package cl.duoc.rinconsur.data.local.storage

/* Comentario general: Este archivo guarda y lee en DataStore el estado de sesión y los datos básicos que necesita la interfaz. */

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.preferencesDataStore
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.stringPreferencesKey
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map


/*
    creamos un archivo con las preferencias en el telefono
    llamado user_session_prefs el cual servira para guardar la información de
    inicio de sesion para que no tenga que iniciar sesion
    siempre al abrir la app
 */
private val Context.dataStore: DataStore<Preferences> by preferencesDataStore("user_session_prefs")

data class SesionPersistida(
    val iniciada: Boolean,
    val rol: String?,
    val token: String?
)

class UserSessionPrefs(context: Context) {
    private val appContext = context.applicationContext
    /*
        definimos las claves para guardar y leer datos

     */
    companion object{
        val IS_LOGGED_IN = booleanPreferencesKey("is_logged_in")
        val USER_EMAIL = stringPreferencesKey("user_email")
        val USER_NAME = stringPreferencesKey("user_name")
        val USER_PHOTO = stringPreferencesKey("user_photo")
        val JWT_TOKEN = stringPreferencesKey("jwt_token")
        val USER_ROLE = stringPreferencesKey("user_role")

    }
    /*
        flujo para leer si el usuario esta logeado boolean en true o false
     */
    val isLoggedIn: Flow<Boolean> = appContext.dataStore.data.map { preferences ->
        preferences[IS_LOGGED_IN] ?: false
    }

    val nombreUsuario: Flow<String> = appContext.dataStore.data.map { preferences ->
        preferences[USER_NAME].orEmpty()
    }

    val emailUsuario: Flow<String> = appContext.dataStore.data.map { preferences ->
        preferences[USER_EMAIL].orEmpty()
    }

    val fotoPerfilUri: Flow<String?> = appContext.dataStore.data.map { preferences ->
        preferences[USER_PHOTO]
    }

    val token: Flow<String?> = appContext.dataStore.data.map { preferences ->
        preferences[JWT_TOKEN]
    }

    val rolUsuario: Flow<String?> = appContext.dataStore.data.map { preferences ->
        preferences[USER_ROLE]
    }

    val sesionPersistida: Flow<SesionPersistida> = appContext.dataStore.data.map { preferences ->
        SesionPersistida(
            iniciada = preferences[IS_LOGGED_IN] ?: false,
            rol = preferences[USER_ROLE],
            token = preferences[JWT_TOKEN]
        )
    }

    /*
        esta funcion se encarga de guardar la sesion una vez
        el usuario se registra correctamente
        usando suspend fun
     */
    suspend fun guardarSesion(
        email: String,
        nombre: String,
        fotoPerfilUri: String? = null,
        token: String? = null,
        rol: String? = null
    ) {
        appContext.dataStore.edit { preferences ->
            preferences[IS_LOGGED_IN] = true
            preferences[USER_EMAIL] = email
            preferences[USER_NAME] = nombre
            if (fotoPerfilUri == null) preferences.remove(USER_PHOTO)
            else preferences[USER_PHOTO] = fotoPerfilUri
            if (token != null) preferences[JWT_TOKEN] = token
            if (rol != null) preferences[USER_ROLE] = rol
        }
    }

    /*
        Funcion para cerrar sesion
     */
    suspend fun cerrarSesion(){
        appContext.dataStore.edit { preferences ->
            preferences[IS_LOGGED_IN] = false
            preferences[USER_EMAIL] = ""
            preferences[USER_NAME] = ""
            preferences.remove(USER_PHOTO)
            preferences.remove(JWT_TOKEN)
            preferences.remove(USER_ROLE)
        }
    }
}
