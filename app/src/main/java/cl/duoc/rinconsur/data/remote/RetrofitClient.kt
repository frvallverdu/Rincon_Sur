package cl.duoc.rinconsur.data.remote

/* Comentario general: Aquí se configura Retrofit, que es el cliente usado para comunicarse con el servidor. */

import cl.duoc.rinconsur.data.remote.api.AuthApiService
import cl.duoc.rinconsur.data.remote.api.IngresoApiService
import okhttp3.OkHttpClient
import okhttp3.logging.HttpLoggingInterceptor
import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory
import java.util.concurrent.TimeUnit

/**
 * Cliente Retrofit Singleton para comunicarse con el servidor monolito (REST API + MySQL).
 *
 * NOTA PARA DESARROLLO / PRUEBAS LOCALES:
 * - Emulador Android ➔ Usa "http://10.0.2.2:8080/" para conectar al localhost de tu PC.
 * - Dispositivo físico ➔ Usa la IP local de tu PC (ej: "http://192.168.1.50:8080/").
 */
object RetrofitClient {

    // Cambia la BASE_URL a la dirección de tu servidor backend en MySQL (Spring Boot, Node.js, Laravel, etc.)
    const val BASE_URL = "http://10.0.2.2:8080/"

    private val loggingInterceptor = HttpLoggingInterceptor().apply {
        // BODY dejaría contraseñas y datos personales en Logcat.
        level = HttpLoggingInterceptor.Level.BASIC
    }

    private val okHttpClient = OkHttpClient.Builder()
        .addInterceptor(loggingInterceptor)
        .connectTimeout(15, TimeUnit.SECONDS)
        .readTimeout(15, TimeUnit.SECONDS)
        .writeTimeout(15, TimeUnit.SECONDS)
        .build()

    private val retrofit: Retrofit by lazy {
        Retrofit.Builder()
            .baseUrl(BASE_URL)
            .client(okHttpClient)
            .addConverterFactory(GsonConverterFactory.create())
            .build()
    }

    val authApiService: AuthApiService by lazy {
        retrofit.create(AuthApiService::class.java)
    }

    val ingresoApiService: IngresoApiService by lazy {
        retrofit.create(IngresoApiService::class.java)
    }
}
