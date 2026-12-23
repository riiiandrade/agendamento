package com.chacara.diarias.telas.reserva

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import com.chacara.diarias.telas.componentes.IconesDoApp
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import com.chacara.diarias.estado.reserva.EstadoDoDetalheDaReserva
import com.chacara.diarias.regras.clientes.DadosDoCliente
import com.chacara.diarias.regras.reservas.DadosDaReserva
import com.chacara.diarias.telas.componentes.CabecalhoDeTela
import com.chacara.diarias.telas.componentes.CartaoPadrao
import com.chacara.diarias.telas.componentes.EtiquetaDeStatus
import com.chacara.diarias.telas.componentes.FaixaDeErro
import com.chacara.diarias.telas.componentes.FormatadorDeExibicao
import com.chacara.diarias.telas.tema.AmareloPendenteTexto
import com.chacara.diarias.telas.tema.AzulPrimario
import com.chacara.diarias.telas.tema.BordaSuave
import com.chacara.diarias.telas.tema.FundoTela
import com.chacara.diarias.telas.tema.TextoPrincipal
import com.chacara.diarias.telas.tema.TextoSecundario
import com.chacara.diarias.telas.tema.VerdeReservadoTexto
import com.chacara.diarias.telas.tema.VermelhoBloqueadoTexto

data class AcoesDoDetalheDaReserva(
    val aoVoltar: () -> Unit,
    val aoEditar: () -> Unit,
    val aoExcluir: () -> Unit,
    val aoAbrirPagamento: () -> Unit,
    val aoFecharPagamento: () -> Unit,
    val aoAtualizarValorPagamento: (String) -> Unit,
    val aoConfirmarPagamento: () -> Unit,
)

@Composable
fun TelaDoDetalheDaReserva(
    estado: EstadoDoDetalheDaReserva,
    acoes: AcoesDoDetalheDaReserva,
    modifier: Modifier = Modifier,
) {
    Scaffold(
        modifier = modifier,
        containerColor = FundoTela,
        topBar = {
            CabecalhoDeTela(
                titulo = "Detalhe da reserva",
                aoVoltar = acoes.aoVoltar,
            )
        },
    ) { preenchimentoInterno ->
        val reserva = estado.reserva
        if (reserva == null) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(preenchimentoInterno),
                contentAlignment = Alignment.Center,
            ) {
                Text(
                    text = "Reserva não encontrada.",
                    style = MaterialTheme.typography.bodyMedium,
                    color = TextoSecundario,
                )
            }
            return@Scaffold
        }

        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(preenchimentoInterno)
                .verticalScroll(rememberScrollState())
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            CartaoDoCliente(cliente = estado.cliente)
            CartaoDoPeriodo(reserva = reserva)
            CartaoFinanceiro(reserva = reserva)
            estado.mensagemDeErro?.takeIf { !estado.exibindoDialogoDePagamento }?.let { mensagem ->
                FaixaDeErro(mensagem = mensagem)
            }
            AcoesDaReserva(
                aoAbrirPagamento = acoes.aoAbrirPagamento,
                aoEditar = acoes.aoEditar,
                aoExcluir = acoes.aoExcluir,
            )
        }
    }

    if (estado.exibindoDialogoDePagamento) {
        DialogoDePagamento(
            valorTexto = estado.valorDoPagamentoTexto,
            mensagemDeErro = estado.mensagemDeErro,
            aoAtualizarValor = acoes.aoAtualizarValorPagamento,
            aoFechar = acoes.aoFecharPagamento,
            aoConfirmar = acoes.aoConfirmarPagamento,
        )
    }
}

@Composable
private fun CartaoDoCliente(cliente: DadosDoCliente?) {
    CartaoPadrao {
        Text(
            text = "Cliente",
            style = MaterialTheme.typography.labelMedium,
            color = TextoSecundario,
        )
        Spacer(modifier = Modifier.height(8.dp))
        Row(verticalAlignment = Alignment.CenterVertically) {
            Icon(
                imageVector = IconesDoApp.Pessoa,
                contentDescription = null,
                tint = AzulPrimario,
                modifier = Modifier.size(20.dp),
            )
            Spacer(modifier = Modifier.width(8.dp))
            Text(
                text = cliente?.nome ?: "Cliente não encontrado",
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.SemiBold,
                color = TextoPrincipal,
            )
        }
        cliente?.telefone?.takeIf { it.isNotBlank() }?.let { telefone ->
            Spacer(modifier = Modifier.height(4.dp))
            Text(
                text = telefone,
                style = MaterialTheme.typography.bodyMedium,
                color = TextoSecundario,
            )
        }
        cliente?.cpf?.takeIf { it.isNotBlank() }?.let { cpf ->
            Spacer(modifier = Modifier.height(2.dp))
            Text(
                text = "CPF: $cpf",
                style = MaterialTheme.typography.bodyMedium,
                color = TextoSecundario,
            )
        }
    }
}

@Composable
private fun CartaoDoPeriodo(reserva: DadosDaReserva) {
    CartaoPadrao {
        Text(
            text = "Período",
            style = MaterialTheme.typography.labelMedium,
            color = TextoSecundario,
        )
        Spacer(modifier = Modifier.height(10.dp))
        LinhaDePeriodo(
            rotulo = "Entrada",
            valor = FormatadorDeExibicao.dataHora(reserva.periodo.entrada),
        )
        Spacer(modifier = Modifier.height(8.dp))
        LinhaDePeriodo(
            rotulo = "Saída",
            valor = FormatadorDeExibicao.dataHora(reserva.periodo.saida),
        )
    }
}

