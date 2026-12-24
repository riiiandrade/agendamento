package com.chacara.diarias.regras.preferencias

import com.chacara.diarias.regras.lembretes.AntecedenciaDoLembrete
import com.chacara.diarias.regras.preco.TabelaDePrecos

/** Retrato de todas as configurações do app. */
data class Configuracoes(
    val antecedencia: AntecedenciaDoLembrete,
    val tabelaDePrecos: TabelaDePrecos,
    val bloqueioAoAbrir: Boolean,
)

/** Lê e grava todas as preferências de uma vez. */
class ConfiguracoesDoApp(
    private val antecedencia: PreferenciaDeAntecedenciaDoLembrete,
    private val tabelaDePrecos: PreferenciaDeTabelaDePrecos,
    private val bloqueioAoAbrir: PreferenciaDeBloqueioAoAbrir,
) {
    suspend fun atuais() = Configuracoes(
        valorAtual(antecedencia.observar()),
        valorAtual(tabelaDePrecos.observar()),
        valorAtual(bloqueioAoAbrir.observar()),
    )

    suspend fun salvar(configuracoes: Configuracoes) {
        antecedencia.salvar(configuracoes.antecedencia)
        tabelaDePrecos.salvar(configuracoes.tabelaDePrecos)
        bloqueioAoAbrir.salvar(configuracoes.bloqueioAoAbrir)
    }
}
