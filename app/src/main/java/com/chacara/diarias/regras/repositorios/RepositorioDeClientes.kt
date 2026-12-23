package com.chacara.diarias.regras.repositorios

import com.chacara.diarias.regras.clientes.Cliente
import com.chacara.diarias.regras.clientes.Clientes
import com.chacara.diarias.regras.clientes.IdDoCliente
import kotlinx.coroutines.flow.Flow

interface RepositorioDeClientes {
    /** Busca sem diferenciar maiúsculas, ordenada por nome. Termo vazio devolve todos. */
    fun observarPorNome(termo: String): Flow<Clientes>

    suspend fun buscarPorId(id: IdDoCliente): Cliente?

    /** Insere quando o id é [IdDoCliente.NOVO]; senão atualiza. Devolve o id gravado. */
    suspend fun salvar(cliente: Cliente): IdDoCliente

    /** Só pode ser chamado para cliente sem reservas; o armazenamento recusa os demais. */
    suspend fun excluir(id: IdDoCliente)
}
