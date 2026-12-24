package com.chacara.diarias.telas.tema

import android.content.res.Configuration
import android.graphics.Color
import android.os.Build
import android.util.TypedValue
import android.view.ContextThemeWrapper
import androidx.core.content.ContextCompat
import androidx.test.platform.app.InstrumentationRegistry
import com.chacara.diarias.R
import org.junit.Assert.assertEquals
import org.junit.Test

class TelaDeAberturaTemaEscuroTest {

    @Test
    fun telaDeAberturaUsaFundoClaroNoDiaEAzulMarinhoNoTemaEscuro() {
        val contextoBase = InstrumentationRegistry.getInstrumentation().targetContext

        assertEquals(Color.parseColor("#07131D"), ContextCompat.getColor(contextoBase, R.color.splash_fundo_escuro))
        assertEquals(Color.parseColor("#F5F7F9"), ContextCompat.getColor(contextoBase, R.color.splash_fundo_claro))

        val configNoite = Configuration(contextoBase.resources.configuration).apply {
            uiMode = (uiMode and Configuration.UI_MODE_NIGHT_MASK.inv()) or Configuration.UI_MODE_NIGHT_YES
        }
        val contextoNoite = ContextThemeWrapper(
            contextoBase.createConfigurationContext(configNoite),
            R.style.Theme_Agendamento,
        )

        val valorFundoNoite = TypedValue()
        contextoNoite.theme.resolveAttribute(android.R.attr.windowBackground, valorFundoNoite, true)
        assertEquals(Color.parseColor("#07131D"), valorFundoNoite.data)

        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
            val valorSplashNoite = TypedValue()
            contextoNoite.theme.resolveAttribute(android.R.attr.windowSplashScreenBackground, valorSplashNoite, true)
            assertEquals(Color.parseColor("#07131D"), valorSplashNoite.data)
        }
    }
}
