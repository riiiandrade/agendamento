package com.chacara.diarias.regras.preferencias

import com.chacara.diarias.regras.lembretes.AntecedenciaDoLembrete
import com.chacara.diarias.regras.preco.TabelaDePrecos

/** Retrato de todas as configurações do app. */
data class Configuracoes( // EXC-018
    val antecedencia: AntecedenciaDoLembrete,
    val tabelaDePrecos: TabelaDePrecos,
    val bloqueioAoAbrir: Boolean,
)

/** Lê e grava todas as preferências de uma vez. */
class ConfiguracoesDoApp(
    antecedencia: PreferenciaDeAntecedenciaDoLembrete,
    tabelaDePrecos: PreferenciaDeTabelaDePrecos,
    private val bloqueioAoAbrir: PreferenciaDeBloqueioAoAbrir,
) {
    private val preferenciasDeReserva = PreferenciasDeReserva(antecedencia, tabelaDePrecos)

    suspend fun atuais() = Configuracoes(
        preferenciasDeReserva.antecedenciaAtual(),
        preferenciasDeReserva.tabelaDePrecosAtual(),
        valorAtual(bloqueioAoAbrir.observar()),
    )

    suspend fun salvar(configuracoes: Configuracoes) {
        preferenciasDeReserva.salvar(configuracoes)
        bloqueioAoAbrir.salvar(configuracoes.bloqueioAoAbrir)
    }
}

/** Preferências que afetam as reservas: o preço e o lembrete. */
internal class PreferenciasDeReserva(
    private val antecedencia: PreferenciaDeAntecedenciaDoLembrete,
    private val tabelaDePrecos: PreferenciaDeTabelaDePrecos,
) {
    suspend fun antecedenciaAtual(): AntecedenciaDoLembrete = valorAtual(antecedencia.observar())

    suspend fun tabelaDePrecosAtual(): TabelaDePrecos = valorAtual(tabelaDePrecos.observar())

    suspend fun salvar(configuracoes: Configuracoes) {
        antecedencia.salvar(configuracoes.antecedencia)
        tabelaDePrecos.salvar(configuracoes.tabelaDePrecos)
    }
}
