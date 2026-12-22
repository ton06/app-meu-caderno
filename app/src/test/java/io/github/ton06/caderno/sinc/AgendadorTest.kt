package io.github.ton06.caderno.sinc

import android.content.Context
import androidx.test.core.app.ApplicationProvider
import androidx.work.ListenableWorker
import androidx.work.NetworkType
import androidx.work.WorkInfo
import androidx.work.WorkManager
import androidx.work.testing.TestListenableWorkerBuilder
import androidx.work.testing.WorkManagerTestInitHelper
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner

@RunWith(RobolectricTestRunner::class)
class AgendadorTest {
    private val context = ApplicationProvider.getApplicationContext<Context>()

    @Before
    fun iniciar() = WorkManagerTestInitHelper.initializeTestWorkManager(context)

    @Test
    fun trabalhoUnicoEsperaARede() {
        Agendador(context).agora()
        val info = WorkManager.getInstance(context).getWorkInfosForUniqueWork(Agendador.UNICO).get().single()
        assertEquals(WorkInfo.State.ENQUEUED, info.state)
        assertEquals(NetworkType.CONNECTED, info.constraints.requiredNetworkType)
    }

    @Test
    fun periodicoDe15Minutos() {
        Agendador(context).periodico()
        Agendador(context).periodico()
        val infos = WorkManager.getInstance(context).getWorkInfosForUniqueWork(Agendador.PERIODICO).get()
        assertEquals(1, infos.size)
        assertEquals(15 * 60 * 1000L, infos.single().periodicityInfo!!.repeatIntervalMillis)
    }

    @Test
    fun semServidorOTrabalhoTerminaSemFazerNada() = runTest {
        val trabalho = TestListenableWorkerBuilder<TrabalhoDeSincronizacao>(context).build()
        assertEquals(ListenableWorker.Result.success(), trabalho.doWork())
    }
}
