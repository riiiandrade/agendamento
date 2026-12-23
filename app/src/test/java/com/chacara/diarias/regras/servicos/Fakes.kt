package com.chacara.diarias.regras.servicos

import com.chacara.diarias.regras.bloqueio.DataBloqueada
import com.chacara.diarias.regras.bloqueio.DatasBloqueadas
import com.chacara.diarias.regras.clientes.Cliente
import com.chacara.diarias.regras.clientes.Clientes
import com.chacara.diarias.regras.clientes.IdDoCliente
import com.chacara.diarias.regras.lembretes.AgendadorDeLembretes
import com.chacara.diarias.regras.lembretes.AntecedenciaDoLembrete
import com.chacara.diarias.regras.lembretes.DadosDoLembrete
import com.chacara.diarias.regras.lembretes.NoDiaDaEntrada
import com.chacara.diarias.regras.preco.TabelaDePrecos
import com.chacara.diarias.regras.preferencias.PreferenciaDeAntecedenciaDoLembrete
import com.chacara.diarias.regras.preferencias.PreferenciaDeTabelaDePrecos
import com.chacara.diarias.regras.repositorios.RepositorioDeClientes
import com.chacara.diarias.regras.repositorios.RepositorioDeDatasBloqueadas
import com.chacara.diarias.regras.repositorios.RepositorioDeReservas
import com.chacara.diarias.regras.reservas.IdDaReserva
import com.chacara.diarias.regras.reservas.Reserva
import com.chacara.diarias.regras.reservas.Reservas
import com.chacara.diarias.regras.valores.Valor
import java.time.LocalDate
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.map

class RepositorioDeClientesEmMemoria : RepositorioDeClientes {
    private val itens = MutableStateFlow<List<Cliente>>(emptyList())
    private var proximoId = 1L

    override fun observarPorNome(termo: String): Flow<Clientes> = itens.map { lista ->
        val filtrados = lista.filter { it.nome().emTexto().contains(termo, ignoreCase = true) }
        Clientes(filtrados.sortedBy { it.nome().emTexto().lowercase() })
    }

    override suspend fun buscarPorId(id: IdDoCliente): Cliente? = itens.value.firstOrNull { it.id == id }

    override suspend fun salvar(cliente: Cliente): IdDoCliente {
        val id = if (cliente.id == IdDoCliente.NOVO) IdDoCliente(proximoId++) else cliente.id
        itens.value = itens.value.filter { it.id != id } + cliente.comId(id)
        return id
    }

    override suspend fun excluir(id: IdDoCliente) {
        itens.value = itens.value.filter { it.id != id }
    }
}

class RepositorioDeReservasEmMemoria : RepositorioDeReservas {
    private val itens = MutableStateFlow<List<Reserva>>(emptyList())
    private var proximoId = 1L

    override fun observarTodas(): Flow<Reservas> = itens.map { Reservas(it) }

    override fun observarDoCliente(idDoCliente: IdDoCliente): Flow<Reservas> =
        itens.map { Reservas(it).doCliente(idDoCliente) }

    override suspend fun listarTodas(): Reservas = Reservas(itens.value)

    override suspend fun buscarPorId(id: IdDaReserva): Reserva? = itens.value.firstOrNull { it.id == id }

    override suspend fun salvar(reserva: Reserva): IdDaReserva {
        val id = if (reserva.id == IdDaReserva.NOVA) IdDaReserva(proximoId++) else reserva.id
        itens.value = itens.value.filter { it.id != id } + reserva.comId(id)
        return id
    }

    override suspend fun excluir(id: IdDaReserva) {
        itens.value = itens.value.filter { it.id != id }
    }
}

class RepositorioDeDatasBloqueadasEmMemoria : RepositorioDeDatasBloqueadas {
    private val itens = MutableStateFlow<List<DataBloqueada>>(emptyList())

    override fun observarTodas(): Flow<DatasBloqueadas> = itens.map { DatasBloqueadas(it) }

    override suspend fun listarTodas(): DatasBloqueadas = DatasBloqueadas(itens.value)

    override suspend fun bloquear(dataBloqueada: DataBloqueada) {
        itens.value = itens.value.filter { it.data != dataBloqueada.data } + dataBloqueada
    }

    override suspend fun desbloquear(data: LocalDate) {
        itens.value = itens.value.filter { it.data != data }
    }
}

class PreferenciaDeTabelaEmMemoria(
    tabela: TabelaDePrecos = TabelaDePrecos(Valor.deReais("100"), Valor.deReais("200")),
) : PreferenciaDeTabelaDePrecos {
    private val atual = MutableStateFlow(tabela)

    override fun observar(): Flow<TabelaDePrecos> = atual

    override suspend fun salvar(tabela: TabelaDePrecos) {
        atual.value = tabela
    }
}

class PreferenciaDeAntecedenciaEmMemoria(
    antecedencia: AntecedenciaDoLembrete = NoDiaDaEntrada,
) : PreferenciaDeAntecedenciaDoLembrete {
    private val atual = MutableStateFlow(antecedencia)

    override fun observar(): Flow<AntecedenciaDoLembrete> = atual

    override suspend fun salvar(antecedencia: AntecedenciaDoLembrete) {
        atual.value = antecedencia
    }
}

class AgendadorDeLembretesEmMemoria : AgendadorDeLembretes {
    val agendados = mutableMapOf<Long, DadosDoLembrete>()

    override suspend fun agendar(lembrete: DadosDoLembrete) {
        agendados[lembrete.idDaReserva] = lembrete
    }

    override suspend fun cancelar(idDaReserva: IdDaReserva) {
        agendados.remove(idDaReserva.valor)
    }
}
