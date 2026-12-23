package com.chacara.diarias.telas.tema

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color

private val EsquemaDeCoresClaro = lightColorScheme(
    primary = AzulPrimario,
    onPrimary = Color.White,
    primaryContainer = AzulPrimarioSuave,
    onPrimaryContainer = AzulPrimarioEscuro,
    secondary = TextoSecundario,
    onSecondary = Color.White,
    background = FundoTela,
    onBackground = TextoPrincipal,
    surface = SuperficieCartao,
    onSurface = TextoPrincipal,
    surfaceVariant = CinzaSemInfoFundo,
    onSurfaceVariant = TextoSecundario,
    outline = BordaSuave,
    error = VermelhoBloqueadoTexto,
    errorContainer = VermelhoBloqueadoFundo,
    onErrorContainer = VermelhoBloqueadoTexto,
)

@Composable
fun AgendamentoTheme(
    content: @Composable () -> Unit,
) {
    MaterialTheme(
        colorScheme = EsquemaDeCoresClaro,
        typography = Typography,
        content = content,
    )
}
