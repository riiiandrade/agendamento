package com.chacara.diarias.regras.clientes

class Telefone(texto: String) {
    private val digitos: String = apenasDigitos(texto)

    init {
        require(digitos.length in TAMANHOS_VALIDOS) {
            "O telefone deve ter 10 ou 11 dígitos."
        }
    }

    override fun equals(other: Any?): Boolean = other is Telefone && other.digitos == digitos

    override fun hashCode(): Int = digitos.hashCode()

    fun emDigitos(): String = digitos

    fun formatado(): String {
        val ddd = digitos.substring(0, 2)
        val final = digitos.takeLast(4)
        val meio = digitos.substring(2, digitos.length - 4)
        return "($ddd) $meio-$final"
    }

    private companion object {
        val TAMANHOS_VALIDOS = 10..11

        fun apenasDigitos(texto: String): String = texto.filter { it.isDigit() }
    }
}
