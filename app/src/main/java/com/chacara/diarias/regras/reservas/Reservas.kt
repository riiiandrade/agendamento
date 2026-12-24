package com.chacara.diarias.regras.reservas

import com.chacara.diarias.regras.clientes.IdDoCliente
import com.chacara.diarias.regras.valores.Periodo
import com.chacara.diarias.regras.valores.QuantidadeDeDias
import com.chacara.diarias.regras.valores.Valor
import java.time.LocalDate
import java.time.LocalDateTime
import java.time.YearMonth

/** Coleção de primeira classe de reservas. */
class Reservas(private val itens: List<Reserva>) : Iterable<Reserva> {

    override fun iterator(): Iterator<Reserva> = itens.iterator()

    fun quantidade(): Int = itens.size

    fun estaVazia(): Boolean = itens.isEmpty()

    fun buscar(id: IdDaReserva): Reserva? = itens.firstOrNull { it.ehADoId(id) }

    fun temConflitoCom(periodo: Periodo, ignorando: IdDaReserva? = null): Boolean =
        itens.any { it.conflitaCom(periodo, ignorando) }

    fun doMes(mes: YearMonth): Reservas =
        Reservas(itens.filter { it.comecaNoMes(mes) })

    fun naoTerminadasEm(momento: LocalDateTime): Reservas =
        Reservas(itens.filterNot { it.terminouAntesDe(momento) })

    fun doDia(data: LocalDate): Reservas =
        Reservas(itens.filter { it.ocupa(data) })

    fun doCliente(idDoCliente: IdDoCliente): Reservas =
        Reservas(itens.filter { it.pertenceA(idDoCliente) })

    fun daMaisRecenteParaAMaisAntiga(): Reservas =
        Reservas(itens.sortedByDescending { it.entrada() })

    fun daMaisAntigaParaAMaisRecente(): Reservas =
        Reservas(itens.sortedBy { it.entrada() })

    /** Cada noite cobrada conta um dia; uso no mesmo dia também. Datas repetidas contam uma vez. */
    fun quantidadeDeDiasAlugados(): QuantidadeDeDias =
        QuantidadeDeDias.dasDatas(itens.flatMap { it.diariasCobradas() })

    /** Soma só as reservas com valor recebido informado. */
    fun totalRecebido(): Valor = somar { it.valorRecebido() }

    /** Soma dos saldos; reserva sem informação fica de fora. */
    fun totalAReceber(): Valor = somar { it.saldo() }

    private fun somar(valorDaReserva: (Reserva) -> Valor?): Valor {
        val valores = itens.mapNotNull(valorDaReserva)
        return valores.fold(Valor.ZERO) { soma, valor -> soma + valor }
    }

    fun temReservaNoDia(data: LocalDate): Boolean = itens.any { it.ocupa(data) }
}
