package com.chacara.diarias.telas.tema

import androidx.compose.material3.ColorScheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.ReadOnlyComposable
import androidx.compose.runtime.staticCompositionLocalOf

private val LocalCoresDoTema = staticCompositionLocalOf { PaletaEscura }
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

fun esquemaDeCoresDe(cores: CoresDoTema): ColorScheme = darkColorScheme(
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
    surfaceVariant = cores.livreFundo,
    onSurfaceVariant = cores.textoSecundario,
    outline = cores.bordaSuave,
    error = cores.bloqueadoTexto,
    errorContainer = cores.bloqueadoFundo,
    onErrorContainer = cores.bloqueadoTexto,
)

@Composable
fun AgendamentoTheme(
    cores: CoresDoTema = PaletaEscura,
    formas: FormasDoTema = FormasPadrao,
    content: @Composable () -> Unit,
) {
    CompositionLocalProvider(
        LocalCoresDoTema provides cores,
        LocalFormasDoTema provides formas,
    ) {
        MaterialTheme(
            colorScheme = esquemaDeCoresDe(cores),
            shapes = FormasMaterial,
            typography = Typography,
            content = content,
        )
    }
}
