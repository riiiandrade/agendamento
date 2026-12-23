package com.chacara.diarias.regras.lembretes

import com.chacara.diarias.regras.clientes.Nome
import com.chacara.diarias.regras.reservas.IdDaReserva
import java.time.LocalDateTime
import java.time.format.DateTimeFormatter

/** Dados prontos para o agendador do aparelho. */
data class DadosDoLembrete(
    val idDaReserva: Long,
    val horario: LocalDateTime,
    val texto: String,
)

class LembreteDeReserva(
    private val idDaReserva: IdDaReserva,
    private val nomeDoCliente: Nome,
    private val entrada: LocalDateTime,
    private val antecedencia: AntecedenciaDoLembrete,
) {
    fun horario(): LocalDateTime = antecedencia.horarioPara(entrada)

    fun jaPassou(agora: LocalDateTime): Boolean = !horario().isAfter(agora)

    fun texto(): String =
        "${nomeDoCliente.emTexto()} entra ${quando()} às ${entrada.format(FORMATO_DA_HORA)}"

    fun paraAgendamento(): DadosDoLembrete =
        DadosDoLembrete(idDaReserva.valor, horario(), texto())

    private fun quando(): String {
        val diaDoAviso = horario().toLocalDate()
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
