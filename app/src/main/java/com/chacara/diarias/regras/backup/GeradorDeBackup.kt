package com.chacara.diarias.regras.backup

import com.chacara.diarias.regras.bloqueio.DataBloqueada
import com.chacara.diarias.regras.bloqueio.DatasBloqueadas
import com.chacara.diarias.regras.clientes.Cliente
import com.chacara.diarias.regras.clientes.Clientes
import com.chacara.diarias.regras.reservas.Reserva
import com.chacara.diarias.regras.reservas.Reservas
import java.time.LocalDateTime
import java.time.format.DateTimeFormatter
import kotlinx.serialization.encodeToString
import kotlinx.serialization.json.Json

/** Gera o JSON versionado do backup. Não grava nada: quem chama decide onde salvar. */
class GeradorDeBackup {
    private val json = Json {
        prettyPrint = true
        explicitNulls = true
        encodeDefaults = true
    }

    fun gerar(
        clientes: Clientes,
        reservas: Reservas,
        datasBloqueadas: DatasBloqueadas,
        geradoEm: LocalDateTime,
    ): String {
        val dados = DadosDoBackup(
            versao = VERSAO,
            geradoEm = formatar(geradoEm),
            clientes = clientes.map { paraTransporte(it) },
            reservas = reservas.map { paraTransporte(it) },
            datasBloqueadas = datasBloqueadas.paraExibicao().map { paraTransporte(it) },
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
        )
    }

    private fun paraTransporte(dataBloqueada: DataBloqueada) =
        DataBloqueadaDoBackup(dataBloqueada.data.toString(), dataBloqueada.motivo)

    private fun formatar(momento: LocalDateTime): String = momento.format(FORMATO_ISO)

    private companion object {
        const val VERSAO = 1
        val FORMATO_ISO: DateTimeFormatter = DateTimeFormatter.ISO_LOCAL_DATE_TIME
    }
}
