package io.github.ton06.caderno.sinc

import android.content.Context
import androidx.work.CoroutineWorker
import androidx.work.WorkerParameters
import io.github.ton06.caderno.CadernoApp
import io.github.ton06.caderno.rede.ErroDoServidor

/** Roda a sincronização do espaço ativo; sem rede ou com servidor fora, tenta de novo depois. */
class TrabalhoDeSincronizacao(context: Context, params: WorkerParameters) : CoroutineWorker(context, params) {
    override suspend fun doWork(): Result {
        val app = applicationContext as CadernoApp
        return when (app.sincronizacao.executar()) {
            is ErroDoServidor.Inacessivel, is ErroDoServidor.Http -> Result.retry()
            else -> Result.success()
        }
    }
}
