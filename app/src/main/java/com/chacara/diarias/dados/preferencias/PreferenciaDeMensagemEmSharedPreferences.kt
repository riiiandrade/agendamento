package com.chacara.diarias.dados.preferencias

import android.content.SharedPreferences
import com.chacara.diarias.regras.mensagens.TEXTO_PADRAO_DA_MENSAGEM
import com.chacara.diarias.regras.preferencias.PreferenciaDeMensagemPadraoDoWhatsApp
import kotlinx.coroutines.flow.Flow

/** Guarda o texto da mensagem junto das demais configurações. */
class PreferenciaDeMensagemEmSharedPreferences(
    private val preferencias: SharedPreferences,
    private val observador: ObservadorDePreferencia,
) : PreferenciaDeMensagemPadraoDoWhatsApp {
    override fun observar(): Flow<String> = observador.observar(::ler)

    override suspend fun salvar(texto: String) {
        preferencias.edit().putString(CHAVE, texto).apply()
    }

    private fun ler(): String =
        preferencias.getString(CHAVE, TEXTO_PADRAO_DA_MENSAGEM) ?: TEXTO_PADRAO_DA_MENSAGEM

    private companion object {
        const val CHAVE = "mensagem_padrao_do_whatsapp"
    }
}
