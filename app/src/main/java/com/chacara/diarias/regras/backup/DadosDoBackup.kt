package com.chacara.diarias.regras.backup

import com.chacara.diarias.regras.pagamento.StatusDePagamento
import kotlinx.serialization.Serializable

/** Classes somente de transporte do arquivo de backup. */
@Serializable
internal data class DadosDoBackup( // EXC-002
    val versao: Int,
    val geradoEm: String,
    val clientes: List<ClienteDoBackup>,
    val reservas: List<ReservaDoBackup>,
    val datasBloqueadas: List<DataBloqueadaDoBackup>,
    /** Ausente nos backups gerados antes de as configurações entrarem no arquivo. */
    val configuracoes: ConfiguracoesDoBackup? = null,
)

@Serializable
internal data class ClienteDoBackup( // EXC-003
    val id: Long,
    val nome: String,
    val telefone: String,
    val cpf: String?,
)

@Serializable
internal data class ReservaDoBackup( // EXC-004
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
internal data class DataBloqueadaDoBackup( // EXC-005
    val data: String,
    val motivo: String?,
)

@Serializable
internal data class ConfiguracoesDoBackup( // EXC-006
    val antecedenciaDoLembreteEmHoras: Int,
    val bloqueioAoAbrir: Boolean,
    val valorDiaDeSemanaEmCentavos: Long,
    val valorFimDeSemanaEmCentavos: Long,
)
