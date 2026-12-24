package com.chacara.diarias.regras.backup

/** Em qualquer resultado diferente de [Importado], nenhum dado foi alterado. */
sealed interface ResultadoDaImportacao {
    data object Importado : ResultadoDaImportacao

    /** Não é um backup do app ou está corrompido. */
    data object ArquivoInvalido : ResultadoDaImportacao

    data object VersaoNaoSuportada : ResultadoDaImportacao

    data object FalhaAoRestaurar : ResultadoDaImportacao
}
