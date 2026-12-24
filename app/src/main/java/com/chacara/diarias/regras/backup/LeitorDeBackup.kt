package com.chacara.diarias.regras.backup

import java.time.DateTimeException
import kotlinx.serialization.json.Json
import kotlinx.serialization.json.JsonElement
import kotlinx.serialization.json.decodeFromJsonElement
import kotlinx.serialization.json.int
import kotlinx.serialization.json.jsonObject
import kotlinx.serialization.json.jsonPrimitive

/** Lê e valida o texto do backup por inteiro. Não grava nada. */
class LeitorDeBackup {
    private val conversor = ConversorDoBackup()

    fun ler(texto: String): LeituraDoBackup = try {
        lerJson(Json.parseToJsonElement(texto))
    } catch (_: IllegalArgumentException) {
        // Inclui SerializationException e as recusas dos tipos do domínio.
        LeituraDoBackup.ArquivoInvalido
    } catch (_: DateTimeException) {
        LeituraDoBackup.ArquivoInvalido
    }

    private fun lerJson(json: JsonElement): LeituraDoBackup {
        // A versão vem antes do formato: um arquivo de outra versão pode ter outros campos.
        if (versaoDe(json) != VERSAO_DO_BACKUP) return LeituraDoBackup.VersaoNaoSuportada
        val dados = Json.decodeFromJsonElement<DadosDoBackup>(json)
        val consistencia = ConsistenciaDoBackup(dados)
        consistencia.exigir()
        return LeituraDoBackup.Lido(conversor.paraDominio(dados))
    }

    private fun versaoDe(json: JsonElement): Int {
        val versao = requireNotNull(json.jsonObject["versao"]) { "Backup sem versão." }
        val numeroDaVersao = versao.jsonPrimitive
        return numeroDaVersao.int
    }
}
