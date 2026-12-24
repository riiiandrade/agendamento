package com.chacara.diarias.regras.clientes

class Cpf(texto: String) {
    private val digitos: String = texto.filter { it.isDigit() }

    init {
        validar(digitos)
    }

    override fun equals(other: Any?): Boolean = other is Cpf && other.digitos == digitos

    override fun hashCode(): Int = digitos.hashCode()

    fun emDigitos(): String = digitos

    fun formatado(): String =
        "${digitos.substring(0, 3)}.${digitos.substring(3, 6)}." +
            "${digitos.substring(6, 9)}-${digitos.substring(9)}"

    companion object {
        private const val TAMANHO = 11

        /** Texto ausente ou em branco significa CPF não informado. */
        fun informado(texto: String?): Cpf? {
            if (texto.isNullOrBlank()) return null
            return Cpf(texto)
        }

        private fun validar(digitos: String) {
            require(digitos.length == TAMANHO) { "O CPF deve ter 11 dígitos." }
            val digitosDistintos = digitos.toSet()
            require(digitosDistintos.size > 1) { "CPF inválido." }
            val primeiro = digitoVerificador(digitos.take(9), 10)
            val segundo = digitoVerificador(digitos.take(10), 11)
            require(digitos.endsWith("$primeiro$segundo")) { "CPF inválido." }
        }

        private fun digitoVerificador(base: String, pesoInicial: Int): Int {
            val parcelas = base.mapIndexed { posicao, caractere ->
                caractere.digitToInt() * (pesoInicial - posicao)
            }
            val resto = parcelas.sum() * 10 % 11
            return resto % 10
        }
    }
}
