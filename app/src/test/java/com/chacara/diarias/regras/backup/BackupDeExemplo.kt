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

/** Backup usado nos testes, em objetos e em texto. */
object BackupDeExemplo {
    const val CLIENTE = """{"id": 7, "nome": "Ana", "telefone": "11987654321", "cpf": "52998224725"}"""
    const val TRECHO_DO_STATUS = """, "statusDePagamento": "PENDENTE""""
    const val RESERVA = """{"id": 70, "clienteId": 7, "entrada": "2026-03-06T14:00:00",
        "saida": "2026-03-08T12:00:00", "valorTotalEmCentavos": 90000,
        "valorRecebidoEmCentavos": 10000$TRECHO_DO_STATUS}"""
    const val DATA_BLOQUEADA = """{"data": "2026-04-01", "motivo": "Obra"}"""
    const val TRECHO_DAS_CONFIGURACOES = """, "configuracoes": {"antecedenciaDoLembreteEmHoras": 3,
        "bloqueioAoAbrir": false, "valorDiaDeSemanaEmCentavos": 15000, "valorFimDeSemanaEmCentavos": 25000}"""
    const val JSON = """{"versao": 1, "geradoEm": "2026-01-30T10:15:00", "clientes": [$CLIENTE],
        "reservas": [$RESERVA], "datasBloqueadas": [$DATA_BLOQUEADA]$TRECHO_DAS_CONFIGURACOES}"""

    fun conteudo() = ConteudoDoBackup(
        Clientes(
            listOf(
                Cliente(IdDoCliente(5), Nome("Ana"), Telefone("11987654321"), Cpf("52998224725")),
                Cliente(IdDoCliente(9), Nome("Bruno"), Telefone("1133334444"), null),
            ),
        ),
        Reservas(listOf(reserva(50, 9, 6, "300"), reserva(51, 5, 12, null), reserva(52, 5, 20, "900"))),
        DatasBloqueadas(
            listOf(DataBloqueada(LocalDate.of(2026, 4, 1), "Obra"), DataBloqueada(LocalDate.of(2026, 4, 2), null)),
        ),
        Configuracoes(HorasAntes(5), TabelaDePrecos(Valor.deReais("150"), Valor.deReais("250.50")), false),
    )

    private fun reserva(id: Long, idDoCliente: Long, dia: Int, recebido: String?): Reserva {
        val entrada = LocalDateTime.of(2026, 3, dia, 14, 0)
        val pagamento = Pagamento(Valor.deReais("900"), recebido?.let { Valor.deReais(it) })
        return Reserva(IdDaReserva(id), IdDoCliente(idDoCliente), Periodo(entrada, entrada.plusDays(2)), pagamento)
    }
}
