package com.chacara.diarias.telas.configuracoes

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.RadioButton
import androidx.compose.material3.RadioButtonDefaults
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import com.chacara.diarias.estado.configuracoes.EstadoDasConfiguracoes
import com.chacara.diarias.regras.lembretes.HorasAntes
import com.chacara.diarias.regras.lembretes.NoDiaDaEntrada
import com.chacara.diarias.telas.componentes.CabecalhoDeTela
import com.chacara.diarias.telas.componentes.CartaoPadrao
import com.chacara.diarias.telas.componentes.FaixaDeErro
import com.chacara.diarias.telas.tema.CoresDoTema
import com.chacara.diarias.telas.tema.Espacamento
import com.chacara.diarias.telas.tema.TemaDoApp

data class EstiloDasConfiguracoes(
    val fundo: Color,
    val exibeDivisoresEntreSecoes: Boolean = false,
)

fun estiloDasConfiguracoes(cores: CoresDoTema): EstiloDasConfiguracoes = EstiloDasConfiguracoes(
    fundo = cores.fundoTela,
    exibeDivisoresEntreSecoes = false,
)

data class AcoesDasConfiguracoes(
    val aoSelecionarNoDiaDaEntrada: () -> Unit,
    val aoSalvarHorasAntes: (String) -> Unit,
    val aoAlternarBloqueioAoAbrir: (Boolean) -> Unit,
    val aoAtualizarValorDiaDeSemana: (String) -> Unit,
    val aoAtualizarValorFimDeSemana: (String) -> Unit,
    val aoSalvarTabelaDePrecos: () -> Unit,
    val aoExportarBackup: () -> Unit,
    val aoImportarBackup: () -> Unit = {},
    val aoCancelarImportacao: () -> Unit = {},
    val aoConfirmarImportacao: () -> Unit = {},
    val aoAtualizarMensagemWhatsApp: (String) -> Unit = {},
    val aoSalvarMensagemWhatsApp: () -> Unit = {},
)

@Composable
fun TelaDeConfiguracoes(
    estado: EstadoDasConfiguracoes,
    acoes: AcoesDasConfiguracoes,
    modifier: Modifier = Modifier,
) {
    val estilo = estiloDasConfiguracoes(TemaDoApp.cores)
    Column(
        modifier = modifier
            .fillMaxSize()
            .background(estilo.fundo)
            .imePadding(),
    ) {
        CabecalhoDeTela(titulo = "Configurações")
        Column(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .padding(Espacamento.medio),
            verticalArrangement = Arrangement.spacedBy(Espacamento.grande),
        ) {
            estado.mensagemDeFeedback?.let { mensagem ->
                FaixaDeFeedback(mensagem = mensagem)
            }
            estado.mensagemDeErro?.let { erro ->
                FaixaDeErro(mensagem = erro)
            }
            SecaoDeLembretes(
                estado = estado,
                aoSelecionarNoDiaDaEntrada = acoes.aoSelecionarNoDiaDaEntrada,
                aoSalvarHorasAntes = acoes.aoSalvarHorasAntes,
            )
            SecaoDeTabelaDePrecos(
                valorDiaDeSemana = estado.valorDiaDeSemanaTexto,
                valorFimDeSemana = estado.valorFimDeSemanaTexto,
                aoAtualizarValorDiaDeSemana = acoes.aoAtualizarValorDiaDeSemana,
                aoAtualizarValorFimDeSemana = acoes.aoAtualizarValorFimDeSemana,
                aoSalvarTabelaDePrecos = acoes.aoSalvarTabelaDePrecos,
            )
            SecaoDeAcesso(
                bloqueioAoAbrir = estado.bloqueioAoAbrir,
                aoAlternarBloqueioAoAbrir = acoes.aoAlternarBloqueioAoAbrir,
            )
            SecaoDeMensagemDoWhatsApp(
                mensagem = estado.mensagemPadraoWhatsApp,
                erro = estado.erroMensagemWhatsApp,
                aoAtualizarMensagem = acoes.aoAtualizarMensagemWhatsApp,
                aoSalvarMensagem = acoes.aoSalvarMensagemWhatsApp,
            )
            SecaoDeBackup(
                aoExportarBackup = acoes.aoExportarBackup,
                aoImportarBackup = acoes.aoImportarBackup,
            )
        }
    }

    if (estado.exibindoConfirmacaoDeImportacao) {
        DialogoDeConfirmacaoDeImportacao(
            aoCancelar = acoes.aoCancelarImportacao,
            aoConfirmar = acoes.aoConfirmarImportacao,
        )
    }
}

@Composable
private fun FaixaDeFeedback(mensagem: String) {
    val cores = TemaDoApp.cores
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .clip(TemaDoApp.formas.padrao)
            .background(cores.pagoFundo)
            .padding(horizontal = Espacamento.medio, vertical = Espacamento.pequeno),
    ) {
        Text(
            text = mensagem,
            style = MaterialTheme.typography.bodyMedium,
            color = cores.pagoTexto,
        )
    }
}

