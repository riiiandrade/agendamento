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
        val dados = DadosDoBackup(
            versao = VERSAO_DO_BACKUP,
            geradoEm = formatar(geradoEm),
            clientes = conteudo.clientes.map { paraTransporte(it) },
            reservas = conteudo.reservas.map { paraTransporte(it) },
            datasBloqueadas = conteudo.datasBloqueadas.paraExibicao().map { paraTransporte(it) },
            configuracoes = conteudo.configuracoes?.let { paraTransporte(it) },
        )
        return json.encodeToString(dados)
    }

    private fun paraTransporte(cliente: Cliente): ClienteDoBackup {
        val dados = cliente.paraExibicao()
        return ClienteDoBackup(
            id = dados.id,
            nome = dados.nome,
            telefone = dados.telefone.filter { it.isDigit() },
            cpf = dados.cpf?.filter { it.isDigit() },
        )
    }

    private fun paraTransporte(reserva: Reserva): ReservaDoBackup {
        val dados = reserva.paraExibicao()
        return ReservaDoBackup(
            id = dados.id,
            clienteId = dados.idDoCliente,
            entrada = formatar(dados.periodo.entrada),
            saida = formatar(dados.periodo.saida),
            valorTotalEmCentavos = dados.valorTotal.emCentavos(),
            valorRecebidoEmCentavos = dados.valorRecebido?.emCentavos(),
            statusDePagamento = dados.status,
        )
    }

    private fun paraTransporte(dataBloqueada: DataBloqueada) =
        DataBloqueadaDoBackup(dataBloqueada.data.toString(), dataBloqueada.motivo)

    private fun paraTransporte(configuracoes: Configuracoes) = ConfiguracoesDoBackup(
        antecedenciaDoLembreteEmHoras = configuracoes.antecedencia.emHoras(),
        bloqueioAoAbrir = configuracoes.bloqueioAoAbrir,
        valorDiaDeSemanaEmCentavos = configuracoes.tabelaDePrecos.valorDoDiaDeSemana().emCentavos(),
        valorFimDeSemanaEmCentavos = configuracoes.tabelaDePrecos.valorDoFimDeSemana().emCentavos(),
    )

    private fun formatar(momento: LocalDateTime): String = momento.format(FORMATO_ISO)

    private companion object {
        val FORMATO_ISO: DateTimeFormatter = DateTimeFormatter.ISO_LOCAL_DATE_TIME
    }
}
