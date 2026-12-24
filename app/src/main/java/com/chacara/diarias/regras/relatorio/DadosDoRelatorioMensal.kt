package com.chacara.diarias.regras.relatorio

import com.chacara.diarias.regras.clientes.Clientes
import com.chacara.diarias.regras.clientes.DadosDoCliente
import com.chacara.diarias.regras.pagamento.StatusDePagamento
import com.chacara.diarias.regras.reservas.Reserva
import com.chacara.diarias.regras.reservas.Reservas
import com.chacara.diarias.regras.valores.Valor
import java.time.LocalDateTime

/** Reservas que começam no mês, da entrada mais antiga para a mais recente. */
data class DadosDoRelatorioMensal( // EXC-019
    val reservas: List<ReservaDoRelatorio>,
    val totalRecebido: Valor,
    val totalAReceber: Valor,
    val quantidadeDeDiasAlugados: Int,
) {
    companion object {
        fun de(reservasDoMes: Reservas, clientes: Clientes): DadosDoRelatorioMensal {
            val reservasOrdenadas = reservasDoMes.daMaisAntigaParaAMaisRecente()
            val diasAlugados = reservasDoMes.quantidadeDeDiasAlugados()
            return DadosDoRelatorioMensal(
                reservas = reservasOrdenadas.map { ReservaDoRelatorio.de(it, clientes) },
                totalRecebido = reservasDoMes.totalRecebido(),
                totalAReceber = reservasDoMes.totalAReceber(),
                quantidadeDeDiasAlugados = diasAlugados.emNumero(),
            )
        }
    }
}

/** [valorRecebido] e [saldoAReceber] são nulos quando [status] é SEM_INFORMACAO. */
data class ReservaDoRelatorio( // EXC-020
    val cliente: DadosDoCliente,
    val entrada: LocalDateTime,
    val saida: LocalDateTime,
    val valorTotal: Valor,
    val valorRecebido: Valor?,
    val saldoAReceber: Valor?,
    val status: StatusDePagamento,
) {
    companion object {
        fun de(reserva: Reserva, clientes: Clientes): ReservaDoRelatorio = with(reserva.paraExibicao()) {
            ReservaDoRelatorio(
                cliente = donoDa(reserva, clientes),
                entrada = periodo.entrada,
                saida = periodo.saida,
                valorTotal = valorTotal,
                valorRecebido = valorRecebido,
                saldoAReceber = saldo,
                status = status,
            )
        }

        private fun donoDa(reserva: Reserva, clientes: Clientes): DadosDoCliente {
            val cliente = checkNotNull(clientes.buscar(reserva.idDoCliente)) { "Reserva sem cliente." }
            return cliente.paraExibicao()
        }
    }
}
