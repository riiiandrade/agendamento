package com.chacara.diarias.regras.lembretes

import java.time.LocalDateTime
import java.time.LocalTime

/** Às 08:00 do dia da entrada; se a entrada for antes, no próprio horário da entrada. */
object NoDiaDaEntrada : AntecedenciaDoLembrete {
    private val HORARIO_PADRAO = LocalTime.of(8, 0)

    override fun horarioPara(entrada: LocalDateTime): LocalDateTime {
        val diaDaEntrada = entrada.toLocalDate()
        val padrao = diaDaEntrada.atTime(HORARIO_PADRAO)
        if (entrada < padrao) return entrada
        return padrao
    }

    override fun emHoras(): Int = 0
}
