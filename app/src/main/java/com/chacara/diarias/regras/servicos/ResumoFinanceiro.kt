package com.chacara.diarias.regras.servicos

import com.chacara.diarias.regras.repositorios.RepositorioDeReservas
import com.chacara.diarias.regras.resumo.CalculadoraDoResumoMensal
import com.chacara.diarias.regras.resumo.ResumoDoMes
import java.time.YearMonth
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

class ResumoFinanceiro(private val reservas: RepositorioDeReservas) {
    fun observar(mes: YearMonth): Flow<ResumoDoMes> {
        val calculadora = CalculadoraDoResumoMensal(mes)
        val todasAsReservas = reservas.observarTodas()
        return todasAsReservas.map { calculadora.calcular(it) }
    }
}
