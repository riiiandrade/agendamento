package com.chacara.diarias.regras.clientes

/** O que se sabe de um cliente, sem a identificação no banco. */
internal class CadastroDoCliente(
    private val nome: Nome,
    private val documentoEContato: DocumentoEContato,
) {
    fun nome(): Nome = nome

    fun paraExibicao(id: IdDoCliente): DadosDoCliente = DadosDoCliente(
        id = id.valor,
        nome = nome.emTexto(),
        telefone = documentoEContato.telefoneFormatado(),
        cpf = documentoEContato.cpfFormatado(),
    )
}

internal class DocumentoEContato(
    private val telefone: Telefone,
    private val cpf: Cpf?,
) {
    fun telefoneFormatado(): String = telefone.formatado()

    fun cpfFormatado(): String? = cpf?.formatado()
}
