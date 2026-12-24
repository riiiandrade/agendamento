package com.chacara.diarias.regras.resumo

import com.chacara.diarias.regras.pagamento.StatusDePagamento
import com.chacara.diarias.regras.reservas.Reservas
import java.time.YearMonth

class CalculadoraDoResumoMensal(private val mes: YearMonth) {

    fun calcular(reservas: Reservas): ResumoDoMes {
        val doMes = reservas.doMes(mes)
        return ResumoDoMes(
            totalRecebido = doMes.totalRecebido(),
            saldoAReceber = doMes.totalAReceber(),
            diasAlugados = contarDiasAlugados(reservas),
            reservasSemInformacao = doMes.count { it.status() == StatusDePagamento.SEM_INFORMACAO },
        )
    }

    private fun contarDiasAlugados(reservas: Reservas): Int =
        reservas
            .flatMap { it.periodo.diasOcupados() }
            .filter { YearMonth.from(it) == mes }
            .distinct()
            .size
}
