package com.chacara.diarias.regras.valores

import java.math.BigDecimal

/** Dinheiro em centavos. Nunca negativo. */
@JvmInline
value class Valor private constructor(private val centavos: Long) : Comparable<Valor> {

    init {
        require(centavos >= 0) { "O valor não pode ser negativo." }
    }

    operator fun plus(outro: Valor): Valor = Valor(centavos + outro.centavos)

    operator fun minus(outro: Valor): Valor = Valor(centavos - outro.centavos)

    override fun compareTo(other: Valor): Int = centavos.compareTo(other.centavos)

    fun emCentavos(): Long = centavos

    fun emTextoDeReais(): String {
        val reais = centavos / CENTAVOS_POR_REAL
        val resto = centavos % CENTAVOS_POR_REAL
        val digitosDoResto = resto.toString()
        return "$reais,${digitosDoResto.padStart(2, '0')}"
    }

    companion object {
        private const val CENTAVOS_POR_REAL = 100L

        val ZERO = Valor(0)

        fun deCentavos(centavos: Long): Valor = Valor(centavos)

        fun deReais(texto: String): Valor {
            val decimal = decimalDe(texto)
            val centavos = decimal.movePointRight(2)
            return Valor(centavos.longValueExact())
        }

        private fun decimalDe(texto: String): BigDecimal {
            val textoSemEspacos = texto.trim()
            val normalizado = textoSemEspacos.replace(',', '.')
            return normalizado.toBigDecimalOrNull()
                ?: throw IllegalArgumentException("Valor inválido: $texto")
        }
    }
}
