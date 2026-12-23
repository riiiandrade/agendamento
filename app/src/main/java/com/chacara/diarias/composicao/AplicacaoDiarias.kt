package com.chacara.diarias.composicao

import android.app.Application

/** Cria a composição do app uma única vez e a expõe às telas. */
class AplicacaoDiarias : Application() {
    val composicao: ComposicaoDoApp by lazy { ComposicaoDoApp(this) }
}
