package com.chacara.diarias.regras.resumo

import com.chacara.diarias.regras.pagamento.StatusDePagamento
import com.chacara.diarias.regras.reservas.Reservas
import com.chacara.diarias.regras.valores.QuantidadeDeDias
import java.time.YearMonth

class CalculadoraDoResumoMensal(private val mes: YearMonth) {

    fun calcular(reservas: Reservas): ResumoDoMes {
        val doMes = reservas.doMes(mes)
        val diasAlugados = diasAlugados(reservas)
        return ResumoDoMes(
            totalRecebido = doMes.totalRecebido(),
            saldoAReceber = doMes.totalAReceber(),
            diasAlugados = diasAlugados.emNumero(),
            reservasSemInformacao = doMes.count { it.status() == StatusDePagamento.SEM_INFORMACAO },
        )
    }

    private fun diasAlugados(reservas: Reservas): QuantidadeDeDias {
        val datasOcupadas = reservas.flatMap { it.diasOcupados() }
        return QuantidadeDeDias.dasDatas(datasOcupadas.filter { YearMonth.from(it) == mes })
    }
}
