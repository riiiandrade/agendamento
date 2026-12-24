package com.chacara.diarias.regras.servicos

import com.chacara.diarias.regras.clientes.IdDoCliente
import com.chacara.diarias.regras.historico.HistoricoDoCliente
import com.chacara.diarias.regras.historico.ResultadoDoHistorico
import com.chacara.diarias.regras.repositorios.RepositorioDeClientes
import com.chacara.diarias.regras.repositorios.RepositorioDeReservas
import kotlinx.coroutines.flow.first

class HistoricoDeReservas(
    private val clientes: RepositorioDeClientes,
    private val reservas: RepositorioDeReservas,
) {
    suspend fun historicoDoCliente(id: IdDoCliente): ResultadoDoHistorico {
        if (clientes.buscarPorId(id) == null) return ResultadoDoHistorico.ClienteInexistente
        val reservasDoCliente = reservas.observarDoCliente(id).first()
        return ResultadoDoHistorico.HistoricoEncontrado(HistoricoDoCliente.de(reservasDoCliente))
    }
}
