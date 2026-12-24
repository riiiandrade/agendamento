package com.chacara.diarias.regras.backup

/** Confere o que só dá para ver olhando o arquivo inteiro: ids, repetições e vínculos. */
internal class ConsistenciaDoBackup(private val dados: DadosDoBackup) {
    fun exigir() {
        val idsDosClientes = IdentificadoresDoBackup(dados.clientes.map { it.id })
        val idsDasReservas = IdentificadoresDoBackup(dados.reservas.map { it.id })
        idsDosClientes.exigirValidos()
        idsDasReservas.exigirValidos()
        ItensSemRepeticao(dados.datasBloqueadas.map { it.data }).exigir()
        exigirVinculos(idsDosClientes)
    }

    private fun exigirVinculos(idsDosClientes: IdentificadoresDoBackup) =
        require(dados.reservas.all { idsDosClientes.contem(it.clienteId) }) { "Reserva sem cliente no backup." }
}
