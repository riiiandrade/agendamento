package com.chacara.diarias.regras.backup

/** Coleção de primeira classe dos ids de um tipo de item no arquivo. */
internal class IdentificadoresDoBackup(private val identificadores: List<Long>) {
    fun exigirValidos() {
        require(identificadores.all { it > 0 }) { "Identificador inválido no backup." }
        val itens = ItensSemRepeticao(identificadores)
        itens.exigir()
    }

    fun contem(identificador: Long): Boolean = identificador in identificadores
}

/** Itens que só podem aparecer uma vez no arquivo. */
internal class ItensSemRepeticao(private val itens: List<Any>) {
    fun exigir() {
        val itensDistintos = itens.toSet()
        require(itensDistintos.size == itens.size) { "Item repetido no backup." }
    }
}