@Composable
private fun SecaoDeLembretes(
    estado: EstadoDasConfiguracoes,
    aoSelecionarNoDiaDaEntrada: () -> Unit,
    aoSalvarHorasAntes: (String) -> Unit,
) {
    val cores = TemaDoApp.cores
    var horasDigitadas by remember(estado.horasAntesTexto) {
        mutableStateOf(estado.horasAntesTexto)
    }
    Column(verticalArrangement = Arrangement.spacedBy(Espacamento.pequeno)) {
        TituloDaSecao(texto = "Lembretes")
        Row(
            verticalAlignment = Alignment.CenterVertically,
            modifier = Modifier
                .fillMaxWidth()
                .defaultMinSize(minHeight = Espacamento.alturaMinimaToque)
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
            verticalAlignment = Alignment.Bottom,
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
            CampoComRotuloAcima(
                rotulo = "Horas antes",
                valor = horasDigitadas,
                aoAlterar = { horasDigitadas = it },
                tipoDeTeclado = KeyboardType.Number,
                tagDoCampo = "campo_horas_antes",
                modifier = Modifier.weight(1f),
            )
            Spacer(modifier = Modifier.width(Espacamento.pequeno))
            OutlinedButton(
                onClick = { aoSalvarHorasAntes(horasDigitadas) },
                shape = TemaDoApp.formas.padrao,
                border = BorderStroke(1.dp, cores.bordaSuave),
                modifier = Modifier.height(Espacamento.alturaMinimaToque),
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
private fun SecaoDeTabelaDePrecos(
    valorDiaDeSemana: String,
    valorFimDeSemana: String,
    aoAtualizarValorDiaDeSemana: (String) -> Unit,
    aoAtualizarValorFimDeSemana: (String) -> Unit,
    aoSalvarTabelaDePrecos: () -> Unit,
) {
    val cores = TemaDoApp.cores
    CartaoPadrao(
        modifier = Modifier.testTag("bloco_tabela_de_precos"),
    ) {
        Column(verticalArrangement = Arrangement.spacedBy(Espacamento.medio)) {
            TituloDaSecao(texto = "Tabela de preços")
            CampoComRotuloAcima(
                rotulo = "Dia de semana (R$)",
                valor = valorDiaDeSemana,
                aoAlterar = aoAtualizarValorDiaDeSemana,
                tipoDeTeclado = KeyboardType.Decimal,
                tagDoCampo = "campo_dia_de_semana",
            )
            CampoComRotuloAcima(
                rotulo = "Fim de semana (R$)",
                valor = valorFimDeSemana,
                aoAlterar = aoAtualizarValorFimDeSemana,
                tipoDeTeclado = KeyboardType.Decimal,
                tagDoCampo = "campo_fim_de_semana",
            )
            Button(
                onClick = aoSalvarTabelaDePrecos,
                shape = TemaDoApp.formas.padrao,
                colors = ButtonDefaults.buttonColors(
                    containerColor = cores.primaria,
                    contentColor = cores.sobrePrimaria,
                ),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(Espacamento.alturaMinimaToque),
            ) {
                Text(
                    text = "Salvar preços",
                    fontWeight = FontWeight.SemiBold,
                )
            }
        }
    }
}

@Composable
private fun CampoComRotuloAcima(
    rotulo: String,
    valor: String,
    aoAlterar: (String) -> Unit,
    tipoDeTeclado: KeyboardType,
    tagDoCampo: String,
    modifier: Modifier = Modifier,
) {
    val cores = TemaDoApp.cores
    Column(
        modifier = modifier,
        verticalArrangement = Arrangement.spacedBy(Espacamento.extraPequeno),
    ) {
        Text(
            text = rotulo,
            style = MaterialTheme.typography.bodySmall,
            color = cores.textoSecundario,
        )
        OutlinedTextField(
            value = valor,
            onValueChange = aoAlterar,
            singleLine = true,
            textStyle = MaterialTheme.typography.bodyLarge.copy(
                fontWeight = FontWeight.SemiBold,
                color = cores.textoPrincipal,
            ),
            keyboardOptions = KeyboardOptions(keyboardType = tipoDeTeclado),
            shape = TemaDoApp.formas.padrao,
            colors = coresDeCampoDeConfiguracao(),
            modifier = Modifier
                .fillMaxWidth()
                .defaultMinSize(minHeight = Espacamento.alturaMinimaToque)
                .testTag(tagDoCampo),
        )
    }
}

@Composable
private fun SecaoDeAcesso(
    bloqueioAoAbrir: Boolean,
    aoAlternarBloqueioAoAbrir: (Boolean) -> Unit,
) {
    val cores = TemaDoApp.cores
    Column(verticalArrangement = Arrangement.spacedBy(Espacamento.pequeno)) {
        TituloDaSecao(texto = "Acesso")
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .defaultMinSize(minHeight = Espacamento.alturaMinimaToque),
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
                    uncheckedTrackColor = cores.superficieSecundaria,
                    uncheckedBorderColor = cores.bordaSuave,
                ),
            )
        }
    }
}

@Composable
private fun SecaoDeMensagemDoWhatsApp(
    mensagem: String,
    erro: String?,
    aoAtualizarMensagem: (String) -> Unit,
    aoSalvarMensagem: () -> Unit,
) {
    val cores = TemaDoApp.cores
    Column(verticalArrangement = Arrangement.spacedBy(Espacamento.pequeno)) {
        TituloDaSecao(texto = "Mensagem do WhatsApp")
        OutlinedTextField(
            value = mensagem,
            onValueChange = aoAtualizarMensagem,
            minLines = 3,
            maxLines = 5,
            shape = TemaDoApp.formas.padrao,
            colors = coresDeCampoDeConfiguracao(),
            modifier = Modifier.fillMaxWidth(),
        )
        Text(
            text = "Use {nome}, {entrada} e {saida} para preencher com os dados da reserva.",
            style = MaterialTheme.typography.bodySmall,
            color = cores.textoSecundario,
        )
        erro?.let { mensagemDeErro ->
            FaixaDeErro(mensagem = mensagemDeErro)
        }
        Button(
            onClick = aoSalvarMensagem,
            shape = TemaDoApp.formas.padrao,
            colors = ButtonDefaults.buttonColors(
                containerColor = cores.primaria,
                contentColor = cores.sobrePrimaria,
            ),
            modifier = Modifier
                .fillMaxWidth()
                .height(Espacamento.alturaMinimaToque),
        ) {
            Text(
                text = "Salvar mensagem",
                fontWeight = FontWeight.SemiBold,
            )
        }
    }
}

@Composable
private fun SecaoDeBackup(
    aoExportarBackup: () -> Unit,
    aoImportarBackup: () -> Unit,
) {
    val cores = TemaDoApp.cores
    Column(verticalArrangement = Arrangement.spacedBy(Espacamento.pequeno)) {
        TituloDaSecao(texto = "Backup")
        Text(
            text = "Exporte uma cópia dos dados para compartilhar ou guardar em segurança.",
            style = MaterialTheme.typography.bodySmall,
            color = cores.textoSecundario,
        )
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(Espacamento.pequeno),
        ) {
            OutlinedButton(
                onClick = aoExportarBackup,
                shape = TemaDoApp.formas.padrao,
                border = BorderStroke(1.dp, cores.bordaSuave),
                modifier = Modifier
                    .weight(1f)
                    .height(Espacamento.alturaMinimaToque),
            ) {
                Text(
                    text = "Exportar backup",
                    color = cores.primaria,
                    fontWeight = FontWeight.SemiBold,
                )
            }
            OutlinedButton(
                onClick = aoImportarBackup,
                shape = TemaDoApp.formas.padrao,
                border = BorderStroke(1.dp, cores.bordaSuave),
                modifier = Modifier
                    .weight(1f)
                    .height(Espacamento.alturaMinimaToque),
            ) {
                Text(
                    text = "Importar backup",
                    color = cores.primaria,
                    fontWeight = FontWeight.SemiBold,
                )
            }
        }
    }
}

