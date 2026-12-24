package com.chacara.diarias.widget

import android.content.Context
import android.view.View
import android.widget.FrameLayout
import android.widget.TextView
import androidx.test.core.app.ApplicationProvider
import androidx.test.ext.junit.runners.AndroidJUnit4
import com.chacara.diarias.MainActivity
import com.chacara.diarias.R
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith

@RunWith(AndroidJUnit4::class)
class WidgetProximaReservaTest {

    private val contexto: Context = ApplicationProvider.getApplicationContext()

    @Test
    fun widgetRetangularExibeNomeEPeriodoEmUmaLinha() {
        val estado = EstadoDoWidgetProximaReserva(
            titulo = "Próxima reserva",
            textoPrincipal = "Ricardo Silva",
            periodoUmaLinha = "24/12 às 14:00 até 25/12 às 12:00",
            periodoDuasLinhas = "24/12 às 14:00\naté 25/12 às 12:00",
            possuiReserva = true,
        )

        val views = AtualizadorDeWidgets.criarRemoteViews(
            contexto = contexto,
            estado = estado,
            formato = FormatoDoWidget.RETANGULAR,
        )
        val raiz = views.apply(contexto, FrameLayout(contexto))

        assertEquals("Próxima reserva", raiz.findViewById<TextView>(R.id.widget_titulo).text.toString())
        assertEquals("Ricardo Silva", raiz.findViewById<TextView>(R.id.widget_nome).text.toString())
        val periodo = raiz.findViewById<TextView>(R.id.widget_periodo)
        assertEquals(View.VISIBLE, periodo.visibility)
        assertEquals("24/12 às 14:00 até 25/12 às 12:00", periodo.text.toString())
    }

    @Test
    fun widgetQuadradoExibeEmAndamentoEPeriodoEmDuasLinhas() {
        val estado = EstadoDoWidgetProximaReserva(
            titulo = "Em andamento",
            textoPrincipal = "Ricardo Silva",
            periodoUmaLinha = "24/12 às 14:00 até 25/12 às 12:00",
            periodoDuasLinhas = "24/12 às 14:00\naté 25/12 às 12:00",
            possuiReserva = true,
        )

        val views = AtualizadorDeWidgets.criarRemoteViews(
            contexto = contexto,
            estado = estado,
            formato = FormatoDoWidget.QUADRADO,
        )
        val raiz = views.apply(contexto, FrameLayout(contexto))

        assertEquals("Em andamento", raiz.findViewById<TextView>(R.id.widget_titulo).text.toString())
        assertEquals("Ricardo Silva", raiz.findViewById<TextView>(R.id.widget_nome).text.toString())
        val periodo = raiz.findViewById<TextView>(R.id.widget_periodo)
        assertEquals(View.VISIBLE, periodo.visibility)
        assertEquals("24/12 às 14:00\naté 25/12 às 12:00", periodo.text.toString())
    }

    @Test
    fun widgetSemReservaExibeMensagemEOcultaPeriodo() {
        val estado = MontadorDoWidgetProximaReserva.montarDe(null)

        val views = AtualizadorDeWidgets.criarRemoteViews(
            contexto = contexto,
            estado = estado,
            formato = FormatoDoWidget.QUADRADO,
        )
        val raiz = views.apply(contexto, FrameLayout(contexto))

        assertEquals("Próxima reserva", raiz.findViewById<TextView>(R.id.widget_titulo).text.toString())
        assertEquals("Nenhuma reserva próxima", raiz.findViewById<TextView>(R.id.widget_nome).text.toString())
        assertEquals(View.GONE, raiz.findViewById<TextView>(R.id.widget_periodo).visibility)
    }

    @Test
    fun toqueNoWidgetAbreTelaDeAgendamentos() {
        val intent = MontadorDoWidgetProximaReserva.criarIntentParaAgendamentos(contexto)

        assertEquals(MainActivity::class.java.name, intent.component?.className)
        assertTrue(intent.getBooleanExtra(MontadorDoWidgetProximaReserva.EXTRA_ABRIR_AGENDAMENTOS, false))
    }
}
