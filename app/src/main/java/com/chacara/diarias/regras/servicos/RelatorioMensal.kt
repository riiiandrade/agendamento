package com.chacara.diarias.regras.servicos

import com.chacara.diarias.regras.relatorio.DadosDoRelatorioMensal
import com.chacara.diarias.regras.relatorio.ResultadoDoRelatorioMensal
import com.chacara.diarias.regras.repositorios.RepositorioDeClientes
import com.chacara.diarias.regras.repositorios.RepositorioDeReservas
import java.time.DateTimeException
import java.time.YearMonth
import kotlinx.coroutines.flow.first

class RelatorioMensal(
    private val clientes: RepositorioDeClientes,
    private val reservas: RepositorioDeReservas,
) {
    /** [mes] de 1 a 12. Cada reserva pertence, inteira, ao mês da entrada. */
    suspend fun dadosDoRelatorioMensal(mes: Int, ano: Int): ResultadoDoRelatorioMensal {
        val mesDoRelatorio = mesOuNulo(mes, ano) ?: return ResultadoDoRelatorioMensal.MesInvalido
        val reservasDoMes = reservas.listarTodas().doMes(mesDoRelatorio)
        val todosOsClientes = clientes.observarPorNome("").first()
        return ResultadoDoRelatorioMensal.RelatorioGerado(
            DadosDoRelatorioMensal.de(reservasDoMes, todosOsClientes),
        )
    }

    private fun mesOuNulo(mes: Int, ano: Int): YearMonth? = try {
        YearMonth.of(ano, mes)
    } catch (_: DateTimeException) {
        null
    }
}
