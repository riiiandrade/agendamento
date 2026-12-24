package com.chacara.diarias.regras.historico

import com.chacara.diarias.regras.pagamento.StatusDePagamento
import com.chacara.diarias.regras.reservas.Reserva
import com.chacara.diarias.regras.reservas.Reservas
import com.chacara.diarias.regras.valores.Valor
import java.time.LocalDateTime

/** Reservas de um cliente, da entrada mais recente para a mais antiga. */
data class HistoricoDoCliente( // EXC-014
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
data class ReservaDoHistorico( // EXC-015
    val entrada: LocalDateTime,
    val saida: LocalDateTime,
    val valorTotal: Valor,
    val valorRecebido: Valor?,
    val saldoAReceber: Valor?,
    val status: StatusDePagamento,
) {
    companion object {
        fun de(reserva: Reserva): ReservaDoHistorico = with(reserva.paraExibicao()) {
            ReservaDoHistorico(
                entrada = periodo.entrada,
                saida = periodo.saida,
                valorTotal = valorTotal,
                valorRecebido = valorRecebido,
                saldoAReceber = saldo,
                status = status,
            )
        }
    }
}
