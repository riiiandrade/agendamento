package com.chacara.diarias.regras.servicos

import com.chacara.diarias.regras.repositorios.RepositorioDeReservas
import com.chacara.diarias.regras.reservas.IdDaReserva
import com.chacara.diarias.regras.reservas.Reserva
import com.chacara.diarias.regras.valores.Valor

/** Grava as reservas e mantém os lembretes de acordo com elas. Não valida nada. */
internal class AgendaDeReservas(
    private val reservas: RepositorioDeReservas,
    private val lembretes: LembretesDeReservas,
) {
    suspend fun aceitaGravar(reserva: Reserva): Boolean {
        if (reserva.id == IdDaReserva.NOVA) return true
        return reservas.buscarPorId(reserva.id) != null
    }

    suspend fun gravar(reserva: Reserva): IdDaReserva {
        val id = reservas.salvar(reserva)
        lembretes.atualizar(reserva.comId(id))
        return id
    }

    suspend fun excluir(id: IdDaReserva) {
        reservas.excluir(id)
        lembretes.cancelar(id)
    }

    suspend fun registrarPagamento(id: IdDaReserva, valor: Valor): ResultadoDoAgendamento {
        val reserva = reservas.buscarPorId(id) ?: return ResultadoDoAgendamento.ReservaInexistente
        reservas.salvar(reserva.registrarPagamento(valor))
        return ResultadoDoAgendamento.Salva(id)
    }

    suspend fun reagendarLembretes() = lembretes.reagendarTodos(reservas.listarTodas())
}
