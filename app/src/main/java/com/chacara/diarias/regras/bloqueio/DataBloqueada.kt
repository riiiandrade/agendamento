package com.chacara.diarias.regras.bloqueio

import java.time.LocalDate

data class DataBloqueada(val data: LocalDate, val motivo: String?) { // EXC-008
    fun ehEm(outraData: LocalDate): Boolean = data == outraData
}
