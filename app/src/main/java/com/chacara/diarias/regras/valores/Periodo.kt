package com.chacara.diarias.regras.valores

import java.time.LocalDate
import java.time.LocalDateTime

/** Intervalo semiaberto [entrada, saida). */
data class Periodo(val entrada: LocalDateTime, val saida: LocalDateTime) {

    init {
        require(saida.isAfter(entrada)) { "A saída deve ser depois da entrada." }
    }

    fun sobrepoe(outro: Periodo): Boolean =
        entrada < outro.saida && outro.entrada < saida

    fun diasOcupados(): List<LocalDate> {
        val ultimoInstante = saida.minusNanos(1)
        return datasDe(entrada.toLocalDate(), ultimoInstante.toLocalDate().plusDays(1))
    }

    fun diariasCobradas(): List<LocalDate> {
        val diaDaSaida = saida.toLocalDate()
        val diaDaEntrada = entrada.toLocalDate()
        if (diaDaSaida == diaDaEntrada) return listOf(diaDaEntrada)
        return datasDe(diaDaEntrada, diaDaSaida)
    }

    private fun datasDe(inicio: LocalDate, fimExclusivo: LocalDate): List<LocalDate> =
        generateSequence(inicio) { it.plusDays(1) }
            .takeWhile { it < fimExclusivo }
            .toList()
}
