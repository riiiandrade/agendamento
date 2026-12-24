package com.chacara.diarias.regras.lembretes

import com.chacara.diarias.regras.clientes.Nome
import java.time.LocalDateTime
import java.time.format.DateTimeFormatter

/** Quando avisar sobre uma entrada, e como esse momento é dito ao usuário. */
internal class HorarioDoLembrete(
    private val entrada: LocalDateTime,
    private val antecedencia: AntecedenciaDoLembrete,
) {
    fun horario(): LocalDateTime = antecedencia.horarioPara(entrada)

    fun entradaPorExtenso(): String = "${quando()} às ${entrada.format(FORMATO_DA_HORA)}"

    private fun quando(): String {
        val horario = horario()
        val diaDoAviso = horario.toLocalDate()
        val diaDaEntrada = entrada.toLocalDate()
        if (diaDoAviso == diaDaEntrada) return "hoje"
        if (diaDoAviso.plusDays(1) == diaDaEntrada) return "amanhã"
        return "em ${diaDaEntrada.format(FORMATO_DA_DATA)}"
    }

    private companion object {
        val FORMATO_DA_HORA: DateTimeFormatter = DateTimeFormatter.ofPattern("HH:mm")
        val FORMATO_DA_DATA: DateTimeFormatter = DateTimeFormatter.ofPattern("dd/MM")
    }
}

/** O que dizer no aviso de uma entrada. */
internal class AvisoDeEntrada(
    private val nomeDoCliente: Nome,
    private val horarioDoLembrete: HorarioDoLembrete,
) {
    fun horario(): LocalDateTime = horarioDoLembrete.horario()

    fun texto(): String = "${nomeDoCliente.emTexto()} entra ${horarioDoLembrete.entradaPorExtenso()}"
}
