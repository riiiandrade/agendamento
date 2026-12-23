package com.chacara.diarias.telas.clientes

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.chacara.diarias.estado.clientes.EstadoDaFichaDoCliente
import com.chacara.diarias.regras.clientes.DadosDoCliente
import com.chacara.diarias.regras.reservas.DadosDaReserva
import com.chacara.diarias.telas.componentes.CabecalhoDeTela
import com.chacara.diarias.telas.componentes.CartaoPadrao
import com.chacara.diarias.telas.componentes.EtiquetaDeStatus
import com.chacara.diarias.telas.componentes.FormatadorDeExibicao
import com.chacara.diarias.telas.tema.AzulPrimario
import com.chacara.diarias.telas.tema.FundoTela
import com.chacara.diarias.telas.tema.TextoPrincipal
import com.chacara.diarias.telas.tema.TextoSecundario

@Composable
fun TelaDaFichaDoCliente(
    estado: EstadoDaFichaDoCliente,
    aoVoltar: () -> Unit,
    aoEditarCliente: () -> Unit,
    aoAbrirReserva: (Long) -> Unit,
    modifier: Modifier = Modifier,
) {
    Column(
        modifier = modifier
            .fillMaxSize()
            .background(FundoTela),
    ) {
        CabecalhoDeTela(
            titulo = "Ficha do cliente",
            aoVoltar = aoVoltar,
            acoes = {
                TextButton(onClick = aoEditarCliente) {
                    Text(
                        text = "Editar",
                        color = AzulPrimario,
                        fontWeight = FontWeight.SemiBold,
                    )
                }
            },
        )
        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            estado.cliente?.let { cliente ->
                item {
                    CartaoResumoDoCliente(cliente = cliente)
                }
            }
            item {
                Text(
                    text = "Reservas (${estado.reservas.size})",
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.SemiBold,
                    color = TextoPrincipal,
                    modifier = Modifier.padding(top = 4.dp),
                )
            }
            if (estado.reservas.isEmpty()) {
                item {
                    Text(
                        text = "Nenhuma reserva registrada para este cliente.",
                        style = MaterialTheme.typography.bodyMedium,
                        color = TextoSecundario,
                    )
                }
            }
            items(items = estado.reservas, key = { it.id }) { reserva ->
                CartaoDeReservaDoCliente(
                    reserva = reserva,
                    aoClicar = { aoAbrirReserva(reserva.id) },
                )
            }
        }
    }
}

@Composable
private fun CartaoResumoDoCliente(cliente: DadosDoCliente) {
    CartaoPadrao {
        Text(
            text = cliente.nome,
            style = MaterialTheme.typography.titleLarge,
            fontWeight = FontWeight.SemiBold,
            color = TextoPrincipal,
        )
        Spacer(modifier = Modifier.height(4.dp))
        Text(
            text = "Telefone: ${cliente.telefone}",
            style = MaterialTheme.typography.bodyMedium,
            color = TextoSecundario,
        )
        cliente.cpf?.takeIf { it.isNotBlank() }?.let { cpf ->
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
private fun CartaoDeReservaDoCliente(
    reserva: DadosDaReserva,
    aoClicar: () -> Unit,
) {
    val entradaTexto = FormatadorDeExibicao.data(reserva.periodo.entrada.toLocalDate())
    val saidaTexto = FormatadorDeExibicao.data(reserva.periodo.saida.toLocalDate())
    CartaoPadrao(
        modifier = Modifier.clickable(onClick = aoClicar),
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.Top,
        ) {
            Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                Text(
                    text = "$entradaTexto - $saidaTexto",
                    style = MaterialTheme.typography.bodyMedium,
                    fontWeight = FontWeight.Medium,
                    color = TextoPrincipal,
                )
                Text(
                    text = FormatadorDeExibicao.moeda(reserva.valorTotal),
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.SemiBold,
                    color = TextoPrincipal,
                )
            }
            EtiquetaDeStatus(status = reserva.status)
        }
    }
}
