package com.chacara.diarias.regras.clientes

@JvmInline
value class Nome(private val texto: String) {
    init {
        require(texto.isNotBlank()) { "O nome é obrigatório." }
    }

    fun emTexto(): String = texto.trim()
}
