package com.chacara.diarias.regras.backup

import com.chacara.diarias.regras.bloqueio.DataBloqueada
import com.chacara.diarias.regras.bloqueio.DatasBloqueadas
import com.chacara.diarias.regras.clientes.Cliente
import com.chacara.diarias.regras.clientes.Clientes
import com.chacara.diarias.regras.clientes.Cpf
import com.chacara.diarias.regras.clientes.IdDoCliente
import com.chacara.diarias.regras.clientes.Nome
import com.chacara.diarias.regras.clientes.Telefone
import com.chacara.diarias.regras.lembretes.AntecedenciaDoLembrete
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

/** Leva os dados do arquivo para o domínio, cujos tipos recusam valores inválidos. */
internal class ConversorDoBackup {
    fun paraDominio(dados: DadosDoBackup): ConteudoDoBackup = with(dados) {
        ConteudoDoBackup(
            Clientes(clientes.map { paraDominio(it) }),
            Reservas(reservas.map { paraDominio(it) }),
            DatasBloqueadas(datasBloqueadas.map { paraDominio(it) }),
            configuracoes?.let { paraDominio(it) },
        )
    }

    private fun paraDominio(cliente: ClienteDoBackup) = Cliente(
        IdDoCliente(cliente.id),
        Nome(cliente.nome),
        Telefone(cliente.telefone),
        cpfDe(cliente.cpf),
    )

    /** Só a ausência vale como não informado; texto em branco no arquivo é inválido. */
    private fun cpfDe(texto: String?): Cpf? = texto?.let { Cpf(it) }

    private fun paraDominio(reserva: ReservaDoBackup) = Reserva(
        IdDaReserva(reserva.id),
        IdDoCliente(reserva.clienteId),
        Periodo(LocalDateTime.parse(reserva.entrada), LocalDateTime.parse(reserva.saida)),
        pagamentoDe(reserva),
    )

    private fun pagamentoDe(reserva: ReservaDoBackup) = Pagamento(
        Valor.deCentavos(reserva.valorTotalEmCentavos),
        valorDe(reserva.valorRecebidoEmCentavos),
    )

    private fun valorDe(centavos: Long?): Valor? = centavos?.let { Valor.deCentavos(it) }

    private fun paraDominio(dataBloqueada: DataBloqueadaDoBackup) =
        DataBloqueada(LocalDate.parse(dataBloqueada.data), dataBloqueada.motivo)

    private fun paraDominio(configuracoes: ConfiguracoesDoBackup) = Configuracoes(
        AntecedenciaDoLembrete.deHoras(configuracoes.antecedenciaDoLembreteEmHoras),
        TabelaDePrecos(
            Valor.deCentavos(configuracoes.valorDiaDeSemanaEmCentavos),
            Valor.deCentavos(configuracoes.valorFimDeSemanaEmCentavos),
        ),
        configuracoes.bloqueioAoAbrir,
    )
}
