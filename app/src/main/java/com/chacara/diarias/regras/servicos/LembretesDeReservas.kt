package com.chacara.diarias.regras.servicos

import com.chacara.diarias.regras.lembretes.AgendadorDeLembretes
import com.chacara.diarias.regras.lembretes.LembreteDeReserva
import com.chacara.diarias.regras.preferencias.PreferenciaDeAntecedenciaDoLembrete
import com.chacara.diarias.regras.preferencias.valorAtual
import com.chacara.diarias.regras.repositorios.RepositorioDeClientes
import com.chacara.diarias.regras.reservas.IdDaReserva
import com.chacara.diarias.regras.reservas.Reserva
import com.chacara.diarias.regras.reservas.Reservas
import java.time.Clock
import java.time.LocalDateTime

class LembretesDeReservas(
    private val clientes: RepositorioDeClientes,
    private val antecedencia: PreferenciaDeAntecedenciaDoLembrete,
    private val agendador: AgendadorDeLembretes,
    private val relogio: Clock,
) {
    /** Agenda (ou reagenda) o lembrete da reserva; não agenda se o horário já passou. */
    suspend fun atualizar(reserva: Reserva) {
        agendador.cancelar(reserva.id)
        val lembrete = lembreteDa(reserva) ?: return
        if (lembrete.jaPassou(LocalDateTime.now(relogio))) return
        agendador.agendar(lembrete.paraAgendamento())
    }

    private suspend fun lembreteDa(reserva: Reserva): LembreteDeReserva? {
        val cliente = clientes.buscarPorId(reserva.idDoCliente) ?: return null
        return LembreteDeReserva(
            reserva.id,
            cliente.nome(),
            reserva.entrada(),
            valorAtual(antecedencia.observar()),
        )
    }

    suspend fun cancelar(id: IdDaReserva) = agendador.cancelar(id)

    suspend fun reagendarTodos(reservas: Reservas) {
        reservas.forEach { atualizar(it) }
    }
}
