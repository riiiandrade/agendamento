package com.chacara.diarias.regras.backup

import com.chacara.diarias.regras.pagamento.StatusDePagamento
import kotlinx.serialization.Serializable

/** Classes somente de transporte do arquivo de backup. */
@Serializable
internal data class DadosDoBackup(
    val versao: Int,
    val geradoEm: String,
    val clientes: List<ClienteDoBackup>,
    val reservas: List<ReservaDoBackup>,
    val datasBloqueadas: List<DataBloqueadaDoBackup>,
    /** Ausente nos backups gerados antes de as configurações entrarem no arquivo. */
    val configuracoes: ConfiguracoesDoBackup? = null,
)

@Serializable
internal data class ClienteDoBackup(
    val id: Long,
    val nome: String,
    val telefone: String,
    val cpf: String?,
)

@Serializable
internal data class ReservaDoBackup(
    val id: Long,
    val clienteId: Long,
    val entrada: String,
    val saida: String,
    val valorTotalEmCentavos: Long,
    val valorRecebidoEmCentavos: Long?,
    /** Informativo: na leitura, o status é sempre recalculado a partir dos valores. */
    val statusDePagamento: StatusDePagamento? = null,
)

@Serializable
internal data class DataBloqueadaDoBackup(
    val data: String,
    val motivo: String?,
)

@Serializable
internal data class ConfiguracoesDoBackup(
    val antecedenciaDoLembreteEmHoras: Int,
    val bloqueioAoAbrir: Boolean,
    val valorDiaDeSemanaEmCentavos: Long,
    val valorFimDeSemanaEmCentavos: Long,
)
