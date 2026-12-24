package com.chacara.diarias.telas.clientes

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import com.chacara.diarias.estado.clientes.EstadoDoCadastroDeCliente
import com.chacara.diarias.estado.clientes.ItemDoHistoricoDoCliente
import com.chacara.diarias.regras.clientes.IdDoCliente
import com.chacara.diarias.regras.pagamento.StatusDePagamento
import com.chacara.diarias.regras.valores.Valor
import com.chacara.diarias.telas.componentes.CabecalhoDeTela
import com.chacara.diarias.telas.componentes.CartaoPadrao
import com.chacara.diarias.telas.componentes.FaixaDeErro
import com.chacara.diarias.telas.componentes.FormatadorDeExibicao
import com.chacara.diarias.telas.componentes.IconesDoApp
import com.chacara.diarias.telas.componentes.estiloDaBarraSuperior
import com.chacara.diarias.telas.tema.CoresDoTema
import com.chacara.diarias.telas.tema.Espacamento
import com.chacara.diarias.telas.tema.TemaDoApp

data class EstiloDaEdicaoDeCliente(
    val fundoBarraSuperior: Color,
    val conteudoBarraSuperior: Color,
    val fundoAreaExclusao: Color,
    val fundoBarraInferior: Color,
)

fun estiloDaEdicaoDeCliente(cores: CoresDoTema): EstiloDaEdicaoDeCliente {
    val topo = estiloDaBarraSuperior(cores)
    return EstiloDaEdicaoDeCliente(
        fundoBarraSuperior = topo.fundo,
        conteudoBarraSuperior = topo.conteudo,
        fundoAreaExclusao = cores.fundoTela,
        fundoBarraInferior = cores.fundoTela,
    )
}

@Composable
fun TelaDeCadastroDeCliente(
    estado: EstadoDoCadastroDeCliente,
    aoAtualizarNome: (String) -> Unit,
    aoAtualizarTelefone: (String) -> Unit,
    aoAtualizarCpf: (String) -> Unit,
    aoSalvar: () -> Unit,
    aoCancelar: () -> Unit,
    aoSolicitarExclusao: () -> Unit = {},
    aoCancelarExclusao: () -> Unit = {},
    aoConfirmarExclusao: () -> Unit = {},
    aoAbrirReserva: (Long) -> Unit = {},
    modifier: Modifier = Modifier,
) {
    val cores = TemaDoApp.cores
    val estilo = estiloDaEdicaoDeCliente(cores)
    Column(
        modifier = modifier
            .fillMaxSize()
            .background(cores.fundoTela)
            .imePadding(),
    ) {
        CabecalhoDeTela(
            titulo = tituloDaTela(estado.idEmEdicao),
            aoVoltar = aoCancelar,
        )
        Column(
            modifier = Modifier
                .weight(1f)
                .verticalScroll(rememberScrollState())
                .padding(Espacamento.medio),
            verticalArrangement = Arrangement.spacedBy(Espacamento.medio),
        ) {
            CartaoDeDadosDoCliente(
                estado = estado,
                aoAtualizarNome = aoAtualizarNome,
                aoAtualizarTelefone = aoAtualizarTelefone,
                aoAtualizarCpf = aoAtualizarCpf,
            )
            estado.mensagemDeErro?.let { erro ->
                FaixaDeErro(mensagem = erro)
            }
            if (estado.idEmEdicao != IdDoCliente.NOVO) {
                SecaoDeHistoricoDoCliente(
                    totalPago = estado.totalPago,
                    totalEmAberto = estado.totalEmAberto,
                    itens = estado.historico,
                    aoAbrirReserva = aoAbrirReserva,
                )
                BotaoDeExcluirCliente(
                    fundo = estilo.fundoAreaExclusao,
                    aoClicar = aoSolicitarExclusao,
                )
            }
        }
        BarraDeBotoesDoCadastro(
            fundo = estilo.fundoBarraInferior,
            aoCancelar = aoCancelar,
            aoSalvar = aoSalvar,
        )
    }

    if (estado.exibindoConfirmacaoDeExclusao) {
        DialogoDeConfirmacaoDeExclusao(
            aoCancelar = aoCancelarExclusao,
            aoConfirmar = aoConfirmarExclusao,
        )
    }
}

