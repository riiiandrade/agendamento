package com.chacara.diarias.dados.backup

import androidx.room.withTransaction
import com.chacara.diarias.dados.BancoDeDados
import com.chacara.diarias.dados.conversores.ConversorDeCliente
import com.chacara.diarias.dados.conversores.ConversorDeDataBloqueada
import com.chacara.diarias.dados.conversores.ConversorDeReserva
import com.chacara.diarias.regras.backup.ConteudoDoBackup
import com.chacara.diarias.regras.backup.RestauradorDeDados
import com.chacara.diarias.regras.preferencias.ConfiguracoesDoApp
import kotlinx.coroutines.NonCancellable
import kotlinx.coroutines.withContext

/**
 * Troca os dados em uma única transação. As configurações ficam fora do banco: são gravadas por
 * último e devolvidas ao valor anterior se algo falhar. Depois de começar, não é interrompida.
 */
class RoomRestauradorDeDados(
    private val banco: BancoDeDados,
    private val conversores: ConversoresDoBackup,
    private val configuracoes: ConfiguracoesDoApp,
) : RestauradorDeDados {
    override suspend fun substituirTudo(conteudo: ConteudoDoBackup) = withContext(NonCancellable) {
        val anteriores = configuracoes.atuais()
        try {
            banco.withTransaction { trocar(conteudo) }
        } catch (falha: Exception) {
            configuracoes.salvar(anteriores)
            throw falha
        }
    }

    private suspend fun trocar(conteudo: ConteudoDoBackup) {
        apagarTudo()
        gravar(conteudo)
        conteudo.configuracoes?.let { configuracoes.salvar(it) }
    }

    /** Reservas antes de clientes: a chave estrangeira impede a ordem contrária. */
    private suspend fun apagarTudo() {
        banco.reservaDao().excluirTodas()
        banco.clienteDao().excluirTodos()
        banco.dataBloqueadaDao().excluirTodas()
    }

    private suspend fun gravar(conteudo: ConteudoDoBackup) {
        conteudo.clientes.forEach { banco.clienteDao().inserir(conversores.cliente.paraEntidade(it)) }
        conteudo.reservas.forEach { banco.reservaDao().inserir(conversores.reserva.paraEntidade(it)) }
        conteudo.datasBloqueadas.paraExibicao()
            .forEach { banco.dataBloqueadaDao().bloquear(conversores.dataBloqueada.paraEntidade(it)) }
    }
}

/** Agrupa os conversores usados na restauração. */
class ConversoresDoBackup(
    val cliente: ConversorDeCliente,
    val reserva: ConversorDeReserva,
    val dataBloqueada: ConversorDeDataBloqueada,
)
