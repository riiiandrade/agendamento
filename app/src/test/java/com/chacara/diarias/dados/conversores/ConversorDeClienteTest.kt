package com.chacara.diarias.dados.conversores

import com.chacara.diarias.dados.entidades.ClienteEntidade
import com.chacara.diarias.regras.clientes.Cliente
import com.chacara.diarias.regras.clientes.Cpf
import com.chacara.diarias.regras.clientes.IdDoCliente
import com.chacara.diarias.regras.clientes.Nome
import com.chacara.diarias.regras.clientes.Telefone
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test

class ConversorDeClienteTest {
    private val conversor = ConversorDeCliente()

    @Test
    fun converteClienteParaEntidadeComDigitos() {
        val cliente = Cliente(IdDoCliente(3), Nome(" Mariana Silva "), Telefone("(11) 91234-5678"), Cpf("529.982.247-25"))

        val entidade = conversor.paraEntidade(cliente)

        assertEquals(ClienteEntidade(3, "Mariana Silva", "11912345678", "52998224725", "mariana silva"), entidade)
    }

    @Test
    fun converteEntidadeSemCpfParaDominio() {
        val entidade = ClienteEntidade(7, "João", "1133334444", null, "joao")

        val dados = conversor.paraDominio(entidade).paraExibicao()

        assertEquals(7L, dados.id)
        assertEquals("João", dados.nome)
        assertEquals("(11) 3333-4444", dados.telefone)
        assertNull(dados.cpf)
    }

    @Test
    fun idNovoViraZeroNaEntidade() {
        val cliente = Cliente(IdDoCliente.NOVO, Nome("Ana"), Telefone("1133334444"), null)

        assertEquals(0L, conversor.paraEntidade(cliente).id)
    }
}
