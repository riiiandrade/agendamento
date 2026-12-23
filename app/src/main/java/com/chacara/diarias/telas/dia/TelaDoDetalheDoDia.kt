package com.chacara.diarias.telas.dia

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
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import com.chacara.diarias.telas.componentes.IconesDoApp
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.chacara.diarias.estado.dia.EstadoDoDetalheDoDia
import com.chacara.diarias.estado.dia.ItemDeReservaDoDia
import com.chacara.diarias.telas.componentes.CabecalhoDeTela
import com.chacara.diarias.telas.componentes.CartaoPadrao
import com.chacara.diarias.telas.componentes.EtiquetaDeStatus
import com.chacara.diarias.telas.componentes.FormatadorDeExibicao
import com.chacara.diarias.telas.tema.TemaDoApp

@Composable
fun TelaDoDetalheDoDia(
    estado: EstadoDoDetalheDoDia,
    aoVoltar: () -> Unit,
    aoAbrirReserva: (Long) -> Unit,
    aoNovaReserva: () -> Unit,
    aoBloquearDia: () -> Unit,
    aoDesbloquearDia: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Scaffold(
        modifier = modifier.fillMaxSize(),
        containerColor = TemaDoApp.cores.fundoTela,
        topBar = {
            CabecalhoDeTela(
                titulo = FormatadorDeExibicao.diaCompleto(estado.data),
                aoVoltar = aoVoltar,
            )
        },
        bottomBar = {
            AcoesInferioresDoDia(
                aoBloquearDia = aoBloquearDia,
                aoNovaReserva = aoNovaReserva,
            )
        },
    ) { espacamentoInterno ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(espacamentoInterno)
                .verticalScroll(rememberScrollState())
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            if (estado.bloqueado) {
                AvisoDeBloqueio(
                    motivo = estado.motivoDoBloqueio,
                    aoDesbloquearDia = aoDesbloquearDia,
                )
            }
            ConteudoDeReservasDoDia(
                reservas = estado.reservas,
                bloqueado = estado.bloqueado,
                aoAbrirReserva = aoAbrirReserva,
            )
        }
    }
}

@Composable
private fun AvisoDeBloqueio(
    motivo: String?,
    aoDesbloquearDia: () -> Unit,
) {
    val cores = TemaDoApp.cores
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clip(TemaDoApp.formas.cartao)
            .background(cores.bloqueadoFundo)
            .padding(16.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween,
    ) {
        Row(
            modifier = Modifier.weight(1f),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Icon(
                imageVector = IconesDoApp.Cadeado,
                contentDescription = null,
                tint = cores.bloqueadoTexto,
                modifier = Modifier.size(20.dp),
            )
            Spacer(modifier = Modifier.width(10.dp))
            Column {
                Text(
                    text = "Dia bloqueado",
                    style = MaterialTheme.typography.titleSmall,
                    fontWeight = FontWeight.SemiBold,
                    color = cores.bloqueadoTexto,
                )
                if (!motivo.isNullOrBlank()) {
                    Text(
                        text = motivo,
                        style = MaterialTheme.typography.bodySmall,
                        color = cores.bloqueadoTexto,
                    )
                }
            }
        }
        Spacer(modifier = Modifier.width(8.dp))
        OutlinedButton(
            onClick = aoDesbloquearDia,
            shape = TemaDoApp.formas.media,
            border = BorderStroke(1.dp, cores.bloqueadoTexto),
            colors = ButtonDefaults.outlinedButtonColors(
                contentColor = cores.bloqueadoTexto,
            ),
        ) {
            Text(text = "Desbloquear", fontWeight = FontWeight.SemiBold)
        }
    }
}

@Composable
private fun ConteudoDeReservasDoDia(
    reservas: List<ItemDeReservaDoDia>,
    bloqueado: Boolean,
    aoAbrirReserva: (Long) -> Unit,
) {
    val cores = TemaDoApp.cores
    if (reservas.isEmpty() && !bloqueado) {
        CartaoPadrao {
            Text(
                text = "Nenhuma reserva para este dia",
                style = MaterialTheme.typography.bodyMedium,
                color = cores.textoSecundario,
            )
        }
        return
    }
    if (reservas.isEmpty()) return
    Text(
        text = "Reservas do dia (${reservas.size})",
        style = MaterialTheme.typography.titleSmall,
        fontWeight = FontWeight.SemiBold,
        color = cores.textoPrincipal,
    )
    reservas.forEach { reserva ->
        CartaoDeReservaDoDia(
            reserva = reserva,
            aoClicar = { aoAbrirReserva(reserva.id) },
        )
    }
}

@Composable
private fun CartaoDeReservaDoDia(
    reserva: ItemDeReservaDoDia,
    aoClicar: () -> Unit,
) {
    val cores = TemaDoApp.cores
    CartaoPadrao(
        modifier = Modifier.clickable(onClick = aoClicar),
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Text(
                text = reserva.nomeDoCliente,
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.SemiBold,
                color = cores.textoPrincipal,
                modifier = Modifier.weight(1f),
            )
            Spacer(modifier = Modifier.width(8.dp))
            EtiquetaDeStatus(status = reserva.status)
        }
        Spacer(modifier = Modifier.height(6.dp))
        Text(
            text = "Entrada: ${reserva.horarioEntrada}  •  Saída: ${reserva.horarioSaida}",
            style = MaterialTheme.typography.bodyMedium,
            color = cores.textoSecundario,
        )
    }
}

@Composable
private fun AcoesInferioresDoDia(
    aoBloquearDia: () -> Unit,
    aoNovaReserva: () -> Unit,
) {
    val cores = TemaDoApp.cores
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .background(cores.superficieCartao)
            .padding(16.dp),
        horizontalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        OutlinedButton(
            onClick = aoBloquearDia,
            modifier = Modifier.weight(1f),
            shape = TemaDoApp.formas.grande,
            border = BorderStroke(1.dp, cores.bordaSuave),
            colors = ButtonDefaults.outlinedButtonColors(contentColor = cores.textoPrincipal),
        ) {
            Text(text = "Bloquear dia", fontWeight = FontWeight.SemiBold)
        }
        Button(
            onClick = aoNovaReserva,
            modifier = Modifier.weight(1f),
            shape = TemaDoApp.formas.grande,
            colors = ButtonDefaults.buttonColors(
                containerColor = cores.primaria,
                contentColor = cores.sobrePrimaria,
            ),
        ) {
            Icon(
                imageVector = IconesDoApp.Adicionar,
                contentDescription = null,
                modifier = Modifier.size(18.dp),
            )
            Spacer(modifier = Modifier.width(6.dp))
            Text(text = "Nova reserva", fontWeight = FontWeight.SemiBold)
        }
    }
}
