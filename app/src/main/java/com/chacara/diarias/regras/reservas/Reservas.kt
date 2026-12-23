package com.chacara.diarias.regras.reservas

import com.chacara.diarias.regras.clientes.IdDoCliente
import com.chacara.diarias.regras.valores.Periodo
import java.time.LocalDate
import java.time.YearMonth

/** Coleção de primeira classe de reservas. */
class Reservas(private val itens: List<Reserva>) : Iterable<Reserva> {

    override fun iterator(): Iterator<Reserva> = itens.iterator()

    fun quantidade(): Int = itens.size

    fun estaVazia(): Boolean = itens.isEmpty()

    fun buscar(id: IdDaReserva): Reserva? = itens.firstOrNull { it.id == id }

    fun temConflitoCom(periodo: Periodo, ignorando: IdDaReserva? = null): Boolean =
        itens.any { it.id != ignorando && it.periodo.sobrepoe(periodo) }

    fun doMes(mes: YearMonth): Reservas =
        Reservas(itens.filter { YearMonth.from(it.periodo.entrada) == mes })

    fun doDia(data: LocalDate): Reservas =
        Reservas(itens.filter { data in it.periodo.diasOcupados() })

    fun doCliente(idDoCliente: IdDoCliente): Reservas =
        Reservas(itens.filter { it.idDoCliente == idDoCliente })

    fun temReservaNoDia(data: LocalDate): Boolean = itens.any { data in it.periodo.diasOcupados() }
}
