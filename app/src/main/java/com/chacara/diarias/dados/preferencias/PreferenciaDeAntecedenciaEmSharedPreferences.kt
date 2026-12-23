package com.chacara.diarias.dados.preferencias

import android.content.SharedPreferences
import com.chacara.diarias.regras.lembretes.AntecedenciaDoLembrete
import com.chacara.diarias.regras.preferencias.PreferenciaDeAntecedenciaDoLembrete
import kotlinx.coroutines.flow.Flow

/** Guarda a antecedência em horas; zero é "no dia da entrada" (padrão). */
class PreferenciaDeAntecedenciaEmSharedPreferences(
    private val preferencias: SharedPreferences,
    private val observador: ObservadorDePreferencia,
) : PreferenciaDeAntecedenciaDoLembrete {
    override fun observar(): Flow<AntecedenciaDoLembrete> = observador.observar(::ler)

    override suspend fun salvar(antecedencia: AntecedenciaDoLembrete) {
        preferencias.edit().putInt(CHAVE, antecedencia.emHoras()).apply()
    }

    private fun ler(): AntecedenciaDoLembrete =
        AntecedenciaDoLembrete.deHoras(preferencias.getInt(CHAVE, 0))

    private companion object {
        const val CHAVE = "antecedencia_do_lembrete_em_horas"
    }
}
