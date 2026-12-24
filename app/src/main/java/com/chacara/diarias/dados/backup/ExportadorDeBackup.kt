package com.chacara.diarias.dados.backup

import android.content.Context
import android.content.Intent
import androidx.core.content.FileProvider
import com.chacara.diarias.regras.backup.ConteudoDoBackup
import com.chacara.diarias.regras.backup.GeradorDeBackup
import com.chacara.diarias.regras.preferencias.ConfiguracoesDoApp
import com.chacara.diarias.regras.repositorios.RepositorioDeClientes
import com.chacara.diarias.regras.repositorios.RepositorioDeDatasBloqueadas
import com.chacara.diarias.regras.repositorios.RepositorioDeReservas
import java.io.File
import java.time.Clock
import java.time.LocalDateTime
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.withContext

/** Gera o backup, grava em cache/backups e devolve o Intent de compartilhamento. */
class ExportadorDeBackup(
    private val contexto: Context,
    private val fontes: FontesDoBackup,
    private val gerador: GeradorDeBackup,
    private val relogio: Clock,
) {
    suspend fun exportar(): Intent {
        val momento = LocalDateTime.now(relogio)
        val conteudo = gerador.gerar(fontes.lerTudo(), momento)
        val arquivo = gravar(conteudo, "backup-diarias-${momento.toLocalDate()}.json")
        return Intent.createChooser(intentDeCompartilhamento(arquivo), TITULO_DO_SELETOR)
    }

    private suspend fun gravar(conteudo: String, nome: String): File = withContext(Dispatchers.IO) {
        val pasta = File(contexto.cacheDir, "backups")
        pasta.mkdirs()
        File(pasta, nome).also { it.writeText(conteudo) }
    }

    private fun intentDeCompartilhamento(arquivo: File): Intent {
        val uri = FileProvider.getUriForFile(contexto, "${contexto.packageName}.arquivos", arquivo)
        return Intent(Intent.ACTION_SEND).apply {
            type = "application/json"
            putExtra(Intent.EXTRA_STREAM, uri)
            addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
        }
    }

    private companion object {
        const val TITULO_DO_SELETOR = "Compartilhar backup"
    }
}

/** Reúne tudo o que entra no backup. */
class FontesDoBackup(
    private val clientes: RepositorioDeClientes,
    private val reservas: RepositorioDeReservas,
    private val datasBloqueadas: RepositorioDeDatasBloqueadas,
    private val configuracoes: ConfiguracoesDoApp,
) {
    suspend fun lerTudo() = ConteudoDoBackup(
        clientes.observarPorNome("").first(),
        reservas.listarTodas(),
        datasBloqueadas.listarTodas(),
        configuracoes.atuais(),
    )
}
