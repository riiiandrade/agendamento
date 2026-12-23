package com.chacara.diarias.dados.preferencias

import android.content.SharedPreferences
import kotlinx.coroutines.channels.awaitClose
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.callbackFlow
import kotlinx.coroutines.flow.distinctUntilChanged

/** Transforma a leitura de uma preferência em Flow que emite a cada mudança. */
class ObservadorDePreferencia(private val preferencias: SharedPreferences) {
    fun <T> observar(leitura: () -> T): Flow<T> = callbackFlow {
        val ouvinte = SharedPreferences.OnSharedPreferenceChangeListener { _, _ -> trySend(leitura()) }
        preferencias.registerOnSharedPreferenceChangeListener(ouvinte)
        trySend(leitura())
        awaitClose { preferencias.unregisterOnSharedPreferenceChangeListener(ouvinte) }
    }.distinctUntilChanged()
}
