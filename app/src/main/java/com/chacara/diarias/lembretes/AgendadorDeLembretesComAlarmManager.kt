package com.chacara.diarias.lembretes

import android.app.AlarmManager
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import com.chacara.diarias.regras.lembretes.AgendadorDeLembretes
import com.chacara.diarias.regras.lembretes.DadosDoLembrete
import com.chacara.diarias.regras.reservas.IdDaReserva

/** Usa alarme inexato (sem permissão de alarme exato) que também dispara com o aparelho em repouso. */
class AgendadorDeLembretesComAlarmManager(
    private val contexto: Context,
    private val gerenciador: AlarmManager,
    private val instante: InstanteDoAlarme,
) : AgendadorDeLembretes {
    override suspend fun agendar(lembrete: DadosDoLembrete) {
        val intent = IntentDoLembrete.criar(contexto, lembrete.idDaReserva, lembrete.texto)
        val pendente = pendenteDe(lembrete.idDaReserva, intent)
        gerenciador.setAndAllowWhileIdle(
            AlarmManager.RTC_WAKEUP,
            instante.emMilissegundos(lembrete.horario),
            pendente,
        )
    }

    override suspend fun cancelar(idDaReserva: IdDaReserva) {
        val intent = IntentDoLembrete.criar(contexto, idDaReserva.valor, "")
        val pendente = pendenteDe(idDaReserva.valor, intent)
        gerenciador.cancel(pendente)
        pendente.cancel()
    }

    private fun pendenteDe(idDaReserva: Long, intent: Intent): PendingIntent =
        PendingIntent.getBroadcast(
            contexto,
            idDaReserva.toInt(),
            intent,
            PendingIntent.FLAG_IMMUTABLE or PendingIntent.FLAG_UPDATE_CURRENT,
        )
}
