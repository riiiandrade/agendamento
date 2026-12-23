package com.chacara.diarias.regras.resumo

import com.chacara.diarias.regras.pagamento.StatusDePagamento
import com.chacara.diarias.regras.reservas.Reserva
import com.chacara.diarias.regras.reservas.Reservas
import com.chacara.diarias.regras.valores.Valor
import java.time.YearMonth

class CalculadoraDoResumoMensal(private val mes: YearMonth) {

    fun calcular(reservas: Reservas): ResumoDoMes {
        val doMes = reservas.doMes(mes)
        return ResumoDoMes(
            totalRecebido = somar(doMes) { it.paraExibicao().valorRecebido },
            saldoAReceber = somar(doMes) { it.saldo() },
            diasAlugados = contarDiasAlugados(reservas),
            reservasSemInformacao = doMes.count { it.status() == StatusDePagamento.SEM_INFORMACAO },
        )
    }

    private fun somar(reservas: Reservas, extrair: (Reserva) -> Valor?): Valor =
        reservas.fold(Valor.ZERO) { soma, reserva -> soma + (extrair(reserva) ?: Valor.ZERO) }

    private fun contarDiasAlugados(reservas: Reservas): Int =
        reservas
            .flatMap { it.periodo.diasOcupados() }
            .filter { YearMonth.from(it) == mes }
            .distinct()
            .size
}
