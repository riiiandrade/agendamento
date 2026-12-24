package com.chacara.diarias.regras.backup

interface RestauradorDeDados {
    /** Troca todos os dados atuais pelos do backup. Se lançar exceção, nada mudou. */
    suspend fun substituirTudo(conteudo: ConteudoDoBackup)
}
