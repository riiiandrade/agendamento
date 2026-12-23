package com.chacara.diarias.lembretes

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent

/** Recebe o alarme e mostra a notificação do lembrete. */
class ReceptorDeLembrete : BroadcastReceiver() {
    override fun onReceive(contexto: Context, intent: Intent) {
        NotificacaoDeLembrete(contexto).publicar(IntentDoLembrete.idDaReserva(intent), IntentDoLembrete.texto(intent))
    }
}
