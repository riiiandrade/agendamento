package com.chacara.diarias.regras.backup

sealed interface LeituraDoBackup {
    class Lido(val conteudo: ConteudoDoBackup) : LeituraDoBackup // EXC-007

    data object ArquivoInvalido : LeituraDoBackup

    data object VersaoNaoSuportada : LeituraDoBackup
}
