package com.chacara.diarias.telas.navegacao

import android.content.Context
import android.content.Intent
import android.net.Uri
import androidx.activity.compose.BackHandler
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.consumeWindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Scaffold
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import com.chacara.diarias.estado.bloqueio.BloqueioDeDatasViewModel
import com.chacara.diarias.estado.calendario.CalendarioViewModel
import com.chacara.diarias.estado.clientes.CadastroDeClienteViewModel
import com.chacara.diarias.estado.clientes.FichaDoClienteViewModel
import com.chacara.diarias.estado.clientes.ListaDeClientesViewModel
import com.chacara.diarias.estado.configuracoes.ConfiguracoesViewModel
import com.chacara.diarias.estado.dia.DetalheDoDiaViewModel
import com.chacara.diarias.estado.reserva.DetalheDaReservaViewModel
import com.chacara.diarias.estado.reserva.FormularioDeReservaViewModel
import com.chacara.diarias.estado.reserva.montarLinkDoWhatsApp
import com.chacara.diarias.estado.resumo.ResumoFinanceiroViewModel
import com.chacara.diarias.composicao.ComposicaoDoApp
import com.chacara.diarias.regras.backup.ResultadoDaImportacao
import com.chacara.diarias.regras.clientes.IdDoCliente
import com.chacara.diarias.regras.preferencias.PreferenciaDeAntecedenciaDoLembrete
import com.chacara.diarias.regras.preferencias.PreferenciaDeBloqueioAoAbrir
import com.chacara.diarias.regras.preferencias.PreferenciaDeTabelaDePrecos
import com.chacara.diarias.regras.repositorios.RepositorioDeClientes
import com.chacara.diarias.regras.repositorios.RepositorioDeReservas
import com.chacara.diarias.regras.reservas.IdDaReserva
import com.chacara.diarias.regras.servicos.AgendamentoDeReservas
import com.chacara.diarias.regras.servicos.BloqueioDeDatas
import com.chacara.diarias.regras.servicos.CadastroDeClientes
import com.chacara.diarias.regras.servicos.CalendarioDoMes
import com.chacara.diarias.regras.servicos.HistoricoDeReservas
import com.chacara.diarias.regras.servicos.MensagemPadraoDoWhatsApp
import com.chacara.diarias.regras.servicos.RelatorioMensal
import com.chacara.diarias.regras.servicos.ResumoFinanceiro
import com.chacara.diarias.telas.bloqueio.TelaDeBloqueioDeDatas
import com.chacara.diarias.telas.calendario.TelaDoCalendario
import com.chacara.diarias.telas.clientes.TelaDaFichaDoCliente
import com.chacara.diarias.telas.clientes.TelaDeCadastroDeCliente
import com.chacara.diarias.telas.clientes.TelaDeListaDeClientes
import com.chacara.diarias.telas.componentes.AbaPrincipal
import com.chacara.diarias.telas.componentes.BarraInferiorDeNavegacao
import com.chacara.diarias.telas.configuracoes.AcoesDasConfiguracoes
import com.chacara.diarias.telas.configuracoes.TelaDeConfiguracoes
import com.chacara.diarias.telas.dia.PainelAnimadoDoDia
import com.chacara.diarias.telas.dia.TelaDoDetalheDoDia
import com.chacara.diarias.telas.reserva.AcoesDoDetalheDaReserva
import com.chacara.diarias.telas.reserva.AcoesDoFormularioDeReserva
import com.chacara.diarias.telas.reserva.TelaDoDetalheDaReserva
import com.chacara.diarias.telas.reserva.TelaDoFormularioDeReserva
import com.chacara.diarias.telas.resumo.ExportadorDeRelatorioPdf
import com.chacara.diarias.telas.resumo.TelaDoResumoFinanceiro
import java.time.LocalDate
import java.time.YearMonth

