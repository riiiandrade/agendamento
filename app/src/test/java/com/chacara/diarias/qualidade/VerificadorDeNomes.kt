package com.chacara.diarias.qualidade

enum class TipoDeNome { CLASSE, FUNCAO, VARIAVEL, CONSTANTE }

class NomeDeclarado(val nome: String, val linha: Int, val tipo: TipoDeNome) {
    fun temAbreviacaoProibida(): Boolean {
        val palavras = PALAVRA.findAll(nome).map { it.value.lowercase() }
        return palavras.any { it in ABREVIACOES_PROIBIDAS }
    }

    fun segueAConvencao(): Boolean = when (tipo) {
        TipoDeNome.CLASSE -> PASCAL_CASE.matches(nome)
        TipoDeNome.FUNCAO -> CAMEL_CASE.matches(nome)
        TipoDeNome.VARIAVEL -> CAMEL_CASE.matches(nome) || UPPER_SNAKE_CASE.matches(nome)
        TipoDeNome.CONSTANTE -> UPPER_SNAKE_CASE.matches(nome)
    }

    fun ehPascalCase(): Boolean = PASCAL_CASE.matches(nome)

    private companion object {
        val ABREVIACOES_PROIBIDAS = setOf("cli", "res", "qtd", "val", "dt", "vlr")
        val PALAVRA = Regex("[A-Z]?[a-z]+|[A-Z]+(?![a-z])")
        val PASCAL_CASE = Regex("[A-Z][A-Za-z0-9]*")
        val CAMEL_CASE = Regex("[a-z][A-Za-z0-9]*")
        val UPPER_SNAKE_CASE = Regex("[A-Z][A-Z0-9]*(_[A-Z0-9]+)*")
    }
}

/** Todos os nomes que um arquivo declara. */
class NomesDeclarados(private val arquivo: ArquivoDeCodigo) {
    fun todos(): List<NomeDeclarado> = arquivo.linhas.flatMapIndexed { indice, linha -> nomesDa(linha, indice + 1) }

    private fun nomesDa(linha: String, numero: Int): List<NomeDeclarado> =
        PADROES.flatMap { (padrao, tipo) ->
            padrao.findAll(linha).map { NomeDeclarado(it.groupValues[1], numero, tipo) }
        }

    private companion object {
        const val RECEPTOR = "(?:<[^>]*>\\s*)?(?:[\\w<>?, ]+\\.)?"
        const val NOME = "(`[^`]+`|[\\w-]+)"
        val PADROES = listOf(
            Regex("\\b(?:class|interface|object)\\s+(?!:)$NOME") to TipoDeNome.CLASSE,
            Regex("\\bfun\\s+$RECEPTOR$NOME\\s*\\(") to TipoDeNome.FUNCAO,
            Regex("\\bconst\\s+val\\s+$NOME") to TipoDeNome.CONSTANTE,
            Regex("(?<!const )\\bva[lr]\\s+$RECEPTOR$NOME") to TipoDeNome.VARIAVEL,
            Regex("(?:^|[(,])\\s*(?:vararg\\s+)?([a-zA-Z]\\w*)\\s*:\\s*[A-Z(]") to TipoDeNome.VARIAVEL,
        )
    }
}

class VerificadorDeNomes {
    fun violacoes(arquivos: List<ArquivoDeCodigo>): List<Violacao> = arquivos.flatMap { violacoesDo(it) }

    private fun violacoesDo(arquivo: ArquivoDeCodigo): List<Violacao> =
        NomesDeclarados(arquivo).todos()
            .filterNot { ehAceito(arquivo, it) }
            .map { Violacao(6, arquivo.caminho, it.linha, "nome fora da convenção: \"${it.nome}\"") }

    private fun ehAceito(arquivo: ArquivoDeCodigo, declarado: NomeDeclarado): Boolean =
        estaCerto(declarado) || ehConvencaoDoCompose(arquivo, declarado) || ehAceitoEmTeste(arquivo, declarado)

    private fun estaCerto(declarado: NomeDeclarado): Boolean =
        declarado.segueAConvencao() && !declarado.temAbreviacaoProibida()

    private fun ehConvencaoDoCompose(arquivo: ArquivoDeCodigo, declarado: NomeDeclarado): Boolean { // EXC-029
        if (!declarado.ehPascalCase() || declarado.temAbreviacaoProibida()) return false
        if (declarado.tipo == TipoDeNome.FUNCAO) return temAnotacaoComposable(arquivo, declarado.linha)
        return declarado.tipo == TipoDeNome.VARIAVEL && PASTA_DE_TELAS in arquivo.caminho
    }

    /** A anotação fica na linha da função ou nas linhas de anotação logo acima dela. */
    private fun temAnotacaoComposable(arquivo: ArquivoDeCodigo, linha: Int): Boolean {
        val acima = arquivo.linhas.take(linha - 1).asReversed().takeWhile { it.trim().startsWith("@") }
        return (acima + arquivo.linhas[linha - 1]).any { ANOTACAO_COMPOSABLE.containsMatchIn(it) }
    }

    private fun ehAceitoEmTeste(arquivo: ArquivoDeCodigo, declarado: NomeDeclarado): Boolean =
        NOMES_ACEITOS_EM_TESTES[arquivo.caminho.substringAfterLast("/")] == declarado.nome

    private companion object {
        const val PASTA_DE_TELAS = "src/main/java/com/chacara/diarias/telas/"
        val ANOTACAO_COMPOSABLE = Regex("@Composable\\b")
        val NOMES_ACEITOS_EM_TESTES = mapOf("TemaDeAberturaUnitTest.kt" to "resDir") // EXC-030
    }
}