@Composable
private fun CartaoDeDadosDoCliente(
    estado: EstadoDoCadastroDeCliente,
    aoAtualizarNome: (String) -> Unit,
    aoAtualizarTelefone: (String) -> Unit,
    aoAtualizarCpf: (String) -> Unit,
) {
    CartaoPadrao {
        CampoDoFormulario(
            rotulo = "Nome",
            valor = estado.nome,
            aoAlterar = aoAtualizarNome,
            tipoDeTeclado = KeyboardType.Text,
        )
        Spacer(modifier = Modifier.height(Espacamento.medio))
        CampoDoFormulario(
            rotulo = "Telefone",
            valor = estado.telefone,
            aoAlterar = aoAtualizarTelefone,
            tipoDeTeclado = KeyboardType.Phone,
        )
        Spacer(modifier = Modifier.height(Espacamento.medio))
        CampoDoFormulario(
            rotulo = "CPF (opcional)",
            valor = estado.cpf,
            aoAlterar = aoAtualizarCpf,
            tipoDeTeclado = KeyboardType.Number,
        )
    }
}

@Composable
private fun CampoDoFormulario(
    rotulo: String,
    valor: String,
    aoAlterar: (String) -> Unit,
    tipoDeTeclado: KeyboardType,
) {
    val cores = TemaDoApp.cores
    OutlinedTextField(
        value = valor,
        onValueChange = aoAlterar,
        label = { Text(text = rotulo) },
        singleLine = true,
        keyboardOptions = KeyboardOptions(keyboardType = tipoDeTeclado),
        shape = TemaDoApp.formas.padrao,
        colors = OutlinedTextFieldDefaults.colors(
            focusedTextColor = cores.textoPrincipal,
            unfocusedTextColor = cores.textoPrincipal,
            focusedBorderColor = cores.primaria,
            unfocusedBorderColor = cores.bordaSuave,
            focusedLabelColor = cores.primaria,
            unfocusedLabelColor = cores.textoSecundario,
            cursorColor = cores.primaria,
        ),
        modifier = Modifier.fillMaxWidth(),
    )
}

@Composable
private fun SecaoDeHistoricoDoCliente(
    totalPago: Valor,
    totalEmAberto: Valor,
    itens: List<ItemDoHistoricoDoCliente>,
    aoAbrirReserva: (Long) -> Unit,
) {
    val cores = TemaDoApp.cores
    CartaoPadrao {
        Column(verticalArrangement = Arrangement.spacedBy(Espacamento.medio)) {
            Text(
                text = "Histórico",
                style = MaterialTheme.typography.titleMedium,
                color = cores.textoPrincipal,
            )
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(Espacamento.medio),
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = "Total pago",
                        style = MaterialTheme.typography.bodySmall,
                        color = cores.textoSecundario,
                    )
                    Text(
                        text = FormatadorDeExibicao.moeda(totalPago),
                        style = MaterialTheme.typography.headlineSmall,
                        color = cores.pagoTexto,
                    )
                }
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = "Em aberto",
                        style = MaterialTheme.typography.bodySmall,
                        color = cores.textoSecundario,
                    )
                    Text(
                        text = FormatadorDeExibicao.moeda(totalEmAberto),
                        style = MaterialTheme.typography.headlineSmall,
                        color = cores.pendenteTexto,
                    )
                }
            }
            if (itens.isEmpty()) {
                Text(
                    text = "Nenhuma reserva ainda",
                    style = MaterialTheme.typography.bodyMedium,
                    color = cores.textoSecundario,
                )
            }
            itens.forEachIndexed { indice, item ->
                if (indice > 0) {
                    HorizontalDivider(color = cores.bordaSuave)
                }
                LinhaDoHistoricoDoCliente(
                    item = item,
                    aoClicar = { item.idDaReserva?.let(aoAbrirReserva) },
                )
            }
        }
    }
}

@Composable
private fun LinhaDoHistoricoDoCliente(
    item: ItemDoHistoricoDoCliente,
    aoClicar: () -> Unit,
) {
    val cores = TemaDoApp.cores
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(enabled = item.idDaReserva != null, onClick = aoClicar)
            .padding(vertical = Espacamento.pequeno),
        verticalArrangement = Arrangement.spacedBy(Espacamento.extraPequeno),
    ) {
        Text(
            text = "${FormatadorDeExibicao.dataHora(item.entrada)} – ${FormatadorDeExibicao.dataHora(item.saida)}",
            style = MaterialTheme.typography.bodyMedium,
            color = cores.textoPrincipal,
        )
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
        ) {
            Text(
                text = FormatadorDeExibicao.moeda(item.valorTotal),
                style = MaterialTheme.typography.bodyMedium,
                fontWeight = FontWeight.SemiBold,
                color = cores.textoPrincipal,
            )
            Text(
                text = situacaoDoHistorico(item.status),
                style = MaterialTheme.typography.bodySmall,
                color = corDaSituacaoNoHistorico(item.status),
            )
        }
    }
}