sealed interface RotaDoApp {
    data object Calendario : RotaDoApp
    data object ListaDeClientes : RotaDoApp
    data object ResumoFinanceiro : RotaDoApp
    data object Configuracoes : RotaDoApp
    data class DetalheDoDia(val data: LocalDate) : RotaDoApp
    data class FormularioDeReserva(
        val dataInicial: LocalDate = LocalDate.now(),
        val idDaReserva: IdDaReserva = IdDaReserva.NOVA,
        val idDoClienteSelecionado: IdDoCliente? = null,
    ) : RotaDoApp
    data class DetalheDaReserva(val idDaReserva: IdDaReserva) : RotaDoApp
    data class CadastroDeCliente(
        val idDoCliente: IdDoCliente = IdDoCliente.NOVO,
        val retornarParaFormularioDeReserva: Boolean = false,
    ) : RotaDoApp
    data class FichaDoCliente(val idDoCliente: IdDoCliente) : RotaDoApp
    data class BloqueioDeDatas(val dataInicial: LocalDate? = null) : RotaDoApp
}

/** Contrato de dependências que liga o front-end aos serviços de regras e preferências. */
data class DependenciasDoFrontEnd(
    val calendarioDoMes: CalendarioDoMes,
    val agendamentoDeReservas: AgendamentoDeReservas,
    val cadastroDeClientes: CadastroDeClientes,
    val bloqueioDeDatas: BloqueioDeDatas,
    val resumoFinanceiro: ResumoFinanceiro,
    val repositorioDeReservas: RepositorioDeReservas,
    val repositorioDeClientes: RepositorioDeClientes,
    val preferenciaDeAntecedencia: PreferenciaDeAntecedenciaDoLembrete,
    val preferenciaDeBloqueio: PreferenciaDeBloqueioAoAbrir,
    val preferenciaDeTabela: PreferenciaDeTabelaDePrecos,
    val exportarBackup: suspend () -> Unit,
    val importarBackup: suspend (String) -> ResultadoDaImportacao,
    val mensagemPadraoDoWhatsApp: MensagemPadraoDoWhatsApp,
    val historicoDeReservas: HistoricoDeReservas,
    val relatorioMensal: RelatorioMensal,
) {
    companion object {
        fun de(
            composicao: ComposicaoDoApp,
            aoCompartilharBackup: (android.content.Intent) -> Unit,
        ): DependenciasDoFrontEnd = DependenciasDoFrontEnd(
            calendarioDoMes = composicao.calendarioDoMes,
            agendamentoDeReservas = composicao.agendamentoDeReservas,
            cadastroDeClientes = composicao.cadastroDeClientes,
            bloqueioDeDatas = composicao.bloqueioDeDatas,
            resumoFinanceiro = composicao.resumoFinanceiro,
            repositorioDeReservas = composicao.repositorioDeReservas,
            repositorioDeClientes = composicao.repositorioDeClientes,
            preferenciaDeAntecedencia = composicao.preferenciaDeAntecedencia,
            preferenciaDeBloqueio = composicao.preferenciaDeBloqueioAoAbrir,
            preferenciaDeTabela = composicao.preferenciaDeTabelaDePrecos,
            exportarBackup = {
                val intent = composicao.exportadorDeBackup.exportar()
                aoCompartilharBackup(intent)
            },
            importarBackup = composicao.importadorDeBackup::importar,
            mensagemPadraoDoWhatsApp = composicao.mensagemPadraoDoWhatsApp,
            historicoDeReservas = composicao.historicoDeReservas,
            relatorioMensal = composicao.relatorioMensal,
        )
    }
}

class NavegadorDoApp(rotaInicial: RotaDoApp = RotaDoApp.Calendario) {
    private val pilha = mutableStateListOf(rotaInicial)

    var ultimaAcaoFoiVoltar: Boolean = false
        private set

    val rotaAtual: RotaDoApp
        get() = pilha.last()

    val abaAtual: AbaPrincipal
        get() = abaDe(pilha.first())

    fun exibeBarraInferior(): Boolean = rotaAtual in ROTAS_RAIZ

    fun selecionarAba(aba: AbaPrincipal) {
        ultimaAcaoFoiVoltar = false
        val destino = rotaDe(aba)
        pilha.clear()
        pilha.add(destino)
    }

