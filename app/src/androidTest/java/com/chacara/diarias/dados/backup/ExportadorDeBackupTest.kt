package com.chacara.diarias.dados.backup

import android.content.Context
import android.content.Intent
import androidx.test.core.app.ApplicationProvider
import com.chacara.diarias.dados.BancoDeDados
import com.chacara.diarias.dados.BancoEmMemoria
import com.chacara.diarias.dados.conversores.ConversorDeCliente
import com.chacara.diarias.dados.conversores.ConversorDeDataBloqueada
import com.chacara.diarias.dados.conversores.ConversorDeMomento
import com.chacara.diarias.dados.conversores.ConversorDeReserva
import com.chacara.diarias.dados.repositorios.RoomRepositorioDeClientes
import com.chacara.diarias.dados.repositorios.RoomRepositorioDeDatasBloqueadas
import com.chacara.diarias.dados.repositorios.RoomRepositorioDeReservas
import com.chacara.diarias.regras.backup.GeradorDeBackup
import com.chacara.diarias.regras.bloqueio.DataBloqueada
import com.chacara.diarias.regras.clientes.Cliente
import com.chacara.diarias.regras.clientes.IdDoCliente
import com.chacara.diarias.regras.clientes.Nome
import com.chacara.diarias.regras.clientes.Telefone
import com.chacara.diarias.regras.reservas.Reserva
import com.chacara.diarias.regras.valores.Periodo
import com.chacara.diarias.regras.valores.Valor
import java.io.File
import java.time.Clock
import java.time.Instant
import java.time.LocalDate
import java.time.LocalDateTime
import java.time.ZoneId
import kotlinx.coroutines.runBlocking
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test

class ExportadorDeBackupTest {
    private val contexto: Context = ApplicationProvider.getApplicationContext()
    private val zona = ZoneId.of("America/Sao_Paulo")
    private val relogio = Clock.fixed(Instant.parse("2026-02-10T15:00:00Z"), zona)
    private lateinit var banco: BancoDeDados
    private lateinit var exportador: ExportadorDeBackup
    private val pasta = File(contexto.cacheDir, "backups")

    @Before
    fun preparar() = runBlocking {
        pasta.deleteRecursively()
        val momento = ConversorDeMomento(zona)
        banco = BancoEmMemoria.criar()
        val clientes = RoomRepositorioDeClientes(banco.clienteDao(), ConversorDeCliente())
        val reservas = RoomRepositorioDeReservas(banco.reservaDao(), ConversorDeReserva(momento))
        val datas = RoomRepositorioDeDatasBloqueadas(banco.dataBloqueadaDao(), ConversorDeDataBloqueada(momento), momento)
        val idDoCliente = clientes.salvar(Cliente(IdDoCliente.NOVO, Nome("Mariana Silva"), Telefone("11912345678"), null))
        val periodo = Periodo(LocalDateTime.of(2026, 3, 6, 14, 0), LocalDateTime.of(2026, 3, 8, 12, 0))
        reservas.salvar(Reserva.nova(idDoCliente, periodo, Valor.deReais("900.00"), null))
        datas.bloquear(DataBloqueada(LocalDate.of(2026, 4, 1), "Manutenção"))
        val fontes = FontesDoBackup(clientes, reservas, datas, configuracoesDeTeste(contexto))
        exportador = ExportadorDeBackup(contexto, fontes, GeradorDeBackup(), relogio)
    }

    @After
    fun encerrar() {
        banco.close()
        pasta.deleteRecursively()
    }

    @Test
    fun gravaArquivoComNomeDaDataEConteudoJson() = runBlocking {
        exportador.exportar()

        val arquivo = File(pasta, "backup-diarias-2026-02-10.json")
        assertTrue(arquivo.exists())
        val conteudo = arquivo.readText()
        assertTrue(conteudo.contains("Mariana Silva"))
        assertTrue(conteudo.contains("90000"))
        assertTrue(conteudo.contains("Manutenção"))
        assertTrue(conteudo.contains("2026-03-06T14:00:00"))
        assertTrue(conteudo.contains("configuracoes"))
    }

    @Test
    fun devolveSeletorComIntentDeEnvioEUriDoFileProvider() = runBlocking {
        val seletor = exportador.exportar()

        assertEquals(Intent.ACTION_CHOOSER, seletor.action)
        val envio = seletor.getParcelableExtra(Intent.EXTRA_INTENT, Intent::class.java)!!
        assertEquals(Intent.ACTION_SEND, envio.action)
        assertEquals("application/json", envio.type)
        assertTrue(envio.flags and Intent.FLAG_GRANT_READ_URI_PERMISSION != 0)
        val uri = envio.getParcelableExtra(Intent.EXTRA_STREAM, android.net.Uri::class.java)!!
        assertEquals("content", uri.scheme)
        assertEquals("${contexto.packageName}.arquivos", uri.authority)
        val lido = contexto.contentResolver.openInputStream(uri)!!.use { it.readBytes().decodeToString() }
        assertTrue(lido.contains("Mariana Silva"))
    }
}
