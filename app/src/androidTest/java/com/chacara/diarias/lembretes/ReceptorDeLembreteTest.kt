package com.chacara.diarias.lembretes

import android.Manifest
import android.app.NotificationManager
import android.content.Context
import android.content.Intent
import android.os.Build
import android.os.SystemClock
import android.service.notification.StatusBarNotification
import androidx.test.core.app.ApplicationProvider
import androidx.test.platform.app.InstrumentationRegistry
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test

class ReceptorDeLembreteTest {
    private val contexto: Context = ApplicationProvider.getApplicationContext()
    private val gerenciador = contexto.getSystemService(NotificationManager::class.java)

    @Before
    fun preparar() {
        gerenciador.cancelAll()
    }

    @After
    fun limpar() {
        gerenciador.cancelAll()
    }

    @Test
    fun publicaNotificacaoComOTextoEOIdDaReserva() {
        concederPermissao()

        ReceptorDeLembrete().onReceive(contexto, intentDoLembrete(55, "Mariana Silva entra hoje às 14:00"))

        val publicada = aguardarNotificacao(55)
        val texto = publicada.notification.extras.getCharSequence("android.text").toString()
        assertEquals("Mariana Silva entra hoje às 14:00", texto)
        assertEquals("lembretes_de_reserva", publicada.notification.channelId)
    }

    @Test
    fun semPermissaoNaoPublicaNada() {
        NotificacaoDeLembrete(contexto, temPermissao = { false }).publicar(56, "Sem permissão")

        assertTrue(gerenciador.activeNotifications.none { it.id == 56 })
    }

    /** A publicação é assíncrona no sistema: espera até a notificação aparecer. */
    private fun aguardarNotificacao(id: Int): StatusBarNotification {
        val limite = SystemClock.uptimeMillis() + ESPERA_MAXIMA_EM_MILISSEGUNDOS
        while (SystemClock.uptimeMillis() < limite) {
            gerenciador.activeNotifications.firstOrNull { it.id == id }?.let { return it }
            SystemClock.sleep(INTERVALO_EM_MILISSEGUNDOS)
        }
        return gerenciador.activeNotifications.single { it.id == id }
    }

    private companion object {
        const val ESPERA_MAXIMA_EM_MILISSEGUNDOS = 5_000L
        const val INTERVALO_EM_MILISSEGUNDOS = 100L
    }

    private fun intentDoLembrete(id: Long, texto: String): Intent =
        IntentDoLembrete.criar(contexto, id, texto)

    private fun concederPermissao() {
        if (Build.VERSION.SDK_INT < 33) return
        InstrumentationRegistry.getInstrumentation().uiAutomation
            .grantRuntimePermission(contexto.packageName, Manifest.permission.POST_NOTIFICATIONS)
    }
}
