package com.chacara.diarias.regras.widget

import com.chacara.diarias.regras.clientes.Nome
import com.chacara.diarias.regras.valores.Periodo
import java.time.LocalDateTime

/** O que o widget mostra de uma reserva. Não traz valores de dinheiro. */
class ReservaParaWidget internal constructor(
    private val nomeDoCliente: Nome,
    private val estadia: EstadiaNoMomento,
) {
    fun nomeDoCliente(): String = nomeDoCliente.emTexto()

    fun entrada(): LocalDateTime = estadia.entrada()

    fun saida(): LocalDateTime = estadia.saida()

    /** Verdadeiro quando é a reserva atual: começou antes do momento consultado e ainda não terminou. */
    fun estaEmAndamento(): Boolean = estadia.estaEmAndamento()
}

/** O período de uma reserva visto de um momento. */
internal class EstadiaNoMomento(
    private val periodo: Periodo,
    private val momento: LocalDateTime,
) {
    fun entrada(): LocalDateTime = periodo.entrada

    fun saida(): LocalDateTime = periodo.saida

    fun estaEmAndamento(): Boolean = periodo.estaEmAndamentoEm(momento)
}