    fun abrir(rota: RotaDoApp) {
        ultimaAcaoFoiVoltar = false
        pilha.add(rota)
    }

    fun voltar(): Boolean {
        if (pilha.size <= 1) return false
        ultimaAcaoFoiVoltar = true
        pilha.removeAt(pilha.lastIndex)
        return true
    }

    fun substituirTopo(rota: RotaDoApp) {
        ultimaAcaoFoiVoltar = false
        pilha[pilha.lastIndex] = rota
    }

    private fun abaDe(rota: RotaDoApp): AbaPrincipal = when (rota) {
        RotaDoApp.ListaDeClientes -> AbaPrincipal.CLIENTES
        RotaDoApp.ResumoFinanceiro -> AbaPrincipal.FINANCEIRO
        RotaDoApp.Configuracoes -> AbaPrincipal.CONFIGURACOES
        else -> AbaPrincipal.CALENDARIO
    }

    private fun rotaDe(aba: AbaPrincipal): RotaDoApp = when (aba) {
        AbaPrincipal.CALENDARIO -> RotaDoApp.Calendario
        AbaPrincipal.CLIENTES -> RotaDoApp.ListaDeClientes
        AbaPrincipal.FINANCEIRO -> RotaDoApp.ResumoFinanceiro
        AbaPrincipal.CONFIGURACOES -> RotaDoApp.Configuracoes
    }

    private companion object {
        val ROTAS_RAIZ = setOf<RotaDoApp>(
            RotaDoApp.Calendario,
            RotaDoApp.ListaDeClientes,
            RotaDoApp.ResumoFinanceiro,
            RotaDoApp.Configuracoes,
        )
    }
}

@Composable
fun AppDeDiarias(
    dependencias: DependenciasDoFrontEnd,
    navegador: NavegadorDoApp = remember { NavegadorDoApp() },
) {
    val calendarioViewModel = remember(dependencias) {
        CalendarioViewModel(
            calendarioDoMes = dependencias.calendarioDoMes,
            repositorioDeReservas = dependencias.repositorioDeReservas,
            repositorioDeClientes = dependencias.repositorioDeClientes,
        )
    }
    val clientesViewModel = remember(dependencias) {
        ListaDeClientesViewModel(dependencias.cadastroDeClientes)
    }
    val contexto = LocalContext.current
    val resumoViewModel = remember(dependencias, contexto) {
        val exportadorPdf = ExportadorDeRelatorioPdf(contexto)
        ResumoFinanceiroViewModel(
            dependencias.resumoFinanceiro,
            dependencias.repositorioDeReservas,
            dependencias.repositorioDeClientes,
            acaoDeBuscarDadosDoRelatorio = dependencias.relatorioMensal::dadosDoRelatorioMensal,
            acaoDeGerarECompartilharPdf = { mes, dados ->
                val intent = exportadorPdf.gerarECompartilhar(mes, dados)
                contexto.startActivity(intent)
            },
        )
    }
    val configuracoesViewModel = remember(dependencias) {
        ConfiguracoesViewModel(
            dependencias.preferenciaDeAntecedencia,
            dependencias.preferenciaDeBloqueio,
            dependencias.preferenciaDeTabela,
            dependencias.agendamentoDeReservas,
            dependencias.exportarBackup,
            dependencias.importarBackup,
            dependencias.mensagemPadraoDoWhatsApp::lerMensagemPadraoDoWhatsApp,
            dependencias.mensagemPadraoDoWhatsApp::salvarMensagemPadraoDoWhatsApp,
        )
    }

    Scaffold(
        bottomBar = {
            if (navegador.exibeBarraInferior()) {
                BarraInferiorDeNavegacao(
                    abaAtual = navegador.abaAtual,
                    aoSelecionarAba = { navegador.selecionarAba(it) },
                )
            }
        },
    ) { espacamento ->
        Box(
            modifier = Modifier
                .padding(espacamento)
                .consumeWindowInsets(espacamento),
        ) {
            ConteudoAnimadoDeRota(
                rotaAtual = navegador.rotaAtual,
                voltando = navegador.ultimaAcaoFoiVoltar,
            ) { rota ->
                ConteudoDaRota(
                    rota = rota,
                    navegador = navegador,
                    dependencias = dependencias,
                    calendarioViewModel = calendarioViewModel,
                    clientesViewModel = clientesViewModel,
                    resumoViewModel = resumoViewModel,
                    configuracoesViewModel = configuracoesViewModel,
                )
            }
        }
    }
}

