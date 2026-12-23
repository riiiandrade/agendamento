package com.chacara.diarias.regras.servicos

import com.chacara.diarias.regras.bloqueio.SemDiaBloqueado
import com.chacara.diarias.regras.repositorios.RepositorioDeDatasBloqueadas
import com.chacara.diarias.regras.repositorios.RepositorioDeReservas
import com.chacara.diarias.regras.reservas.IdDaReserva
import com.chacara.diarias.regras.reservas.Reserva
import com.chacara.diarias.regras.reservas.ResultadoDaValidacao
import com.chacara.diarias.regras.reservas.SemConflitoComReservas
import com.chacara.diarias.regras.reservas.ValidacoesDeReserva
import com.chacara.diarias.regras.valores.Periodo
import com.chacara.diarias.regras.valores.Valor

class AgendamentoDeReservas(
    private val reservas: RepositorioDeReservas,
    private val datasBloqueadas: RepositorioDeDatasBloqueadas,
    private val sugestaoDePreco: SugestaoDePreco,
    private val lembretes: LembretesDeReservas,
) {
    suspend fun sugerirValor(periodo: Periodo): Valor = sugestaoDePreco.sugerir(periodo)

    /** Salva uma reserva nova (id NOVA) ou uma edição, validando conflito e bloqueio. */
    suspend fun salvar(reserva: Reserva): ResultadoDoAgendamento {
        if (!existeOuENova(reserva)) return ResultadoDoAgendamento.ReservaInexistente
        val validacao = validar(reserva)
        if (!validacao.ehValida()) return ResultadoDoAgendamento.Recusada(validacao)
        val id = reservas.salvar(reserva)
        lembretes.atualizar(reserva.comId(id))
        return ResultadoDoAgendamento.Salva(id)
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

    /** Chamar quando a antecedência do lembrete mudar. */
    suspend fun reagendarLembretes() = lembretes.reagendarTodos(reservas.listarTodas())

    private suspend fun existeOuENova(reserva: Reserva): Boolean {
        if (reserva.id == IdDaReserva.NOVA) return true
        return reservas.buscarPorId(reserva.id) != null
    }

    private suspend fun validar(reserva: Reserva): ResultadoDaValidacao {
        val regras = ValidacoesDeReserva(
            listOf(
                SemConflitoComReservas(reservas.listarTodas()),
                SemDiaBloqueado(datasBloqueadas.listarTodas()),
            ),
        )
        return regras.validar(reserva)
    }
}
