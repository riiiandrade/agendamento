package com.chacara.diarias.regras.lembretes

import com.chacara.diarias.regras.clientes.Nome
import com.chacara.diarias.regras.reservas.IdDaReserva
import java.time.LocalDateTime

/** Dados prontos para o agendador do aparelho. */
data class DadosDoLembrete( // EXC-017
    val idDaReserva: Long,
    val horario: LocalDateTime,
    val texto: String,
)

class LembreteDeReserva(
    private val idDaReserva: IdDaReserva,
    nomeDoCliente: Nome,
    entrada: LocalDateTime,
    antecedencia: AntecedenciaDoLembrete,
) {
    private val aviso = AvisoDeEntrada(nomeDoCliente, HorarioDoLembrete(entrada, antecedencia))

    fun horario(): LocalDateTime = aviso.horario()

    fun jaPassou(agora: LocalDateTime): Boolean = !horario().isAfter(agora)

    fun texto(): String = aviso.texto()

    fun paraAgendamento(): DadosDoLembrete =
        DadosDoLembrete(idDaReserva.valor, horario(), texto())
}
