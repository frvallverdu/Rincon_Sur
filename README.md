# Segmentación del flujo de clientes — Rincón Sur

## 1. Nombre del proyecto

**Segmentación del flujo de clientes de la tienda departamental Rincón Sur.**

La aplicación permite registrar y revisar los ingresos por cada acceso de la tienda, diferenciando clientes de transeúntes. La solución está formada por una aplicación Android en Kotlin y un backend Spring Boot con una API REST.

## 2. Integrantes

- Francisco Vallverdu
- Diego Ramos

## 3. Funcionalidades

- Inicio de sesión y registro de usuarios mediante el backend.
- Roles de usuario **ADMIN** y **TRABAJADOR**. El administrador inicial se configura al iniciar el backend; las cuentas registradas desde la aplicación quedan con rol trabajador.
- Administración de usuarios: listar, editar, activar, desactivar y eliminar cuentas.
- Edición del perfil de la persona que inició sesión.
- Registro de ingresos indicando puerta, tipo de flujo, rango de edad y cantidad de acompañantes.
- Consulta de ingresos agrupados por puerta y por tipo de flujo.
- Edición y eliminación de ingresos desde la aplicación.
- Almacenamiento local de ingresos con Room (SQLite). Los cambios quedan pendientes y se envían al backend cuando vuelve la conexión.
- Verificación de ubicación del teléfono para permitir el flujo definido por la aplicación.
- Diseño adaptable a distintos tamaños de pantalla con Jetpack Compose.

## 4. APIs y endpoints utilizados

### Servicio externo de ubicación

La aplicación usa **Fused Location Provider**, parte de Google Play Services Location, para solicitar la ubicación actual del dispositivo. En el código se usa el método getCurrentLocation de LocationServices.getFusedLocationProviderClient.

Este servicio no se consume como una ruta REST con URL; es una API de Android/Google Play Services. La aplicación solicita permiso de ubicación aproximada o precisa al usuario.

### API propia del backend Spring Boot

La dirección base configurada actualmente está en RetrofitClient.BASE_URL:

- Teléfono físico conectado a la misma red Wi-Fi: http://192.168.4.79:8080/
- Emulador Android: http://10.0.2.2:8080/

La IP del teléfono físico puede cambiar. Si ocurre, actualiza BASE_URL en app/src/main/java/cl/duoc/rinconsur/data/remote/RetrofitClient.kt.

Las rutas de ingresos requieren autenticación. Las rutas de administración requieren el rol **ADMIN**.

| Método | Endpoint | Uso |
|---|---|---|
| POST | /api/auth/login | Iniciar sesión y recibir un token JWT. |
| POST | /api/auth/registro | Registrar una cuenta con rol trabajador. |
| GET | /api/auth/perfil | Consultar el perfil de la sesión autenticada. |
| PUT | /api/auth/perfil | Actualizar el perfil propio y recibir un token actualizado. |
| GET | /api/ingresos | Obtener los ingresos del backend. |
| POST | /api/ingresos | Registrar en el backend un ingreso local pendiente. |
| PUT | /api/ingresos/{id} | Actualizar un ingreso existente en el backend. |
| DELETE | /api/ingresos/{id} | Eliminar un ingreso del backend. |
| GET | /api/admin/usuarios | Listar usuarios. Solo ADMIN. |
| PUT | /api/admin/usuarios/{id} | Editar los datos de un usuario. Solo ADMIN. |
| PATCH | /api/admin/usuarios/{id}/desactivar | Desactivar un usuario. Solo ADMIN. |
| PATCH | /api/admin/usuarios/{id}/activar | Reactivar un usuario. Solo ADMIN. |
| DELETE | /api/admin/usuarios/{id} | Eliminar un usuario. Solo ADMIN. |

Las interfaces Retrofit que describen estas rutas están en data/remote/api: AuthApiService, IngresoApiService y AdminApiService.

## 5. Pasos para ejecutar

### Backend

**Requisitos:** JDK 21, MySQL iniciado y acceso a la carpeta del repositorio backend.

1. En src/main/resources/application.properties, revisa la conexión a MySQL. La configuración actual usa localhost:3306, base rincon_sur_db, usuario root y contraseña vacía. Ajusta esos valores si tu MySQL tiene otra configuración.
2. Abre PowerShell en la carpeta del backend.
3. Define las variables de entorno. Reemplaza los textos entre < > por tus propios valores; JWT_SECRET debe ser una clave Base64 que al decodificarse tenga al menos 32 bytes.

       $env:JWT_SECRET = "<tu-clave-secreta-en-Base64>"
       $env:ADMIN_EMAIL = "admin@admin.cl"
       $env:ADMIN_PASSWORD = "<contraseña-del-admin>"
       .\mvnw.cmd spring-boot:run

4. El backend queda escuchando en el puerto 8080. Si es el primer inicio y no existe un administrador, se crea usando ADMIN_EMAIL y ADMIN_PASSWORD.

No guardes la clave JWT, la contraseña del administrador ni contraseñas de un archivo .jks en este README o en Git.

### Aplicación Android

**Requisitos:** Android Studio, Android SDK instalado y el repositorio del backend ejecutándose.

1. Abre la carpeta RinconSur en Android Studio.
2. Revisa RetrofitClient.BASE_URL y elige la dirección adecuada:
   - Emulador: http://10.0.2.2:8080/
   - Teléfono físico: IP local del computador, por ejemplo http://192.168.4.79:8080/
3. Para usar un teléfono físico, conecta el computador y el teléfono a la misma red Wi-Fi.
4. Espera la sincronización de Gradle.
5. Selecciona un emulador o teléfono conectado y ejecuta la configuración **app** desde Android Studio.

También puedes instalar la versión debug desde PowerShell, en la carpeta del proyecto Android:

       .\gradlew.bat installDebug

### Generar un APK firmado

1. En Android Studio abre **Build > Generate Signed Bundle / APK**.
2. Selecciona **APK** y continúa.
3. Selecciona un archivo .jks existente o crea uno nuevo. Guarda el archivo y sus contraseñas en un lugar seguro.
4. Elige la variante release y completa el asistente.
5. Android Studio mostrará dónde dejó el APK firmado, normalmente dentro de app/release/.

## 6. Capturas del APK firmado y del archivo .jks

Las capturas reales todavía deben agregarse. Guárdalas en docs/evidencias/ con estos nombres para que sea fácil encontrarlas:

- docs/evidencias/apk-firmado.png: pantalla o carpeta donde se vea el APK release generado.
- docs/evidencias/archivo-jks.png: archivo .jks seleccionado o creado en el asistente de firma.

No agregues el archivo .jks real al repositorio: contiene la clave privada usada para firmar la aplicación. En las capturas, oculta contraseñas, alias u otros datos secretos. La aplicación incluye actualmente app/debug/app-debug.apk, que es una versión de desarrollo y no reemplaza la evidencia de un APK release firmado.

Cuando estén las capturas, se pueden mostrar aquí con estas líneas:

       ![APK release firmado](docs/evidencias/apk-firmado.png)

       ![Archivo JKS](docs/evidencias/archivo-jks.png)

## Tecnologías

- **Android:** Kotlin, Jetpack Compose, Material Design 3, ViewModel y corrutinas.
- **Datos locales:** Room sobre SQLite y DataStore para la sesión.
- **Comunicación HTTP:** Retrofit y OkHttp.
- **Sincronización en segundo plano:** WorkManager.
- **Backend:** Java 21, Spring Boot, Spring Security y JWT.
- **Base de datos central:** MySQL.
- **Pruebas Android:** JUnit para pruebas unitarias del repositorio.