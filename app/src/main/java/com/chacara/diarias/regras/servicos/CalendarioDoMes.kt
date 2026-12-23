package com.chacara.diarias.regras.servicos

import com.chacara.diarias.regras.repositorios.RepositorioDeDatasBloqueadas
import com.chacara.diarias.regras.repositorios.RepositorioDeReservas
import java.time.YearMonth
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.combine

class CalendarioDoMes(
    private val reservas: RepositorioDeReservas,
    private val datasBloqueadas: RepositorioDeDatasBloqueadas,
) {
    fun observar(mes: YearMonth): Flow<DiasDoMes> =
        combine(reservas.observarTodas(), datasBloqueadas.observarTodas()) { todasAsReservas, bloqueadas ->
            DiasDoMes(mes, todasAsReservas, bloqueadas)
        }
}
