package com.chacara.diarias.regras.servicos

import com.chacara.diarias.regras.reservas.IdDaReserva
import com.chacara.diarias.regras.reservas.Reserva
import com.chacara.diarias.regras.valores.Valor

/** Só deixa chegar à agenda a reserva que passa na avaliação. */
internal class GravacaoValidada(
    private val avaliacao: AvaliacaoDeReserva,
    private val agenda: AgendaDeReservas,
) {
    suspend fun salvar(reserva: Reserva): ResultadoDoAgendamento {
        if (!agenda.aceitaGravar(reserva)) return ResultadoDoAgendamento.ReservaInexistente
        val validacao = avaliacao.avaliar(reserva)
        if (!validacao.ehValida()) return ResultadoDoAgendamento.Recusada(validacao)
        return ResultadoDoAgendamento.Salva(agenda.gravar(reserva))
    }

    suspend fun excluir(id: IdDaReserva) = agenda.excluir(id)

    suspend fun registrarPagamento(id: IdDaReserva, valor: Valor): ResultadoDoAgendamento =
        agenda.registrarPagamento(id, valor)

    suspend fun reagendarLembretes() = agenda.reagendarLembretes()
}
