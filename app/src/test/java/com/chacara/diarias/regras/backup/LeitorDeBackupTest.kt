package com.chacara.diarias.regras.backup

import com.chacara.diarias.regras.bloqueio.DataBloqueada
import com.chacara.diarias.regras.clientes.IdDoCliente
import com.chacara.diarias.regras.lembretes.HorasAntes
import com.chacara.diarias.regras.preco.TabelaDePrecos
import com.chacara.diarias.regras.preferencias.Configuracoes
import com.chacara.diarias.regras.valores.Valor
import java.time.LocalDate
import java.time.LocalDateTime
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class LeitorDeBackupTest {
    private val leitor = LeitorDeBackup()

    private fun ler(texto: String): ConteudoDoBackup = (leitor.ler(texto) as LeituraDoBackup.Lido).conteudo

    private fun assertInvalido(texto: String) = assertEquals(LeituraDoBackup.ArquivoInvalido, leitor.ler(texto))

    @Test
    fun leTudoOQueOGeradorGrava() {
        val original = BackupDeExemplo.conteudo()

        val lido = ler(GeradorDeBackup().gerar(original, LocalDateTime.parse("2026-01-30T10:15:00")))

        assertEquals(original.clientes.map { it.paraExibicao() }, lido.clientes.map { it.paraExibicao() })
        assertEquals(original.reservas.toList(), lido.reservas.toList())
        assertEquals(original.datasBloqueadas.paraExibicao(), lido.datasBloqueadas.paraExibicao())
        assertEquals(original.configuracoes, lido.configuracoes)
    }

    @Test
    fun mantemVinculoComOClienteEValorPago() {
        val reserva = ler(BackupDeExemplo.JSON).reservas.single()

        assertEquals(IdDoCliente(7), reserva.idDoCliente)
        assertEquals(Valor.deReais("100"), reserva.paraExibicao().valorRecebido)
    }

    @Test
    fun leDatasBloqueadasEConfiguracoes() {
        val lido = ler(BackupDeExemplo.JSON)

        assertEquals(listOf(DataBloqueada(LocalDate.of(2026, 4, 1), "Obra")), lido.datasBloqueadas.paraExibicao())
        val tabela = TabelaDePrecos(Valor.deReais("150"), Valor.deReais("250"))
        assertEquals(Configuracoes(HorasAntes(3), tabela, bloqueioAoAbrir = false), lido.configuracoes)
    }

    @Test
    fun aceitaBackupAntigoSemConfiguracoesNemStatus() {
        val antigo = BackupDeExemplo.JSON
            .replace(BackupDeExemplo.TRECHO_DAS_CONFIGURACOES, "")
            .replace(BackupDeExemplo.TRECHO_DO_STATUS, "")

        val lido = ler(antigo)

        assertNull(lido.configuracoes)
        assertEquals(1, lido.reservas.quantidade())
    }

    @Test
    fun recusaTextoQueNaoEBackup() {
        assertInvalido("")
        assertInvalido("isto não é JSON")
        assertInvalido("[]")
        assertInvalido("{}")
        assertInvalido("""{"versao": 1}""")
        assertInvalido("""{"versao": {}}""")
    }

    @Test
    fun recusaArquivoCortado() {
        val metade = BackupDeExemplo.JSON.take(BackupDeExemplo.JSON.length / 2)
        assertInvalido(metade)
    }

    @Test
    fun recusaOutraVersao() {
        val outra = BackupDeExemplo.JSON.replace("\"versao\": 1", "\"versao\": 2")
        assertEquals(LeituraDoBackup.VersaoNaoSuportada, leitor.ler(outra))
        assertEquals(LeituraDoBackup.VersaoNaoSuportada, leitor.ler("""{"versao": 2, "formatoNovo": true}"""))
    }

    @Test
    fun recusaDadosQueODominioNaoAceita() {
        assertInvalidoAoTrocar("\"nome\": \"Ana\"", "\"nome\": \" \"")
        assertInvalidoAoTrocar("11987654321", "123")
        assertInvalidoAoTrocar("52998224725", "11111111111")
        assertInvalidoAoTrocar("2026-03-08T12:00:00", "2026-03-01T12:00:00")
        assertInvalidoAoTrocar("2026-03-08T12:00:00", "ontem")
        assertInvalidoAoTrocar("2026-04-01", "2026-02-31")
        assertInvalidoAoTrocar("\"valorRecebidoEmCentavos\": 10000", "\"valorRecebidoEmCentavos\": -1")
        assertInvalidoAoTrocar("\"antecedenciaDoLembreteEmHoras\": 3", "\"antecedenciaDoLembreteEmHoras\": 99")
    }

    @Test
    fun recusaReservaDeClienteQueNaoEstaNoArquivo() =
        assertInvalidoAoTrocar("\"clienteId\": 7", "\"clienteId\": 8")

    @Test
    fun recusaIdentificadorNaoPositivo() = assertInvalidoAoTrocar("\"id\": 70", "\"id\": 0")

    @Test
    fun recusaItensRepetidos() {
        assertInvalidoAoRepetir(BackupDeExemplo.CLIENTE)
        assertInvalidoAoRepetir(BackupDeExemplo.RESERVA)
        assertInvalidoAoRepetir(BackupDeExemplo.DATA_BLOQUEADA)
    }

    private fun assertInvalidoAoRepetir(item: String) = assertInvalidoAoTrocar(item, "$item, $item")

    private fun assertInvalidoAoTrocar(trecho: String, novo: String) {
        assertTrue(trecho in BackupDeExemplo.JSON)
        assertInvalido(BackupDeExemplo.JSON.replace(trecho, novo))
    }
}
