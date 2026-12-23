package com.chacara.diarias.regras.clientes

sealed interface ResultadoDaExclusaoDeCliente {
    data object Excluido : ResultadoDaExclusaoDeCliente

    /** O cliente tem ao menos uma reserva, passada ou futura; nada foi apagado. */
    data object ClienteComReservas : ResultadoDaExclusaoDeCliente

    data object ClienteInexistente : ResultadoDaExclusaoDeCliente
}
