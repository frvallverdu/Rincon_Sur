package cl.duoc.rinconsur.data.sync

import android.content.Context
import androidx.work.BackoffPolicy
import androidx.work.Constraints
import androidx.work.CoroutineWorker
import androidx.work.ExistingWorkPolicy
import androidx.work.NetworkType
import androidx.work.OneTimeWorkRequestBuilder
import androidx.work.WorkManager
import androidx.work.WorkerParameters
import cl.duoc.rinconsur.data.local.database.Database
import cl.duoc.rinconsur.data.remote.RetrofitClient
import cl.duoc.rinconsur.data.repository.IngresoRepository
import java.io.IOException
import java.util.concurrent.TimeUnit
import kotlinx.coroutines.CancellationException
import retrofit2.HttpException

class IngresoSyncWorker(
    context: Context,
    parameters: WorkerParameters
) : CoroutineWorker(context, parameters) {

    override suspend fun doWork(): Result {
        RetrofitClient.inicializar(applicationContext)

        val dao = Database.obtenerInstancia(applicationContext).ingresoDao()
        val repository = IngresoRepository(dao)

        return try {
            repository.sincronizarIngresos(RetrofitClient.ingresoApiService)
            Result.success()
        } catch (error: CancellationException) {
            throw error
        } catch (error: HttpException) {
            if (error.code() == 408 || error.code() == 429 || error.code() >= 500) {
                Result.retry()
            } else {
                Result.failure()
            }
        } catch (_: IOException) {
            Result.retry()
        } catch (_: Exception) {
            Result.failure()
        }
    }
}

object IngresoSyncScheduler {

    private const val NOMBRE_TRABAJO = "sincronizar_ingresos_pendientes"

    fun programar(context: Context) {
        val restricciones = Constraints.Builder()
            .setRequiredNetworkType(NetworkType.CONNECTED)
            .build()

        val solicitud = OneTimeWorkRequestBuilder<IngresoSyncWorker>()
            .setConstraints(restricciones)
            .setBackoffCriteria(
                BackoffPolicy.EXPONENTIAL,
                30,
                TimeUnit.SECONDS
            )
            .build()

        WorkManager.getInstance(context.applicationContext)
            .enqueueUniqueWork(
                NOMBRE_TRABAJO,
                ExistingWorkPolicy.APPEND_OR_REPLACE,
                solicitud
            )
    }
}
