package com.chacara.diarias.telas.componentes

import com.chacara.diarias.regras.valores.Valor
import java.time.DayOfWeek
import java.time.LocalDate
import java.time.LocalDateTime
import java.time.LocalTime
import java.time.Month
import java.time.YearMonth
import java.time.format.DateTimeFormatter

object FormatadorDeExibicao {
    private val FORMATADOR_DATA: DateTimeFormatter = DateTimeFormatter.ofPattern("dd/MM/yyyy")
    private val FORMATADOR_HORA: DateTimeFormatter = DateTimeFormatter.ofPattern("HH:mm")
    private val FORMATADOR_DATA_HORA: DateTimeFormatter = DateTimeFormatter.ofPattern("dd/MM/yyyy 'às' HH:mm")

    fun moeda(valor: Valor): String = "R$ ${valor.emTextoDeReais()}"

    fun data(data: LocalDate): String = FORMATADOR_DATA.format(data)

    fun hora(hora: LocalTime): String = FORMATADOR_HORA.format(hora)

    fun dataHora(momento: LocalDateTime): String = FORMATADOR_DATA_HORA.format(momento)

    fun mesEAno(mes: YearMonth): String = "${nomeDoMes(mes.month)} ${mes.year}"

    fun diaCompleto(data: LocalDate): String =
        "${nomeDoDiaDaSemana(data.dayOfWeek)}, ${data.dayOfMonth} de ${nomeCurtoDoMes(data.month)} ${data.year}"

    private fun nomeDoMes(mes: Month): String = when (mes) {
        Month.JANUARY -> "Janeiro"
        Month.FEBRUARY -> "Fevereiro"
        Month.MARCH -> "Março"
        Month.APRIL -> "Abril"
        Month.MAY -> "Maio"
        Month.JUNE -> "Junho"
        Month.JULY -> "Julho"
        Month.AUGUST -> "Agosto"
        Month.SEPTEMBER -> "Setembro"
        Month.OCTOBER -> "Outubro"
        Month.NOVEMBER -> "Novembro"
        Month.DECEMBER -> "Dezembro"
    }

    private fun nomeCurtoDoMes(mes: Month): String = nomeDoMes(mes).take(3)

    private fun nomeDoDiaDaSemana(dia: DayOfWeek): String = when (dia) {
        DayOfWeek.SUNDAY -> "Domingo"
        DayOfWeek.MONDAY -> "Segunda"
        DayOfWeek.TUESDAY -> "Terça"
        DayOfWeek.WEDNESDAY -> "Quarta"
        DayOfWeek.THURSDAY -> "Quinta"
        DayOfWeek.FRIDAY -> "Sexta"
        DayOfWeek.SATURDAY -> "Sábado"
    }
}
