package com.chacara.diarias.dados.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.Query
import androidx.room.Update
import com.chacara.diarias.dados.entidades.ClienteEntidade
import kotlinx.coroutines.flow.Flow

@Dao
interface ClienteDao {
    @Query("SELECT * FROM clientes WHERE nomeParaBusca LIKE '%' || :termoNormalizado || '%' ORDER BY nomeParaBusca")
    fun observarPorNome(termoNormalizado: String): Flow<List<ClienteEntidade>>

    @Query("SELECT * FROM clientes WHERE id = :id")
    suspend fun buscarPorId(id: Long): ClienteEntidade?

    @Insert
    suspend fun inserir(cliente: ClienteEntidade): Long

    @Update
    suspend fun atualizar(cliente: ClienteEntidade)

    @Query("DELETE FROM clientes WHERE id = :id")
    suspend fun excluir(id: Long)

    @Query("DELETE FROM clientes")
    suspend fun excluirTodos()
}
