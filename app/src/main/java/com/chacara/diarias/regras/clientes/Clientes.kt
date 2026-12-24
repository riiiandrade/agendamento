package com.chacara.diarias.regras.clientes

/** Coleção de primeira classe de clientes. */
class Clientes(private val itens: List<Cliente>) : Iterable<Cliente> {
    override fun iterator(): Iterator<Cliente> = itens.iterator()

    fun quantidade(): Int = itens.size

    fun buscar(id: IdDoCliente): Cliente? = itens.firstOrNull { it.ehODoId(id) }
}
