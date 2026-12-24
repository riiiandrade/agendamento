package com.chacara.diarias.regras.servicos

import com.chacara.diarias.regras.preferencias.valorAtual
import com.chacara.diarias.regras.relatorio.DadosDoRelatorioMensal
import com.chacara.diarias.regras.relatorio.ResultadoDoRelatorioMensal
import com.chacara.diarias.regras.repositorios.RepositorioDeClientes
import com.chacara.diarias.regras.repositorios.RepositorioDeReservas
import java.time.DateTimeException
import java.time.YearMonth

class RelatorioMensal(
    private val clientes: RepositorioDeClientes,
    private val reservas: RepositorioDeReservas,
) {
    /** [mes] de 1 a 12. Cada reserva pertence, inteira, ao mês da entrada. */
    suspend fun dadosDoRelatorioMensal(mes: Int, ano: Int): ResultadoDoRelatorioMensal {
        val mesDoRelatorio = mesOuNulo(mes, ano) ?: return ResultadoDoRelatorioMensal.MesInvalido
        val todasAsReservas = reservas.listarTodas()
        val reservasDoMes = todasAsReservas.doMes(mesDoRelatorio)
        val todosOsClientes = valorAtual(clientes.observarPorNome(""))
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
