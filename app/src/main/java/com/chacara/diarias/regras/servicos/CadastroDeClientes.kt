package com.chacara.diarias.regras.servicos

import com.chacara.diarias.regras.clientes.Cliente
import com.chacara.diarias.regras.clientes.Clientes
import com.chacara.diarias.regras.clientes.Cpf
import com.chacara.diarias.regras.clientes.IdDoCliente
import com.chacara.diarias.regras.clientes.Nome
import com.chacara.diarias.regras.clientes.ResultadoDoCadastro
import com.chacara.diarias.regras.clientes.Telefone
import com.chacara.diarias.regras.repositorios.RepositorioDeClientes
import com.chacara.diarias.regras.repositorios.RepositorioDeReservas
import com.chacara.diarias.regras.reservas.Reservas
import kotlinx.coroutines.flow.Flow

class CadastroDeClientes(
    private val clientes: RepositorioDeClientes,
    private val reservas: RepositorioDeReservas,
) {
    suspend fun cadastrar(nome: String, telefone: String, cpf: String?): ResultadoDoCadastro =
        gravar(IdDoCliente.NOVO, nome, telefone, cpf)

    suspend fun editar(id: IdDoCliente, nome: String, telefone: String, cpf: String?): ResultadoDoCadastro {
        if (clientes.buscarPorId(id) == null) return ResultadoDoCadastro.ClienteInexistente
        return gravar(id, nome, telefone, cpf)
    }

    fun buscarPorNome(termo: String): Flow<Clientes> = clientes.observarPorNome(termo)

    fun reservasDoCliente(id: IdDoCliente): Flow<Reservas> = reservas.observarDoCliente(id)

    private suspend fun gravar(
        id: IdDoCliente,
        nome: String,
        telefone: String,
        cpf: String?,
    ): ResultadoDoCadastro {
        val montado = runCatching { montar(id, nome, telefone, cpf) }
        val cliente = montado.getOrNull()
            ?: return ResultadoDoCadastro.DadosInvalidos(montado.exceptionOrNull()?.message.orEmpty())
        return ResultadoDoCadastro.Cadastrado(clientes.salvar(cliente))
    }

    private fun montar(id: IdDoCliente, nome: String, telefone: String, cpf: String?): Cliente {
        val cpfInformado = cpf?.takeIf { it.isNotBlank() }?.let { Cpf(it) }
        return Cliente(id, Nome(nome), Telefone(telefone), cpfInformado)
    }
}
