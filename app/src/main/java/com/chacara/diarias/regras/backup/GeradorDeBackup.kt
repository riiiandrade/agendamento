package com.chacara.diarias.regras.backup

import java.time.LocalDateTime
import kotlinx.serialization.encodeToString
import kotlinx.serialization.json.Json

/** Muda só quando arquivos antigos deixarem de poder ser lidos. */
internal const val VERSAO_DO_BACKUP = 1

/** Gera o JSON versionado do backup. Não grava nada: quem chama decide onde salvar. */
class GeradorDeBackup {
    private val conversor = ConversorParaArquivo()
    private val json = Json {
        prettyPrint = true
        explicitNulls = true
        encodeDefaults = true
    }

    fun gerar(conteudo: ConteudoDoBackup, geradoEm: LocalDateTime): String {
        val dados = conversor.paraTransporte(conteudo, geradoEm)
        return json.encodeToString(dados)
    }
}
