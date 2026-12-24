package com.chacara.diarias.telas.clientes

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.ExtendedFloatingActionButton
import androidx.compose.material3.FloatingActionButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.chacara.diarias.estado.clientes.EstadoDaListaDeClientes
import com.chacara.diarias.regras.clientes.DadosDoCliente
import com.chacara.diarias.telas.componentes.CabecalhoDeTela
import com.chacara.diarias.telas.componentes.CartaoPadrao
import com.chacara.diarias.telas.componentes.IconesDoApp
import com.chacara.diarias.telas.tema.Espacamento
import com.chacara.diarias.telas.tema.TemaDoApp

@Composable
fun TelaDeListaDeClientes(
    estado: EstadoDaListaDeClientes,
    aoAtualizarBusca: (String) -> Unit,
    aoSelecionarCliente: (Long) -> Unit,
    aoNovoCliente: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val cores = TemaDoApp.cores
    Scaffold(
        modifier = modifier.fillMaxSize(),
        containerColor = cores.fundoTela,
        topBar = { CabecalhoDeTela(titulo = "Clientes") },
        floatingActionButton = {
            ExtendedFloatingActionButton(
                onClick = aoNovoCliente,
                icon = { Icon(imageVector = IconesDoApp.Adicionar, contentDescription = null) },
                text = { Text(text = "Novo cliente") },
                containerColor = cores.primaria,
                contentColor = cores.sobrePrimaria,
                shape = TemaDoApp.formas.padrao,
                elevation = FloatingActionButtonDefaults.elevation(
                    defaultElevation = 0.dp,
                    pressedElevation = 0.dp,
                    focusedElevation = 0.dp,
                    hoveredElevation = 0.dp,
                ),
            )
        },
    ) { preenchimentoInterno ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(preenchimentoInterno)
                .padding(horizontal = Espacamento.medio),
        ) {
            CampoDeBuscaDeCliente(
                termo = estado.termoDeBusca,
                aoAtualizarBusca = aoAtualizarBusca,
                modifier = Modifier.padding(vertical = Espacamento.medio),
            )
            ConteudoDaListaDeClientes(
                termoDeBusca = estado.termoDeBusca,
                clientes = estado.clientes,
                aoSelecionarCliente = aoSelecionarCliente,
            )
        }
    }
}

@Composable
private fun CampoDeBuscaDeCliente(
    termo: String,
    aoAtualizarBusca: (String) -> Unit,
    modifier: Modifier = Modifier,
) {
    val cores = TemaDoApp.cores
    OutlinedTextField(
        value = termo,
        onValueChange = aoAtualizarBusca,
        placeholder = { Text(text = "Buscar cliente por nome...") },
        leadingIcon = {
            Icon(
                imageVector = IconesDoApp.Busca,
                contentDescription = "Buscar",
                tint = cores.textoSecundario,
            )
        },
        singleLine = true,
        shape = TemaDoApp.formas.padrao,
        colors = OutlinedTextFieldDefaults.colors(
            focusedTextColor = cores.textoPrincipal,
            unfocusedTextColor = cores.textoPrincipal,
            focusedContainerColor = cores.superficieSecundaria,
            unfocusedContainerColor = cores.superficieSecundaria,
            focusedBorderColor = cores.primaria,
            unfocusedBorderColor = cores.bordaSuave,
            focusedPlaceholderColor = cores.textoSecundario,
            unfocusedPlaceholderColor = cores.textoSecundario,
            cursorColor = cores.primaria,
        ),
        modifier = modifier.fillMaxWidth(),
    )
}

@Composable
private fun ConteudoDaListaDeClientes(
    termoDeBusca: String,
    clientes: List<DadosDoCliente>,
    aoSelecionarCliente: (Long) -> Unit,
) {
    if (clientes.isEmpty()) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .padding(vertical = Espacamento.grande),
            contentAlignment = Alignment.Center,
        ) {
            Text(
                text = mensagemDeListaVazia(termoDeBusca),
                style = MaterialTheme.typography.bodyMedium,
                color = TemaDoApp.cores.textoSecundario,
            )
        }
        return
    }
    LazyColumn(
        verticalArrangement = Arrangement.spacedBy(Espacamento.pequeno),
        contentPadding = PaddingValues(bottom = 88.dp),
    ) {
        items(items = clientes, key = { it.id }) { cliente ->
            ItemDeCliente(
                cliente = cliente,
                aoClicar = { aoSelecionarCliente(cliente.id) },
            )
        }
    }
}

private fun mensagemDeListaVazia(termoDeBusca: String): String {
    if (termoDeBusca.isNotBlank()) return "Nenhum cliente encontrado para a busca."
    return "Nenhum cliente cadastrado. Toque em Novo cliente para cadastrar."
}

@Composable
private fun ItemDeCliente(
    cliente: DadosDoCliente,
    aoClicar: () -> Unit,
) {
    val cores = TemaDoApp.cores
    CartaoPadrao(
        modifier = Modifier
            .defaultMinSize(minHeight = Espacamento.alturaMinimaToque)
            .clickable(onClick = aoClicar),
    ) {
        Column(verticalArrangement = Arrangement.spacedBy(Espacamento.extraPequeno)) {
            Text(
                text = cliente.nome,
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.SemiBold,
                color = cores.textoPrincipal,
            )
            Text(
                text = cliente.telefone,
                style = MaterialTheme.typography.bodyMedium,
                color = cores.textoSecundario,
            )
        }
    }
}
