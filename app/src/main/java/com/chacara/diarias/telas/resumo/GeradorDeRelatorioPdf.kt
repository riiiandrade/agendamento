package com.chacara.diarias.telas.resumo

import android.content.Context
import android.content.Intent
import android.graphics.Color
import android.graphics.Paint
import android.graphics.Typeface
import android.graphics.pdf.PdfDocument
import androidx.core.content.FileProvider
import com.chacara.diarias.regras.relatorio.DadosDoRelatorioMensal
import com.chacara.diarias.regras.relatorio.ReservaDoRelatorio
import com.chacara.diarias.telas.componentes.FormatadorDeExibicao
import java.io.File
import java.io.FileOutputStream
import java.time.YearMonth
import java.time.format.DateTimeFormatter
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

private val FORMATADOR_RELATORIO: DateTimeFormatter = DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm")

fun montarLinhasDoRelatorio(mes: YearMonth, dados: DadosDoRelatorioMensal): List<String> {
    val linhas = mutableListOf<String>()
    linhas.add("Relatório de ${FormatadorDeExibicao.mesEAno(mes)}")
    linhas.add("")
    if (dados.reservas.isEmpty()) {
        linhas.add("Nenhuma reserva neste mês.")
    }
    dados.reservas.forEach { reserva ->
        linhas.add(formatarLinhaDeReserva(reserva))
    }
    linhas.add("")
    linhas.add("Total recebido: ${FormatadorDeExibicao.moeda(dados.totalRecebido)}")
    linhas.add("Total a receber: ${FormatadorDeExibicao.moeda(dados.totalAReceber)}")
    linhas.add("Dias alugados: ${dados.quantidadeDeDiasAlugados}")
    return linhas
}

private fun formatarLinhaDeReserva(reserva: ReservaDoRelatorio): String {
    val entrada = FORMATADOR_RELATORIO.format(reserva.entrada)
    val saida = FORMATADOR_RELATORIO.format(reserva.saida)
    val total = FormatadorDeExibicao.moeda(reserva.valorTotal)
    val recebido = reserva.valorRecebido?.let { FormatadorDeExibicao.moeda(it) } ?: "sem informação"
    val saldo = reserva.saldoAReceber?.let { FormatadorDeExibicao.moeda(it) } ?: "sem informação"
    return "${reserva.cliente.nome} | $entrada a $saida | Total: $total | Recebido: $recebido | Saldo: $saldo"
}

class ExportadorDeRelatorioPdf(private val contexto: Context) {

    suspend fun gerarECompartilhar(mes: YearMonth, dados: DadosDoRelatorioMensal): Intent {
        val arquivo = gerarArquivoPdf(mes, dados)
        return intentDeCompartilhamento(arquivo)
    }

    private suspend fun gerarArquivoPdf(mes: YearMonth, dados: DadosDoRelatorioMensal): File =
        withContext(Dispatchers.IO) {
            val pasta = File(contexto.cacheDir, "relatorios")
            pasta.mkdirs()
            val nomeArquivo = "relatorio-${mes.year}-${mes.monthValue.toString().padStart(2, '0')}.pdf"
            val arquivo = File(pasta, nomeArquivo)
            escreverPdf(arquivo, montarLinhasDoRelatorio(mes, dados))
            arquivo
        }

    private fun escreverPdf(arquivo: File, linhas: List<String>) {
        val documento = PdfDocument()
        val pincelTitulo = criarPincel(tamanho = 14f, negrito = true)
        val pincelCorpo = criarPincel(tamanho = 9.5f, negrito = false)
        var numeroPagina = 1
        var pagina = documento.startPage(PdfDocument.PageInfo.Builder(LARGURA_A4, ALTURA_A4, numeroPagina).create())
        var canvas = pagina.canvas
        canvas.drawColor(Color.WHITE)
        var posicaoY = MARGEM

        linhas.forEachIndexed { indice, linha ->
            if (posicaoY > ALTURA_A4 - MARGEM) {
                documento.finishPage(pagina)
                numeroPagina += 1
                pagina = documento.startPage(PdfDocument.PageInfo.Builder(LARGURA_A4, ALTURA_A4, numeroPagina).create())
                canvas = pagina.canvas
                canvas.drawColor(Color.WHITE)
                posicaoY = MARGEM
            }
            val pincel = if (indice == 0) pincelTitulo else pincelCorpo
            canvas.drawText(linha, MARGEM, posicaoY, pincel)
            posicaoY += if (indice == 0) ESPACO_TITULO else ESPACO_LINHA
        }

        documento.finishPage(pagina)
        FileOutputStream(arquivo).use { documento.writeTo(it) }
        documento.close()
    }

    private fun criarPincel(tamanho: Float, negrito: Boolean): Paint = Paint().apply {
        color = Color.BLACK
        textSize = tamanho
        isAntiAlias = true
        typeface = if (negrito) Typeface.DEFAULT_BOLD else Typeface.DEFAULT
    }

    private fun intentDeCompartilhamento(arquivo: File): Intent {
        val uri = FileProvider.getUriForFile(contexto, "${contexto.packageName}.arquivos", arquivo)
        val envio = Intent(Intent.ACTION_SEND).apply {
            type = "application/pdf"
            putExtra(Intent.EXTRA_STREAM, uri)
            addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
        }
        return Intent.createChooser(envio, "Compartilhar relatório")
    }

    private companion object {
        const val LARGURA_A4 = 595
        const val ALTURA_A4 = 842
        const val MARGEM = 36f
        const val ESPACO_TITULO = 24f
        const val ESPACO_LINHA = 16f
    }
}
