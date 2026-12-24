package com.chacara.diarias.qualidade

import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class RegistroDeExcecoesTest {
    private val caminhoDoDominio = "app/src/main/java/com/chacara/diarias/regras/Exemplo.kt"
    private val codigoComentado = listOf(ArquivoDeCodigo(caminhoDoDominio, "class Exemplo { // EXC-001\n}"))

    @Test
    fun registroECodigoBatem() {
        val registro = CodigoDoProjeto.registroDeExcecoes()

        val problemas = registro.problemas(CodigoDoProjeto.arquivos())

        assertTrue("O registro de exceções está vazio.", registro.excecoes.isNotEmpty())
        assertTrue(problemas.joinToString("\n", "\n"), problemas.isEmpty())
    }

    @Test
    fun registroCompletoEComentadoNaoTemProblemas() {
        assertEquals(emptyList<String>(), RegistroDeExcecoes(registro()).problemas(codigoComentado))
    }

    @Test
    fun acusaComentarioSemRegistro() {
        verificarProblema("EXC-001 não está no registro", RegistroDeExcecoes(""), codigoComentado)
    }

    @Test
    fun acusaRegistroSemComentario() {
        verificarProblema("não há comentário", RegistroDeExcecoes(registro()), emptyList())
    }

    @Test
    fun acusaCampoObrigatorioVazioOuAusente() {
        val vazio = registro().replace("Não há outra forma.", "")
        val ausente = registro().replace("- **Data de revisão:** 24/06/2027", "")

        verificarProblema("falta Motivo técnico", RegistroDeExcecoes(vazio), codigoComentado)
        verificarProblema("falta Data de revisão", RegistroDeExcecoes(ausente), codigoComentado)
    }

    @Test
    fun acusaExcecaoDeDominioSemConfirmacaoDoUsuario() {
        val pendente = registro().replace("aprovada", "pendente")
        val aprovadaPeloAgente = registro().replace("usuário", "agente aprovador")

        verificarProblema("sem confirmação", RegistroDeExcecoes(pendente), codigoComentado)
        verificarProblema("sem confirmação", RegistroDeExcecoes(aprovadaPeloAgente), codigoComentado)
    }

    private fun verificarProblema(trecho: String, registro: RegistroDeExcecoes, codigo: List<ArquivoDeCodigo>) {
        val problemas = registro.problemas(codigo)
        assertTrue("Esperava \"$trecho\" em $problemas", problemas.any { trecho in it })
    }

    private fun registro(): String = listOf(
        "## EXC-001",
        "- **Regra violada:** 8, 9",
        "- **Arquivo e local:** `$caminhoDoDominio`, classe `Exemplo`",
        "- **Motivo técnico:** Não há outra forma.",
        "- **Alternativas consideradas:** Nenhuma serviu.",
        "- **Aprovação:** usuário, 24/12/2026",
        "- **Situação:** aprovada",
        "- **Data de revisão:** 24/06/2027",
    ).joinToString("\n", postfix = "\n")
}
