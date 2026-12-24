package com.chacara.diarias.regras.valores

import java.time.LocalDate

/** Quantos dias diferentes há em um conjunto de datas. */
@JvmInline
value class QuantidadeDeDias private constructor(private val dias: Int) {
    fun emNumero(): Int = dias

    companion object {
        fun dasDatas(datas: List<LocalDate>): QuantidadeDeDias {
            val datasDistintas = datas.toSet()
            return QuantidadeDeDias(datasDistintas.size)
        }
    }
}
