package com.chacara.diarias.widget

import android.appwidget.AppWidgetManager
import android.appwidget.AppWidgetProvider
import android.content.Context
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.launch

class WidgetProximaReservaRetangular : AppWidgetProvider() {

    override fun onUpdate(
        context: Context,
        appWidgetManager: AppWidgetManager,
        appWidgetIds: IntArray,
    ) {
        val resultadoPendente = goAsync()
        CoroutineScope(SupervisorJob() + Dispatchers.IO).launch {
            try {
                AtualizadorDeWidgets.atualizarInstancias(
                    contexto = context,
                    gerenciador = appWidgetManager,
                    idsDosWidgets = appWidgetIds,
                    formato = FormatoDoWidget.RETANGULAR,
                )
            } finally {
                resultadoPendente.finish()
            }
        }
    }
}
