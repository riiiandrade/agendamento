package com.chacara.diarias.telas.reserva

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.consumeWindowInsets
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.relocation.BringIntoViewRequester
import androidx.compose.foundation.relocation.bringIntoViewRequester
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import com.chacara.diarias.telas.componentes.IconesDoApp
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.DatePicker
import androidx.compose.material3.DatePickerDialog
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TimePicker
import androidx.compose.material3.rememberDatePickerState
import androidx.compose.material3.rememberTimePickerState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.focus.onFocusEvent
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import kotlinx.coroutines.launch
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import com.chacara.diarias.estado.reserva.EstadoDoFormularioDeReserva
import com.chacara.diarias.regras.clientes.DadosDoCliente
import com.chacara.diarias.regras.reservas.IdDaReserva
import com.chacara.diarias.telas.componentes.CabecalhoDeTela
import com.chacara.diarias.telas.componentes.CartaoPadrao
import com.chacara.diarias.telas.componentes.FaixaDeErro
import com.chacara.diarias.telas.componentes.FormatadorDeExibicao
import com.chacara.diarias.telas.componentes.estiloDaBarraSuperior
import com.chacara.diarias.telas.tema.CoresDoTema
import com.chacara.diarias.telas.tema.Espacamento
import com.chacara.diarias.telas.tema.TemaDoApp
import java.time.Instant
import java.time.LocalDate
import java.time.LocalTime
import java.time.ZoneOffset

data class AcoesDoFormularioDeReserva(
    val aoAtualizarBuscaDeCliente: (String) -> Unit,
    val aoSelecionarCliente: (DadosDoCliente) -> Unit,
    val aoCadastrarNovoCliente: () -> Unit,
    val aoAtualizarEntrada: (LocalDate, LocalTime) -> Unit,
    val aoAtualizarSaida: (LocalDate, LocalTime) -> Unit,
    val aoAtualizarValorTotal: (String) -> Unit,
    val aoRestaurarCalculoAutomatico: () -> Unit,
    val aoAtualizarValorRecebido: (String) -> Unit,
    val aoSalvar: () -> Unit,
    val aoCancelar: () -> Unit,
)

data class EstiloDoFormularioDeReserva(
    val fundoBarraSuperior: Color,
    val conteudoBarraSuperior: Color,
    val fundoAreaBotoes: Color,
)

fun estiloDoFormularioDeReserva(cores: CoresDoTema): EstiloDoFormularioDeReserva {
    val topo = estiloDaBarraSuperior(cores)
    return EstiloDoFormularioDeReserva(
        fundoBarraSuperior = topo.fundo,
        conteudoBarraSuperior = topo.conteudo,
        fundoAreaBotoes = cores.fundoTela,
    )
}

@Composable
fun TelaDoFormularioDeReserva(
    estado: EstadoDoFormularioDeReserva,
    acoes: AcoesDoFormularioDeReserva,
    modifier: Modifier = Modifier,
) {
    val cores = TemaDoApp.cores
    val estilo = estiloDoFormularioDeReserva(cores)
    Scaffold(
        modifier = modifier.imePadding(),
        containerColor = cores.fundoTela,
        topBar = {
            CabecalhoDeTela(
                titulo = tituloDoFormulario(estado.idDaReservaEmEdicao),
                aoVoltar = acoes.aoCancelar,
            )
        },
        bottomBar = {
            BarraInferiorDoFormulario(
                fundo = estilo.fundoAreaBotoes,
                aoCancelar = acoes.aoCancelar,
                aoSalvar = acoes.aoSalvar,
            )
        },
    ) { preenchimentoInterno ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(preenchimentoInterno)
                .consumeWindowInsets(preenchimentoInterno)
                .verticalScroll(rememberScrollState())
                .padding(Espacamento.medio),
            verticalArrangement = Arrangement.spacedBy(Espacamento.medio),
        ) {
            SecaoDeCliente(estado = estado, acoes = acoes)
            SecaoDePeriodo(
                dataEntrada = estado.dataEntrada,
                horaEntrada = estado.horaEntrada,
                dataSaida = estado.dataSaida,
                horaSaida = estado.horaSaida,
                aoAtualizarEntrada = acoes.aoAtualizarEntrada,
                aoAtualizarSaida = acoes.aoAtualizarSaida,
            )
            CartaoDeValores(estado = estado, acoes = acoes)
            estado.mensagemDeErro?.let { mensagem ->
                FaixaDeErro(mensagem = mensagem)
            }
        }
    }
}

