package com.chacara.diarias.dados.entidades

import androidx.room.Entity
import androidx.room.Index
import androidx.room.PrimaryKey

@Entity(tableName = "datas_bloqueadas", indices = [Index(value = ["data"], unique = true)])
data class DataBloqueadaEntidade(
    @PrimaryKey(autoGenerate = true) val id: Long,
    /** Epoch-day. */
    val data: Long,
    val motivo: String?,
)
