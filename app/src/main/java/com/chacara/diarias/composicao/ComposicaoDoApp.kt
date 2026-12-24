package com.chacara.diarias.composicao

import android.app.AlarmManager
import android.content.Context
import android.content.SharedPreferences
import com.chacara.diarias.acesso.SessaoDeAcesso
import com.chacara.diarias.dados.BancoDeDados
import com.chacara.diarias.dados.backup.ExportadorDeBackup
import com.chacara.diarias.dados.backup.FontesDoBackup
import com.chacara.diarias.lembretes.AgendadorDeLembretesComAlarmManager
import com.chacara.diarias.lembretes.FabricaDeLembretesDoAparelho
import com.chacara.diarias.lembretes.InstanteDoAlarme
import com.chacara.diarias.regras.acesso.PoliticaDeAcesso
import com.chacara.diarias.regras.backup.GeradorDeBackup
import com.chacara.diarias.regras.backup.ImportadorDeBackup
import com.chacara.diarias.regras.backup.LeitorDeBackup
import com.chacara.diarias.regras.lembretes.AgendadorDeLembretes
import com.chacara.diarias.regras.servicos.AgendamentoDeReservas
import com.chacara.diarias.regras.servicos.BloqueioDeDatas
import com.chacara.diarias.regras.servicos.CadastroDeClientes
import com.chacara.diarias.regras.servicos.CalendarioDoMes
import com.chacara.diarias.regras.servicos.HistoricoDeReservas
import com.chacara.diarias.regras.servicos.LembretesDeReservas
import com.chacara.diarias.regras.servicos.MensagemPadraoDoWhatsApp
import com.chacara.diarias.regras.servicos.RelatorioMensal
import com.chacara.diarias.regras.servicos.ReservasDoWidget
import com.chacara.diarias.regras.servicos.ResumoFinanceiro
import com.chacara.diarias.regras.servicos.SugestaoDePreco
import java.time.Clock
import java.time.ZoneId
import kotlinx.coroutines.flow.first

/** Injeção manual: tudo é criado sob demanda e uma única vez. Banco, preferências e relógio podem ser trocados em testes. */
class ComposicaoDoApp(
    private val contexto: Context,
    bancoDeDados: BancoDeDados = BancoDeDados.criar(contexto),
    preferencias: SharedPreferences = contexto.getSharedPreferences(
        FabricaDeLembretesDoAparelho.NOME_DAS_PREFERENCIAS,
        Context.MODE_PRIVATE,
    ),
    private val zona: ZoneId = ZoneId.systemDefault(),
    private val relogio: Clock = Clock.system(zona),
) {
    private val dados = ComposicaoDeDados(bancoDeDados, preferencias, zona)

    val bancoDeDados: BancoDeDados get() = dados.bancoDeDados
    val repositorioDeClientes get() = dados.repositorioDeClientes
    val repositorioDeReservas get() = dados.repositorioDeReservas
    val repositorioDeDatasBloqueadas get() = dados.repositorioDeDatasBloqueadas
    val preferenciaDeAntecedencia get() = dados.preferenciaDeAntecedencia
    val preferenciaDeTabelaDePrecos get() = dados.preferenciaDeTabelaDePrecos
    val preferenciaDeBloqueioAoAbrir get() = dados.preferenciaDeBloqueioAoAbrir

    val agendadorDeLembretes: AgendadorDeLembretes by lazy {
        AgendadorDeLembretesComAlarmManager(
            contexto.applicationContext,
            contexto.getSystemService(AlarmManager::class.java),
            InstanteDoAlarme(zona),
        )
    }

    val lembretesDeReservas by lazy {
        LembretesDeReservas(repositorioDeClientes, preferenciaDeAntecedencia, agendadorDeLembretes, relogio)
    }

    val cadastroDeClientes by lazy { CadastroDeClientes(repositorioDeClientes, repositorioDeReservas) }

    val agendamentoDeReservas by lazy {
        AgendamentoDeReservas(
            repositorioDeReservas,
            repositorioDeDatasBloqueadas,
            SugestaoDePreco(preferenciaDeTabelaDePrecos),
            lembretesDeReservas,
        )
    }

    val bloqueioDeDatas by lazy { BloqueioDeDatas(repositorioDeReservas, repositorioDeDatasBloqueadas) }

    val calendarioDoMes by lazy { CalendarioDoMes(repositorioDeReservas, repositorioDeDatasBloqueadas) }

    val resumoFinanceiro by lazy { ResumoFinanceiro(repositorioDeReservas) }

    val historicoDeReservas by lazy { HistoricoDeReservas(repositorioDeClientes, repositorioDeReservas) }

    val relatorioMensal by lazy { RelatorioMensal(repositorioDeClientes, repositorioDeReservas) }

    val reservasDoWidget by lazy { ReservasDoWidget(repositorioDeClientes, repositorioDeReservas) }

    val mensagemPadraoDoWhatsApp by lazy { MensagemPadraoDoWhatsApp(dados.preferenciaDeMensagemPadraoDoWhatsApp) }

    val exportadorDeBackup by lazy {
        ExportadorDeBackup(
            contexto.applicationContext,
            FontesDoBackup(
                repositorioDeClientes,
                repositorioDeReservas,
                repositorioDeDatasBloqueadas,
                dados.configuracoesDoApp,
            ),
            GeradorDeBackup(),
            relogio,
        )
    }

    val importadorDeBackup by lazy {
        ImportadorDeBackup(LeitorDeBackup(), dados.restauradorDeDados, repositorioDeReservas, lembretesDeReservas)
    }

    val sessaoDeAcesso by lazy { SessaoDeAcesso() }

    /** Lê a preferência "bloqueio ao abrir" no momento da chamada. */
    suspend fun politicaDeAcesso(): PoliticaDeAcesso =
        PoliticaDeAcesso(preferenciaDeBloqueioAoAbrir.observar().first())
}
