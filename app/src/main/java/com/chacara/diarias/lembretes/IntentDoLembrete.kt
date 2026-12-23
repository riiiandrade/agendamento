package com.chacara.diarias.lembretes

import android.content.Context
import android.content.Intent

/** Monta e lê o Intent que o alarme entrega ao receptor do lembrete. */
object IntentDoLembrete {
    private const val EXTRA_ID_DA_RESERVA = "id_da_reserva"
    private const val EXTRA_TEXTO = "texto_do_lembrete"

    fun criar(contexto: Context, idDaReserva: Long, texto: String): Intent =
        Intent(contexto, ReceptorDeLembrete::class.java)
            .putExtra(EXTRA_ID_DA_RESERVA, idDaReserva)
            .putExtra(EXTRA_TEXTO, texto)

    fun idDaReserva(intent: Intent): Long = intent.getLongExtra(EXTRA_ID_DA_RESERVA, 0)

    fun texto(intent: Intent): String = intent.getStringExtra(EXTRA_TEXTO).orEmpty()
}
