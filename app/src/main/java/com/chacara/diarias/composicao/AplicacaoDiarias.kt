package com.chacara.diarias.composicao

import android.app.Application
import com.chacara.diarias.widget.AtualizadorDeWidgets
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.launch

/** Cria a composição do app uma única vez e a expõe às telas. */
class AplicacaoDiarias : Application() {
    val composicao: ComposicaoDoApp by lazy { ComposicaoDoApp(this) }
    private val escopoDaAplicacao = CoroutineScope(SupervisorJob() + Dispatchers.IO)

    override fun onCreate() {
        super.onCreate()
        escopoDaAplicacao.launch {
            composicao.repositorioDeReservas.observarTodas().collect {
                runCatching { AtualizadorDeWidgets.atualizarTodos(this@AplicacaoDiarias) }
            }
        }
    }
}
