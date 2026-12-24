package com.chacara.diarias.widget

import android.content.Context
import android.content.Intent
import com.chacara.diarias.MainActivity
import com.chacara.diarias.regras.widget.ReservaParaWidget
import java.time.LocalDateTime
import java.time.format.DateTimeFormatter

enum class FormatoDoWidget {
    RETANGULAR,
    QUADRADO,
}

data class EstadoDoWidgetProximaReserva(
    val titulo: String,
    val textoPrincipal: String,
    val periodoUmaLinha: String?,
    val periodoDuasLinhas: String?,
    val possuiReserva: Boolean,
)

object MontadorDoWidgetProximaReserva {
    const val EXTRA_ABRIR_AGENDAMENTOS = "abrir_agendamentos"
    private const val TITULO_PROXIMA = "Próxima reserva"
    private const val TITULO_EM_ANDAMENTO = "Em andamento"
    private const val MENSAGEM_SEM_RESERVA = "Nenhuma reserva próxima"
    private val FORMATADOR_DATA: DateTimeFormatter = DateTimeFormatter.ofPattern("dd/MM")
    private val FORMATADOR_HORA: DateTimeFormatter = DateTimeFormatter.ofPattern("HH:mm")

    suspend fun carregar(
        buscarProximaReserva: suspend (LocalDateTime) -> ReservaParaWidget?,
        agora: LocalDateTime = LocalDateTime.now(),
    ): EstadoDoWidgetProximaReserva {
        val reserva = runCatching { buscarProximaReserva(agora) }.getOrNull()
        return montarDe(reserva)
    }

    fun montarDe(reserva: ReservaParaWidget?): EstadoDoWidgetProximaReserva {
        if (reserva == null) {
            return EstadoDoWidgetProximaReserva(
                titulo = TITULO_PROXIMA,
                textoPrincipal = MENSAGEM_SEM_RESERVA,
                periodoUmaLinha = null,
                periodoDuasLinhas = null,
                possuiReserva = false,
            )
        }
        val titulo = if (reserva.estaEmAndamento()) TITULO_EM_ANDAMENTO else TITULO_PROXIMA
        val entradaTexto = formatarDataEHora(reserva.entrada())
        val saidaTexto = formatarDataEHora(reserva.saida())
        return EstadoDoWidgetProximaReserva(
            titulo = titulo,
            textoPrincipal = reserva.nomeDoCliente(),
            periodoUmaLinha = "$entradaTexto até $saidaTexto",
            periodoDuasLinhas = "$entradaTexto\naté $saidaTexto",
            possuiReserva = true,
        )
    }

    fun criarIntentParaAgendamentos(contexto: Context): Intent =
        Intent(contexto, MainActivity::class.java).apply {
            flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TOP
            putExtra(EXTRA_ABRIR_AGENDAMENTOS, true)
        }

    private fun formatarDataEHora(instante: LocalDateTime): String =
        "${FORMATADOR_DATA.format(instante)} às ${FORMATADOR_HORA.format(instante)}"
}