private fun tituloDoFormulario(idDaReserva: IdDaReserva): String {
    if (idDaReserva == IdDaReserva.NOVA) return "Nova reserva"
    return "Editar reserva"
}

@Composable
private fun SecaoDeCliente(
    estado: EstadoDoFormularioDeReserva,
    acoes: AcoesDoFormularioDeReserva,
) {
    val cores = TemaDoApp.cores
    val formas = TemaDoApp.formas
    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
        OutlinedTextField(
            value = estado.termoDeBuscaDoCliente,
            onValueChange = acoes.aoAtualizarBuscaDeCliente,
            modifier = Modifier.fillMaxWidth(),
            placeholder = { Text("Buscar cliente por nome...", color = cores.textoSecundario) },
            trailingIcon = {
                Icon(
                    imageVector = IconesDoApp.Busca,
                    contentDescription = "Buscar cliente",
                    tint = cores.textoSecundario,
                )
            },
            singleLine = true,
            shape = formas.grande,
            colors = coresDeCampo(),
        )
        if (estado.clientesEncontrados.isNotEmpty()) {
            ListaDeSugestoesDeClientes(
                clientes = estado.clientesEncontrados,
                aoSelecionar = acoes.aoSelecionarCliente,
            )
        }
        estado.clienteSelecionado?.let { cliente ->
            ResumoDoClienteSelecionado(cliente = cliente)
        }
        if (deveExibirBotaoDeNovoCliente(estado)) {
            OutlinedButton(
                onClick = acoes.aoCadastrarNovoCliente,
                modifier = Modifier.fillMaxWidth(),
                shape = formas.media,
                border = BorderStroke(1.dp, cores.primaria),
                colors = ButtonDefaults.outlinedButtonColors(contentColor = cores.primaria),
            ) {
                Icon(
                    imageVector = IconesDoApp.Adicionar,
                    contentDescription = null,
                    modifier = Modifier.size(18.dp),
                )
                Spacer(modifier = Modifier.width(8.dp))
                Text(text = "Cadastrar novo cliente")
            }
        }
    }
}

private fun deveExibirBotaoDeNovoCliente(estado: EstadoDoFormularioDeReserva): Boolean {
    if (estado.clienteSelecionado == null) return true
    return estado.termoDeBuscaDoCliente.isNotBlank() &&
        estado.clientesEncontrados.isEmpty() &&
        estado.termoDeBuscaDoCliente != estado.clienteSelecionado.nome
}

@Composable
private fun ListaDeSugestoesDeClientes(
    clientes: List<DadosDoCliente>,
    aoSelecionar: (DadosDoCliente) -> Unit,
) {
    val cores = TemaDoApp.cores
    Surface(
        modifier = Modifier.fillMaxWidth(),
        shape = TemaDoApp.formas.grande,
        color = cores.superficieCartao,
        border = BorderStroke(1.dp, cores.bordaSuave),
    ) {
        Column {
            clientes.forEachIndexed { indice, cliente ->
                ItemDeSugestaoDeCliente(
                    cliente = cliente,
                    aoClicar = { aoSelecionar(cliente) },
                )
                if (indice < clientes.lastIndex) {
                    HorizontalDivider(color = cores.bordaSuave)
                }
            }
        }
    }
}

@Composable
private fun ItemDeSugestaoDeCliente(
    cliente: DadosDoCliente,
    aoClicar: () -> Unit,
) {
    val cores = TemaDoApp.cores
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = aoClicar)
            .padding(horizontal = 14.dp, vertical = 10.dp),
    ) {
        Text(
            text = cliente.nome,
            style = MaterialTheme.typography.bodyMedium,
            fontWeight = FontWeight.Medium,
            color = cores.textoPrincipal,
        )
        Text(
            text = detalheDoCliente(cliente),
            style = MaterialTheme.typography.bodySmall,
            color = cores.textoSecundario,
        )
    }
}

@Composable
private fun ResumoDoClienteSelecionado(cliente: DadosDoCliente) {
    val cores = TemaDoApp.cores
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 4.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Icon(
            imageVector = IconesDoApp.Pessoa,
            contentDescription = null,
            tint = cores.primaria,
            modifier = Modifier.size(18.dp),
        )
        Spacer(modifier = Modifier.width(8.dp))
        Column {
            Text(
                text = "Cliente encontrado: ${cliente.nome}",
                style = MaterialTheme.typography.bodySmall,
                fontWeight = FontWeight.Medium,
                color = cores.textoPrincipal,
            )
            Text(
                text = detalheDoCliente(cliente),
                style = MaterialTheme.typography.bodySmall,
                color = cores.textoSecundario,
            )
        }
    }
}

