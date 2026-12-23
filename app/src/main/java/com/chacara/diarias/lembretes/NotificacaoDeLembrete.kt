package com.chacara.diarias.lembretes

import android.Manifest
import android.annotation.SuppressLint
import android.app.NotificationChannel
import android.app.NotificationManager
import android.content.Context
import android.content.pm.PackageManager
import android.os.Build
import androidx.core.app.NotificationCompat
import androidx.core.app.NotificationManagerCompat
import androidx.core.content.ContextCompat
import com.chacara.diarias.R

/** Cria o canal e publica a notificação do lembrete; sem permissão, não faz nada. */
class NotificacaoDeLembrete(
    private val contexto: Context,
    private val temPermissao: () -> Boolean = { permissaoConcedida(contexto) },
) {
    @SuppressLint("MissingPermission")
    fun publicar(idDaReserva: Long, texto: String) {
        if (!temPermissao()) return
        criarCanal()
        val notificacao = NotificationCompat.Builder(contexto, ID_DO_CANAL)
            .setSmallIcon(R.drawable.ic_notificacao_lembrete)
            .setContentTitle(TITULO)
            .setContentText(texto)
            .setPriority(NotificationCompat.PRIORITY_DEFAULT)
            .setAutoCancel(true)
            .build()
        NotificationManagerCompat.from(contexto).notify(idDaReserva.toInt(), notificacao)
    }

    private fun criarCanal() {
        val canal = NotificationChannel(ID_DO_CANAL, NOME_DO_CANAL, NotificationManager.IMPORTANCE_DEFAULT)
        NotificationManagerCompat.from(contexto).createNotificationChannel(canal)
    }

    private companion object {
        fun permissaoConcedida(contexto: Context): Boolean {
            if (Build.VERSION.SDK_INT < Build.VERSION_CODES.TIRAMISU) return true
            val concedida = ContextCompat.checkSelfPermission(contexto, Manifest.permission.POST_NOTIFICATIONS)
            return concedida == PackageManager.PERMISSION_GRANTED
        }

        const val ID_DO_CANAL = "lembretes_de_reserva"
        const val NOME_DO_CANAL = "Lembretes de reserva"
        const val TITULO = "Lembrete de reserva"
    }
}