@Composable
private fun DialogoDeConfirmacaoDeImportacao(
    aoCancelar: () -> Unit,
    aoConfirmar: () -> Unit,
) {
    val cores = TemaDoApp.cores
    AlertDialog(
        onDismissRequest = aoCancelar,
        containerColor = cores.superficieCartao,
        title = {
            Text(
                text = "Importar backup",
                color = cores.textoPrincipal,
                fontWeight = FontWeight.SemiBold,
            )
        },
        text = {
            Text(
                text = "Os clientes, os agendamentos, os pagamentos e as configurações atuais serão substituídos pelos do arquivo. Deseja continuar?",
                color = cores.textoSecundario,
            )
        },
        confirmButton = {
            Button(
                onClick = aoConfirmar,
                shape = TemaDoApp.formas.padrao,
                colors = ButtonDefaults.buttonColors(
                    containerColor = cores.primaria,
                    contentColor = cores.sobrePrimaria,
                ),
            ) {
                Text(text = "Confirmar")
            }
        },
        dismissButton = {
            TextButton(onClick = aoCancelar) {
                Text(text = "Cancelar", color = cores.textoSecundario)
            }
        },
    )
}

@Composable
private fun TituloDaSecao(texto: String) {
    Text(
        text = texto,
        style = MaterialTheme.typography.titleMedium,
        fontWeight = FontWeight.SemiBold,
        color = TemaDoApp.cores.textoPrincipal,
    )
}

@Composable
private fun coresDeCampoDeConfiguracao() = OutlinedTextFieldDefaults.colors(
    focusedTextColor = TemaDoApp.cores.textoPrincipal,
    unfocusedTextColor = TemaDoApp.cores.textoPrincipal,
    focusedContainerColor = TemaDoApp.cores.superficieSecundaria,
    unfocusedContainerColor = TemaDoApp.cores.superficieSecundaria,
    focusedBorderColor = TemaDoApp.cores.primaria,
    unfocusedBorderColor = TemaDoApp.cores.bordaSuave,
    focusedLabelColor = TemaDoApp.cores.primaria,
    unfocusedLabelColor = TemaDoApp.cores.textoSecundario,
    cursorColor = TemaDoApp.cores.primaria,
)
