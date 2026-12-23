package com.chacara.diarias.lembretes

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch

/** Depois de reiniciar o aparelho, os alarmes somem: reagenda todos os lembretes futuros. */
class ReceptorDeReinicializacao : BroadcastReceiver() {
    override fun onReceive(contexto: Context, intent: Intent) {
        if (intent.action != Intent.ACTION_BOOT_COMPLETED) return
        val fabrica = FabricaDeLembretesDoAparelho(contexto.applicationContext)
        val pendente = goAsync()
        CoroutineScope(Dispatchers.Default).launch {
            try {
                fabrica.reagendarTodos()
            } finally {
                pendente.finish()
            }
        }
    }
}
