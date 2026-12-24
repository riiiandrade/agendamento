package com.chacara.diarias.regras.mensagens

sealed interface ResultadoDaMensagemPadrao {
    data object MensagemSalva : ResultadoDaMensagemPadrao

    /** O texto está vazio ou só tem espaços; o anterior foi mantido. */
    data object TextoVazio : ResultadoDaMensagemPadrao
}
