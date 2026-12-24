package com.chacara.diarias.regras.reservas

import com.chacara.diarias.regras.clientes.IdDoCliente
import com.chacara.diarias.regras.valores.Periodo
import com.chacara.diarias.regras.valores.QuantidadeDeDias
import com.chacara.diarias.regras.valores.Valor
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

    fun daMaisRecenteParaAMaisAntiga(): Reservas =
        Reservas(itens.sortedByDescending { it.periodo.entrada })

    fun daMaisAntigaParaAMaisRecente(): Reservas =
        Reservas(itens.sortedBy { it.periodo.entrada })

    /** Cada noite cobrada conta um dia; uso no mesmo dia também. Datas repetidas contam uma vez. */
    fun quantidadeDeDiasAlugados(): QuantidadeDeDias =
        QuantidadeDeDias.dasDatas(itens.flatMap { it.periodo.diariasCobradas() })

    /** Soma só as reservas com valor recebido informado. */
    fun totalRecebido(): Valor = somar { it.paraExibicao().valorRecebido }

    /** Soma dos saldos; reserva sem informação fica de fora. */
    fun totalAReceber(): Valor = somar { it.saldo() }

    private fun somar(valorDaReserva: (Reserva) -> Valor?): Valor =
        itens.mapNotNull(valorDaReserva).fold(Valor.ZERO) { soma, valor -> soma + valor }

    fun temReservaNoDia(data: LocalDate): Boolean = itens.any { data in it.periodo.diasOcupados() }
}
