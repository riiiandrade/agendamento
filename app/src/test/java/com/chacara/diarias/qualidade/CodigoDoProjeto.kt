package com.chacara.diarias.qualidade

import java.io.File

/** Um trecho do código que não segue uma regra. */
data class Violacao(val regra: Int, val arquivo: String, val linha: Int, val descricao: String) {
    override fun toString(): String = "$arquivo:$linha: $descricao (regra $regra)"
}

/** Um arquivo Kotlin, com o texto original e uma versão sem textos entre aspas nem comentários. */
class ArquivoDeCodigo(val caminho: String, texto: String) {
    val semTextos: List<String> = LimpezaDeCodigo(texto).semTextos().split("\n")
    val linhas: List<String> = LimpezaDeCodigo(texto).semTextosNemComentarios().split("\n")

    fun excecoesDaLinha(linha: Int): List<String> {
        val comentarios = COMENTARIO_DE_EXCECAO.findAll(semTextos[linha - 1])
        return comentarios.map { it.groupValues[1] }.toList()
    }

    fun comentariosDeExcecao(): Map<Int, List<String>> =
        semTextos.indices.map { it + 1 }.associateWith { excecoesDaLinha(it) }.filterValues { it.isNotEmpty() }

    private companion object {
        val COMENTARIO_DE_EXCECAO = Regex("//.*?\\b(EXC-\\d{3})\\b")
    }
}

/** Apaga textos e comentários sem mudar a quantidade de linhas. */
class LimpezaDeCodigo(private val texto: String) {
    fun semTextos(): String = TEXTOS_E_COMENTARIOS.replace(texto) { achado ->
        val trecho = achado.value
        if (trecho.startsWith("/")) trecho else apagar(trecho)
    }

    fun semTextosNemComentarios(): String = TEXTOS_E_COMENTARIOS.replace(texto) { apagar(it.value) }

    private fun apagar(trecho: String): String = trecho.filter { it == '\n' }

    private companion object {
        val TEXTOS_E_COMENTARIOS = Regex(
            "\"\"\"[\\s\\S]*?\"\"\"|\"(?:\\\\.|[^\"\\\\\n])*\"|'(?:\\\\.|[^'\\\\\n])+'|/\\*[\\s\\S]*?\\*/|//[^\n]*",
        )
    }
}

object CodigoDoProjeto {
    val raiz: File = generateSequence(File("").absoluteFile) { it.parentFile }
        .first { File(it, "settings.gradle.kts").exists() }

    fun arquivos(): List<ArquivoDeCodigo> = File(raiz, "app/src").walkTopDown()
        .filter { it.extension == "kt" }
        .map { ArquivoDeCodigo(it.relativeTo(raiz).invariantSeparatorsPath, it.readText()) }
        .sortedBy { it.caminho }
        .toList()

    fun arquivosDoDominio(): List<ArquivoDeCodigo> = arquivos().filter { ehDoDominio(it.caminho) }

    /** A pasta do domínio neste projeto é regras/. */
    fun ehDoDominio(caminho: String): Boolean = "src/main/" in caminho && "/diarias/regras/" in caminho

    fun registroDeExcecoes(): RegistroDeExcecoes {
        val arquivo = File(raiz, "EXCECOES_CALISTENIA.md")
        if (!arquivo.exists()) return RegistroDeExcecoes("")
        return RegistroDeExcecoes(arquivo.readText())
    }
}
