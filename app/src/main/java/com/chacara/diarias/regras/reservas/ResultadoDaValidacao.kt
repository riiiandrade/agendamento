package com.chacara.diarias.regras.reservas

sealed interface ResultadoDaValidacao {
    data object Valida : ResultadoDaValidacao

    data object ConflitoComReserva : ResultadoDaValidacao

    data object DiaBloqueado : ResultadoDaValidacao

    data object DiaComReserva : ResultadoDaValidacao

    fun ehValida(): Boolean = this == Valida
}
