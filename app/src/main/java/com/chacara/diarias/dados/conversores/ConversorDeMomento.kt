package com.chacara.diarias.dados.conversores

import java.time.Instant
import java.time.LocalDate
import java.time.LocalDateTime
import java.time.ZoneId

/** Converte datas e horários do domínio para os números gravados no banco. */
class ConversorDeMomento(private val zona: ZoneId) {
    fun paraMilissegundos(dataHora: LocalDateTime): Long =
        dataHora.atZone(zona).toInstant().toEpochMilli()

    fun paraDataHora(milissegundos: Long): LocalDateTime =
        Instant.ofEpochMilli(milissegundos).atZone(zona).toLocalDateTime()

    fun paraEpochDia(data: LocalDate): Long = data.toEpochDay()

    fun paraData(epochDia: Long): LocalDate = LocalDate.ofEpochDay(epochDia)
}
