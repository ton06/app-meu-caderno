package io.github.ton06.caderno.sinc

import android.content.Context
import androidx.work.Constraints
import androidx.work.ExistingPeriodicWorkPolicy
import androidx.work.ExistingWorkPolicy
import androidx.work.NetworkType
import androidx.work.OneTimeWorkRequestBuilder
import androidx.work.PeriodicWorkRequestBuilder
import androidx.work.WorkManager
import java.util.concurrent.TimeUnit

/**
 * Gatilhos da sincronização (P5 da spec 05). O trabalho único exige rede: sem
 * conexão, o WorkManager espera e roda quando ela volta, mesmo com o app fechado.
 */
class Agendador(private val context: Context) {
    private val comRede = Constraints.Builder().setRequiredNetworkType(NetworkType.CONNECTED).build()

    /** Pede uma sincronização; se já houver uma rodando, a próxima vem logo depois. */
    fun agora() {
        val pedido = OneTimeWorkRequestBuilder<TrabalhoDeSincronizacao>().setConstraints(comRede).build()
        WorkManager.getInstance(context).enqueueUniqueWork(UNICO, ExistingWorkPolicy.APPEND_OR_REPLACE, pedido)
    }

    fun periodico() {
        val pedido = PeriodicWorkRequestBuilder<TrabalhoDeSincronizacao>(15, TimeUnit.MINUTES).setConstraints(comRede).build()
        WorkManager.getInstance(context).enqueueUniquePeriodicWork(PERIODICO, ExistingPeriodicWorkPolicy.KEEP, pedido)
    }

    companion object {
        const val UNICO = "sincronizar"
        const val PERIODICO = "sincronizar-15min"
    }
}
