package com.chacara.diarias.regras.clientes

sealed interface ResultadoDoCadastro {
    data class Cadastrado(val id: IdDoCliente) : ResultadoDoCadastro // EXC-012

    /** Motivo pronto para mostrar ao usuário. */
    data class DadosInvalidos(val motivo: String) : ResultadoDoCadastro // EXC-013

    data object ClienteInexistente : ResultadoDoCadastro
}
