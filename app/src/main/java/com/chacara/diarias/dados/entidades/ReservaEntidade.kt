package com.chacara.diarias.dados.entidades

import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.Index
import androidx.room.PrimaryKey

@Entity(
    tableName = "reservas",
    foreignKeys = [
        ForeignKey(
            entity = ClienteEntidade::class,
            parentColumns = ["id"],
            childColumns = ["clienteId"],
            onDelete = ForeignKey.RESTRICT,
        ),
    ],
    indices = [Index("clienteId")],
)
data class ReservaEntidade(
    @PrimaryKey(autoGenerate = true) val id: Long,
    val clienteId: Long,
    val dataHoraEntrada: Long,
    val dataHoraSaida: Long,
    val valorTotalEmCentavos: Long,
    val valorRecebidoEmCentavos: Long?,
)
