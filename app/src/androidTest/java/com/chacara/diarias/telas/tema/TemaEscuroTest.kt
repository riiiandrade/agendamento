package com.chacara.diarias.telas.tema

import androidx.compose.material3.MaterialTheme
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.test.junit4.createComposeRule
import org.junit.Assert.assertEquals
import org.junit.Rule
import org.junit.Test

class TemaEscuroTest {
    @get:Rule
    val regraCompose = createComposeRule()

    @Test
    fun aplicaTemaClaroComTokensDaPaletaGremio() {
        var fundoMaterial = Color.Unspecified
        var primariaMaterial = Color.Unspecified
        var coresDoTema: CoresDoTema? = null
        var formasDoTema: FormasDoTema? = null

        regraCompose.setContent {
            AgendamentoTheme(temaEscuro = false) {
                fundoMaterial = MaterialTheme.colorScheme.background
                primariaMaterial = MaterialTheme.colorScheme.primary
                coresDoTema = TemaDoApp.cores
                formasDoTema = TemaDoApp.formas
            }
        }

        val cores = requireNotNull(coresDoTema)
        assertEquals(PaletaClara, cores)
        assertEquals(PaletaClara.fundoTela, fundoMaterial)
        assertEquals(PaletaClara.primaria, primariaMaterial)
        assertEquals(FormasPadrao, formasDoTema)
    }

    @Test
    fun aplicaTemaEscuroComTokensDaPaletaGremio() {
        var fundoMaterial = Color.Unspecified
        var primariaMaterial = Color.Unspecified
        var coresDoTema: CoresDoTema? = null

        regraCompose.setContent {
            AgendamentoTheme(temaEscuro = true) {
                fundoMaterial = MaterialTheme.colorScheme.background
                primariaMaterial = MaterialTheme.colorScheme.primary
                coresDoTema = TemaDoApp.cores
            }
        }

        val cores = requireNotNull(coresDoTema)
        assertEquals(PaletaEscura, cores)
        assertEquals(PaletaEscura.fundoTela, fundoMaterial)
        assertEquals(PaletaEscura.primaria, primariaMaterial)
    }
}
