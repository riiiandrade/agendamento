package com.chacara.diarias.regras.clientes

sealed interface ResultadoDoCadastro {
    data class Cadastrado(val id: IdDoCliente) : ResultadoDoCadastro

    /** Motivo pronto para mostrar ao usuário. */
    data class DadosInvalidos(val motivo: String) : ResultadoDoCadastro

    data object ClienteInexistente : ResultadoDoCadastro
}
