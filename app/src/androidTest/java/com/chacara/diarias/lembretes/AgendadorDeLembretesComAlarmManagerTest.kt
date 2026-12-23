package com.chacara.diarias.lembretes

import android.app.AlarmManager
import android.content.Context
import androidx.test.core.app.ApplicationProvider
import com.chacara.diarias.regras.lembretes.DadosDoLembrete
import com.chacara.diarias.regras.reservas.IdDaReserva
import java.time.LocalDateTime
import java.time.ZoneId
import kotlinx.coroutines.runBlocking
import org.junit.After
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Test

class AgendadorDeLembretesComAlarmManagerTest {
    private val contexto: Context = ApplicationProvider.getApplicationContext()
    private val gerenciador = contexto.getSystemService(AlarmManager::class.java)
    private val agendador = AgendadorDeLembretesComAlarmManager(
        contexto,
        gerenciador,
        InstanteDoAlarme(ZoneId.of("America/Sao_Paulo")),
    )
    private val idDaReserva = 7101L
    private val lembrete = DadosDoLembrete(idDaReserva, LocalDateTime.of(2035, 5, 4, 8, 0), "Mariana entra hoje às 14:00")

    @After
    fun limpar() = runBlocking {
        agendador.cancelar(IdDaReserva(idDaReserva))
    }

    @Test
    fun agendarCriaOPendingIntentDaReserva() = runBlocking {
        assertNull(PendingIntentDoLembrete.existente(contexto, idDaReserva))

        agendador.agendar(lembrete)

        assertNotNull(PendingIntentDoLembrete.existente(contexto, idDaReserva))
    }

    @Test
    fun agendarDeNovoSubstituiSemDuplicar() = runBlocking {
        agendador.agendar(lembrete)
        agendador.agendar(lembrete.copy(texto = "Outro texto"))

        assertNotNull(PendingIntentDoLembrete.existente(contexto, idDaReserva))
    }

    @Test
    fun cancelarRemoveOPendingIntent() = runBlocking {
        agendador.agendar(lembrete)

        agendador.cancelar(IdDaReserva(idDaReserva))

        assertNull(PendingIntentDoLembrete.existente(contexto, idDaReserva))
    }

    @Test
    fun cancelarSemAgendamentoNaoFalha() = runBlocking {
        agendador.cancelar(IdDaReserva(idDaReserva))

        assertNull(PendingIntentDoLembrete.existente(contexto, idDaReserva))
    }
}
