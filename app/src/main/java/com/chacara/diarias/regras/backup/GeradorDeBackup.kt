package com.chacara.diarias.regras.backup

import com.chacara.diarias.regras.bloqueio.DataBloqueada
import com.chacara.diarias.regras.clientes.Cliente
import com.chacara.diarias.regras.preferencias.Configuracoes
import com.chacara.diarias.regras.reservas.Reserva
import java.time.LocalDateTime
import java.time.format.DateTimeFormatter
import kotlinx.serialization.encodeToString
import kotlinx.serialization.json.Json

/** Muda só quando arquivos antigos deixarem de poder ser lidos. */
internal const val VERSAO_DO_BACKUP = 1

/** Gera o JSON versionado do backup. Não grava nada: quem chama decide onde salvar. */
class GeradorDeBackup {
    private val json = Json {
        prettyPrint = true
        explicitNulls = true
        encodeDefaults = true
    }

    fun gerar(conteudo: ConteudoDoBackup, geradoEm: LocalDateTime): String {
        val dados = paraTransporte(conteudo, geradoEm)
        return json.encodeToString(dados)
    }

    private fun paraTransporte(conteudo: ConteudoDoBackup, geradoEm: LocalDateTime) = with(conteudo) {
        val bloqueios = datasBloqueadas.paraExibicao()
        DadosDoBackup(
            versao = VERSAO_DO_BACKUP,
            geradoEm = formatar(geradoEm),
            clientes = clientes.map { paraTransporte(it) },
            reservas = reservas.map { paraTransporte(it) },
            datasBloqueadas = bloqueios.map { paraTransporte(it) },
            configuracoes = configuracoes?.let { paraTransporte(it) },
        )
    }

    private fun paraTransporte(cliente: Cliente): ClienteDoBackup {
        val dados = cliente.paraExibicao()
        return ClienteDoBackup(
            id = dados.id,
            nome = dados.nome,
            telefone = apenasDigitos(dados.telefone),
            cpf = apenasDigitosOuNulo(dados.cpf),
        )
    }

    private fun paraTransporte(reserva: Reserva): ReservaDoBackup = with(reserva.paraExibicao()) {
        ReservaDoBackup(
            id = id,
            clienteId = idDoCliente,
            entrada = formatar(periodo.entrada),
            saida = formatar(periodo.saida),
            valorTotalEmCentavos = valorTotal.emCentavos(),
            valorRecebidoEmCentavos = valorRecebido?.emCentavos(),
            statusDePagamento = status,
        )
    }

    private fun paraTransporte(dataBloqueada: DataBloqueada) =
        DataBloqueadaDoBackup("${dataBloqueada.data}", dataBloqueada.motivo)

    private fun paraTransporte(configuracoes: Configuracoes) = with(configuracoes) {
        val valorDiaDeSemana = tabelaDePrecos.valorDoDiaDeSemana()
        val valorFimDeSemana = tabelaDePrecos.valorDoFimDeSemana()
        ConfiguracoesDoBackup(
            antecedenciaDoLembreteEmHoras = antecedencia.emHoras(),
            bloqueioAoAbrir = bloqueioAoAbrir,
            valorDiaDeSemanaEmCentavos = valorDiaDeSemana.emCentavos(),
            valorFimDeSemanaEmCentavos = valorFimDeSemana.emCentavos(),
        )
    }

    private fun apenasDigitos(texto: String): String = texto.filter { it.isDigit() }

    private fun apenasDigitosOuNulo(texto: String?): String? = texto?.let { apenasDigitos(it) }

    private fun formatar(momento: LocalDateTime): String = momento.format(FORMATO_ISO)

    private companion object {
        val FORMATO_ISO: DateTimeFormatter = DateTimeFormatter.ISO_LOCAL_DATE_TIME
    }
}
