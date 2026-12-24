package com.chacara.diarias.telas.tema

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.ColorScheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.ReadOnlyComposable
import androidx.compose.runtime.staticCompositionLocalOf

private val LocalCoresDoTema = staticCompositionLocalOf { PaletaClara }
private val LocalFormasDoTema = staticCompositionLocalOf { FormasPadrao }

object TemaDoApp {
    val cores: CoresDoTema
        @Composable
        @ReadOnlyComposable
        get() = LocalCoresDoTema.current

    val formas: FormasDoTema
        @Composable
        @ReadOnlyComposable
        get() = LocalFormasDoTema.current
}

fun esquemaDeCoresDe(cores: CoresDoTema, temaEscuro: Boolean): ColorScheme {
    if (temaEscuro) {
        return darkColorScheme(
            primary = cores.primaria,
            onPrimary = cores.sobrePrimaria,
            primaryContainer = cores.primariaSuave,
            onPrimaryContainer = cores.textoPrincipal,
            secondary = cores.textoSecundario,
            onSecondary = cores.fundoTela,
            background = cores.fundoTela,
            onBackground = cores.textoPrincipal,
            surface = cores.superficieCartao,
            onSurface = cores.textoPrincipal,
            surfaceVariant = cores.superficieSecundaria,
            onSurfaceVariant = cores.textoSecundario,
            outline = cores.bordaSuave,
            error = cores.erroTexto,
            errorContainer = cores.erroFundo,
            onErrorContainer = cores.erroTexto,
        )
    }
    return lightColorScheme(
        primary = cores.primaria,
        onPrimary = cores.sobrePrimaria,
        primaryContainer = cores.primariaSuave,
        onPrimaryContainer = cores.textoPrincipal,
        secondary = cores.textoSecundario,
        onSecondary = cores.sobrePrimaria,
        background = cores.fundoTela,
        onBackground = cores.textoPrincipal,
        surface = cores.superficieCartao,
        onSurface = cores.textoPrincipal,
        surfaceVariant = cores.superficieSecundaria,
        onSurfaceVariant = cores.textoSecundario,
        outline = cores.bordaSuave,
        error = cores.erroTexto,
        errorContainer = cores.erroFundo,
        onErrorContainer = cores.erroTexto,
    )
}

@Composable
fun AgendamentoTheme(
    temaEscuro: Boolean = isSystemInDarkTheme(),
    formas: FormasDoTema = FormasPadrao,
    content: @Composable () -> Unit,
) {
    val cores = paletaPara(temaEscuro)
    CompositionLocalProvider(
        LocalCoresDoTema provides cores,
        LocalFormasDoTema provides formas,
    ) {
        MaterialTheme(
            colorScheme = esquemaDeCoresDe(cores, temaEscuro),
            shapes = FormasMaterial,
            typography = tipografiaPara(cores),
            content = content,
        )
    }
}

private fun paletaPara(temaEscuro: Boolean): CoresDoTema {
    if (temaEscuro) return PaletaEscura
    return PaletaClara
}
