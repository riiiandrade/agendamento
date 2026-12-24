package com.chacara.diarias.regras.servicos

import com.chacara.diarias.regras.repositorios.RepositorioDeClientes
import com.chacara.diarias.regras.repositorios.RepositorioDeReservas
import com.chacara.diarias.regras.reservas.Reserva
import com.chacara.diarias.regras.widget.EstadiaNoMomento
import com.chacara.diarias.regras.widget.ReservaParaWidget
import java.time.LocalDateTime

class ReservasDoWidget(
    private val clientes: RepositorioDeClientes,
    private val reservas: RepositorioDeReservas,
) {
    /** A reserva em andamento ou, sem ela, a de entrada mais próxima. Nulo quando não há nenhuma. */
    suspend fun proximaReservaParaWidget(agora: LocalDateTime): ReservaParaWidget? {
        val todasAsReservas = reservas.listarTodas()
        val naoTerminadas = todasAsReservas.naoTerminadasEm(agora)
        val emOrdemDeEntrada = naoTerminadas.daMaisAntigaParaAMaisRecente()
        return emOrdemDeEntrada.firstNotNullOfOrNull { paraWidget(it, agora) }
    }

    /** Nulo quando o cliente da reserva não existe mais. */
    private suspend fun paraWidget(reserva: Reserva, agora: LocalDateTime): ReservaParaWidget? {
        val cliente = clientes.buscarPorId(reserva.idDoCliente) ?: return null
        return ReservaParaWidget(cliente.nome(), EstadiaNoMomento(reserva.periodo, agora))
    }
}
