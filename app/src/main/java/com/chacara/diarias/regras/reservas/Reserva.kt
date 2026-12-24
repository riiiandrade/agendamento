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
value class IdDaReserva(val valor: Long) {
    companion object {
        val NOVA = IdDaReserva(0)
    }
}

/** Dados de leitura para telas e persistência. */
data class DadosDaReserva(
    val id: Long,
    val idDoCliente: Long,
    val periodo: Periodo,
    val valorTotal: Valor,
    val valorRecebido: Valor?,
    val status: StatusDePagamento,
    val saldo: Valor?,
)

class Reserva(
    val id: IdDaReserva,
    val idDoCliente: IdDoCliente,
    val periodo: Periodo,
    private val pagamento: Pagamento,
) {
    companion object {
        fun nova(idDoCliente: IdDoCliente, periodo: Periodo, total: Valor, recebido: Valor?): Reserva =
            Reserva(IdDaReserva.NOVA, idDoCliente, periodo, Pagamento(total, recebido))
    }

    fun comId(novoId: IdDaReserva): Reserva = Reserva(novoId, idDoCliente, periodo, pagamento)

    fun entrada(): LocalDateTime = periodo.entrada

    fun comecaNoMes(mes: YearMonth): Boolean = periodo.comecaNoMes(mes)

    fun ocupa(data: LocalDate): Boolean = periodo.ocupa(data)

    fun diasOcupados(): List<LocalDate> = periodo.diasOcupados()

    fun diariasCobradas(): List<LocalDate> = periodo.diariasCobradas()

    /** A própria reserva não conflita consigo mesma: na edição, passe o id dela em [ignorando]. */
    fun conflitaCom(outroPeriodo: Periodo, ignorando: IdDaReserva?): Boolean {
        if (id == ignorando) return false
        return periodo.sobrepoe(outroPeriodo)
    }

    fun status(): StatusDePagamento = pagamento.status()

    fun valorRecebido(): Valor? = pagamento.valorRecebido()

    fun saldo(): Valor? = pagamento.saldo()

    fun registrarPagamento(valor: Valor): Reserva =
        Reserva(id, idDoCliente, periodo, pagamento.registrar(valor))

    fun comPeriodoEValores(novoPeriodo: Periodo, total: Valor, recebido: Valor?): Reserva =
        Reserva(id, idDoCliente, novoPeriodo, Pagamento(total, recebido))

    fun paraExibicao(): DadosDaReserva = DadosDaReserva(
        id = id.valor,
        idDoCliente = idDoCliente.valor,
        periodo = periodo,
        valorTotal = pagamento.valorTotal(),
        valorRecebido = pagamento.valorRecebido(),
        status = pagamento.status(),
        saldo = pagamento.saldo(),
    )

    override fun equals(other: Any?): Boolean =
        other is Reserva &&
            other.id == id &&
            other.idDoCliente == idDoCliente &&
            other.periodo == periodo &&
            other.pagamento == pagamento

    override fun hashCode(): Int = id.hashCode()
}
