package com.chacara.diarias.regras.valores

import java.time.LocalDate
import java.time.LocalDateTime
import java.time.YearMonth
import java.time.format.DateTimeFormatter

/**
 * Período de [entrada] a [saida]. Para conflito, os extremos contam: um período que começa
 * exatamente quando outro termina sobrepõe (fechado [entrada, saida]).
 */
data class Periodo(val entrada: LocalDateTime, val saida: LocalDateTime) { // EXC-028

    init {
        require(saida.isAfter(entrada)) { "A saída deve ser depois da entrada." }
    }

    fun sobrepoe(outro: Periodo): Boolean =
        entrada <= outro.saida && outro.entrada <= saida

    /** O horário da saída ainda faz parte do período. */
    fun terminouAntesDe(momento: LocalDateTime): Boolean = saida < momento

    /** Começou antes de [momento] e ainda não terminou. */
    fun estaEmAndamentoEm(momento: LocalDateTime): Boolean =
        entrada < momento && !terminouAntesDe(momento)

    fun entradaNoFormato(formato: DateTimeFormatter): String = entrada.format(formato)

    fun saidaNoFormato(formato: DateTimeFormatter): String = saida.format(formato)

    fun comecaNoMes(mes: YearMonth): Boolean = YearMonth.from(entrada) == mes

    fun ocupa(data: LocalDate): Boolean = data in diasOcupados()

    fun diasOcupados(): List<LocalDate> {
        val ultimoInstante = saida.minusNanos(1)
        val ultimoDia = ultimoInstante.toLocalDate()
        return datasDe(entrada.toLocalDate(), ultimoDia.plusDays(1))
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
