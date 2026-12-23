package com.chacara.diarias.telas.acesso

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.chacara.diarias.estado.acesso.EstadoDeAcesso
import com.chacara.diarias.telas.componentes.CartaoPadrao
import com.chacara.diarias.telas.componentes.IconesDoApp
import com.chacara.diarias.telas.tema.AzulPrimario
import com.chacara.diarias.telas.tema.AzulPrimarioSuave
import com.chacara.diarias.telas.tema.FundoTela
import com.chacara.diarias.telas.tema.TextoPrincipal
import com.chacara.diarias.telas.tema.TextoSecundario

@Composable
fun TelaDeBloqueioDeAcesso(
    estado: EstadoDeAcesso,
    aoTentarNovamente: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Box(
        modifier = modifier
            .fillMaxSize()
            .background(FundoTela)
            .padding(24.dp),
        contentAlignment = Alignment.Center,
    ) {
        CartaoPadrao {
            Column(
                modifier = Modifier.fillMaxWidth(),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(12.dp),
            ) {
                Box(
                    modifier = Modifier
                        .size(64.dp)
                        .clip(CircleShape)
                        .background(AzulPrimarioSuave),
                    contentAlignment = Alignment.Center,
                ) {
                    Icon(
                        imageVector = IconesDoApp.Cadeado,
                        contentDescription = "Acesso protegido",
                        tint = AzulPrimario,
                        modifier = Modifier.size(32.dp),
                    )
                }
                Text(
                    text = "Acesso protegido",
                    style = MaterialTheme.typography.titleLarge,
                    fontWeight = FontWeight.SemiBold,
                    color = TextoPrincipal,
                )
                Text(
                    text = mensagemDeOrientacao(estado),
                    style = MaterialTheme.typography.bodyMedium,
                    color = TextoSecundario,
                    textAlign = TextAlign.Center,
                )
                Spacer(modifier = Modifier.height(8.dp))
                Button(
                    onClick = aoTentarNovamente,
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(12.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = AzulPrimario,
                        contentColor = Color.White,
                    ),
                ) {
                    Text(text = "Tentar novamente")
                }
            }
        }
    }
}

private fun mensagemDeOrientacao(estado: EstadoDeAcesso): String {
    if (estado.falhouAutenticacao) {
        return "Autenticação não concluída. Use a biometria ou senha do aparelho para continuar."
    }
    return "Use a biometria ou senha do aparelho para acessar suas reservas."
}
