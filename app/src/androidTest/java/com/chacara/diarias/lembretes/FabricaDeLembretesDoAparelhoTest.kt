package com.chacara.diarias.lembretes

import android.content.Context
import androidx.test.core.app.ApplicationProvider
import com.chacara.diarias.dados.BancoDeDados
import com.chacara.diarias.dados.BancoEmMemoria
import com.chacara.diarias.regras.clientes.Cliente
import com.chacara.diarias.regras.clientes.IdDoCliente
import com.chacara.diarias.regras.clientes.Nome
import com.chacara.diarias.regras.clientes.Telefone
import com.chacara.diarias.regras.reservas.IdDaReserva
import com.chacara.diarias.regras.reservas.Reserva
import com.chacara.diarias.regras.valores.Periodo
import com.chacara.diarias.regras.valores.Valor
import java.time.Clock
import java.time.Instant
import java.time.LocalDateTime
import java.time.ZoneId
import kotlinx.coroutines.runBlocking
import org.junit.After
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Before
import org.junit.Test

class FabricaDeLembretesDoAparelhoTest {
    private val contexto: Context = ApplicationProvider.getApplicationContext()
    private val zona = ZoneId.of("America/Sao_Paulo")
    private val relogio = Clock.fixed(Instant.parse("2030-01-10T15:00:00Z"), zona)
    private val nomeDasPreferencias = "preferencias_do_teste_da_fabrica"
    private lateinit var banco: BancoDeDados
    private lateinit var fabrica: FabricaDeLembretesDoAparelho
    private var idDaReserva = 0L

    @Before
    fun preparar() = runBlocking {
        val preferencias = contexto.getSharedPreferences(nomeDasPreferencias, Context.MODE_PRIVATE)
        preferencias.edit().clear().commit()
        banco = BancoEmMemoria.criar()
        fabrica = FabricaDeLembretesDoAparelho(contexto, banco, preferencias, zona, relogio)
        val idDoCliente = fabrica.repositorioDeClientes.salvar(
            Cliente(IdDoCliente.NOVO, Nome("Mariana Silva"), Telefone("11912345678"), null),
        )
        val periodo = Periodo(LocalDateTime.of(2030, 3, 8, 14, 0), LocalDateTime.of(2030, 3, 10, 12, 0))
        idDaReserva = fabrica.repositorioDeReservas.salvar(Reserva.nova(idDoCliente, periodo, Valor.deReais("900.00"), null)).valor
    }

    @After
    fun encerrar() = runBlocking {
        fabrica.agendador().cancelar(IdDaReserva(idDaReserva))
        banco.close()
    }

    @Test
    fun reagendarTodosAgendaOsLembretesDasReservasFuturas() = runBlocking {
        assertNull(PendingIntentDoLembrete.existente(contexto, idDaReserva))

        fabrica.reagendarTodos()

        assertNotNull(PendingIntentDoLembrete.existente(contexto, idDaReserva))
    }
}
