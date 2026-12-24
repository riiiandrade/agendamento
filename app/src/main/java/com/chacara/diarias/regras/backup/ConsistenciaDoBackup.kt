package com.chacara.diarias.regras.backup

/** Confere o que só dá para ver olhando o arquivo inteiro: ids, repetições e vínculos. */
internal class ConsistenciaDoBackup(private val dados: DadosDoBackup) {
    fun exigir() {
        val idsDosClientes = idsDosClientes(dados.clientes)
        idsDosClientes.exigirValidos()
        exigirReservas(dados.reservas, idsDosClientes)
        exigirDatas(dados.datasBloqueadas)
    }

    private fun idsDosClientes(clientes: List<ClienteDoBackup>) = IdentificadoresDoBackup(clientes.map { it.id })

    private fun exigirReservas(reservas: List<ReservaDoBackup>, idsDosClientes: IdentificadoresDoBackup) {
        val idsDasReservas = IdentificadoresDoBackup(reservas.map { it.id })
        idsDasReservas.exigirValidos()
        require(reservas.all { idsDosClientes.contem(it.clienteId) }) { "Reserva sem cliente no backup." }
    }

    private fun exigirDatas(datasBloqueadas: List<DataBloqueadaDoBackup>) {
        val datas = ItensSemRepeticao(datasBloqueadas.map { it.data })
        datas.exigir()
    }
}
