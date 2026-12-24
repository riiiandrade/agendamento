package com.chacara.diarias.regras.mensagens

import com.chacara.diarias.regras.clientes.Nome
import com.chacara.diarias.regras.valores.Periodo
import java.time.LocalDateTime
import java.time.format.DateTimeFormatter

const val TEXTO_PADRAO_DA_MENSAGEM =
    "Olá, {nome}! Sua reserva na chácara está confirmada: entrada {entrada}, saída {saida}."

/** Texto com os marcadores {nome}, {entrada} e {saida}. Qualquer outro marcador fica como está. */
@JvmInline
value class ModeloDeMensagem(private val texto: String) {
    /** Troca tudo em uma só passada: um nome que pareça marcador não é preenchido de novo. */
    fun preencher(nome: Nome, periodo: Periodo): String {
        val dadosPorMarcador = mapOf(
            "{nome}" to nome.emTexto(),
            "{entrada}" to formatar(periodo.entrada),
            "{saida}" to formatar(periodo.saida),
        )
        return MARCADORES.replace(texto) { dadosPorMarcador.getValue(it.value) }
    }

    private fun formatar(dataHora: LocalDateTime): String = dataHora.format(FORMATO_DE_DATA_E_HORA)

    private companion object {
        val MARCADORES = Regex("\\{(nome|entrada|saida)\\}")
        val FORMATO_DE_DATA_E_HORA: DateTimeFormatter = DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm")
    }
}
