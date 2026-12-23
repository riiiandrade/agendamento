package com.chacara.diarias.lembretes

import android.app.PendingIntent
import android.content.Context
import android.content.Intent

/** Auxiliar dos testes: procura o PendingIntent do lembrete sem criá-lo. */
object PendingIntentDoLembrete {
    fun existente(contexto: Context, idDaReserva: Long): PendingIntent? =
        PendingIntent.getBroadcast(
            contexto,
            idDaReserva.toInt(),
            Intent(contexto, ReceptorDeLembrete::class.java),
            PendingIntent.FLAG_NO_CREATE or PendingIntent.FLAG_IMMUTABLE,
        )
}
