package com.chacara.diarias.regras.pagamento

import com.chacara.diarias.regras.valores.Valor

/** Valor total e valor recebido (opcional) de uma reserva. Imutável. */
data class Pagamento(
    private val total: Valor,
    private val recebido: Valor?,
) {
    fun status(): StatusDePagamento {
        if (recebido == null) return StatusDePagamento.SEM_INFORMACAO
        if (recebido >= total) return StatusDePagamento.PAGO
        return StatusDePagamento.PENDENTE
    }

    fun saldo(): Valor? {
        if (recebido == null) return null
        if (recebido >= total) return Valor.ZERO
        return total - recebido
    }

    fun registrar(valor: Valor): Pagamento = Pagamento(total, (recebido ?: Valor.ZERO) + valor)

    fun valorTotal(): Valor = total

    fun valorRecebido(): Valor? = recebido
}
