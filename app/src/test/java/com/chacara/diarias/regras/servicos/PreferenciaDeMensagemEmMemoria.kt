package com.chacara.diarias.regras.servicos

import com.chacara.diarias.regras.mensagens.TEXTO_PADRAO_DA_MENSAGEM
import com.chacara.diarias.regras.preferencias.PreferenciaDeMensagemPadraoDoWhatsApp
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow

class PreferenciaDeMensagemEmMemoria : PreferenciaDeMensagemPadraoDoWhatsApp {
    private val atual = MutableStateFlow(TEXTO_PADRAO_DA_MENSAGEM)

    override fun observar(): Flow<String> = atual

    override suspend fun salvar(texto: String) {
        atual.value = texto
    }
}
