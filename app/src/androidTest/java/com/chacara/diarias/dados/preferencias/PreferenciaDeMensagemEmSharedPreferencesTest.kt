package com.chacara.diarias.dados.preferencias

import android.content.Context
import androidx.test.core.app.ApplicationProvider
import com.chacara.diarias.regras.mensagens.ResultadoDaMensagemPadrao
import com.chacara.diarias.regras.mensagens.TEXTO_PADRAO_DA_MENSAGEM
import com.chacara.diarias.regras.servicos.MensagemPadraoDoWhatsApp
import kotlinx.coroutines.runBlocking
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Before
import org.junit.Test

class PreferenciaDeMensagemEmSharedPreferencesTest {
    private val nomeDoArquivo = "preferencias-de-teste-da-mensagem"
    private val contexto: Context = ApplicationProvider.getApplicationContext()
    private val preferencias = contexto.getSharedPreferences(nomeDoArquivo, Context.MODE_PRIVATE)

    @Before
    fun limpar() {
        preferencias.edit().clear().commit()
    }

    @After
    fun apagar() {
        contexto.deleteSharedPreferences(nomeDoArquivo)
    }

    @Test
    fun semNadaSalvoDevolveOTextoPadrao() = runBlocking {
        assertEquals(TEXTO_PADRAO_DA_MENSAGEM, novaMensagem().lerMensagemPadraoDoWhatsApp())
    }

    @Test
    fun textoSalvoContinuaDisponivelEmOutraInstancia() = runBlocking {
        novaMensagem().salvarMensagemPadraoDoWhatsApp("Oi, {nome}!")

        assertEquals("Oi, {nome}!", novaMensagem().lerMensagemPadraoDoWhatsApp())
    }

    @Test
    fun textoVazioNaoApagaOAnterior() = runBlocking {
        novaMensagem().salvarMensagemPadraoDoWhatsApp("Oi, {nome}!")

        val resultado = novaMensagem().salvarMensagemPadraoDoWhatsApp("   ")

        assertEquals(ResultadoDaMensagemPadrao.TextoVazio, resultado)
        assertEquals("Oi, {nome}!", novaMensagem().lerMensagemPadraoDoWhatsApp())
    }

    private fun novaMensagem() = MensagemPadraoDoWhatsApp(
        PreferenciaDeMensagemEmSharedPreferences(preferencias, ObservadorDePreferencia(preferencias)),
    )
}
