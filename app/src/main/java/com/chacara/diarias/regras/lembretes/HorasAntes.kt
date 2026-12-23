package com.chacara.diarias.regras.lembretes

import java.time.LocalDateTime

data class HorasAntes(private val horas: Int) : AntecedenciaDoLembrete {
    init {
        require(horas in 1..48) { "A antecedência deve ficar entre 1 e 48 horas." }
    }

    override fun horarioPara(entrada: LocalDateTime): LocalDateTime = entrada.minusHours(horas.toLong())

    override fun emHoras(): Int = horas
}