@Composable
private fun LinhaDePeriodo(rotulo: String, valor: String) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Icon(
            imageVector = IconesDoApp.Calendario,
            contentDescription = null,
            tint = TextoSecundario,
            modifier = Modifier.size(18.dp),
        )
        Spacer(modifier = Modifier.width(8.dp))
        Text(
            text = rotulo,
            style = MaterialTheme.typography.bodyMedium,
            color = TextoSecundario,
            modifier = Modifier.weight(1f),
        )
        Text(
            text = valor,
            style = MaterialTheme.typography.bodyMedium,
            fontWeight = FontWeight.Medium,
            color = TextoPrincipal,
        )
    }
}

@Composable
private fun CartaoFinanceiro(reserva: DadosDaReserva) {
    CartaoPadrao {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Text(
                text = "Financeiro",
                style = MaterialTheme.typography.labelMedium,
                color = TextoSecundario,
            )
            EtiquetaDeStatus(status = reserva.status)
        }
        Spacer(modifier = Modifier.height(12.dp))
        LinhaDeValor(
            rotulo = "Valor total",
            valor = FormatadorDeExibicao.moeda(reserva.valorTotal),
            corValor = TextoPrincipal,
        )
        Spacer(modifier = Modifier.height(8.dp))
        LinhaDeValor(
            rotulo = "Valor recebido",
            valor = reserva.valorRecebido?.let(FormatadorDeExibicao::moeda) ?: "—",
            corValor = if (reserva.valorRecebido != null) VerdeReservadoTexto else TextoSecundario,
        )
        reserva.saldo?.let { saldo ->
            Spacer(modifier = Modifier.height(10.dp))
            HorizontalDivider(color = BordaSuave)
            Spacer(modifier = Modifier.height(10.dp))
            LinhaDeValor(
                rotulo = "Saldo a receber",
                valor = FormatadorDeExibicao.moeda(saldo),
                corValor = AmareloPendenteTexto,
            )
        }
    }
}

@Composable
private fun LinhaDeValor(
    rotulo: String,
    valor: String,
    corValor: Color,
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Text(
            text = rotulo,
            style = MaterialTheme.typography.bodyMedium,
            color = TextoSecundario,
        )
        Text(
            text = valor,
            style = MaterialTheme.typography.bodyLarge,
            fontWeight = FontWeight.SemiBold,
            color = corValor,
        )
    }
}

@Composable
private fun AcoesDaReserva(
    aoAbrirPagamento: () -> Unit,
    aoEditar: () -> Unit,
    aoExcluir: () -> Unit,
) {
    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
        Button(
            onClick = aoAbrirPagamento,
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(10.dp),
            colors = ButtonDefaults.buttonColors(containerColor = AzulPrimario),
        ) {
            Text(text = "Registrar pagamento")
        }
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            OutlinedButton(
                onClick = aoEditar,
                modifier = Modifier.weight(1f),
                shape = RoundedCornerShape(10.dp),
                border = BorderStroke(1.dp, BordaSuave),
                colors = ButtonDefaults.outlinedButtonColors(contentColor = TextoPrincipal),
            ) {
                Icon(
                    imageVector = IconesDoApp.Editar,
                    contentDescription = null,
                    modifier = Modifier.size(18.dp),
                )
                Spacer(modifier = Modifier.width(6.dp))
                Text(text = "Editar")
            }
            OutlinedButton(
                onClick = aoExcluir,
                modifier = Modifier.weight(1f),
                shape = RoundedCornerShape(10.dp),
                border = BorderStroke(1.dp, VermelhoBloqueadoTexto),
                colors = ButtonDefaults.outlinedButtonColors(contentColor = VermelhoBloqueadoTexto),
            ) {
                Icon(
                    imageVector = IconesDoApp.Excluir,
                    contentDescription = null,
                    modifier = Modifier.size(18.dp),
                )
                Spacer(modifier = Modifier.width(6.dp))
                Text(text = "Excluir")
            }
        }
    }
}

@Composable
private fun DialogoDePagamento(
    valorTexto: String,
    mensagemDeErro: String?,
    aoAtualizarValor: (String) -> Unit,
    aoFechar: () -> Unit,
    aoConfirmar: () -> Unit,
) {
    AlertDialog(
        onDismissRequest = aoFechar,
        title = {
            Text(
                text = "Registrar pagamento",
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.SemiBold,
            )
        },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                OutlinedTextField(
                    value = valorTexto,
                    onValueChange = aoAtualizarValor,
                    modifier = Modifier.fillMaxWidth(),
                    label = { Text("Valor recebido") },
                    prefix = { Text("R$ ") },
                    singleLine = true,
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                    shape = RoundedCornerShape(10.dp),
                )
                mensagemDeErro?.let { mensagem ->
                    FaixaDeErro(mensagem = mensagem)
                }
            }
        },
        confirmButton = {
            Button(
                onClick = aoConfirmar,
                colors = ButtonDefaults.buttonColors(containerColor = AzulPrimario),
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