@Composable
private fun ConteudoDaRota(
    rota: RotaDoApp,
    navegador: NavegadorDoApp,
    dependencias: DependenciasDoFrontEnd,
    calendarioViewModel: CalendarioViewModel,
    clientesViewModel: ListaDeClientesViewModel,
    resumoViewModel: ResumoFinanceiroViewModel,
    configuracoesViewModel: ConfiguracoesViewModel,
) {
    when (rota) {
        RotaDoApp.Calendario -> SecaoDoCalendario(calendarioViewModel, dependencias, navegador)
        RotaDoApp.ListaDeClientes -> SecaoDeListaDeClientes(clientesViewModel, navegador)
        RotaDoApp.ResumoFinanceiro -> SecaoDeResumoFinanceiro(resumoViewModel, navegador)
        RotaDoApp.Configuracoes -> SecaoDeConfiguracoes(configuracoesViewModel)
        is RotaDoApp.DetalheDoDia -> SecaoDoDetalheDoDia(rota.data, dependencias, navegador)
        is RotaDoApp.FormularioDeReserva -> SecaoDoFormularioDeReserva(rota, dependencias, navegador)
        is RotaDoApp.DetalheDaReserva -> SecaoDoDetalheDaReserva(rota.idDaReserva, dependencias, navegador)
        is RotaDoApp.CadastroDeCliente -> SecaoDeCadastroDeCliente(rota, dependencias, navegador)
        is RotaDoApp.FichaDoCliente -> SecaoDaFichaDoCliente(rota.idDoCliente, dependencias, navegador)
        is RotaDoApp.BloqueioDeDatas -> SecaoDeBloqueioDeDatas(rota.dataInicial, dependencias, navegador)
    }
}

@Composable
private fun SecaoDoCalendario(
    viewModel: CalendarioViewModel,
    dependencias: DependenciasDoFrontEnd,
    navegador: NavegadorDoApp,
) {
    val estado by viewModel.estado.collectAsState()
    var diaAbertoNoPainel by remember { mutableStateOf<LocalDate?>(null) }

    BackHandler(enabled = diaAbertoNoPainel != null) {
        diaAbertoNoPainel = null
    }

    Box(modifier = Modifier.fillMaxSize()) {
        TelaDoCalendario(
            estado = estado,
            aoVoltarMes = viewModel::voltarMes,
            aoAvancarMes = viewModel::avancarMes,
            aoSelecionarDia = { data ->
                viewModel.selecionarDia(data)
                diaAbertoNoPainel = data
            },
            aoNovaReserva = { navegador.abrir(RotaDoApp.FormularioDeReserva()) },
            aoBloquearDatas = { navegador.abrir(RotaDoApp.BloqueioDeDatas()) },
        )
        PainelAnimadoDoDia(
            visivel = diaAbertoNoPainel != null,
            modifier = Modifier.fillMaxSize(),
        ) {
            val dataDoPainel = diaAbertoNoPainel ?: estado.diaSelecionado ?: LocalDate.now()
            SecaoDoDetalheDoDia(
                data = dataDoPainel,
                dependencias = dependencias,
                navegador = navegador,
                aoFechar = { diaAbertoNoPainel = null },
            )
        }
    }
}

@Composable
private fun SecaoDeListaDeClientes(viewModel: ListaDeClientesViewModel, navegador: NavegadorDoApp) {
    val estado by viewModel.estado.collectAsState()
    TelaDeListaDeClientes(
        estado = estado,
        aoAtualizarBusca = viewModel::atualizarBusca,
        aoSelecionarCliente = { id -> navegador.abrir(RotaDoApp.FichaDoCliente(IdDoCliente(id))) },
        aoNovoCliente = { navegador.abrir(RotaDoApp.CadastroDeCliente()) },
    )
}

