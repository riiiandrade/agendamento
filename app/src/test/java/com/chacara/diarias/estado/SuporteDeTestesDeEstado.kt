package com.chacara.diarias.estado

import com.chacara.diarias.regras.preferencias.PreferenciaDeBloqueioAoAbrir
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.test.StandardTestDispatcher
import kotlinx.coroutines.test.TestDispatcher
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.setMain
import org.junit.rules.TestWatcher
import org.junit.runner.Description

@OptIn(ExperimentalCoroutinesApi::class)
class RegraDeDispatcherPrincipal(
    val dispatcher: TestDispatcher = StandardTestDispatcher(),
) : TestWatcher() {
    override fun starting(description: Description) {
        Dispatchers.setMain(dispatcher)
    }

    override fun finished(description: Description) {
        Dispatchers.resetMain()
    }
}

class PreferenciaDeBloqueioEmMemoria(
    ativadoInicial: Boolean = true,
) : PreferenciaDeBloqueioAoAbrir {
    private val atual = MutableStateFlow(ativadoInicial)

    override fun observar(): Flow<Boolean> = atual

    override suspend fun salvar(ativado: Boolean) {
        atual.value = ativado
    }
}
