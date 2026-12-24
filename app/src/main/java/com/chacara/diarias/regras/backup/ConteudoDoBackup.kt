package com.chacara.diarias.regras.backup

import com.chacara.diarias.regras.bloqueio.DatasBloqueadas
import com.chacara.diarias.regras.clientes.Clientes
import com.chacara.diarias.regras.preferencias.Configuracoes
import com.chacara.diarias.regras.reservas.Reservas

/** Tudo o que o backup guarda, já em objetos do domínio. */
class ConteudoDoBackup( // EXC-001
    val clientes: Clientes,
    val reservas: Reservas,
    val datasBloqueadas: DatasBloqueadas,
    /** Nulo em backups antigos: as configurações atuais são mantidas. */
    val configuracoes: Configuracoes?,
)
