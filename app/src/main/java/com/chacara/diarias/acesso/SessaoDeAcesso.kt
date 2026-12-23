package com.chacara.diarias.acesso

/** Guarda, só em memória, se o usuário já se autenticou desde que o app foi aberto. */
class SessaoDeAcesso {
    private var autenticada = false

    fun estaAutenticada(): Boolean = autenticada

    fun marcarComoAutenticada() {
        autenticada = true
    }
}
