package com.chacara.diarias.regras.servicos

import com.chacara.diarias.regras.lembretes.LembreteDeReserva
import com.chacara.diarias.regras.preferencias.PreferenciaDeAntecedenciaDoLembrete
import com.chacara.diarias.regras.preferencias.valorAtual
import com.chacara.diarias.regras.repositorios.RepositorioDeClientes
import com.chacara.diarias.regras.reservas.Reserva

/** Monta o lembrete de uma reserva com o nome do cliente e a antecedência configurada. */
internal class FabricaDeLembretes(
    private val clientes: RepositorioDeClientes,
    private val antecedencia: PreferenciaDeAntecedenciaDoLembrete,
) {
    /** Nulo quando o cliente da reserva não existe mais. */
    suspend fun lembreteDa(reserva: Reserva): LembreteDeReserva? {
        val cliente = clientes.buscarPorId(reserva.idDoCliente) ?: return null
        return LembreteDeReserva(
            reserva.id,
            cliente.nome(),
            reserva.entrada(),
            valorAtual(antecedencia.observar()),
        )
    }
}
