package com.chacara.diarias.lembretes

import android.app.AlarmManager
import android.content.Context
import android.content.SharedPreferences
import com.chacara.diarias.dados.BancoDeDados
import com.chacara.diarias.dados.conversores.ConversorDeCliente
import com.chacara.diarias.dados.conversores.ConversorDeMomento
import com.chacara.diarias.dados.conversores.ConversorDeReserva
import com.chacara.diarias.dados.preferencias.ObservadorDePreferencia
import com.chacara.diarias.dados.preferencias.PreferenciaDeAntecedenciaEmSharedPreferences
import com.chacara.diarias.dados.repositorios.RoomRepositorioDeClientes
import com.chacara.diarias.dados.repositorios.RoomRepositorioDeReservas
import com.chacara.diarias.regras.lembretes.AgendadorDeLembretes
import com.chacara.diarias.regras.servicos.LembretesDeReservas
import java.time.Clock
import java.time.ZoneId

/** Monta só o necessário para reagendar lembretes (usada quando o aparelho reinicia, sem telas). */
class FabricaDeLembretesDoAparelho(
    private val contexto: Context,
    private val banco: BancoDeDados = BancoDeDados.criar(contexto),
    private val preferencias: SharedPreferences =
        contexto.getSharedPreferences(NOME_DAS_PREFERENCIAS, Context.MODE_PRIVATE),
    private val zona: ZoneId = ZoneId.systemDefault(),
    private val relogio: Clock = Clock.system(zona),
) {
    val repositorioDeClientes by lazy { RoomRepositorioDeClientes(banco.clienteDao(), ConversorDeCliente()) }

    val repositorioDeReservas by lazy {
        RoomRepositorioDeReservas(banco.reservaDao(), ConversorDeReserva(ConversorDeMomento(zona)))
    }

    fun agendador(): AgendadorDeLembretes = AgendadorDeLembretesComAlarmManager(
        contexto.applicationContext,
        contexto.getSystemService(AlarmManager::class.java),
        InstanteDoAlarme(zona),
    )

    fun lembretes(): LembretesDeReservas {
        val antecedencia = PreferenciaDeAntecedenciaEmSharedPreferences(preferencias, ObservadorDePreferencia(preferencias))
        return LembretesDeReservas(repositorioDeClientes, antecedencia, agendador(), relogio)
    }

    suspend fun reagendarTodos() = lembretes().reagendarTodos(repositorioDeReservas.listarTodas())

    companion object {
        /** Mesmo arquivo de preferências que o restante do app deve usar. */
        const val NOME_DAS_PREFERENCIAS = "preferencias_da_chacara"
    }
}
