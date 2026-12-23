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
import androidx.compose.foundation.shape.RoundedCornerShape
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
import com.chacara.diarias.telas.tema.AzulPrimario
import com.chacara.diarias.telas.tema.AzulPrimarioSuave
import com.chacara.diarias.telas.tema.BordaSuave
import com.chacara.diarias.telas.tema.FundoTela
import com.chacara.diarias.telas.tema.SuperficieCartao
import com.chacara.diarias.telas.tema.TextoPrincipal
import com.chacara.diarias.telas.tema.TextoSecundario

@Composable
fun TelaDeListaDeClientes(
    estado: EstadoDaListaDeClientes,
    aoAtualizarBusca: (String) -> Unit,
    aoSelecionarCliente: (Long) -> Unit,
    aoNovoCliente: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Scaffold(
        modifier = modifier.fillMaxSize(),
        containerColor = FundoTela,
        topBar = { CabecalhoDeTela(titulo = "Clientes") },
        floatingActionButton = {
            ExtendedFloatingActionButton(
                onClick = aoNovoCliente,
                icon = { Icon(imageVector = IconesDoApp.Adicionar, contentDescription = null) },
                text = { Text(text = "Novo cliente") },
                containerColor = AzulPrimario,
                contentColor = SuperficieCartao,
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
    OutlinedTextField(
        value = termo,
        onValueChange = aoAtualizarBusca,
        placeholder = { Text(text = "Buscar cliente por nome...") },
        leadingIcon = {
            Icon(
                imageVector = IconesDoApp.Busca,
                contentDescription = "Buscar",
                tint = TextoSecundario,
            )
        },
        singleLine = true,
        shape = RoundedCornerShape(12.dp),
        colors = OutlinedTextFieldDefaults.colors(
            focusedContainerColor = SuperficieCartao,
            unfocusedContainerColor = SuperficieCartao,
            focusedBorderColor = AzulPrimario,
            unfocusedBorderColor = BordaSuave,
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
                color = TextoSecundario,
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
                    .background(AzulPrimarioSuave),
                contentAlignment = Alignment.Center,
            ) {
                Icon(
                    imageVector = IconesDoApp.Pessoa,
                    contentDescription = null,
                    tint = AzulPrimario,
                )
            }
            Spacer(modifier = Modifier.width(12.dp))
            Column {
                Text(
                    text = cliente.nome,
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.SemiBold,
                    color = TextoPrincipal,
                )
                Text(
                    text = cliente.telefone,
                    style = MaterialTheme.typography.bodyMedium,
                    color = TextoSecundario,
                )
            }
        }
    }
}
