package com.chacara.diarias.dados.repositorios

import com.chacara.diarias.dados.conversores.ConversorDeCliente
import com.chacara.diarias.dados.conversores.NormalizadorDeBusca
import com.chacara.diarias.dados.dao.ClienteDao
import com.chacara.diarias.regras.clientes.Cliente
import com.chacara.diarias.regras.clientes.Clientes
import com.chacara.diarias.regras.clientes.IdDoCliente
import com.chacara.diarias.regras.repositorios.RepositorioDeClientes
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

class RoomRepositorioDeClientes(
    private val dao: ClienteDao,
    private val conversor: ConversorDeCliente,
    private val normalizador: NormalizadorDeBusca = NormalizadorDeBusca(),
) : RepositorioDeClientes {
    override fun observarPorNome(termo: String): Flow<Clientes> =
        dao.observarPorNome(normalizador.normalizar(termo)).map { entidades -> Clientes(entidades.map(conversor::paraDominio)) }

    override suspend fun buscarPorId(id: IdDoCliente): Cliente? =
        dao.buscarPorId(id.valor)?.let(conversor::paraDominio)

    override suspend fun salvar(cliente: Cliente): IdDoCliente {
        val entidade = conversor.paraEntidade(cliente)
        if (cliente.id == IdDoCliente.NOVO) return IdDoCliente(dao.inserir(entidade))
        dao.atualizar(entidade)
        return cliente.id
    }

    override suspend fun excluir(id: IdDoCliente) = dao.excluir(id.valor)
}
