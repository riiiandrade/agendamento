package com.chacara.diarias.regras.clientes

@JvmInline
value class IdDoCliente(val valor: Long) { // EXC-009
    companion object {
        val NOVO = IdDoCliente(0)
    }
}

/** Dados de leitura para telas e persistência. Telefone e CPF vêm formatados e podem ser relidos. */
data class DadosDoCliente( // EXC-010
    val id: Long,
    val nome: String,
    val telefone: String,
    val cpf: String?,
)

class Cliente private constructor( // EXC-011
    val id: IdDoCliente,
    private val cadastro: CadastroDoCliente,
) {
    constructor(id: IdDoCliente, nome: Nome, telefone: Telefone, cpf: Cpf?) :
        this(id, CadastroDoCliente(nome, DocumentoEContato(telefone, cpf)))

    fun comId(novoId: IdDoCliente): Cliente = Cliente(novoId, cadastro)

    fun ehODoId(idProcurado: IdDoCliente): Boolean = id == idProcurado

    fun nome(): Nome = cadastro.nome()

    fun paraExibicao(): DadosDoCliente = cadastro.paraExibicao(id)
}
