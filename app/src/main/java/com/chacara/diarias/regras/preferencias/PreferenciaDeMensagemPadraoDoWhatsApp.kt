package com.chacara.diarias.regras.preferencias

import kotlinx.coroutines.flow.Flow

interface PreferenciaDeMensagemPadraoDoWhatsApp {
    /** Padrão: [com.chacara.diarias.regras.mensagens.TEXTO_PADRAO_DA_MENSAGEM]. */
    fun observar(): Flow<String>

    suspend fun salvar(texto: String)
}
