package com.chacara.diarias.regras.historico

import com.chacara.diarias.regras.pagamento.StatusDePagamento
import com.chacara.diarias.regras.reservas.Reserva
import com.chacara.diarias.regras.reservas.Reservas
import com.chacara.diarias.regras.valores.Valor
import java.time.LocalDateTime

/** Reservas de um cliente, da entrada mais recente para a mais antiga. */
data class HistoricoDoCliente(
    val reservas: List<ReservaDoHistorico>,
    val totalPago: Valor,
    val totalEmAberto: Valor,
) {
    companion object {
        fun de(reservasDoCliente: Reservas): HistoricoDoCliente {
            val reservasOrdenadas = reservasDoCliente.daMaisRecenteParaAMaisAntiga()
            return HistoricoDoCliente(
                reservas = reservasOrdenadas.map { ReservaDoHistorico.de(it) },
                totalPago = reservasDoCliente.totalRecebido(),
                totalEmAberto = reservasDoCliente.totalAReceber(),
            )
        }
    }
}

/** [valorRecebido] e [saldoAReceber] são nulos quando [status] é SEM_INFORMACAO. */
data class ReservaDoHistorico(
    val entrada: LocalDateTime,
    val saida: LocalDateTime,
    val valorTotal: Valor,
    val valorRecebido: Valor?,
    val saldoAReceber: Valor?,
    val status: StatusDePagamento,
) {
    companion object {
        fun de(reserva: Reserva): ReservaDoHistorico {
            val dados = reserva.paraExibicao()
            val periodo = dados.periodo
            return ReservaDoHistorico(
                entrada = periodo.entrada,
                saida = periodo.saida,
                valorTotal = dados.valorTotal,
                valorRecebido = dados.valorRecebido,
                saldoAReceber = dados.saldo,
                status = dados.status,
            )
        }
    }
}
