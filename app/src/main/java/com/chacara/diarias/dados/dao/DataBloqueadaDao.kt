package com.chacara.diarias.dados.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import com.chacara.diarias.dados.entidades.DataBloqueadaEntidade
import kotlinx.coroutines.flow.Flow

@Dao
interface DataBloqueadaDao {
    @Query("SELECT * FROM datas_bloqueadas ORDER BY data")
    fun observarTodas(): Flow<List<DataBloqueadaEntidade>>

    @Query("SELECT * FROM datas_bloqueadas ORDER BY data")
    suspend fun listarTodas(): List<DataBloqueadaEntidade>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun bloquear(dataBloqueada: DataBloqueadaEntidade)

    @Query("DELETE FROM datas_bloqueadas WHERE data = :epochDia")
    suspend fun desbloquear(epochDia: Long)

    @Query("DELETE FROM datas_bloqueadas")
    suspend fun excluirTodas()
}
