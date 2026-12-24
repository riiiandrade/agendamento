package com.chacara.diarias.telas.clientes

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import com.chacara.diarias.telas.componentes.IconesDoApp
import androidx.compose.material3.ExtendedFloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.chacara.diarias.estado.clientes.EstadoDaListaDeClientes
import com.chacara.diarias.regras.clientes.DadosDoCliente
import com.chacara.diarias.telas.componentes.CabecalhoDeTela
import com.chacara.diarias.telas.componentes.CartaoPadrao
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
            )
        },
    ) { preenchimentoInterno ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(preenchimentoInterno)
                .padding(horizontal = 16.dp),
        ) {
            CampoDeBuscaDeCliente(
                termo = estado.termoDeBusca,
                aoAtualizarBusca = aoAtualizarBusca,
                modifier = Modifier.padding(top = 12.dp, bottom = 12.dp),
            )
            ConteudoDaListaDeClientes(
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
        shape = TemaDoApp.formas.grande,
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
    clientes: List<DadosDoCliente>,
    aoSelecionarCliente: (Long) -> Unit,
) {
    if (clientes.isEmpty()) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .padding(vertical = 32.dp),
            contentAlignment = Alignment.Center,
        ) {
            Text(
                text = "Nenhum cliente encontrado.",
                style = MaterialTheme.typography.bodyMedium,
                color = TemaDoApp.cores.textoSecundario,
            )
        }
        return
    }
    LazyColumn(
        verticalArrangement = Arrangement.spacedBy(10.dp),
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

@Composable
private fun ItemDeCliente(
    cliente: DadosDoCliente,
    aoClicar: () -> Unit,
) {
    val cores = TemaDoApp.cores
    CartaoPadrao(
        modifier = Modifier.clickable(onClick = aoClicar),
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            modifier = Modifier.fillMaxWidth(),
        ) {
            Box(
                modifier = Modifier
                    .size(40.dp)
                    .clip(CircleShape)
                    .background(cores.primariaSuave),
                contentAlignment = Alignment.Center,
            ) {
                Icon(
                    imageVector = IconesDoApp.Pessoa,
                    contentDescription = null,
                    tint = cores.primaria,
                )
            }
            Spacer(modifier = Modifier.width(12.dp))
            Column {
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
}
