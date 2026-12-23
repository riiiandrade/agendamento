package com.chacara.diarias.dados.preferencias

import android.content.Context
import androidx.test.core.app.ApplicationProvider
import com.chacara.diarias.regras.lembretes.HorasAntes
import com.chacara.diarias.regras.lembretes.NoDiaDaEntrada
import com.chacara.diarias.regras.preco.TabelaDePrecos
import com.chacara.diarias.regras.valores.Valor
import kotlinx.coroutines.async
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.take
import kotlinx.coroutines.flow.toList
import kotlinx.coroutines.runBlocking
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test

class PreferenciasTest {
    private val nomeDoArquivo = "preferencias-de-teste"
    private val contexto: Context = ApplicationProvider.getApplicationContext()
    private val preferencias = contexto.getSharedPreferences(nomeDoArquivo, Context.MODE_PRIVATE)
    private val observador = ObservadorDePreferencia(preferencias)

    @Before
    fun limpar() {
        preferencias.edit().clear().commit()
    }

    @After
    fun apagar() {
        contexto.deleteSharedPreferences(nomeDoArquivo)
    }

    @Test
    fun padroesIniciais() = runBlocking {
        val tabela = PreferenciaDeTabelaDePrecosEmSharedPreferences(preferencias, observador).observar().first()

        assertEquals(Valor.ZERO, tabela.valorDoDiaDeSemana())
        assertEquals(Valor.ZERO, tabela.valorDoFimDeSemana())
        assertEquals(NoDiaDaEntrada, PreferenciaDeAntecedenciaEmSharedPreferences(preferencias, observador).observar().first())
        assertTrue(PreferenciaDeBloqueioEmSharedPreferences(preferencias, observador).observar().first())
    }

    @Test
    fun salvaELeTabelaDePrecos() = runBlocking {
        val preferencia = PreferenciaDeTabelaDePrecosEmSharedPreferences(preferencias, observador)
        val tabela = TabelaDePrecos(Valor.deReais("450.00"), Valor.deReais("600.50"))

        preferencia.salvar(tabela)

        assertEquals(tabela, preferencia.observar().first())
    }

    @Test
    fun salvaELeAntecedencia() = runBlocking {
        val preferencia = PreferenciaDeAntecedenciaEmSharedPreferences(preferencias, observador)

        preferencia.salvar(HorasAntes(12))

        assertEquals(HorasAntes(12), preferencia.observar().first())
    }

    @Test
    fun salvaELeBloqueioAoAbrir() = runBlocking {
        val preferencia = PreferenciaDeBloqueioEmSharedPreferences(preferencias, observador)

        preferencia.salvar(false)

        assertEquals(false, preferencia.observar().first())
    }

    @Test
    fun fluxoEmiteNovoValorAposSalvar() = runBlocking {
        val preferencia = PreferenciaDeBloqueioEmSharedPreferences(preferencias, observador)
        val deferido = async { preferencia.observar().take(2).toList() }
        delay(300)

        preferencia.salvar(false)

        assertEquals(listOf(true, false), deferido.await())
    }
}
