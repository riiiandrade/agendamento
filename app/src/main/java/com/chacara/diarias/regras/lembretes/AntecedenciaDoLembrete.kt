package com.chacara.diarias.regras.lembretes

import java.time.LocalDateTime

interface AntecedenciaDoLembrete {
    fun horarioPara(entrada: LocalDateTime): LocalDateTime

    /** Zero significa "no dia da entrada". Usado para guardar a preferência. */
    fun emHoras(): Int

    companion object {
        fun deHoras(horas: Int): AntecedenciaDoLembrete {
            if (horas == 0) return NoDiaDaEntrada
            return HorasAntes(horas)
        }
    }
}
