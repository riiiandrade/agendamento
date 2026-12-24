package com.chacara.diarias.regras.preferencias

import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.first

/** Lê uma única vez o valor que o fluxo tem agora. */
internal suspend fun <T> valorAtual(fluxo: Flow<T>): T = fluxo.first()
