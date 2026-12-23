package com.chacara.diarias.estado.acesso

import com.chacara.diarias.acesso.SessaoDeAcesso
import com.chacara.diarias.estado.RegraDeDispatcherPrincipal
import com.chacara.diarias.regras.acesso.PoliticaDeAcesso
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.test.advanceUntilIdle
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test

@OptIn(ExperimentalCoroutinesApi::class)
class AcessoViewModelTest {
    @get:Rule
    val regraDeDispatcher = RegraDeDispatcherPrincipal()

    @Test
    fun liberaDiretoQuandoPoliticaNaoExigeAutenticacao() = runTest {
        val sessao = SessaoDeAcesso()
        val viewModel = AcessoViewModel(
            obterPolitica = { PoliticaDeAcesso(bloqueioAoAbrir = false) },
            sessao = sessao,
        )
        advanceUntilIdle()

        assertEquals(SituacaoDeAcesso.LIBERADO, viewModel.estado.value.situacao)
    }

    @Test
    fun exigeAutenticacaoEAtualizaSessaoAoLiberarOuMostraErroAoFalhar() = runTest {
        val sessao = SessaoDeAcesso()
        val viewModel = AcessoViewModel(
            obterPolitica = { PoliticaDeAcesso(bloqueioAoAbrir = true) },
            sessao = sessao,
        )
        advanceUntilIdle()

        assertEquals(SituacaoDeAcesso.BLOQUEADO, viewModel.estado.value.situacao)
        assertTrue(viewModel.estado.value.deveSolicitarAutenticacao)

        viewModel.registrarFalha()
        assertEquals(SituacaoDeAcesso.BLOQUEADO, viewModel.estado.value.situacao)
        assertFalse(viewModel.estado.value.deveSolicitarAutenticacao)
        assertTrue(viewModel.estado.value.falhouAutenticacao)

        viewModel.tentarNovamente()
        assertTrue(viewModel.estado.value.deveSolicitarAutenticacao)

        viewModel.registrarLiberacao()
        assertEquals(SituacaoDeAcesso.LIBERADO, viewModel.estado.value.situacao)
        assertTrue(sessao.estaAutenticada())
    }
}
