package com.chacara.diarias.dados.backup

import android.content.Context
import androidx.test.core.app.ApplicationProvider
import com.chacara.diarias.composicao.ComposicaoDoApp
import com.chacara.diarias.dados.BancoEmMemoria
import com.chacara.diarias.dados.conversores.ConversorDeCliente
import com.chacara.diarias.dados.conversores.ConversorDeDataBloqueada
import com.chacara.diarias.dados.conversores.ConversorDeMomento
import com.chacara.diarias.dados.conversores.ConversorDeReserva
import com.chacara.diarias.regras.backup.ConteudoDoBackup
import com.chacara.diarias.regras.backup.ResultadoDaImportacao
import com.chacara.diarias.regras.bloqueio.DataBloqueada
import com.chacara.diarias.regras.clientes.Cliente
import com.chacara.diarias.regras.clientes.Clientes
import com.chacara.diarias.regras.clientes.Cpf
import com.chacara.diarias.regras.clientes.DadosDoCliente
import com.chacara.diarias.regras.clientes.IdDoCliente
import com.chacara.diarias.regras.clientes.Nome
import com.chacara.diarias.regras.clientes.Telefone
import com.chacara.diarias.regras.lembretes.HorasAntes
import com.chacara.diarias.regras.lembretes.NoDiaDaEntrada
import com.chacara.diarias.regras.preco.TabelaDePrecos
import com.chacara.diarias.regras.preferencias.Configuracoes
import com.chacara.diarias.regras.preferencias.ConfiguracoesDoApp
import com.chacara.diarias.regras.preferencias.PreferenciaDeBloqueioAoAbrir
import com.chacara.diarias.regras.reservas.IdDaReserva
import com.chacara.diarias.regras.reservas.Reserva
import com.chacara.diarias.regras.reservas.Reservas
import com.chacara.diarias.regras.valores.Periodo
import com.chacara.diarias.regras.valores.Valor
import java.io.File
import java.time.Clock
import java.time.Instant
import java.time.LocalDate
import java.time.LocalDateTime
import java.time.ZoneId
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.runBlocking
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotEquals
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test

class ImportacaoDeBackupTest {
    private val contexto: Context = ApplicationProvider.getApplicationContext()
    private val zona = ZoneId.of("America/Sao_Paulo")
    private val relogio = Clock.fixed(Instant.parse("2030-01-10T15:00:00Z"), zona)
    private val pasta = File(contexto.cacheDir, "backups")
    private lateinit var composicao: ComposicaoDoApp

    @Before
    fun preparar() = runBlocking {
        pasta.deleteRecursively()
        val preferencias = contexto.getSharedPreferences("preferencias_do_teste_de_importacao", Context.MODE_PRIVATE)
        preferencias.edit().clear().commit()
        composicao = ComposicaoDoApp(contexto, BancoEmMemoria.criar(), preferencias, zona, relogio)
        cadastrarDados()
    }

    @After
    fun encerrar() = runBlocking {
        composicao.repositorioDeReservas.listarTodas().forEach { composicao.agendadorDeLembretes.cancelar(it.id) }
        composicao.bancoDeDados.close()
        pasta.deleteRecursively()
        Unit
    }

    @Test
    fun cicloCompletoDevolveOsDadosIguais() = runBlocking {
        val antes = retrato()
        val arquivo = exportar()
        apagarTudo()
        assertNotEquals(antes, retrato())

        assertEquals(ResultadoDaImportacao.Importado, composicao.importadorDeBackup.importar(arquivo))

        assertEquals(antes, retrato())
    }

    @Test
    fun importarSubstituiOsDadosAtuaisEMantemVinculoEValorPago() = runBlocking {
        val antes = retrato()
        val arquivo = exportar()
        val intruso = composicao.repositorioDeClientes.salvar(cliente("Intruso", null))
        composicao.repositorioDeReservas.salvar(reserva(intruso, 25, "1"))

        composicao.importadorDeBackup.importar(arquivo)

        assertEquals(antes, retrato())
        val paga = composicao.repositorioDeReservas.listarTodas().first().paraExibicao()
        val dono = composicao.repositorioDeClientes.buscarPorId(IdDoCliente(paga.idDoCliente))!!
        assertEquals("Mariana Silva", dono.nome().emTexto())
        assertEquals(Valor.deReais("300.00"), paga.valorRecebido)
    }

    @Test
    fun depoisDeImportarNovosCadastrosNaoReaproveitamIds() = runBlocking {
        composicao.importadorDeBackup.importar(exportar())

        val novo = composicao.repositorioDeClientes.salvar(cliente("Novo", null))

        assertEquals(3, composicao.repositorioDeClientes.observarPorNome("").first().quantidade())
        assertEquals("Novo", composicao.repositorioDeClientes.buscarPorId(novo)!!.nome().emTexto())
    }

    @Test
    fun arquivoRecusadoNaoAlteraNada() = runBlocking {
        val arquivo = exportar()
        val outraVersao = arquivo.replace("\"versao\": 1", "\"versao\": 2")
        assertNotEquals(arquivo, outraVersao)
        composicao.preferenciaDeAntecedencia.salvar(HorasAntes(9))
        val antes = retrato()

        assertEquals(ResultadoDaImportacao.ArquivoInvalido, importar("não é JSON"))
        assertEquals(ResultadoDaImportacao.ArquivoInvalido, importar(arquivo.dropLast(20)))
        assertEquals(ResultadoDaImportacao.VersaoNaoSuportada, importar(outraVersao))

        assertEquals(antes, retrato())
    }

