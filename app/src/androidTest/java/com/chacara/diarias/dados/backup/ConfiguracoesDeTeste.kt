package com.chacara.diarias.dados.backup

import android.content.Context
import com.chacara.diarias.dados.preferencias.ObservadorDePreferencia
import com.chacara.diarias.dados.preferencias.PreferenciaDeAntecedenciaEmSharedPreferences
import com.chacara.diarias.dados.preferencias.PreferenciaDeBloqueioEmSharedPreferences
import com.chacara.diarias.dados.preferencias.PreferenciaDeTabelaDePrecosEmSharedPreferences
import com.chacara.diarias.regras.preferencias.ConfiguracoesDoApp

/** Configurações reais, em um arquivo de preferências só dos testes e sempre limpo. */
fun configuracoesDeTeste(contexto: Context): ConfiguracoesDoApp {
    val preferencias = contexto.getSharedPreferences("preferencias_do_teste_de_backup", Context.MODE_PRIVATE)
    preferencias.edit().clear().commit()
    val observador = ObservadorDePreferencia(preferencias)
    return ConfiguracoesDoApp(
        PreferenciaDeAntecedenciaEmSharedPreferences(preferencias, observador),
        PreferenciaDeTabelaDePrecosEmSharedPreferences(preferencias, observador),
        PreferenciaDeBloqueioEmSharedPreferences(preferencias, observador),
    )
}
