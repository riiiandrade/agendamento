package com.chacara.diarias.dados.entidades

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "clientes")
data class ClienteEntidade(
    @PrimaryKey(autoGenerate = true) val id: Long,
    val nome: String,
    val telefone: String,
    val cpf: String?,
    /** Nome sem acentos e em minúsculas, usado só na busca e na ordenação. */
    val nomeParaBusca: String,
)
