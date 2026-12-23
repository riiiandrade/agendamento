package com.chacara.diarias.regras.reservas

import com.chacara.diarias.regras.clientes.IdDoCliente
import com.chacara.diarias.regras.pagamento.Pagamento
import com.chacara.diarias.regras.pagamento.StatusDePagamento
import com.chacara.diarias.regras.valores.Periodo
import com.chacara.diarias.regras.valores.Valor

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

    fun status(): StatusDePagamento = pagamento.status()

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
