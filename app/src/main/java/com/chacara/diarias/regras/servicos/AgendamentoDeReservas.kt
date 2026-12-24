package com.chacara.diarias.regras.servicos

import com.chacara.diarias.regras.repositorios.RepositorioDeDatasBloqueadas
import com.chacara.diarias.regras.repositorios.RepositorioDeReservas
import com.chacara.diarias.regras.reservas.IdDaReserva
import com.chacara.diarias.regras.reservas.Reserva
import com.chacara.diarias.regras.valores.Periodo
import com.chacara.diarias.regras.valores.Valor

class AgendamentoDeReservas(
    reservas: RepositorioDeReservas,
    datasBloqueadas: RepositorioDeDatasBloqueadas,
    private val sugestaoDePreco: SugestaoDePreco,
    lembretes: LembretesDeReservas,
) {
    private val gravacao = GravacaoValidada(
        AvaliacaoDeReserva(reservas, datasBloqueadas),
        AgendaDeReservas(reservas, lembretes),
    )

    suspend fun sugerirValor(periodo: Periodo): Valor = sugestaoDePreco.sugerir(periodo)

    /** Salva uma reserva nova (id NOVA) ou uma edição, validando conflito e bloqueio. */
    suspend fun salvar(reserva: Reserva): ResultadoDoAgendamento = gravacao.salvar(reserva)

    suspend fun excluir(id: IdDaReserva) = gravacao.excluir(id)

    suspend fun registrarPagamento(id: IdDaReserva, valor: Valor): ResultadoDoAgendamento =
        gravacao.registrarPagamento(id, valor)

    /** Chamar quando a antecedência do lembrete mudar. */
    suspend fun reagendarLembretes() = gravacao.reagendarLembretes()
}
