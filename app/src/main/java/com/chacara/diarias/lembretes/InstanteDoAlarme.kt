package com.chacara.diarias.lembretes

import java.time.LocalDateTime
import java.time.ZoneId

/** Converte o horário do lembrete para o instante (epoch em milissegundos) que o AlarmManager entende. */
class InstanteDoAlarme(private val zona: ZoneId) {
    fun emMilissegundos(horario: LocalDateTime): Long =
        horario.atZone(zona).toInstant().toEpochMilli()
}
