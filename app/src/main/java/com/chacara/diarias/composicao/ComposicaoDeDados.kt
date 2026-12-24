package com.chacara.diarias.composicao

import android.content.SharedPreferences
import com.chacara.diarias.dados.BancoDeDados
import com.chacara.diarias.dados.backup.ConversoresDoBackup
import com.chacara.diarias.dados.backup.RoomRestauradorDeDados
import com.chacara.diarias.dados.conversores.ConversorDeCliente
import com.chacara.diarias.dados.conversores.ConversorDeDataBloqueada
import com.chacara.diarias.dados.conversores.ConversorDeMomento
import com.chacara.diarias.dados.conversores.ConversorDeReserva
import com.chacara.diarias.dados.preferencias.ObservadorDePreferencia
import com.chacara.diarias.dados.preferencias.PreferenciaDeAntecedenciaEmSharedPreferences
import com.chacara.diarias.dados.preferencias.PreferenciaDeBloqueioEmSharedPreferences
import com.chacara.diarias.dados.preferencias.PreferenciaDeMensagemEmSharedPreferences
import com.chacara.diarias.dados.preferencias.PreferenciaDeTabelaDePrecosEmSharedPreferences
import com.chacara.diarias.dados.repositorios.RoomRepositorioDeClientes
import com.chacara.diarias.dados.repositorios.RoomRepositorioDeDatasBloqueadas
import com.chacara.diarias.dados.repositorios.RoomRepositorioDeReservas
import com.chacara.diarias.regras.preferencias.ConfiguracoesDoApp
import com.chacara.diarias.regras.preferencias.PreferenciaDeAntecedenciaDoLembrete
import com.chacara.diarias.regras.preferencias.PreferenciaDeBloqueioAoAbrir
import com.chacara.diarias.regras.preferencias.PreferenciaDeMensagemPadraoDoWhatsApp
import com.chacara.diarias.regras.preferencias.PreferenciaDeTabelaDePrecos
import java.time.ZoneId

/** Banco, repositórios e preferências, criados sob demanda. */
class ComposicaoDeDados(
    val bancoDeDados: BancoDeDados,
    private val preferencias: SharedPreferences,
    zona: ZoneId,
) {
    private val conversorDeMomento by lazy { ConversorDeMomento(zona) }
    private val observador by lazy { ObservadorDePreferencia(preferencias) }

    private val conversores by lazy {
        ConversoresDoBackup(
            ConversorDeCliente(),
            ConversorDeReserva(conversorDeMomento),
            ConversorDeDataBloqueada(conversorDeMomento),
        )
    }

    val repositorioDeClientes by lazy { RoomRepositorioDeClientes(bancoDeDados.clienteDao(), ConversorDeCliente()) }

    val repositorioDeReservas by lazy {
        RoomRepositorioDeReservas(bancoDeDados.reservaDao(), ConversorDeReserva(conversorDeMomento))
    }

    val repositorioDeDatasBloqueadas by lazy {
        RoomRepositorioDeDatasBloqueadas(
            bancoDeDados.dataBloqueadaDao(),
            ConversorDeDataBloqueada(conversorDeMomento),
            conversorDeMomento,
        )
    }

    val preferenciaDeAntecedencia: PreferenciaDeAntecedenciaDoLembrete by lazy {
        PreferenciaDeAntecedenciaEmSharedPreferences(preferencias, observador)
    }

    val preferenciaDeTabelaDePrecos: PreferenciaDeTabelaDePrecos by lazy {
        PreferenciaDeTabelaDePrecosEmSharedPreferences(preferencias, observador)
    }

    val preferenciaDeBloqueioAoAbrir: PreferenciaDeBloqueioAoAbrir by lazy {
        PreferenciaDeBloqueioEmSharedPreferences(preferencias, observador)
    }

    val preferenciaDeMensagemPadraoDoWhatsApp: PreferenciaDeMensagemPadraoDoWhatsApp by lazy {
        PreferenciaDeMensagemEmSharedPreferences(preferencias, observador)
    }

    val configuracoesDoApp by lazy {
        ConfiguracoesDoApp(preferenciaDeAntecedencia, preferenciaDeTabelaDePrecos, preferenciaDeBloqueioAoAbrir)
    }

    val restauradorDeDados by lazy { RoomRestauradorDeDados(bancoDeDados, conversores, configuracoesDoApp) }
}
