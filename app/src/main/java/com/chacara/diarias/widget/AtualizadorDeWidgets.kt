package com.chacara.diarias.widget

import android.app.PendingIntent
import android.appwidget.AppWidgetManager
import android.content.ComponentName
import android.content.Context
import android.view.View
import android.widget.RemoteViews
import androidx.core.content.ContextCompat
import com.chacara.diarias.R
import com.chacara.diarias.composicao.AplicacaoDiarias
import java.time.LocalDateTime

object AtualizadorDeWidgets {
    private const val CODIGO_REQUISICAO_TOQUE = 4001

    fun criarRemoteViews(
        contexto: Context,
        estado: EstadoDoWidgetProximaReserva,
        formato: FormatoDoWidget,
    ): RemoteViews {
        val layoutId = layoutPara(formato)
        val views = RemoteViews(contexto.packageName, layoutId)
        views.setTextViewText(R.id.widget_titulo, estado.titulo)
        views.setTextViewText(R.id.widget_nome, estado.textoPrincipal)

        val corTextoPrincipal = corDoTextoPrincipal(contexto, estado.possuiReserva)
        views.setTextColor(R.id.widget_nome, corTextoPrincipal)

        val periodoTexto = textoDoPeriodoPara(estado, formato)
        aplicarPeriodo(views, periodoTexto)

        val intentDeToque = MontadorDoWidgetProximaReserva.criarIntentParaAgendamentos(contexto)
        val pendingIntent = PendingIntent.getActivity(
            contexto,
            CODIGO_REQUISICAO_TOQUE,
            intentDeToque,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE,
        )
        views.setOnClickPendingIntent(R.id.widget_container, pendingIntent)
        return views
    }

    suspend fun atualizarInstancias(
        contexto: Context,
        gerenciador: AppWidgetManager,
        idsDosWidgets: IntArray,
        formato: FormatoDoWidget,
    ) {
        if (idsDosWidgets.isEmpty()) return
        val estado = carregarEstado(contexto)
        val views = criarRemoteViews(contexto, estado, formato)
        idsDosWidgets.forEach { idDoWidget ->
            gerenciador.updateAppWidget(idDoWidget, views)
        }
    }

    suspend fun atualizarTodos(contexto: Context) {
        val gerenciador = AppWidgetManager.getInstance(contexto) ?: return
        val idsRetangulares = gerenciador.getAppWidgetIds(
            ComponentName(contexto, WidgetProximaReservaRetangular::class.java),
        )
        val idsQuadrados = gerenciador.getAppWidgetIds(
            ComponentName(contexto, WidgetProximaReservaQuadrado::class.java),
        )
        if (idsRetangulares.isEmpty() && idsQuadrados.isEmpty()) return
        val estado = carregarEstado(contexto)
        if (idsRetangulares.isNotEmpty()) {
            val viewsRetangulares = criarRemoteViews(contexto, estado, FormatoDoWidget.RETANGULAR)
            idsRetangulares.forEach { gerenciador.updateAppWidget(it, viewsRetangulares) }
        }
        if (idsQuadrados.isNotEmpty()) {
            val viewsQuadrados = criarRemoteViews(contexto, estado, FormatoDoWidget.QUADRADO)
            idsQuadrados.forEach { gerenciador.updateAppWidget(it, viewsQuadrados) }
        }
    }

    private suspend fun carregarEstado(contexto: Context): EstadoDoWidgetProximaReserva {
        val aplicacao = contexto.applicationContext as? AplicacaoDiarias
            ?: return MontadorDoWidgetProximaReserva.montarDe(null)
        return MontadorDoWidgetProximaReserva.carregar(
            buscarProximaReserva = aplicacao.composicao.reservasDoWidget::proximaReservaParaWidget,
            agora = LocalDateTime.now(),
        )
    }

    private fun layoutPara(formato: FormatoDoWidget): Int = when (formato) {
        FormatoDoWidget.RETANGULAR -> R.layout.widget_proxima_reserva_retangular
        FormatoDoWidget.QUADRADO -> R.layout.widget_proxima_reserva_quadrado
    }

    private fun corDoTextoPrincipal(contexto: Context, possuiReserva: Boolean): Int {
        val corId = if (possuiReserva) R.color.widget_texto_principal else R.color.widget_texto_secundario
        return ContextCompat.getColor(contexto, corId)
    }

    private fun textoDoPeriodoPara(
        estado: EstadoDoWidgetProximaReserva,
        formato: FormatoDoWidget,
    ): String? = when (formato) {
        FormatoDoWidget.RETANGULAR -> estado.periodoUmaLinha
        FormatoDoWidget.QUADRADO -> estado.periodoDuasLinhas
    }

    private fun aplicarPeriodo(views: RemoteViews, periodoTexto: String?) {
        if (periodoTexto == null) {
            views.setViewVisibility(R.id.widget_periodo, View.GONE)
            return
        }
        views.setTextViewText(R.id.widget_periodo, periodoTexto)
        views.setViewVisibility(R.id.widget_periodo, View.VISIBLE)
    }
}
