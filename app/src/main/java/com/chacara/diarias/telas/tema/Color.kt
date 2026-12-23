package com.chacara.diarias.telas.tema

import androidx.compose.ui.graphics.Color

data class CoresDoTema(
    val fundoTela: Color,
    val superficieCartao: Color,
    val bordaSuave: Color,
    val primaria: Color,
    val primariaEscura: Color,
    val primariaSuave: Color,
    val sobrePrimaria: Color,
    val textoPrincipal: Color,
    val textoSecundario: Color,
    val reservadoFundo: Color,
    val reservadoTexto: Color,
    val bloqueadoFundo: Color,
    val bloqueadoTexto: Color,
    val livreFundo: Color,
    val livreTexto: Color,
    val pendenteFundo: Color,
    val pendenteTexto: Color,
    val semInformacaoFundo: Color,
    val semInformacaoTexto: Color,
)

val PaletaEscura = CoresDoTema(
    fundoTela = Color(0xFF0B132B),
    superficieCartao = Color(0xFF141E38),
    bordaSuave = Color(0xFF263556),
    primaria = Color(0xFF8B5CF6),
    primariaEscura = Color(0xFF6D28D9),
    primariaSuave = Color(0xFF2B2152),
    sobrePrimaria = Color(0xFFFFFFFF),
    textoPrincipal = Color(0xFFF8FAFC),
    textoSecundario = Color(0xFF94A3B8),
    reservadoFundo = Color(0xFF123528),
    reservadoTexto = Color(0xFF4ADE80),
    bloqueadoFundo = Color(0xFF3B1926),
    bloqueadoTexto = Color(0xFFF87171),
    livreFundo = Color(0xFF1D2842),
    livreTexto = Color(0xFFCBD5E1),
    pendenteFundo = Color(0xFF3A2A15),
    pendenteTexto = Color(0xFFFBBF24),
    semInformacaoFundo = Color(0xFF1F2937),
    semInformacaoTexto = Color(0xFF9CA3AF),
)
