package com.chacara.diarias.regras.backup

import com.chacara.diarias.regras.repositorios.RepositorioDeReservas
import com.chacara.diarias.regras.reservas.Reservas
import com.chacara.diarias.regras.servicos.LembretesDeReservas
import kotlinx.coroutines.CancellationException

/** Troca os dados atuais pelos do backup e, em seguida, os lembretes. */
internal class RestauracaoDeBackup(
    private val restaurador: RestauradorDeDados,
    private val trocaDeLembretes: TrocaDeLembretes,
) {
    suspend fun restaurar(conteudo: ConteudoDoBackup): ResultadoDaImportacao = try {
        val reservasAntigas = trocaDeLembretes.reservasAtuais()
        restaurador.substituirTudo(conteudo)
        trocaDeLembretes.trocar(reservasAntigas, conteudo.reservas)
        ResultadoDaImportacao.Importado
    } catch (cancelamento: CancellationException) {
        throw cancelamento
    } catch (_: Exception) {
        ResultadoDaImportacao.FalhaAoRestaurar
    }
}

/** Cancela os lembretes das reservas antigas e agenda os das novas. */
internal class TrocaDeLembretes(
    private val reservas: RepositorioDeReservas,
    private val lembretes: LembretesDeReservas,
) {
    suspend fun reservasAtuais(): Reservas = reservas.listarTodas()

    /** Os dados já foram trocados: uma falha aqui não pode ser informada como "nada mudou". */
    suspend fun trocar(antigas: Reservas, novas: Reservas) = try {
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
