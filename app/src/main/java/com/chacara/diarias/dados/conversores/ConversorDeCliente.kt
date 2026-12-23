package com.chacara.diarias.dados.conversores

import com.chacara.diarias.dados.entidades.ClienteEntidade
import com.chacara.diarias.regras.clientes.Cliente
import com.chacara.diarias.regras.clientes.Cpf
import com.chacara.diarias.regras.clientes.IdDoCliente
import com.chacara.diarias.regras.clientes.Nome
import com.chacara.diarias.regras.clientes.Telefone

class ConversorDeCliente(private val normalizador: NormalizadorDeBusca = NormalizadorDeBusca()) {
    fun paraEntidade(cliente: Cliente): ClienteEntidade {
        val dados = cliente.paraExibicao()
        return ClienteEntidade(
            id = dados.id,
            nome = dados.nome,
            telefone = apenasDigitos(dados.telefone),
            cpf = dados.cpf?.let { apenasDigitos(it) },
            nomeParaBusca = normalizador.normalizar(dados.nome),
        )
    }

    fun paraDominio(entidade: ClienteEntidade): Cliente = Cliente(
        id = IdDoCliente(entidade.id),
        nome = Nome(entidade.nome),
        telefone = Telefone(entidade.telefone),
        cpf = entidade.cpf?.let { Cpf(it) },
    )

    private fun apenasDigitos(texto: String): String = texto.filter { it.isDigit() }
}
