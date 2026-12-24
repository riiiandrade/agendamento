package com.chacara.diarias.regras.servicos

import com.chacara.diarias.regras.clientes.Cliente
import com.chacara.diarias.regras.mensagens.ModeloDeMensagem
import com.chacara.diarias.regras.mensagens.ResultadoDaMensagemPadrao
import com.chacara.diarias.regras.preferencias.PreferenciaDeMensagemPadraoDoWhatsApp
import com.chacara.diarias.regras.preferencias.valorAtual
import com.chacara.diarias.regras.reservas.Reserva

class MensagemPadraoDoWhatsApp(private val preferencia: PreferenciaDeMensagemPadraoDoWhatsApp) {
    suspend fun lerMensagemPadraoDoWhatsApp(): String = valorAtual(preferencia.observar())

    /** Recusa texto vazio ou só com espaços e, nesse caso, mantém o anterior. */
    suspend fun salvarMensagemPadraoDoWhatsApp(texto: String): ResultadoDaMensagemPadrao {
        if (texto.isBlank()) return ResultadoDaMensagemPadrao.TextoVazio
        preferencia.salvar(texto)
        return ResultadoDaMensagemPadrao.MensagemSalva
    }

    fun preencherMensagemPadraoDoWhatsApp(reserva: Reserva, cliente: Cliente, texto: String): String =
        ModeloDeMensagem(texto).preencher(cliente.nome(), reserva.periodo)
}