    @Test
    fun falhaNoMeioDaGravacaoDesfazTudo() = runBlocking {
        val antes = retrato()
        // O cliente entra, mas a reserva aponta para um cliente que não existe: o banco recusa no meio.
        val conteudo = ConteudoDoBackup(
            Clientes(listOf(cliente("Outro", null).comId(IdDoCliente(90)))),
            Reservas(listOf(reserva(IdDoCliente(999), 6, null).comId(IdDaReserva(900)))),
            composicao.repositorioDeDatasBloqueadas.listarTodas(),
            CONFIGURACOES_DO_ARQUIVO,
        )

        val resultado = runCatching { restaurador(configuracoes()).substituirTudo(conteudo) }

        assertTrue(resultado.isFailure)
        assertEquals(antes, retrato())
    }

    @Test
    fun falhaNasConfiguracoesDesfazBancoEConfiguracoes() = runBlocking {
        val antes = retrato()
        val conteudo = ConteudoDoBackup(
            Clientes(listOf(cliente("Outro", null).comId(IdDoCliente(90)))),
            Reservas(emptyList()),
            composicao.repositorioDeDatasBloqueadas.listarTodas(),
            CONFIGURACOES_DO_ARQUIVO,
        )
        val comFalha = configuracoes(BloqueioQueFalhaNaPrimeiraVez(composicao.preferenciaDeBloqueioAoAbrir))

        val resultado = runCatching { restaurador(comFalha).substituirTudo(conteudo) }

        assertTrue(resultado.isFailure)
        assertEquals(antes, retrato())
    }

    private suspend fun importar(texto: String) = composicao.importadorDeBackup.importar(texto)

    private suspend fun exportar(): String {
        composicao.exportadorDeBackup.exportar()
        return pasta.listFiles()!!.single().readText()
    }

    private suspend fun cadastrarDados() {
        val mariana = composicao.repositorioDeClientes.salvar(cliente("Mariana Silva", "52998224725"))
        val bruno = composicao.repositorioDeClientes.salvar(cliente("Bruno", null))
        composicao.repositorioDeReservas.salvar(reserva(mariana, 6, "300.00"))
        composicao.repositorioDeReservas.salvar(reserva(bruno, 12, null))
        composicao.repositorioDeReservas.salvar(reserva(mariana, 18, "900.00"))
        composicao.repositorioDeDatasBloqueadas.bloquear(DataBloqueada(LocalDate.of(2030, 4, 1), "Obra"))
        composicao.repositorioDeDatasBloqueadas.bloquear(DataBloqueada(LocalDate.of(2030, 4, 2), null))
        val tabela = TabelaDePrecos(Valor.deReais("150"), Valor.deReais("250.50"))
        configuracoes().salvar(Configuracoes(HorasAntes(5), tabela, bloqueioAoAbrir = false))
    }

    private suspend fun apagarTudo() {
        composicao.repositorioDeReservas.listarTodas().forEach { composicao.repositorioDeReservas.excluir(it.id) }
        composicao.repositorioDeClientes.observarPorNome("").first()
            .forEach { composicao.repositorioDeClientes.excluir(it.id) }
        composicao.repositorioDeDatasBloqueadas.listarTodas().paraExibicao()
            .forEach { composicao.repositorioDeDatasBloqueadas.desbloquear(it.data) }
        configuracoes().salvar(CONFIGURACOES_DO_ARQUIVO)
    }

    private suspend fun retrato() = Retrato(
        composicao.repositorioDeClientes.observarPorNome("").first().map { it.paraExibicao() },
        composicao.repositorioDeReservas.listarTodas().toList(),
        composicao.repositorioDeDatasBloqueadas.listarTodas().paraExibicao(),
        configuracoes().atuais(),
    )

    private fun configuracoes(
        bloqueio: PreferenciaDeBloqueioAoAbrir = composicao.preferenciaDeBloqueioAoAbrir,
    ) = ConfiguracoesDoApp(composicao.preferenciaDeAntecedencia, composicao.preferenciaDeTabelaDePrecos, bloqueio)

    private fun restaurador(configuracoes: ConfiguracoesDoApp): RoomRestauradorDeDados {
        val momento = ConversorDeMomento(zona)
        val conversores =
            ConversoresDoBackup(ConversorDeCliente(), ConversorDeReserva(momento), ConversorDeDataBloqueada(momento))
        return RoomRestauradorDeDados(composicao.bancoDeDados, conversores, configuracoes)
    }

    private fun cliente(nome: String, cpf: String?) =
        Cliente(IdDoCliente.NOVO, Nome(nome), Telefone("11912345678"), cpf?.let { Cpf(it) })

    private fun reserva(idDoCliente: IdDoCliente, dia: Int, recebido: String?): Reserva {
        val entrada = LocalDateTime.of(2030, 3, dia, 14, 0)
        val valorRecebido = recebido?.let { Valor.deReais(it) }
        return Reserva.nova(idDoCliente, Periodo(entrada, entrada.plusDays(2)), Valor.deReais("900"), valorRecebido)
    }

    private data class Retrato(
        val clientes: List<DadosDoCliente>,
        val reservas: List<Reserva>,
        val datasBloqueadas: List<DataBloqueada>,
        val configuracoes: Configuracoes,
    )

    private class BloqueioQueFalhaNaPrimeiraVez(
        private val original: PreferenciaDeBloqueioAoAbrir,
    ) : PreferenciaDeBloqueioAoAbrir by original {
        private var jaFalhou = false

        override suspend fun salvar(ativado: Boolean) {
            if (jaFalhou) return original.salvar(ativado)
            jaFalhou = true
            error("falha simulada")
        }
    }

    private companion object {
        val CONFIGURACOES_DO_ARQUIVO =
            Configuracoes(NoDiaDaEntrada, TabelaDePrecos(Valor.ZERO, Valor.ZERO), bloqueioAoAbrir = true)
    }
}
