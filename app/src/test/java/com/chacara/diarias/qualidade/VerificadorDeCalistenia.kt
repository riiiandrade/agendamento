package com.chacara.diarias.qualidade

/** Procura no domínio as violações que dá para ver no texto do código. */
class VerificadorDeCalistenia(private val registro: RegistroDeExcecoes) {
    fun violacoesSemExcecao(arquivos: List<ArquivoDeCodigo>): List<Violacao> =
        arquivos.flatMap { arquivo -> violacoes(arquivo).filterNot { temExcecao(arquivo, it) } }

    private fun temExcecao(arquivo: ArquivoDeCodigo, violacao: Violacao): Boolean =
        arquivo.excecoesDaLinha(violacao.linha).any { registro.cobre(it, violacao) }

    private fun violacoes(arquivo: ArquivoDeCodigo): List<Violacao> =
        violacoesDeLinha(arquivo) + ClassesDoArquivo(arquivo).violacoes() + abreviacoes(arquivo)

    private fun violacoesDeLinha(arquivo: ArquivoDeCodigo): List<Violacao> =
        arquivo.linhas.flatMapIndexed { indice, linha ->
            PADROES_DE_LINHA
                .filter { (padrao, _, _) -> padrao.containsMatchIn(linha) }
                .map { (_, regra, descricao) -> Violacao(regra, arquivo.caminho, indice + 1, descricao) }
        }

    private fun abreviacoes(arquivo: ArquivoDeCodigo): List<Violacao> =
        NomesDeclarados(arquivo).todos()
            .filter { it.temAbreviacaoProibida() }
            .map { Violacao(6, arquivo.caminho, it.linha, "abreviação em \"${it.nome}\"") }

    private companion object {
        val PADROES_DE_LINHA = listOf(
            Triple(Regex("\\belse\\b"), 2, "usa else"),
            Triple(Regex("\\b[gs]et\\s*\\([^)]*\\)\\s*[={]"), 9, "usa get ou set"),
            Triple(Regex("\\bfun\\s+[gs]et[A-Z]\\w*"), 9, "função get ou set"),
        )
    }
}

/** Conta as variáveis de instância e as propriedades expostas de cada classe. */
class ClassesDoArquivo(private val arquivo: ArquivoDeCodigo) {
    private val texto = arquivo.linhas.joinToString("\n")

    fun violacoes(): List<Violacao> = DECLARACAO.findAll(texto).flatMap { violacoesDaClasse(it) }.toList()

    private fun violacoesDaClasse(declaracao: MatchResult): List<Violacao> {
        val propriedades = propriedadesDa(declaracao)
        val guardadas = propriedades.filterNot { it.contains(" get(") }
        val expostas = propriedades.filterNot { it.contains(NAO_EXPOSTA) }
        val nome = declaracao.groupValues[1]
        return listOfNotNull(
            violacao(8, declaracao, "$nome tem ${guardadas.size} variáveis de instância").takeIf { guardadas.size > 2 },
            violacao(9, declaracao, "$nome expõe propriedades").takeIf { expostas.isNotEmpty() },
        )
    }

    private fun violacao(regra: Int, declaracao: MatchResult, descricao: String): Violacao {
        val linha = texto.take(declaracao.range.first).count { it == '\n' } + 1
        return Violacao(regra, arquivo.caminho, linha, descricao)
    }

    private fun propriedadesDa(declaracao: MatchResult): List<String> {
        val depoisDoNome = declaracao.range.last + 1
        val inicioDosParametros = texto.indexOfFirstFrom(depoisDoNome) { !it.isWhitespace() }
        val fimDosParametros = fimDoBloco(inicioDosParametros, '(', ')')
        val parametros = texto.substring(depoisDoNome, fimDosParametros)
        return PROPRIEDADE.findAll("$parametros\n${corpoSemBlocos(fimDosParametros)}").map { it.value }.toList()
    }

    /** O corpo da classe sem o que há dentro de funções, blocos e classes internas. */
    private fun corpoSemBlocos(fimDosParametros: Int): String {
        val inicio = INICIO_DO_CORPO.matchAt(texto, fimDosParametros)?.range?.last ?: return ""
        val corpo = texto.substring(inicio + 1, fimDoBloco(inicio, '{', '}') - 1)
        var profundidade = 0
        return corpo.filter { letra ->
            if (letra in "({") profundidade++
            val fica = profundidade == 0 || (profundidade == 1 && letra == '(')
            if (letra in ")}") profundidade--
            fica
        }
    }

    private fun fimDoBloco(inicio: Int, abre: Char, fecha: Char): Int {
        if (texto.getOrNull(inicio) != abre) return inicio.coerceAtLeast(0)
        var profundidade = 0
        for (indice in inicio until texto.length) {
            if (texto[indice] == abre) profundidade++
            if (texto[indice] == fecha) profundidade--
            if (profundidade == 0) return indice + 1
        }
        return texto.length
    }

    private fun String.indexOfFirstFrom(inicio: Int, condicao: (Char) -> Boolean): Int =
        (inicio until length).firstOrNull { condicao(this[it]) } ?: length

    private companion object {
        val DECLARACAO = Regex("\\bclass\\s+(\\w+)(?:<[^>]*>)?(?:\\s+(?:private|internal)\\s+constructor)?")
        val INICIO_DO_CORPO = Regex("\\s*(?::[^{=]*?)?\\{")
        val PROPRIEDADE = Regex("(?:\\b(?:private|internal|protected|override|const|lateinit)\\s+)*\\bva[lr]\\s+\\w+[^\n]*(?:\n\\s*get\\()?")
        val NAO_EXPOSTA = Regex("\\bprivate\\b")
    }
}
