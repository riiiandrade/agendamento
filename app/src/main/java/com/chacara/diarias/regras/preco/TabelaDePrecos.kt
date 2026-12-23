package com.chacara.diarias.regras.preco

import com.chacara.diarias.regras.valores.Valor
import java.time.DayOfWeek
import java.time.LocalDate

/** Fim de semana = sábado e domingo. */
data class TabelaDePrecos(
    private val valorDiaDeSemana: Valor,
    private val valorFimDeSemana: Valor,
) {
    fun valorDoDia(data: LocalDate): Valor {
        if (data.dayOfWeek in FIM_DE_SEMANA) return valorFimDeSemana
        return valorDiaDeSemana
    }

    fun valorDoDiaDeSemana(): Valor = valorDiaDeSemana

    fun valorDoFimDeSemana(): Valor = valorFimDeSemana

    private companion object {
        val FIM_DE_SEMANA = setOf(DayOfWeek.SATURDAY, DayOfWeek.SUNDAY)
    }
}