@Composable
private fun SecaoDeResumoFinanceiro(viewModel: ResumoFinanceiroViewModel, navegador: NavegadorDoApp) {
    val estado by viewModel.estado.collectAsState()
    TelaDoResumoFinanceiro(
        estado = estado,
        aoVoltarMes = viewModel::voltarMes,
        aoAvancarMes = viewModel::avancarMes,
        aoAbrirReserva = { id -> navegador.abrir(RotaDoApp.DetalheDaReserva(IdDaReserva(id))) },
        aoGerarRelatorio = viewModel::gerarRelatorioDoMes,
    )
}

@Composable
private fun SecaoDeConfiguracoes(viewModel: ConfiguracoesViewModel) {
    val estado by viewModel.estado.collectAsState()
    val contexto = LocalContext.current
    val escopo = rememberCoroutineScope()
    val seletorDeArquivo = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.OpenDocument(),
    ) { uri ->
        if (uri == null) return@rememberLauncherForActivityResult
        escopo.launch {
            val conteudo = lerTextoDoArquivo(contexto, uri)
            if (conteudo == null) {
                viewModel.registrarErroDeLeituraDoBackup()
                return@launch
            }
            viewModel.solicitarConfirmacaoDeImportacao(conteudo)
        }
    }
    TelaDeConfiguracoes(
        estado = estado,
        acoes = AcoesDasConfiguracoes(
            aoSelecionarNoDiaDaEntrada = viewModel::selecionarNoDiaDaEntrada,
            aoSalvarHorasAntes = viewModel::salvarHorasAntes,
            aoAlternarBloqueioAoAbrir = viewModel::alternarBloqueioAoAbrir,
            aoAtualizarValorDiaDeSemana = viewModel::atualizarValorDiaDeSemana,
            aoAtualizarValorFimDeSemana = viewModel::atualizarValorFimDeSemana,
            aoSalvarTabelaDePrecos = viewModel::salvarTabelaDePrecos,
            aoExportarBackup = viewModel::exportarBackup,
            aoImportarBackup = { seletorDeArquivo.launch(arrayOf("application/json")) },
            aoCancelarImportacao = viewModel::cancelarImportacao,
            aoConfirmarImportacao = viewModel::confirmarImportacao,
            aoAtualizarMensagemWhatsApp = viewModel::atualizarMensagemWhatsApp,
            aoSalvarMensagemWhatsApp = viewModel::salvarMensagemWhatsApp,
        ),
    )
}

private suspend fun lerTextoDoArquivo(contexto: Context, uri: Uri): String? =
    withContext(Dispatchers.IO) {
        runCatching {
            contexto.contentResolver.openInputStream(uri)?.bufferedReader()?.use { it.readText() }
        }.getOrNull()
    }

@Composable
private fun SecaoDoDetalheDoDia(
    data: LocalDate,
    dependencias: DependenciasDoFrontEnd,
    navegador: NavegadorDoApp,
    aoFechar: () -> Unit = { navegador.voltar() },
) {
    val viewModel = remember(data, dependencias) {
        DetalheDoDiaViewModel(
            data,
            dependencias.repositorioDeReservas,
            dependencias.repositorioDeClientes,
            dependencias.bloqueioDeDatas,
        )
    }
    val estado by viewModel.estado.collectAsState()
    TelaDoDetalheDoDia(
        estado = estado,
        aoVoltar = aoFechar,
        aoAbrirReserva = { id -> navegador.abrir(RotaDoApp.DetalheDaReserva(IdDaReserva(id))) },
        aoNovaReserva = { navegador.abrir(RotaDoApp.FormularioDeReserva(dataInicial = data)) },
        aoBloquearDia = { navegador.abrir(RotaDoApp.BloqueioDeDatas(dataInicial = data)) },
        aoDesbloquearDia = viewModel::desbloquearDia,
    )
}

