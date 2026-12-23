package com.chacara.diarias.lembretes

import android.Manifest
import android.app.NotificationManager
import android.content.Context
import android.content.Intent
import android.os.Build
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

        val publicada = gerenciador.activeNotifications.single { it.id == 55 }
        val texto = publicada.notification.extras.getCharSequence("android.text").toString()
        assertEquals("Mariana Silva entra hoje às 14:00", texto)
        assertEquals("lembretes_de_reserva", publicada.notification.channelId)
    }

    @Test
    fun semPermissaoNaoPublicaNada() {
        NotificacaoDeLembrete(contexto, temPermissao = { false }).publicar(56, "Sem permissão")

        assertTrue(gerenciador.activeNotifications.none { it.id == 56 })
    }

    private fun intentDoLembrete(id: Long, texto: String): Intent =
        IntentDoLembrete.criar(contexto, id, texto)

    private fun concederPermissao() {
        if (Build.VERSION.SDK_INT < 33) return
        InstrumentationRegistry.getInstrumentation().uiAutomation
            .grantRuntimePermission(contexto.packageName, Manifest.permission.POST_NOTIFICATIONS)
    }
}
