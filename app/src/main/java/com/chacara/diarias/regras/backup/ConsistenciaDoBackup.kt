package com.chacara.diarias.regras.backup

/** Confere o que só dá para ver olhando o arquivo inteiro: ids, repetições e vínculos. */
internal class ConsistenciaDoBackup(private val dados: DadosDoBackup) {
    fun exigir() {
        val idsDosClientes = dados.clientes.map { it.id }
        exigirIdsValidos(idsDosClientes)
        exigirIdsValidos(dados.reservas.map { it.id })
        exigirSemRepeticao(dados.datasBloqueadas.map { it.data })
        exigirVinculos(idsDosClientes.toSet())
    }

    private fun exigirIdsValidos(ids: List<Long>) {
        require(ids.all { it > 0 }) { "Identificador inválido no backup." }
        exigirSemRepeticao(ids)
    }

    private fun exigirSemRepeticao(itens: List<Any>) =
        require(itens.toSet().size == itens.size) { "Item repetido no backup." }

    private fun exigirVinculos(idsDosClientes: Set<Long>) =
        require(dados.reservas.all { it.clienteId in idsDosClientes }) { "Reserva sem cliente no backup." }
}