private fun situacaoDoHistorico(status: StatusDePagamento): String = when (status) {
    StatusDePagamento.PAGO -> "Pago"
    StatusDePagamento.PENDENTE -> "Parcial"
    StatusDePagamento.SEM_INFORMACAO -> "Sem informação"
}

@Composable
private fun corDaSituacaoNoHistorico(status: StatusDePagamento): Color = when (status) {
    StatusDePagamento.PAGO -> TemaDoApp.cores.pagoTexto
    StatusDePagamento.PENDENTE -> TemaDoApp.cores.pendenteTexto
    StatusDePagamento.SEM_INFORMACAO -> TemaDoApp.cores.textoSecundario
}

@Composable
private fun BotaoDeExcluirCliente(
    fundo: Color,
    aoClicar: () -> Unit,
) {
    val cores = TemaDoApp.cores
    OutlinedButton(
        onClick = aoClicar,
        shape = TemaDoApp.formas.padrao,
        border = BorderStroke(1.dp, cores.erroTexto),
        colors = ButtonDefaults.outlinedButtonColors(
            containerColor = fundo,
            contentColor = cores.erroTexto,
        ),
        modifier = Modifier
            .fillMaxWidth()
            .height(Espacamento.alturaMinimaToque),
    ) {
        Icon(
            imageVector = IconesDoApp.Excluir,
            contentDescription = null,
            modifier = Modifier.size(18.dp),
        )
        Spacer(modifier = Modifier.width(Espacamento.pequeno))
        Text(
            text = "Excluir cliente",
            fontWeight = FontWeight.Medium,
        )
    }
}

@Composable
private fun DialogoDeConfirmacaoDeExclusao(
    aoCancelar: () -> Unit,
    aoConfirmar: () -> Unit,
) {
    val cores = TemaDoApp.cores
    AlertDialog(
        onDismissRequest = aoCancelar,
        containerColor = cores.superficieCartao,
        title = {
            Text(
                text = "Excluir cliente",
                color = cores.textoPrincipal,
                fontWeight = FontWeight.SemiBold,
            )
        },
        text = {
            Text(
                text = "Tem certeza que deseja excluir este cliente?",
                color = cores.textoSecundario,
            )
        },
        confirmButton = {
            Button(
                onClick = aoConfirmar,
                shape = TemaDoApp.formas.padrao,
                colors = ButtonDefaults.buttonColors(
                    containerColor = cores.erroTexto,
                    contentColor = cores.sobrePrimaria,
                ),
            ) {
                Text(text = "Excluir")
            }
        },
        dismissButton = {
            TextButton(onClick = aoCancelar) {
                Text(text = "Cancelar", color = cores.textoSecundario)
            }
        },
    )
}

@Composable
private fun BarraDeBotoesDoCadastro(
    fundo: Color,
    aoCancelar: () -> Unit,
    aoSalvar: () -> Unit,
) {
    val cores = TemaDoApp.cores
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .background(fundo)
            .padding(horizontal = Espacamento.medio, vertical = Espacamento.pequeno),
        horizontalArrangement = Arrangement.spacedBy(Espacamento.pequeno),
    ) {
        OutlinedButton(
            onClick = aoCancelar,
            shape = TemaDoApp.formas.padrao,
            border = BorderStroke(1.dp, cores.bordaSuave),
            modifier = Modifier
                .weight(1f)
                .height(Espacamento.alturaMinimaToque),
        ) {
            Text(
                text = "Cancelar",
                color = cores.textoPrincipal,
                fontWeight = FontWeight.Medium,
            )
        }
        Button(
            onClick = aoSalvar,
            shape = TemaDoApp.formas.padrao,
            colors = ButtonDefaults.buttonColors(
                containerColor = cores.primaria,
                contentColor = cores.sobrePrimaria,
            ),
            modifier = Modifier
                .weight(1f)
                .height(Espacamento.alturaMinimaToque),
        ) {
            Text(
                text = "Salvar",
                fontWeight = FontWeight.SemiBold,
            )
        }
    }
}

private fun tituloDaTela(idEmEdicao: IdDoCliente): String {
    if (idEmEdicao == IdDoCliente.NOVO) return "Novo cliente"
    return "Editar cliente"
}
