package com.chacara.diarias.regras.acesso

class PoliticaDeAcesso(private val bloqueioAoAbrir: Boolean) {
    fun precisaAutenticar(autenticadoNaSessao: Boolean): Boolean {
        if (!bloqueioAoAbrir) return false
        return !autenticadoNaSessao
    }
}