@Composable
private fun SecaoDoFormularioDeReserva(
    rota: RotaDoApp.FormularioDeReserva,
    dependencias: DependenciasDoFrontEnd,
    navegador: NavegadorDoApp,
) {
    val viewModel = remember(rota.dataInicial, rota.idDaReserva, dependencias) {
        FormularioDeReservaViewModel(
            dependencias.agendamentoDeReservas,
            dependencias.cadastroDeClientes,
            dependencias.repositorioDeReservas,
            dependencias.repositorioDeClientes,
            rota.dataInicial,
            rota.idDaReserva,
        )
    }
    LaunchedEffect(rota.idDoClienteSelecionado) {
        rota.idDoClienteSelecionado?.let { viewModel.selecionarClientePorId(it) }
    }
    val estado by viewModel.estado.collectAsState()
    LaunchedEffect(estado.salvaComSucesso) {
        if (estado.salvaComSucesso) navegador.voltar()
    }
    TelaDoFormularioDeReserva(
        estado = estado,
        acoes = AcoesDoFormularioDeReserva(
            aoAtualizarBuscaDeCliente = viewModel::atualizarBuscaDeCliente,
            aoSelecionarCliente = viewModel::selecionarCliente,
            aoCadastrarNovoCliente = {
                navegador.abrir(RotaDoApp.CadastroDeCliente(retornarParaFormularioDeReserva = true))
            },
            aoAtualizarEntrada = viewModel::atualizarEntrada,
            aoAtualizarSaida = viewModel::atualizarSaida,
            aoAtualizarValorTotal = viewModel::atualizarValorTotalManual,
            aoRestaurarCalculoAutomatico = viewModel::restaurarCalculoAutomatico,
            aoAtualizarValorRecebido = viewModel::atualizarValorRecebido,
            aoSalvar = viewModel::salvar,
            aoCancelar = { navegador.voltar() },
        ),
    )
}

@Composable
private fun SecaoDoDetalheDaReserva(
    idDaReserva: IdDaReserva,
    dependencias: DependenciasDoFrontEnd,
    navegador: NavegadorDoApp,
) {
    val contexto = LocalContext.current
    val viewModel = remember(idDaReserva, dependencias) {
        DetalheDaReservaViewModel(
            idDaReserva,
            dependencias.repositorioDeReservas,
            dependencias.repositorioDeClientes,
            dependencias.agendamentoDeReservas,
            dependencias.mensagemPadraoDoWhatsApp::lerMensagemPadraoDoWhatsApp,
            dependencias.mensagemPadraoDoWhatsApp::preencherMensagemPadraoDoWhatsApp,
            acaoDeAbrirWhatsApp = { telefone, texto -> abrirLinkNoWhatsApp(contexto, telefone, texto) },
        )
    }
    val estado by viewModel.estado.collectAsState()
    LaunchedEffect(estado.excluida) {
        if (estado.excluida) navegador.voltar()
    }
    TelaDoDetalheDaReserva(
        estado = estado,
        acoes = AcoesDoDetalheDaReserva(
            aoVoltar = { navegador.voltar() },
            aoEditar = { navegador.abrir(RotaDoApp.FormularioDeReserva(idDaReserva = idDaReserva)) },
            aoExcluir = viewModel::excluir,
            aoAbrirPagamento = viewModel::abrirRegistroDePagamento,
            aoFecharPagamento = viewModel::fecharRegistroDePagamento,
            aoAtualizarValorPagamento = viewModel::atualizarValorDoPagamento,
            aoConfirmarPagamento = viewModel::confirmarPagamento,
            aoEnviarWhatsApp = viewModel::enviarMensagemNoWhatsApp,
        ),
    )
}

private fun abrirLinkNoWhatsApp(contexto: Context, telefone: String, texto: String): Boolean {
    val link = montarLinkDoWhatsApp(telefone, texto)
    val intent = Intent(Intent.ACTION_VIEW, Uri.parse(link))
    return runCatching { contexto.startActivity(intent) }.isSuccess
}

