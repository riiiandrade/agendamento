package com.chacara.diarias.regras.servicos

import com.chacara.diarias.regras.lembretes.AgendadorDeLembretes
import com.chacara.diarias.regras.preferencias.PreferenciaDeAntecedenciaDoLembrete
import com.chacara.diarias.regras.repositorios.RepositorioDeClientes
import com.chacara.diarias.regras.reservas.IdDaReserva
import com.chacara.diarias.regras.reservas.Reserva
import com.chacara.diarias.regras.reservas.Reservas
import java.time.Clock

class LembretesDeReservas(
    clientes: RepositorioDeClientes,
    antecedencia: PreferenciaDeAntecedenciaDoLembrete,
    agendador: AgendadorDeLembretes,
    relogio: Clock,
) {
    private val fabrica = FabricaDeLembretes(clientes, antecedencia)
    private val agenda = AgendaDeLembretes(agendador, relogio)

    /** Agenda (ou reagenda) o lembrete da reserva; não agenda se o horário já passou. */
    suspend fun atualizar(reserva: Reserva) {
        agenda.cancelar(reserva.id)
        val lembrete = fabrica.lembreteDa(reserva) ?: return
        agenda.agendar(lembrete)
    }

    suspend fun cancelar(id: IdDaReserva) = agenda.cancelar(id)

    suspend fun reagendarTodos(reservas: Reservas) {
        reservas.forEach { atualizar(it) }
    }
}
