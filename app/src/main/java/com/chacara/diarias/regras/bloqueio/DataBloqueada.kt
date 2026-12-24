package com.chacara.diarias.regras.bloqueio

import java.time.LocalDate

data class DataBloqueada(val data: LocalDate, val motivo: String?) {
    fun ehEm(outraData: LocalDate): Boolean = data == outraData
}
