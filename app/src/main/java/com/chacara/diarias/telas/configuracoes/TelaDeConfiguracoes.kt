package com.chacara.diarias.telas.configuracoes

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import com.chacara.diarias.telas.componentes.IconesDoApp
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.RadioButton
import androidx.compose.material3.RadioButtonDefaults
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import com.chacara.diarias.estado.configuracoes.EstadoDasConfiguracoes
import com.chacara.diarias.regras.lembretes.HorasAntes
import com.chacara.diarias.regras.lembretes.NoDiaDaEntrada
import com.chacara.diarias.telas.componentes.CabecalhoDeTela
import com.chacara.diarias.telas.componentes.CartaoPadrao
import com.chacara.diarias.telas.componentes.FaixaDeErro
import com.chacara.diarias.telas.tema.TemaDoApp

data class AcoesDasConfiguracoes(
    val aoSelecionarNoDiaDaEntrada: () -> Unit,
    val aoSalvarHorasAntes: (String) -> Unit,
    val aoAlternarBloqueioAoAbrir: (Boolean) -> Unit,
    val aoAtualizarValorDiaDeSemana: (String) -> Unit,
    val aoAtualizarValorFimDeSemana: (String) -> Unit,
    val aoSalvarTabelaDePrecos: () -> Unit,
    val aoExportarBackup: () -> Unit,
)

@Composable
fun TelaDeConfiguracoes(
    estado: EstadoDasConfiguracoes,
    acoes: AcoesDasConfiguracoes,
    modifier: Modifier = Modifier,
) {
    Column(
        modifier = modifier
            .fillMaxSize()
            .background(TemaDoApp.cores.fundoTela),
    ) {
        CabecalhoDeTela(titulo = "Configurações")
        Column(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            estado.mensagemDeFeedback?.let { mensagem ->
                FaixaDeFeedback(mensagem = mensagem)
            }
            estado.mensagemDeErro?.let { erro ->
                FaixaDeErro(mensagem = erro)
            }
            CartaoDeLembretes(
                estado = estado,
                aoSelecionarNoDiaDaEntrada = acoes.aoSelecionarNoDiaDaEntrada,
                aoSalvarHorasAntes = acoes.aoSalvarHorasAntes,
            )
            CartaoDeTabelaDePrecos(
                valorDiaDeSemana = estado.valorDiaDeSemanaTexto,
                valorFimDeSemana = estado.valorFimDeSemanaTexto,
                aoAtualizarValorDiaDeSemana = acoes.aoAtualizarValorDiaDeSemana,
                aoAtualizarValorFimDeSemana = acoes.aoAtualizarValorFimDeSemana,
                aoSalvarTabelaDePrecos = acoes.aoSalvarTabelaDePrecos,
            )
            CartaoDeAcesso(
                bloqueioAoAbrir = estado.bloqueioAoAbrir,
                aoAlternarBloqueioAoAbrir = acoes.aoAlternarBloqueioAoAbrir,
            )
            CartaoDeBackup(aoExportarBackup = acoes.aoExportarBackup)
        }
    }
}

@Composable
private fun FaixaDeFeedback(mensagem: String) {
    val cores = TemaDoApp.cores
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .clip(TemaDoApp.formas.media)
            .background(cores.reservadoFundo)
            .padding(horizontal = 12.dp, vertical = 10.dp),
    ) {
        Text(
            text = mensagem,
            style = MaterialTheme.typography.bodyMedium,
            color = cores.reservadoTexto,
        )
    }
}

@Composable
private fun CartaoDeLembretes(
    estado: EstadoDasConfiguracoes,
    aoSelecionarNoDiaDaEntrada: () -> Unit,
    aoSalvarHorasAntes: (String) -> Unit,
) {
    val cores = TemaDoApp.cores
    var horasDigitadas by remember(estado.horasAntesTexto) {
        mutableStateOf(estado.horasAntesTexto)
    }
    CartaoPadrao {
        TituloDaSecao(texto = "Lembretes")
        Row(
            verticalAlignment = Alignment.CenterVertically,
            modifier = Modifier
                .fillMaxWidth()
                .clickable(onClick = aoSelecionarNoDiaDaEntrada),
        ) {
            RadioButton(
                selected = estado.antecedencia is NoDiaDaEntrada,
                onClick = aoSelecionarNoDiaDaEntrada,
                colors = RadioButtonDefaults.colors(
                    selectedColor = cores.primaria,
                    unselectedColor = cores.textoSecundario,
                ),
            )
            Text(
                text = "No dia da entrada",
                style = MaterialTheme.typography.bodyMedium,
                color = cores.textoPrincipal,
            )
        }
        Row(
            verticalAlignment = Alignment.CenterVertically,
            modifier = Modifier.fillMaxWidth(),
        ) {
            RadioButton(
                selected = estado.antecedencia is HorasAntes,
                onClick = { aoSalvarHorasAntes(horasDigitadas) },
                colors = RadioButtonDefaults.colors(
                    selectedColor = cores.primaria,
                    unselectedColor = cores.textoSecundario,
                ),
            )
            OutlinedTextField(
                value = horasDigitadas,
                onValueChange = { horasDigitadas = it },
                label = { Text(text = "Horas antes") },
                singleLine = true,
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                shape = TemaDoApp.formas.media,
                colors = OutlinedTextFieldDefaults.colors(
                    focusedTextColor = cores.textoPrincipal,
                    unfocusedTextColor = cores.textoPrincipal,
                    focusedBorderColor = cores.primaria,
                    unfocusedBorderColor = cores.bordaSuave,
                    focusedLabelColor = cores.primaria,
                    unfocusedLabelColor = cores.textoSecundario,
                    cursorColor = cores.primaria,
                ),
                modifier = Modifier.weight(1f),
            )
            Spacer(modifier = Modifier.width(8.dp))
            OutlinedButton(
                onClick = { aoSalvarHorasAntes(horasDigitadas) },
                shape = TemaDoApp.formas.media,
                border = BorderStroke(1.dp, cores.bordaSuave),
            ) {
                Text(
                    text = "Aplicar",
                    color = cores.primaria,
                    fontWeight = FontWeight.Medium,
                )
            }
        }
    }
}

