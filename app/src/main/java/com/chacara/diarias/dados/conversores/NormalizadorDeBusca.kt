package com.chacara.diarias.dados.conversores

import java.text.Normalizer
import java.util.Locale

/** Normaliza texto para busca: sem acentos, minúsculo e sem espaços nas pontas. */
class NormalizadorDeBusca {
    fun normalizar(texto: String): String {
        val decomposto = Normalizer.normalize(texto, Normalizer.Form.NFD)
        return MARCAS_DIACRITICAS.replace(decomposto, "").lowercase(Locale.ROOT).trim()
    }

    private companion object {
        val MARCAS_DIACRITICAS = Regex("\\p{Mn}+")
    }
}
