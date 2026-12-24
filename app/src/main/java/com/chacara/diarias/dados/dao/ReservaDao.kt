package com.chacara.diarias.dados.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.Query
import androidx.room.Update
import com.chacara.diarias.dados.entidades.ReservaEntidade
import kotlinx.coroutines.flow.Flow

@Dao
interface ReservaDao {
    @Query("SELECT * FROM reservas ORDER BY dataHoraEntrada")
    fun observarTodas(): Flow<List<ReservaEntidade>>

    @Query("SELECT * FROM reservas WHERE clienteId = :clienteId ORDER BY dataHoraEntrada")
    fun observarDoCliente(clienteId: Long): Flow<List<ReservaEntidade>>

    @Query("SELECT * FROM reservas ORDER BY dataHoraEntrada")
    suspend fun listarTodas(): List<ReservaEntidade>

    @Query("SELECT * FROM reservas WHERE id = :id")
    suspend fun buscarPorId(id: Long): ReservaEntidade?

    @Insert
    suspend fun inserir(reserva: ReservaEntidade): Long

    @Update
    suspend fun atualizar(reserva: ReservaEntidade)

    @Query("DELETE FROM reservas WHERE id = :id")
    suspend fun excluir(id: Long)

    @Query("DELETE FROM reservas")
    suspend fun excluirTodas()
}
