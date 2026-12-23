package com.chacara.diarias.regras.reservas

/** Aplica as regras em ordem e devolve a primeira falha. */
class ValidacoesDeReserva(private val regras: List<ValidacaoDeReserva>) : ValidacaoDeReserva {
    override fun validar(reserva: Reserva): ResultadoDaValidacao {
        val falha = regras
            .map { it.validar(reserva) }
            .firstOrNull { !it.ehValida() }
        return falha ?: ResultadoDaValidacao.Valida
    }
}
