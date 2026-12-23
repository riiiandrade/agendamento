package com.chacara.diarias.dados

import androidx.room.Room
import androidx.test.core.app.ApplicationProvider

/** Cria bancos em memória para os testes. */
object BancoEmMemoria {
    fun criar(): BancoDeDados = Room.inMemoryDatabaseBuilder(
        ApplicationProvider.getApplicationContext(),
        BancoDeDados::class.java,
    ).allowMainThreadQueries().build()
}