@Composable
private fun CartaoDeTabelaDePrecos(
    valorDiaDeSemana: String,
    valorFimDeSemana: String,
    aoAtualizarValorDiaDeSemana: (String) -> Unit,
    aoAtualizarValorFimDeSemana: (String) -> Unit,
    aoSalvarTabelaDePrecos: () -> Unit,
) {
    val cores = TemaDoApp.cores
    CartaoPadrao {
        TituloDaSecao(texto = "Tabela de preços")
        OutlinedTextField(
            value = valorDiaDeSemana,
            onValueChange = aoAtualizarValorDiaDeSemana,
            label = { Text(text = "Dia de semana (R$)") },
            singleLine = true,
            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
            shape = TemaDoApp.formas.media,
            colors = OutlinedTextFieldDefaults.colors(
                focusedTextColor = cores.textoPrincipal,
                unfocusedTextColor = cores.textoPrincipal,
                focusedBorderColor = cores.primaria,
                unfocusedBorderColor = cores.bordaSuave,
                focusedLabelColor = cores.primaria,
                unfocusedLabelColor = cores.textoSecundario,
                cursorColor = cores.primaria,
            ),
            modifier = Modifier.fillMaxWidth(),
        )
        Spacer(modifier = Modifier.height(10.dp))
        OutlinedTextField(
            value = valorFimDeSemana,
            onValueChange = aoAtualizarValorFimDeSemana,
            label = { Text(text = "Fim de semana (R$)") },
            singleLine = true,
            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
            shape = TemaDoApp.formas.media,
            colors = OutlinedTextFieldDefaults.colors(
                focusedTextColor = cores.textoPrincipal,
                unfocusedTextColor = cores.textoPrincipal,
                focusedBorderColor = cores.primaria,
                unfocusedBorderColor = cores.bordaSuave,
                focusedLabelColor = cores.primaria,
                unfocusedLabelColor = cores.textoSecundario,
                cursorColor = cores.primaria,
            ),
            modifier = Modifier.fillMaxWidth(),
        )
        Spacer(modifier = Modifier.height(12.dp))
        Button(
            onClick = aoSalvarTabelaDePrecos,
            shape = TemaDoApp.formas.media,
            colors = ButtonDefaults.buttonColors(
                containerColor = cores.primaria,
                contentColor = cores.sobrePrimaria,
            ),
            modifier = Modifier
                .fillMaxWidth()
                .height(46.dp),
        ) {
            Text(
                text = "Salvar preços",
                fontWeight = FontWeight.SemiBold,
            )
        }
    }
}

@Composable
private fun CartaoDeAcesso(
    bloqueioAoAbrir: Boolean,
    aoAlternarBloqueioAoAbrir: (Boolean) -> Unit,
) {
    val cores = TemaDoApp.cores
    CartaoPadrao {
        TituloDaSecao(texto = "Acesso")
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Text(
                text = "Bloqueio ao abrir o app",
                style = MaterialTheme.typography.bodyMedium,
                color = cores.textoPrincipal,
            )
            Switch(
                checked = bloqueioAoAbrir,
                onCheckedChange = aoAlternarBloqueioAoAbrir,
                colors = SwitchDefaults.colors(
                    checkedThumbColor = cores.sobrePrimaria,
                    checkedTrackColor = cores.primaria,
                    uncheckedThumbColor = cores.textoSecundario,
                    uncheckedTrackColor = cores.livreFundo,
                    uncheckedBorderColor = cores.bordaSuave,
                ),
            )
        }
    }
}

@Composable
private fun CartaoDeBackup(aoExportarBackup: () -> Unit) {
    val cores = TemaDoApp.cores
    CartaoPadrao {
        TituloDaSecao(texto = "Backup")
        Text(
            text = "Exporte uma cópia dos dados para compartilhar ou guardar em segurança.",
            style = MaterialTheme.typography.bodySmall,
            color = cores.textoSecundario,
        )
        Spacer(modifier = Modifier.height(12.dp))
        OutlinedButton(
            onClick = aoExportarBackup,
            shape = TemaDoApp.formas.media,
            border = BorderStroke(1.dp, cores.bordaSuave),
            modifier = Modifier
                .fillMaxWidth()
                .height(46.dp),
        ) {
            Icon(
                imageVector = IconesDoApp.Compartilhar,
                contentDescription = null,
                tint = cores.primaria,
            )
            Spacer(modifier = Modifier.width(8.dp))
            Text(
                text = "Exportar backup",
                color = cores.primaria,
                fontWeight = FontWeight.SemiBold,
            )
        }
    }
}

@Composable
private fun TituloDaSecao(texto: String) {
    Text(
        text = texto,
        style = MaterialTheme.typography.titleMedium,
        fontWeight = FontWeight.SemiBold,
        color = TemaDoApp.cores.textoPrincipal,
        modifier = Modifier.padding(bottom = 8.dp),
    )
}
