package com.chacara.diarias.regras.repositorios

import com.chacara.diarias.regras.clientes.IdDoCliente
import com.chacara.diarias.regras.reservas.IdDaReserva
import com.chacara.diarias.regras.reservas.Reserva
import com.chacara.diarias.regras.reservas.Reservas
import kotlinx.coroutines.flow.Flow

interface RepositorioDeReservas {
    fun observarTodas(): Flow<Reservas>

    fun observarDoCliente(idDoCliente: IdDoCliente): Flow<Reservas>

    suspend fun listarTodas(): Reservas

    suspend fun buscarPorId(id: IdDaReserva): Reserva?

    /** Insere quando o id é [IdDaReserva.NOVA]; senão atualiza. Devolve o id gravado. */
    suspend fun salvar(reserva: Reserva): IdDaReserva

    suspend fun excluir(id: IdDaReserva)
}
