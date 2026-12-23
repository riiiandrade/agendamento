package com.chacara.diarias.dados.preferencias

import android.content.SharedPreferences
import com.chacara.diarias.regras.preferencias.PreferenciaDeBloqueioAoAbrir
import kotlinx.coroutines.flow.Flow

/** Padrão: ativado. */
class PreferenciaDeBloqueioEmSharedPreferences(
    private val preferencias: SharedPreferences,
    private val observador: ObservadorDePreferencia,
) : PreferenciaDeBloqueioAoAbrir {
    override fun observar(): Flow<Boolean> = observador.observar(::ler)

    override suspend fun salvar(ativado: Boolean) {
        preferencias.edit().putBoolean(CHAVE, ativado).apply()
    }

    private fun ler(): Boolean = preferencias.getBoolean(CHAVE, true)

    private companion object {
        const val CHAVE = "bloqueio_ao_abrir"
    }
}
