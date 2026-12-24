package com.chacara.diarias.regras.backup

import com.chacara.diarias.regras.repositorios.RepositorioDeReservas
import com.chacara.diarias.regras.servicos.LembretesDeReservas

/** Valida o backup e substitui todos os dados atuais pelos dele. */
class ImportadorDeBackup(
    private val leitor: LeitorDeBackup,
    restaurador: RestauradorDeDados,
    reservas: RepositorioDeReservas,
    lembretes: LembretesDeReservas,
) {
    private val restauracao = RestauracaoDeBackup(restaurador, TrocaDeLembretes(reservas, lembretes))

    /** Recebe o texto do arquivo gerado pelo exportar. */
    suspend fun importar(conteudo: String): ResultadoDaImportacao = when (val leitura = leitor.ler(conteudo)) {
        LeituraDoBackup.ArquivoInvalido -> ResultadoDaImportacao.ArquivoInvalido
        LeituraDoBackup.VersaoNaoSuportada -> ResultadoDaImportacao.VersaoNaoSuportada
        is LeituraDoBackup.Lido -> restauracao.restaurar(leitura.conteudo)
    }
}
