package com.chacara.diarias.regras.reservas

import com.chacara.diarias.regras.clientes.IdDoCliente
import com.chacara.diarias.regras.pagamento.Pagamento
import com.chacara.diarias.regras.pagamento.StatusDePagamento
import com.chacara.diarias.regras.valores.Periodo
import com.chacara.diarias.regras.valores.Valor

/** De quem é a reserva e qual é o id dela. */
internal data class IdentificacaoDaReserva(
    private val idDaReserva: IdDaReserva,
    private val idDoCliente: IdDoCliente,
) {
    fun idDaReserva(): IdDaReserva = idDaReserva

    fun idDoCliente(): IdDoCliente = idDoCliente

    fun comId(novoId: IdDaReserva): IdentificacaoDaReserva = IdentificacaoDaReserva(novoId, idDoCliente)
}

/** O que foi combinado: quando e por quanto. */
internal data class ContratoDaReserva(
    private val periodo: Periodo,
    private val pagamento: Pagamento,
) {
    fun periodo(): Periodo = periodo

    fun status(): StatusDePagamento = pagamento.status()

    fun valorRecebido(): Valor? = pagamento.valorRecebido()

    fun saldo(): Valor? = pagamento.saldo()

    fun comPagamentoDe(valor: Valor): ContratoDaReserva = ContratoDaReserva(periodo, pagamento.registrar(valor))

    fun paraExibicao(identificacao: IdentificacaoDaReserva): DadosDaReserva {
        val idDaReserva = identificacao.idDaReserva()
        val idDoCliente = identificacao.idDoCliente()
        return DadosDaReserva(
            id = idDaReserva.valor,
            idDoCliente = idDoCliente.valor,
            periodo = periodo,
            valorTotal = pagamento.valorTotal(),
            valorRecebido = pagamento.valorRecebido(),
            status = pagamento.status(),
            saldo = pagamento.saldo(),
        )
    }
}
