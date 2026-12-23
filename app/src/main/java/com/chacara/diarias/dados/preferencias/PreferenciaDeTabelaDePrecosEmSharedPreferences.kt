package com.chacara.diarias.dados.preferencias

import android.content.SharedPreferences
import com.chacara.diarias.regras.preco.TabelaDePrecos
import com.chacara.diarias.regras.preferencias.PreferenciaDeTabelaDePrecos
import com.chacara.diarias.regras.valores.Valor
import kotlinx.coroutines.flow.Flow

/** Guarda os dois valores em centavos. Padrão: R$ 0,00 até o usuário configurar. */
class PreferenciaDeTabelaDePrecosEmSharedPreferences(
    private val preferencias: SharedPreferences,
    private val observador: ObservadorDePreferencia,
) : PreferenciaDeTabelaDePrecos {
    override fun observar(): Flow<TabelaDePrecos> = observador.observar(::ler)

    override suspend fun salvar(tabela: TabelaDePrecos) {
        preferencias.edit()
            .putLong(CHAVE_DIA_DE_SEMANA, tabela.valorDoDiaDeSemana().emCentavos())
            .putLong(CHAVE_FIM_DE_SEMANA, tabela.valorDoFimDeSemana().emCentavos())
            .apply()
    }

    private fun ler(): TabelaDePrecos = TabelaDePrecos(
        Valor.deCentavos(preferencias.getLong(CHAVE_DIA_DE_SEMANA, 0)),
        Valor.deCentavos(preferencias.getLong(CHAVE_FIM_DE_SEMANA, 0)),
    )

    private companion object {
        const val CHAVE_DIA_DE_SEMANA = "valor_dia_de_semana_em_centavos"
        const val CHAVE_FIM_DE_SEMANA = "valor_fim_de_semana_em_centavos"
    }
}
