package com.chacara.diarias.regras.backup

import com.chacara.diarias.regras.bloqueio.DataBloqueada
import com.chacara.diarias.regras.bloqueio.DatasBloqueadas
import com.chacara.diarias.regras.clientes.Cliente
import com.chacara.diarias.regras.clientes.Clientes
import com.chacara.diarias.regras.clientes.Cpf
import com.chacara.diarias.regras.clientes.IdDoCliente
import com.chacara.diarias.regras.clientes.Nome
import com.chacara.diarias.regras.clientes.Telefone
import com.chacara.diarias.regras.lembretes.HorasAntes
import com.chacara.diarias.regras.pagamento.Pagamento
import com.chacara.diarias.regras.preco.TabelaDePrecos
import com.chacara.diarias.regras.preferencias.Configuracoes
import com.chacara.diarias.regras.reservas.IdDaReserva
import com.chacara.diarias.regras.reservas.Reserva
import com.chacara.diarias.regras.reservas.Reservas
import com.chacara.diarias.regras.valores.Periodo
import com.chacara.diarias.regras.valores.Valor
import java.time.LocalDate
import java.time.LocalDateTime
import kotlinx.serialization.json.Json
import kotlinx.serialization.json.JsonObject
import kotlinx.serialization.json.JsonNull
import kotlinx.serialization.json.int
import kotlinx.serialization.json.jsonArray
import kotlinx.serialization.json.jsonObject
import kotlinx.serialization.json.jsonPrimitive
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class GeradorDeBackupTest {
    private val clientes = Clientes(
        listOf(
            Cliente(IdDoCliente(1), Nome("Ana"), Telefone("11987654321"), Cpf("52998224725")),
            Cliente(IdDoCliente(2), Nome("Bruno"), Telefone("1133334444"), null),
        ),
    )
    private val reservas = Reservas(
        listOf(
            Reserva(
                IdDaReserva(10),
                IdDoCliente(1),
                Periodo(LocalDateTime.parse("2026-01-23T14:00"), LocalDateTime.parse("2026-01-25T12:00")),
                Pagamento(Valor.deReais("450.50"), Valor.deReais("100")),
            ),
            Reserva(
                IdDaReserva(11),
                IdDoCliente(2),
                Periodo(LocalDateTime.parse("2026-02-01T14:00"), LocalDateTime.parse("2026-02-02T12:00")),
                Pagamento(Valor.deReais("200"), null),
            ),
        ),
    )
    private val bloqueadas = DatasBloqueadas(listOf(DataBloqueada(LocalDate.of(2026, 3, 5), "Manutenção")))
    private val configuracoes = Configuracoes(
        HorasAntes(3),
        TabelaDePrecos(Valor.deReais("150"), Valor.deReais("250")),
        bloqueioAoAbrir = false,
    )

    private fun gerar(): JsonObject {
        val texto = GeradorDeBackup().gerar(
            ConteudoDoBackup(clientes, reservas, bloqueadas, configuracoes),
            LocalDateTime.parse("2026-01-30T10:15:00"),
        )
        return Json.parseToJsonElement(texto).jsonObject
    }

    @Test
    fun trazVersaoEMomentoDaGeracao() {
        val json = gerar()
        assertEquals(1, json.getValue("versao").jsonPrimitive.int)
        assertEquals("2026-01-30T10:15:00", json.getValue("geradoEm").jsonPrimitive.content)
    }

    @Test
    fun trazClientes() {
        val lista = gerar().getValue("clientes").jsonArray
        assertEquals(2, lista.size)
        val primeiro = lista[0].jsonObject
        assertEquals("Ana", primeiro.getValue("nome").jsonPrimitive.content)
        assertEquals("11987654321", primeiro.getValue("telefone").jsonPrimitive.content)
        assertEquals("52998224725", primeiro.getValue("cpf").jsonPrimitive.content)
        assertEquals(JsonNull, lista[1].jsonObject.getValue("cpf"))
    }

    @Test
    fun trazReservasComDatasIsoEValoresEmCentavos() {
        val lista = gerar().getValue("reservas").jsonArray
        val primeira = lista[0].jsonObject
        assertEquals(10, primeira.getValue("id").jsonPrimitive.int)
        assertEquals(1, primeira.getValue("clienteId").jsonPrimitive.int)
        assertEquals("2026-01-23T14:00:00", primeira.getValue("entrada").jsonPrimitive.content)
        assertEquals("2026-01-25T12:00:00", primeira.getValue("saida").jsonPrimitive.content)
        assertEquals(45050L, primeira.getValue("valorTotalEmCentavos").jsonPrimitive.content.toLong())
        assertEquals(10000L, primeira.getValue("valorRecebidoEmCentavos").jsonPrimitive.content.toLong())
        assertEquals(JsonNull, lista[1].jsonObject.getValue("valorRecebidoEmCentavos"))
    }

    @Test
    fun trazDatasBloqueadas() {
        val lista = gerar().getValue("datasBloqueadas").jsonArray
        val primeira = lista.single().jsonObject
        assertEquals("2026-03-05", primeira.getValue("data").jsonPrimitive.content)
        assertEquals("Manutenção", primeira.getValue("motivo").jsonPrimitive.content)
    }

    @Test
    fun cadaReservaDizSeJaFoiPaga() {
        val lista = gerar().getValue("reservas").jsonArray
        val status = lista.map { it.jsonObject.getValue("statusDePagamento").jsonPrimitive.content }
        assertEquals(listOf("PENDENTE", "SEM_INFORMACAO"), status)
    }

    @Test
    fun trazConfiguracoes() {
        val json = gerar().getValue("configuracoes").jsonObject
        assertEquals(3, json.getValue("antecedenciaDoLembreteEmHoras").jsonPrimitive.int)
        assertEquals("false", json.getValue("bloqueioAoAbrir").jsonPrimitive.content)
        assertEquals(15000, json.getValue("valorDiaDeSemanaEmCentavos").jsonPrimitive.int)
        assertEquals(25000, json.getValue("valorFimDeSemanaEmCentavos").jsonPrimitive.int)
    }

    @Test
    fun backupVazioGeraListasVazias() {
        val texto = GeradorDeBackup().gerar(
            ConteudoDoBackup(
                Clientes(emptyList()),
                Reservas(emptyList()),
                DatasBloqueadas(emptyList()),
                configuracoes,
            ),
            LocalDateTime.parse("2026-01-30T10:15:00"),
        )
        assertTrue(Json.parseToJsonElement(texto).jsonObject.getValue("reservas").jsonArray.isEmpty())
    }
}
