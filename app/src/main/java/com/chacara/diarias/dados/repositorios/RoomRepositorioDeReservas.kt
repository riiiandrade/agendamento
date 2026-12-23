package com.chacara.diarias.dados.repositorios

import com.chacara.diarias.dados.conversores.ConversorDeReserva
import com.chacara.diarias.dados.dao.ReservaDao
import com.chacara.diarias.dados.entidades.ReservaEntidade
import com.chacara.diarias.regras.clientes.IdDoCliente
import com.chacara.diarias.regras.repositorios.RepositorioDeReservas
import com.chacara.diarias.regras.reservas.IdDaReserva
import com.chacara.diarias.regras.reservas.Reserva
import com.chacara.diarias.regras.reservas.Reservas
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

class RoomRepositorioDeReservas(
    private val dao: ReservaDao,
    private val conversor: ConversorDeReserva,
) : RepositorioDeReservas {
    override fun observarTodas(): Flow<Reservas> = dao.observarTodas().map(::paraReservas)

    override fun observarDoCliente(idDoCliente: IdDoCliente): Flow<Reservas> =
        dao.observarDoCliente(idDoCliente.valor).map(::paraReservas)

    override suspend fun listarTodas(): Reservas = paraReservas(dao.listarTodas())

    override suspend fun buscarPorId(id: IdDaReserva): Reserva? =
        dao.buscarPorId(id.valor)?.let(conversor::paraDominio)

    override suspend fun salvar(reserva: Reserva): IdDaReserva {
        val entidade = conversor.paraEntidade(reserva)
        if (reserva.id == IdDaReserva.NOVA) return IdDaReserva(dao.inserir(entidade))
        dao.atualizar(entidade)
        return reserva.id
    }

    override suspend fun excluir(id: IdDaReserva) = dao.excluir(id.valor)

    private fun paraReservas(entidades: List<ReservaEntidade>): Reservas =
        Reservas(entidades.map(conversor::paraDominio))
}
