package com.chacara.diarias.dados

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import com.chacara.diarias.dados.dao.ClienteDao
import com.chacara.diarias.dados.dao.DataBloqueadaDao
import com.chacara.diarias.dados.dao.ReservaDao
import com.chacara.diarias.dados.entidades.ClienteEntidade
import com.chacara.diarias.dados.entidades.DataBloqueadaEntidade
import com.chacara.diarias.dados.entidades.ReservaEntidade

@Database(
    entities = [ClienteEntidade::class, ReservaEntidade::class, DataBloqueadaEntidade::class],
    version = 1,
    exportSchema = false,
)
abstract class BancoDeDados : RoomDatabase() {
    abstract fun clienteDao(): ClienteDao

    abstract fun reservaDao(): ReservaDao

    abstract fun dataBloqueadaDao(): DataBloqueadaDao

    companion object {
        private const val NOME_DO_ARQUIVO = "diarias.db"

        fun criar(contexto: Context): BancoDeDados =
            Room.databaseBuilder(contexto.applicationContext, BancoDeDados::class.java, NOME_DO_ARQUIVO).build()
    }
}
