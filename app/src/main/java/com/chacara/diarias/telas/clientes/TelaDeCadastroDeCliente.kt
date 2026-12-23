package com.chacara.diarias.telas.clientes

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import com.chacara.diarias.estado.clientes.EstadoDoCadastroDeCliente
import com.chacara.diarias.regras.clientes.IdDoCliente
import com.chacara.diarias.telas.componentes.CabecalhoDeTela
import com.chacara.diarias.telas.componentes.CartaoPadrao
import com.chacara.diarias.telas.componentes.FaixaDeErro
import com.chacara.diarias.telas.componentes.IconesDoApp
import com.chacara.diarias.telas.tema.TemaDoApp

@Composable
fun TelaDeCadastroDeCliente(
    estado: EstadoDoCadastroDeCliente,
    aoAtualizarNome: (String) -> Unit,
    aoAtualizarTelefone: (String) -> Unit,
    aoAtualizarCpf: (String) -> Unit,
    aoSalvar: () -> Unit,
    aoCancelar: () -> Unit,
    aoSolicitarExclusao: () -> Unit = {},
    aoCancelarExclusao: () -> Unit = {},
    aoConfirmarExclusao: () -> Unit = {},
    modifier: Modifier = Modifier,
) {
    val cores = TemaDoApp.cores
    Column(
        modifier = modifier
            .fillMaxSize()
            .background(cores.fundoTela),
    ) {
        CabecalhoDeTela(
            titulo = tituloDaTela(estado.idEmEdicao),
            aoVoltar = aoCancelar,
        )
        Column(
            modifier = Modifier
                .weight(1f)
                .verticalScroll(rememberScrollState())
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            CartaoDeDadosDoCliente(
                estado = estado,
                aoAtualizarNome = aoAtualizarNome,
                aoAtualizarTelefone = aoAtualizarTelefone,
                aoAtualizarCpf = aoAtualizarCpf,
            )
            estado.mensagemDeErro?.let { erro ->
                FaixaDeErro(mensagem = erro)
            }
            if (estado.idEmEdicao != IdDoCliente.NOVO) {
                BotaoDeExcluirCliente(aoClicar = aoSolicitarExclusao)
            }
        }
        BarraDeBotoesDoCadastro(
            aoCancelar = aoCancelar,
            aoSalvar = aoSalvar,
        )
    }

    if (estado.exibindoConfirmacaoDeExclusao) {
        DialogoDeConfirmacaoDeExclusao(
            aoCancelar = aoCancelarExclusao,
            aoConfirmar = aoConfirmarExclusao,
        )
    }
}

@Composable
private fun CartaoDeDadosDoCliente(
    estado: EstadoDoCadastroDeCliente,
    aoAtualizarNome: (String) -> Unit,
    aoAtualizarTelefone: (String) -> Unit,
    aoAtualizarCpf: (String) -> Unit,
) {
    CartaoPadrao {
        CampoDoFormulario(
            rotulo = "Nome",
            valor = estado.nome,
            aoAlterar = aoAtualizarNome,
            tipoDeTeclado = KeyboardType.Text,
        )
        Spacer(modifier = Modifier.height(12.dp))
        CampoDoFormulario(
            rotulo = "Telefone",
            valor = estado.telefone,
            aoAlterar = aoAtualizarTelefone,
            tipoDeTeclado = KeyboardType.Phone,
        )
        Spacer(modifier = Modifier.height(12.dp))
        CampoDoFormulario(
            rotulo = "CPF (opcional)",
            valor = estado.cpf,
            aoAlterar = aoAtualizarCpf,
            tipoDeTeclado = KeyboardType.Number,
        )
    }
}

@Composable
private fun CampoDoFormulario(
    rotulo: String,
    valor: String,
    aoAlterar: (String) -> Unit,
    tipoDeTeclado: KeyboardType,
) {
    val cores = TemaDoApp.cores
    OutlinedTextField(
        value = valor,
        onValueChange = aoAlterar,
        label = { Text(text = rotulo) },
        singleLine = true,
        keyboardOptions = KeyboardOptions(keyboardType = tipoDeTeclado),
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
}

@Composable
private fun BotaoDeExcluirCliente(aoClicar: () -> Unit) {
    val cores = TemaDoApp.cores
    OutlinedButton(
        onClick = aoClicar,
        shape = TemaDoApp.formas.media,
        border = BorderStroke(1.dp, cores.bloqueadoTexto),
        colors = ButtonDefaults.outlinedButtonColors(contentColor = cores.bloqueadoTexto),
        modifier = Modifier
            .fillMaxWidth()
            .height(48.dp),
    ) {
        Icon(
            imageVector = IconesDoApp.Excluir,
            contentDescription = null,
            modifier = Modifier.size(18.dp),
        )
        Spacer(modifier = Modifier.width(8.dp))
        Text(
            text = "Excluir cliente",
            fontWeight = FontWeight.Medium,
        )
    }
}

@Composable
private fun DialogoDeConfirmacaoDeExclusao(
    aoCancelar: () -> Unit,
    aoConfirmar: () -> Unit,
) {
    val cores = TemaDoApp.cores
    AlertDialog(
        onDismissRequest = aoCancelar,
        containerColor = cores.superficieCartao,
        title = {
            Text(
                text = "Excluir cliente",
                color = cores.textoPrincipal,
                fontWeight = FontWeight.SemiBold,
            )
        },
        text = {
            Text(
                text = "Tem certeza que deseja excluir este cliente?",
                color = cores.textoSecundario,
            )
        },
        confirmButton = {
            Button(
                onClick = aoConfirmar,
                shape = TemaDoApp.formas.media,
                colors = ButtonDefaults.buttonColors(
                    containerColor = cores.bloqueadoTexto,
                    contentColor = cores.sobrePrimaria,
                ),
            ) {
                Text(text = "Excluir")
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
private fun BarraDeBotoesDoCadastro(
    aoCancelar: () -> Unit,
    aoSalvar: () -> Unit,
) {
    val cores = TemaDoApp.cores
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .background(cores.superficieCartao)
            .padding(horizontal = 16.dp, vertical = 12.dp),
        horizontalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        OutlinedButton(
            onClick = aoCancelar,
            shape = TemaDoApp.formas.media,
            border = BorderStroke(1.dp, cores.bordaSuave),
            modifier = Modifier
                .weight(1f)
                .height(48.dp),
        ) {
            Text(
                text = "Cancelar",
                color = cores.textoPrincipal,
                fontWeight = FontWeight.Medium,
            )
        }
        Button(
            onClick = aoSalvar,
            shape = TemaDoApp.formas.media,
            colors = ButtonDefaults.buttonColors(
                containerColor = cores.primaria,
                contentColor = cores.sobrePrimaria,
            ),
            modifier = Modifier
                .weight(1f)
                .height(48.dp),
        ) {
            Text(
                text = "Salvar",
                fontWeight = FontWeight.SemiBold,
            )
        }
    }
}

private fun tituloDaTela(idEmEdicao: IdDoCliente): String {
    if (idEmEdicao == IdDoCliente.NOVO) return "Novo cliente"
    return "Editar cliente"
}