private fun detalheDoCliente(cliente: DadosDoCliente): String {
    val cpf = cliente.cpf?.takeIf { it.isNotBlank() } ?: return cliente.telefone
    return "${cliente.telefone} • CPF: $cpf"
}

@Composable
private fun SecaoDePeriodo(
    dataEntrada: LocalDate,
    horaEntrada: LocalTime,
    dataSaida: LocalDate,
    horaSaida: LocalTime,
    aoAtualizarEntrada: (LocalDate, LocalTime) -> Unit,
    aoAtualizarSaida: (LocalDate, LocalTime) -> Unit,
) {
    CartaoPadrao {
        SeletorDeDataEHora(
            rotulo = "Entrada",
            data = dataEntrada,
            hora = horaEntrada,
            aoAlterar = aoAtualizarEntrada,
        )
        Spacer(modifier = Modifier.height(14.dp))
        SeletorDeDataEHora(
            rotulo = "Saída",
            data = dataSaida,
            hora = horaSaida,
            aoAlterar = aoAtualizarSaida,
        )
    }
}

@Composable
private fun SeletorDeDataEHora(
    rotulo: String,
    data: LocalDate,
    hora: LocalTime,
    aoAlterar: (LocalDate, LocalTime) -> Unit,
) {
    var exibindoCalendario by remember { mutableStateOf(false) }
    var exibindoRelogio by remember { mutableStateOf(false) }

    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
        Text(
            text = rotulo,
            style = MaterialTheme.typography.labelLarge,
            fontWeight = FontWeight.Medium,
            color = TemaDoApp.cores.textoPrincipal,
        )
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            CampoDeExibicaoData(
                data = data,
                modifier = Modifier.weight(1.4f),
                aoClicar = { exibindoCalendario = true },
            )
            CampoDeExibicaoHora(
                hora = hora,
                modifier = Modifier.weight(1f),
                aoClicar = { exibindoRelogio = true },
            )
        }
        BotoesDeAjusteDeDataEHora(
            aoAlterarDias = { dias -> aoAlterar(data.plusDays(dias), hora) },
            aoAlterarHoras = { horas -> aoAlterar(data, hora.plusHours(horas)) },
        )
    }

    if (exibindoCalendario) {
        DialogoDeData(
            dataAtual = data,
            aoFechar = { exibindoCalendario = false },
            aoConfirmar = { novaData ->
                exibindoCalendario = false
                aoAlterar(novaData, hora)
            },
        )
    }

    if (exibindoRelogio) {
        DialogoDeHora(
            horaAtual = hora,
            aoFechar = { exibindoRelogio = false },
            aoConfirmar = { novaHora ->
                exibindoRelogio = false
                aoAlterar(data, novaHora)
            },
        )
    }
}

@Composable
private fun CampoDeExibicaoData(
    data: LocalDate,
    modifier: Modifier = Modifier,
    aoClicar: () -> Unit,
) {
    val cores = TemaDoApp.cores
    Surface(
        modifier = modifier.clickable(onClick = aoClicar),
        shape = TemaDoApp.formas.media,
        color = cores.fundoTela,
        border = BorderStroke(1.dp, cores.bordaSuave),
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 12.dp, vertical = 12.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Text(
                text = FormatadorDeExibicao.data(data),
                style = MaterialTheme.typography.bodyMedium,
                color = cores.textoPrincipal,
            )
            Icon(
                imageVector = IconesDoApp.Calendario,
                contentDescription = "Selecionar data",
                tint = cores.textoSecundario,
                modifier = Modifier.size(18.dp),
            )
        }
    }
}

@Composable
private fun CampoDeExibicaoHora(
    hora: LocalTime,
    modifier: Modifier = Modifier,
    aoClicar: () -> Unit,
) {
    val cores = TemaDoApp.cores
    Surface(
        modifier = modifier.clickable(onClick = aoClicar),
        shape = TemaDoApp.formas.media,
        color = cores.fundoTela,
        border = BorderStroke(1.dp, cores.bordaSuave),
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 12.dp, vertical = 12.dp),
            horizontalArrangement = Arrangement.Center,
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Text(
                text = FormatadorDeExibicao.hora(hora),
                style = MaterialTheme.typography.bodyMedium,
                color = cores.textoPrincipal,
            )
        }
    }
}

