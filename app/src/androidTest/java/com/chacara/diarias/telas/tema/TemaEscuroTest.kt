package com.chacara.diarias.telas.tema

import androidx.compose.material3.MaterialTheme
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.luminance
import androidx.compose.ui.test.junit4.createComposeRule
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test

class TemaEscuroTest {
    @get:Rule
    val regraCompose = createComposeRule()

    @Test
    fun aplicaTemaEscuroComFundoAzulMarinhoBotaoRoxoECoresDeStatus() {
        var fundoMaterial = Color.Unspecified
        var primariaMaterial = Color.Unspecified
        var coresDoTema: CoresDoTema? = null
        var formasDoTema: FormasDoTema? = null

        regraCompose.setContent {
            AgendamentoTheme {
                fundoMaterial = MaterialTheme.colorScheme.background
                primariaMaterial = MaterialTheme.colorScheme.primary
                coresDoTema = TemaDoApp.cores
                formasDoTema = TemaDoApp.formas
            }
        }

        val cores = requireNotNull(coresDoTema)
        val formas = requireNotNull(formasDoTema)

        assertEquals(cores.fundoTela, fundoMaterial)
        assertEquals(cores.primaria, primariaMaterial)
        assertTrue("Fundo deve ser escuro", fundoMaterial.luminance() < 0.12f)
        assertTrue("Fundo deve ser azul-marinho", fundoMaterial.blue > fundoMaterial.red)
        assertTrue("Botão principal deve ser roxo", primariaMaterial.blue > primariaMaterial.green && primariaMaterial.red > 0.3f)
        assertTrue("Texto principal deve ser claro", cores.textoPrincipal.luminance() > 0.8f)
        assertTrue("Reservado deve usar verde", cores.reservadoTexto.green > cores.reservadoTexto.red)
        assertTrue("Bloqueado deve usar vermelho", cores.bloqueadoTexto.red > cores.bloqueadoTexto.green)
        assertTrue("Livre deve usar cinza", cores.livreFundo.luminance() < 0.25f)
        assertEquals(FormasPadrao, formas)
    }
}
