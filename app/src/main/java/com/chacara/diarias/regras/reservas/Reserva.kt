package com.chacara.diarias.regras.reservas

import com.chacara.diarias.regras.clientes.IdDoCliente
import com.chacara.diarias.regras.pagamento.Pagamento
import com.chacara.diarias.regras.pagamento.StatusDePagamento
import com.chacara.diarias.regras.valores.Periodo
import com.chacara.diarias.regras.valores.Valor
import java.time.LocalDate
import java.time.LocalDateTime
import java.time.YearMonth

@JvmInline
value class IdDaReserva(val valor: Long) { // EXC-022
    companion object {
        val NOVA = IdDaReserva(0)
    }
}

/** Dados de leitura para telas e persistência. */
data class DadosDaReserva( // EXC-023
    val id: Long,
    val idDoCliente: Long,
    val periodo: Periodo,
    val valorTotal: Valor,
    val valorRecebido: Valor?,
    val status: StatusDePagamento,
    val saldo: Valor?,
)

class Reserva private constructor( // EXC-024
    private val identificacao: IdentificacaoDaReserva,
    private val contrato: ContratoDaReserva,
) {
    constructor(id: IdDaReserva, idDoCliente: IdDoCliente, periodo: Periodo, pagamento: Pagamento) :
        this(IdentificacaoDaReserva(id, idDoCliente), ContratoDaReserva(periodo, pagamento))

    val id: IdDaReserva get() = identificacao.idDaReserva() // EXC-024

    val idDoCliente: IdDoCliente get() = identificacao.idDoCliente() // EXC-024

    val periodo: Periodo get() = contrato.periodo() // EXC-024

    fun comId(novoId: IdDaReserva): Reserva = Reserva(identificacao.comId(novoId), contrato)

    fun ehNova(): Boolean = id == IdDaReserva.NOVA

    fun ehADoId(idProcurado: IdDaReserva): Boolean = id == idProcurado

    fun pertenceA(cliente: IdDoCliente): Boolean = idDoCliente == cliente

    fun entrada(): LocalDateTime = periodo.entrada

    fun comecaNoMes(mes: YearMonth): Boolean = periodo.comecaNoMes(mes)

    fun terminouAntesDe(momento: LocalDateTime): Boolean = periodo.terminouAntesDe(momento)

    fun ocupa(data: LocalDate): Boolean = periodo.ocupa(data)

    fun diasOcupados(): List<LocalDate> = periodo.diasOcupados()

    fun diariasCobradas(): List<LocalDate> = periodo.diariasCobradas()

    /** A própria reserva não conflita consigo mesma: na edição, passe o id dela em [ignorando]. */
    fun conflitaCom(outroPeriodo: Periodo, ignorando: IdDaReserva?): Boolean {
        if (id == ignorando) return false
        return periodo.sobrepoe(outroPeriodo)
    }

    fun status(): StatusDePagamento = contrato.status()

    fun valorRecebido(): Valor? = contrato.valorRecebido()

    fun saldo(): Valor? = contrato.saldo()

    fun registrarPagamento(valor: Valor): Reserva = Reserva(identificacao, contrato.comPagamentoDe(valor))

    fun comPeriodoEValores(novoPeriodo: Periodo, total: Valor, recebido: Valor?): Reserva =
        Reserva(identificacao, ContratoDaReserva(novoPeriodo, Pagamento(total, recebido)))

    fun paraExibicao(): DadosDaReserva = contrato.paraExibicao(identificacao)

    override fun equals(other: Any?): Boolean =
        other is Reserva && other.identificacao == identificacao && other.contrato == contrato

    override fun hashCode(): Int = identificacao.hashCode()

    companion object {
        fun nova(idDoCliente: IdDoCliente, periodo: Periodo, total: Valor, recebido: Valor?): Reserva =
            Reserva(IdDaReserva.NOVA, idDoCliente, periodo, Pagamento(total, recebido))
    }
}