@Composable
private fun SecaoDeCadastroDeCliente(
    rota: RotaDoApp.CadastroDeCliente,
    dependencias: DependenciasDoFrontEnd,
    navegador: NavegadorDoApp,
) {
    val viewModel = remember(rota.idDoCliente, dependencias) {
        CadastroDeClienteViewModel(
            dependencias.cadastroDeClientes,
            dependencias.repositorioDeClientes,
            rota.idDoCliente,
            dependencias.historicoDeReservas::historicoDoCliente,
        )
    }
    val estado by viewModel.estado.collectAsState()
    LaunchedEffect(estado.clienteSalvoId) {
        val idSalvo = estado.clienteSalvoId ?: return@LaunchedEffect
        navegador.voltar()
        if (rota.retornarParaFormularioDeReserva) {
            val topo = navegador.rotaAtual as? RotaDoApp.FormularioDeReserva ?: return@LaunchedEffect
            navegador.substituirTopo(topo.copy(idDoClienteSelecionado = idSalvo))
        }
    }
    LaunchedEffect(estado.clienteExcluido) {
        if (!estado.clienteExcluido) return@LaunchedEffect
        navegador.voltar()
        if (navegador.rotaAtual is RotaDoApp.FichaDoCliente) {
            navegador.voltar()
        }
    }
    TelaDeCadastroDeCliente(
        estado = estado,
        aoAtualizarNome = viewModel::atualizarNome,
        aoAtualizarTelefone = viewModel::atualizarTelefone,
        aoAtualizarCpf = viewModel::atualizarCpf,
        aoSalvar = viewModel::salvar,
        aoCancelar = { navegador.voltar() },
        aoSolicitarExclusao = viewModel::solicitarExclusao,
        aoCancelarExclusao = viewModel::cancelarExclusao,
        aoConfirmarExclusao = viewModel::confirmarExclusao,
        aoAbrirReserva = { id -> navegador.abrir(RotaDoApp.DetalheDaReserva(IdDaReserva(id))) },
    )
}

@Composable
private fun SecaoDaFichaDoCliente(
    idDoCliente: IdDoCliente,
    dependencias: DependenciasDoFrontEnd,
    navegador: NavegadorDoApp,
) {
    val viewModel = remember(idDoCliente, dependencias) {
        FichaDoClienteViewModel(
            idDoCliente,
            dependencias.repositorioDeClientes,
            dependencias.cadastroDeClientes,
        )
    }
    val estado by viewModel.estado.collectAsState()
    TelaDaFichaDoCliente(
        estado = estado,
        aoVoltar = { navegador.voltar() },
        aoEditarCliente = { navegador.abrir(RotaDoApp.CadastroDeCliente(idDoCliente = idDoCliente)) },
        aoAbrirReserva = { id -> navegador.abrir(RotaDoApp.DetalheDaReserva(IdDaReserva(id))) },
    )
}

@Composable
private fun SecaoDeBloqueioDeDatas(
    dataInicial: LocalDate?,
    dependencias: DependenciasDoFrontEnd,
    navegador: NavegadorDoApp,
) {
    val mesInicial = dataInicial?.let { YearMonth.from(it) } ?: YearMonth.now()
    val viewModel = remember(dataInicial, dependencias) {
        BloqueioDeDatasViewModel(
            dependencias.bloqueioDeDatas,
            dependencias.calendarioDoMes,
            mesInicial,
            dataInicial,
        )
    }
    val estado by viewModel.estado.collectAsState()
    LaunchedEffect(estado.bloqueioSalvo) {
        if (estado.bloqueioSalvo) navegador.voltar()
    }
    TelaDeBloqueioDeDatas(
        estado = estado,
        aoVoltarMes = viewModel::voltarMes,
        aoAvancarMes = viewModel::avancarMes,
        aoAlternarData = viewModel::alternarSelecaoDaData,
        aoAtualizarMotivo = viewModel::atualizarMotivo,
        aoConfirmar = viewModel::confirmarBloqueio,
        aoCancelar = { navegador.voltar() },
    )
}
