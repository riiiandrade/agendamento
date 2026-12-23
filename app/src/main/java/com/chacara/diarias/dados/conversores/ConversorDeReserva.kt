package com.chacara.diarias.dados.conversores

import com.chacara.diarias.dados.entidades.ReservaEntidade
import com.chacara.diarias.regras.clientes.IdDoCliente
import com.chacara.diarias.regras.pagamento.Pagamento
import com.chacara.diarias.regras.reservas.IdDaReserva
import com.chacara.diarias.regras.reservas.Reserva
import com.chacara.diarias.regras.valores.Periodo
import com.chacara.diarias.regras.valores.Valor

class ConversorDeReserva(private val conversorDeMomento: ConversorDeMomento) {
    fun paraEntidade(reserva: Reserva): ReservaEntidade {
        val dados = reserva.paraExibicao()
        return ReservaEntidade(
            id = dados.id,
            clienteId = dados.idDoCliente,
            dataHoraEntrada = conversorDeMomento.paraMilissegundos(dados.periodo.entrada),
            dataHoraSaida = conversorDeMomento.paraMilissegundos(dados.periodo.saida),
            valorTotalEmCentavos = dados.valorTotal.emCentavos(),
            valorRecebidoEmCentavos = dados.valorRecebido?.emCentavos(),
        )
    }

    fun paraDominio(entidade: ReservaEntidade): Reserva {
        val periodo = Periodo(
            conversorDeMomento.paraDataHora(entidade.dataHoraEntrada),
            conversorDeMomento.paraDataHora(entidade.dataHoraSaida),
        )
        val pagamento = Pagamento(
            Valor.deCentavos(entidade.valorTotalEmCentavos),
            entidade.valorRecebidoEmCentavos?.let { Valor.deCentavos(it) },
        )
        return Reserva(IdDaReserva(entidade.id), IdDoCliente(entidade.clienteId), periodo, pagamento)
    }
}
