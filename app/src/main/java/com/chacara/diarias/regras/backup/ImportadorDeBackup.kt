package com.chacara.diarias.regras.backup

import com.chacara.diarias.regras.repositorios.RepositorioDeReservas
import com.chacara.diarias.regras.reservas.Reservas
import com.chacara.diarias.regras.servicos.LembretesDeReservas
import kotlinx.coroutines.CancellationException

/** Valida o backup e substitui todos os dados atuais pelos dele. */
class ImportadorDeBackup(
    private val leitor: LeitorDeBackup,
    private val restaurador: RestauradorDeDados,
    private val reservas: RepositorioDeReservas,
    private val lembretes: LembretesDeReservas,
) {
    /** Recebe o texto do arquivo gerado pelo exportar. */
    suspend fun importar(conteudo: String): ResultadoDaImportacao = when (val leitura = leitor.ler(conteudo)) {
        LeituraDoBackup.ArquivoInvalido -> ResultadoDaImportacao.ArquivoInvalido
        LeituraDoBackup.VersaoNaoSuportada -> ResultadoDaImportacao.VersaoNaoSuportada
        is LeituraDoBackup.Lido -> restaurar(leitura.conteudo)
    }

    private suspend fun restaurar(conteudo: ConteudoDoBackup): ResultadoDaImportacao = try {
        val reservasAntigas = reservas.listarTodas()
        restaurador.substituirTudo(conteudo)
        trocarLembretes(reservasAntigas, conteudo.reservas)
        ResultadoDaImportacao.Importado
    } catch (cancelamento: CancellationException) {
        throw cancelamento
    } catch (_: Exception) {
        ResultadoDaImportacao.FalhaAoRestaurar
    }

    /** Os dados já foram trocados: uma falha aqui não pode ser informada como "nada mudou". */
    private suspend fun trocarLembretes(antigas: Reservas, novas: Reservas) = try {
        cancelarTodos(antigas)
        lembretes.reagendarTodos(novas)
    } catch (cancelamento: CancellationException) {
        throw cancelamento
    } catch (_: Exception) {
        // Os lembretes voltam a ser agendados quando o aparelho reinicia ou a antecedência muda.
    }

    private suspend fun cancelarTodos(reservasAntigas: Reservas) =
        reservasAntigas.forEach { lembretes.cancelar(it.id) }
}
