package com.chacara.diarias.telas.tema

import java.io.File
import org.junit.Assert.assertTrue
import org.junit.Test

class TemaDeAberturaUnitTest {

    @Test
    fun defineTelaDeAberturaNoturnaComFundo07131DEIconeDoApp() {
        val resDir = File("src/main/res")
        val coresXml = File(resDir, "values/colors.xml").readText()
        assertTrue(coresXml.contains("#FF07131D"))
        assertTrue(coresXml.contains("#FFF5F7F9"))

        val temaNoite = File(resDir, "values-night/themes.xml")
        assertTrue("values-night/themes.xml deve existir", temaNoite.exists())
        assertTrue(temaNoite.readText().contains("@color/splash_fundo_escuro"))

        val temaNoiteV31 = File(resDir, "values-night-v31/themes.xml")
        assertTrue("values-night-v31/themes.xml deve existir", temaNoiteV31.exists())
        val conteudoNoiteV31 = temaNoiteV31.readText()
        assertTrue(conteudoNoiteV31.contains("@color/splash_fundo_escuro"))
        assertTrue(conteudoNoiteV31.contains("@mipmap/ic_launcher"))
    }
}
