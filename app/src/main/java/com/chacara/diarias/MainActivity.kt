package com.chacara.diarias

import android.graphics.Color as CorAndroid
import android.os.Bundle
import androidx.activity.SystemBarStyle
import androidx.activity.compose.BackHandler
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.fragment.app.FragmentActivity
import com.chacara.diarias.acesso.AutenticadorDoAparelho
import com.chacara.diarias.composicao.AplicacaoDiarias
import com.chacara.diarias.composicao.ComposicaoDoApp
import com.chacara.diarias.estado.acesso.AcessoViewModel
import com.chacara.diarias.estado.acesso.SituacaoDeAcesso
import com.chacara.diarias.telas.acesso.TelaDeBloqueioDeAcesso
import com.chacara.diarias.telas.componentes.SolicitadorDePermissaoDeNotificacao
import com.chacara.diarias.telas.navegacao.AppDeDiarias
import com.chacara.diarias.telas.navegacao.DependenciasDoFrontEnd
import com.chacara.diarias.telas.navegacao.NavegadorDoApp
import com.chacara.diarias.telas.tema.AgendamentoTheme

class MainActivity : FragmentActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge(
            statusBarStyle = SystemBarStyle.dark(CorAndroid.TRANSPARENT),
            navigationBarStyle = SystemBarStyle.dark(CorAndroid.TRANSPARENT),
        )
        val composicao = (application as AplicacaoDiarias).composicao
        val autenticador = AutenticadorDoAparelho(this)
        val dependencias = DependenciasDoFrontEnd.de(composicao) { intent ->
            startActivity(intent)
        }
        setContent {
            AgendamentoTheme {
                ConteudoPrincipal(composicao, autenticador, dependencias)
            }
        }
    }
}

@Composable
private fun ConteudoPrincipal(
    composicao: ComposicaoDoApp,
    autenticador: AutenticadorDoAparelho,
    dependencias: DependenciasDoFrontEnd,
) {
    val acessoViewModel = remember(composicao) {
        AcessoViewModel(
            obterPolitica = { composicao.politicaDeAcesso() },
            sessao = composicao.sessaoDeAcesso,
        )
    }
    val estadoDeAcesso by acessoViewModel.estado.collectAsState()

    LaunchedEffect(estadoDeAcesso.deveSolicitarAutenticacao) {
        if (!estadoDeAcesso.deveSolicitarAutenticacao) return@LaunchedEffect
        acessoViewModel.marcarSolicitacaoIniciada()
        autenticador.autenticar(
            aoLiberar = acessoViewModel::registrarLiberacao,
            aoFalhar = acessoViewModel::registrarFalha,
        )
    }

    when (estadoDeAcesso.situacao) {
        SituacaoDeAcesso.VERIFICANDO -> Box(modifier = Modifier.fillMaxSize())
        SituacaoDeAcesso.BLOQUEADO -> TelaDeBloqueioDeAcesso(
            estado = estadoDeAcesso,
            aoTentarNovamente = acessoViewModel::tentarNovamente,
        )
        SituacaoDeAcesso.LIBERADO -> AppLiberado(dependencias)
    }
}

@Composable
private fun AppLiberado(dependencias: DependenciasDoFrontEnd) {
    val navegador = remember { NavegadorDoApp() }
    BackHandler(enabled = !navegador.exibeBarraInferior()) {
        navegador.voltar()
    }
    SolicitadorDePermissaoDeNotificacao()
    AppDeDiarias(dependencias = dependencias, navegador = navegador)
}