@Composable
private fun BotoesDeAjusteDeDataEHora(
    aoAlterarDias: (Long) -> Unit,
    aoAlterarHoras: (Long) -> Unit,
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(6.dp),
    ) {
        BotaoDeAjuste(texto = "-1 dia", modifier = Modifier.weight(1f)) { aoAlterarDias(-1L) }
        BotaoDeAjuste(texto = "+1 dia", modifier = Modifier.weight(1f)) { aoAlterarDias(1L) }
        BotaoDeAjuste(texto = "-1h", modifier = Modifier.weight(1f)) { aoAlterarHoras(-1L) }
        BotaoDeAjuste(texto = "+1h", modifier = Modifier.weight(1f)) { aoAlterarHoras(1L) }
    }
}

@Composable
private fun BotaoDeAjuste(
    texto: String,
    modifier: Modifier = Modifier,
    aoClicar: () -> Unit,
) {
    val cores = TemaDoApp.cores
    Surface(
        modifier = modifier.clickable(onClick = aoClicar),
        shape = TemaDoApp.formas.pequena,
        color = cores.superficieCartao,
        border = BorderStroke(1.dp, cores.bordaSuave),
    ) {
        Row(
            modifier = Modifier.padding(vertical = 6.dp),
            horizontalArrangement = Arrangement.Center,
        ) {
            Text(
                text = texto,
                style = MaterialTheme.typography.labelSmall,
                fontWeight = FontWeight.Medium,
                color = cores.primaria,
            )
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun DialogoDeData(
    dataAtual: LocalDate,
    aoFechar: () -> Unit,
    aoConfirmar: (LocalDate) -> Unit,
) {
    val milissegundosIniciais = dataAtual.atStartOfDay(ZoneOffset.UTC).toInstant().toEpochMilli()
    val estadoDoSeletor = rememberDatePickerState(initialSelectedDateMillis = milissegundosIniciais)

    DatePickerDialog(
        onDismissRequest = aoFechar,
        confirmButton = {
            TextButton(
                onClick = {
                    val selecionado = estadoDoSeletor.selectedDateMillis ?: return@TextButton
                    val novaData = Instant.ofEpochMilli(selecionado).atZone(ZoneOffset.UTC).toLocalDate()
                    aoConfirmar(novaData)
                },
            ) {
                Text("Confirmar")
            }
        },
        dismissButton = {
            TextButton(onClick = aoFechar) {
                Text("Cancelar")
            }
        },
    ) {
        DatePicker(state = estadoDoSeletor)
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun DialogoDeHora(
    horaAtual: LocalTime,
    aoFechar: () -> Unit,
    aoConfirmar: (LocalTime) -> Unit,
) {
    val estadoDoSeletor = rememberTimePickerState(
        initialHour = horaAtual.hour,
        initialMinute = horaAtual.minute,
        is24Hour = true,
    )

    AlertDialog(
        onDismissRequest = aoFechar,
        modifier = Modifier.testTag("dialogo_seletor_hora"),
        containerColor = TemaDoApp.cores.superficieCartao,
        title = {
            Text(
                text = "Selecionar hora",
                color = TemaDoApp.cores.textoPrincipal,
            )
        },
        text = {
            TimePicker(state = estadoDoSeletor)
        },
        confirmButton = {
            TextButton(
                onClick = {
                    aoConfirmar(LocalTime.of(estadoDoSeletor.hour, estadoDoSeletor.minute))
                },
            ) {
                Text("Confirmar")
            }
        },
        dismissButton = {
            TextButton(onClick = aoFechar) {
                Text("Cancelar")
            }
        },
    )
}

@Composable
private fun CartaoDeValores(
    estado: EstadoDoFormularioDeReserva,
    acoes: AcoesDoFormularioDeReserva,
) {
    val cores = TemaDoApp.cores
    CartaoPadrao {
        Text(
            text = "Valores",
            style = MaterialTheme.typography.titleMedium,
            fontWeight = FontWeight.SemiBold,
            color = cores.textoPrincipal,
        )
        Spacer(modifier = Modifier.height(Espacamento.medio))
        CampoDeValorComRotuloAcima(
            rotulo = "Valor total",
            valor = estado.valorTotalTexto,
            aoAlterar = acoes.aoAtualizarValorTotal,
            dica = "0,00",
            tagDoCampo = "campo_valor_total",
        )
        IndicadorDeCalculoAutomatico(
            automatico = estado.valorCalculadoAutomaticamente,
            aoRestaurar = acoes.aoRestaurarCalculoAutomatico,
        )
        Spacer(modifier = Modifier.height(Espacamento.medio))
        CampoDeValorComRotuloAcima(
            rotulo = "Valor recebido (opcional)",
            valor = estado.valorRecebidoTexto,
            aoAlterar = acoes.aoAtualizarValorRecebido,
            dica = "0,00",
            tagDoCampo = "campo_valor_recebido",
        )
    }
}

@Composable
private fun CampoDeValorComRotuloAcima(
    rotulo: String,
    valor: String,
    aoAlterar: (String) -> Unit,
    dica: String,
    tagDoCampo: String,
) {
    val cores = TemaDoApp.cores
    val estiloValor = MaterialTheme.typography.bodyLarge.copy(
        fontWeight = FontWeight.SemiBold,
        color = cores.textoPrincipal,
    )
    Column(verticalArrangement = Arrangement.spacedBy(Espacamento.extraPequeno)) {
        Text(
            text = rotulo,
            style = MaterialTheme.typography.bodySmall,
            color = cores.textoSecundario,
        )
        OutlinedTextField(
            value = valor,
            onValueChange = aoAlterar,
            modifier = Modifier
                .fillMaxWidth()
                .defaultMinSize(minHeight = Espacamento.alturaMinimaToque)
                .manterVisivelAoFocar()
                .testTag(tagDoCampo),
            prefix = { Text(text = "R$ ", style = estiloValor) },
            placeholder = { Text(text = dica, color = cores.textoSecundario) },
            textStyle = estiloValor,
            singleLine = true,
            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
            shape = TemaDoApp.formas.padrao,
            colors = coresDeCampo(),
        )
    }
}

@Composable
private fun IndicadorDeCalculoAutomatico(
    automatico: Boolean,
    aoRestaurar: () -> Unit,
) {
    val cores = TemaDoApp.cores
    if (automatico) {
        Text(
            text = "Calculado automaticamente",
            style = MaterialTheme.typography.labelSmall,
            color = cores.textoSecundario,
            modifier = Modifier.padding(top = 4.dp),
        )
        return
    }
    TextButton(onClick = aoRestaurar) {
        Text(
            text = "Restaurar cálculo automático",
            style = MaterialTheme.typography.labelMedium,
            color = cores.primaria,
        )
    }
}

@Composable
private fun BarraInferiorDoFormulario(
    fundo: Color,
    aoCancelar: () -> Unit,
    aoSalvar: () -> Unit,
) {
    val cores = TemaDoApp.cores
    val formas = TemaDoApp.formas
    Surface(
        color = fundo,
        shadowElevation = 0.dp,
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = Espacamento.medio, vertical = Espacamento.pequeno),
            horizontalArrangement = Arrangement.spacedBy(Espacamento.pequeno),
        ) {
            OutlinedButton(
                onClick = aoCancelar,
                modifier = Modifier
                    .weight(1f)
                    .defaultMinSize(minHeight = Espacamento.alturaMinimaToque),
                shape = formas.padrao,
                border = BorderStroke(1.dp, cores.bordaSuave),
                colors = ButtonDefaults.outlinedButtonColors(contentColor = cores.textoPrincipal),
            ) {
                Text(text = "Cancelar")
            }
            Button(
                onClick = aoSalvar,
                modifier = Modifier
                    .weight(1f)
                    .defaultMinSize(minHeight = Espacamento.alturaMinimaToque),
                shape = formas.padrao,
                colors = ButtonDefaults.buttonColors(
                    containerColor = cores.primaria,
                    contentColor = cores.sobrePrimaria,
                ),
            ) {
                Text(text = "Salvar reserva")
            }
        }
    }
}

@Composable
private fun Modifier.manterVisivelAoFocar(): Modifier {
    val solicitador = remember { BringIntoViewRequester() }
    val escopo = rememberCoroutineScope()
    return this
        .bringIntoViewRequester(solicitador)
        .onFocusEvent { foco ->
            if (foco.isFocused) {
                escopo.launch { solicitador.bringIntoView() }
            }
        }
}

@Composable
private fun coresDeCampo() = OutlinedTextFieldDefaults.colors(
    focusedTextColor = TemaDoApp.cores.textoPrincipal,
    unfocusedTextColor = TemaDoApp.cores.textoPrincipal,
    focusedLabelColor = TemaDoApp.cores.primaria,
    unfocusedLabelColor = TemaDoApp.cores.textoSecundario,
    cursorColor = TemaDoApp.cores.primaria,
    focusedContainerColor = TemaDoApp.cores.superficieCartao,
    unfocusedContainerColor = TemaDoApp.cores.superficieCartao,
    focusedBorderColor = TemaDoApp.cores.primaria,
    unfocusedBorderColor = TemaDoApp.cores.bordaSuave,
)
