package com.chacara.diarias.regras.clientes

@JvmInline
value class IdDoCliente(val valor: Long) {
    companion object {
        val NOVO = IdDoCliente(0)
    }
}

/** Dados de leitura para telas e persistência. Telefone e CPF vêm formatados e podem ser relidos. */
data class DadosDoCliente(
    val id: Long,
    val nome: String,
    val telefone: String,
    val cpf: String?,
)

class Cliente(
    val id: IdDoCliente,
    private val nome: Nome,
    private val telefone: Telefone,
    private val cpf: Cpf?,
) {
    fun comId(novoId: IdDoCliente): Cliente = Cliente(novoId, nome, telefone, cpf)

    fun nome(): Nome = nome

    fun paraExibicao(): DadosDoCliente = DadosDoCliente(
        id = id.valor,
        nome = nome.emTexto(),
        telefone = telefone.formatado(),
        cpf = cpf?.formatado(),
    )
}
