package com.chacara.diarias.qualidade

/** Uma exceção do EXCECOES_CALISTENIA.md, com os campos na forma "- **Nome:** conteúdo". */
class ExcecaoRegistrada(val identificador: String, private val campos: Map<String, String>) {
    val regras: List<Int> = NUMERO.findAll(campo(REGRA)).map { it.value.toInt() }.toList()
    val arquivo: String = CAMINHO.find(campo(LOCAL))?.value.orEmpty()

    fun camposFaltando(): List<String> = OBRIGATORIOS.filter { campo(it).isBlank() } + camposInvalidos()

    fun dominioSemConfirmacao(): Boolean = CodigoDoProjeto.ehDoDominio(arquivo) && !confirmadaPeloUsuario()

    private fun confirmadaPeloUsuario(): Boolean =
        campo(SITUACAO) == "aprovada" && campo(APROVACAO).startsWith("usuário")

    private fun camposInvalidos(): List<String> = listOfNotNull(
        "$REGRA de 1 a 9".takeIf { regras.isEmpty() || regras.any { it !in 1..9 } },
        "$LOCAL com o caminho completo".takeIf { arquivo.isEmpty() },
        "$SITUACAO aprovada ou pendente".takeIf { campo(SITUACAO) !in listOf("aprovada", "pendente") },
        "$APROVACAO com data".takeIf { campo(SITUACAO) == "aprovada" && !DATA.containsMatchIn(campo(APROVACAO)) },
        "$REVISAO com data".takeIf { !DATA.containsMatchIn(campo(REVISAO)) },
    )

    private fun campo(nome: String): String = campos[nome].orEmpty()

    private companion object {
        const val REGRA = "Regra violada"
        const val LOCAL = "Arquivo e local"
        const val APROVACAO = "Aprovação"
        const val SITUACAO = "Situação"
        const val REVISAO = "Data de revisão"
        val OBRIGATORIOS =
            listOf(REGRA, LOCAL, "Motivo técnico", "Alternativas consideradas", APROVACAO, SITUACAO, REVISAO)
        val NUMERO = Regex("\\d+")
        val CAMINHO = Regex("app/[\\w/.]+\\.kt")
        val DATA = Regex("\\b\\d{2}/\\d{2}/\\d{4}\\b")
    }
}

class RegistroDeExcecoes(texto: String) {
    val excecoes: List<ExcecaoRegistrada> = SECAO.findAll(texto)
        .map { ExcecaoRegistrada(it.groupValues[1], camposDe(it.groupValues[2])) }
        .toList()

    fun cobre(identificador: String, violacao: Violacao): Boolean = excecoes.any {
        it.identificador == identificador && violacao.regra in it.regras && it.arquivo == violacao.arquivo
    }

    /** Diferenças entre o registro e os comentários // EXC-nnn do código. */
    fun problemas(arquivos: List<ArquivoDeCodigo>): List<String> =
        comentariosSemRegistro(arquivos) + registrosSemComentario(arquivos) + registrosIncompletos() + repetidos()

    private fun comentariosSemRegistro(arquivos: List<ArquivoDeCodigo>): List<String> {
        val registrados = excecoes.map { it.identificador }
        return comentariosDe(arquivos)
            .filter { (_, _, identificador) -> identificador !in registrados }
            .map { (arquivo, linha, identificador) -> "$arquivo:$linha: $identificador não está no registro" }
    }

    private fun registrosSemComentario(arquivos: List<ArquivoDeCodigo>): List<String> {
        val comentados = comentariosDe(arquivos).map { (arquivo, _, identificador) -> identificador to arquivo }
        return excecoes
            .filter { it.identificador to it.arquivo !in comentados }
            .map { "${it.identificador}: não há comentário em ${it.arquivo}" }
    }

    private fun registrosIncompletos(): List<String> = excecoes.flatMap { excecao ->
        val faltando = excecao.camposFaltando().map { "${excecao.identificador}: falta $it" }
        if (!excecao.dominioSemConfirmacao()) return@flatMap faltando
        faltando + "${excecao.identificador}: exceção de domínio sem confirmação do usuário"
    }

    private fun repetidos(): List<String> = excecoes.groupBy { it.identificador }
        .filterValues { it.size > 1 }
        .map { (identificador, _) -> "$identificador: identificador repetido" }

    private fun comentariosDe(arquivos: List<ArquivoDeCodigo>): List<Triple<String, Int, String>> =
        arquivos.flatMap { arquivo ->
            arquivo.comentariosDeExcecao().flatMap { (linha, identificadores) ->
                identificadores.map { Triple(arquivo.caminho, linha, it) }
            }
        }

    private companion object {
        val SECAO = Regex("(?m)^## (EXC-\\d{3})\\b[^\n]*\n([\\s\\S]*?)(?=^## |\\z)")
        val CAMPO = Regex("(?m)^- \\*\\*([^:*]+):\\*\\*[ \t]*(.*)$")

        fun camposDe(secao: String): Map<String, String> =
            CAMPO.findAll(secao).associate { it.groupValues[1] to it.groupValues[2].trim() }
    }
}
