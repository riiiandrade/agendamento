package com.chacara.diarias.telas.tema

import androidx.compose.ui.graphics.Color

data class CoresDoTema(
    val fundoTela: Color,
    val superficieCartao: Color,
    val superficieSecundaria: Color,
    val bordaSuave: Color,
    val primaria: Color,
    val primariaPressionada: Color,
    val primariaSuave: Color,
    val sobrePrimaria: Color,
    val textoPrincipal: Color,
    val textoSecundario: Color,
    val prata: Color,
    val bronze: Color,
    val reservadoFundo: Color,
    val reservadoTexto: Color,
    val bloqueadoFundo: Color,
    val bloqueadoTexto: Color,
    val hojeBorda: Color,
    val livreFundo: Color,
    val livreTexto: Color,
    val pagoFundo: Color,
    val pagoTexto: Color,
    val pendenteFundo: Color,
    val pendenteTexto: Color,
    val erroFundo: Color,
    val erroTexto: Color,
    val semInformacaoFundo: Color,
    val semInformacaoTexto: Color,
)

private val AzulGremio = Color(0xFF0D80BF)
private val AzulGremioClaro = Color(0xFF1599D8)
private val AzulGremioPressionadoClaro = Color(0xFF0A6A9F)
private val BrancoPuro = Color(0xFFFFFFFF)
private val DouradoGremio = Color(0xFFF8C300)
private val PrataGremio = Color(0xFFABAAAA)
private val BronzeGremio = Color(0xFF93754F)

val PaletaClara = CoresDoTema(
    fundoTela = Color(0xFFF5F7F9),
    superficieCartao = BrancoPuro,
    superficieSecundaria = Color(0xFFEEF2F5),
    bordaSuave = Color(0xFFDCE3E8),
    primaria = AzulGremio,
    primariaPressionada = AzulGremioPressionadoClaro,
    primariaSuave = Color(0xFFDDF2FC),
    sobrePrimaria = BrancoPuro,
    textoPrincipal = Color(0xFF17212B),
    textoSecundario = Color(0xFF667482),
    prata = PrataGremio,
    bronze = BronzeGremio,
    reservadoFundo = Color(0xFFDDF2FC),
    reservadoTexto = Color(0xFF095B8A),
    bloqueadoFundo = Color(0xFFFEE4E2),
    bloqueadoTexto = Color(0xFFD92D20),
    hojeBorda = DouradoGremio,
    livreFundo = Color(0xFFEEF2F5),
    livreTexto = Color(0xFF17212B),
    pagoFundo = Color(0xFFDCFCE7),
    pagoTexto = Color(0xFF15803D),
    pendenteFundo = Color(0xFFFEF6D6),
    pendenteTexto = Color(0xFF8A6800),
    erroFundo = Color(0xFFFEE2E2),
    erroTexto = Color(0xFFC62828),
    semInformacaoFundo = Color(0xFFEEF2F5),
    semInformacaoTexto = Color(0xFF667482),
)

val PaletaEscura = CoresDoTema(
    fundoTela = Color(0xFF07131D),
    superficieCartao = Color(0xFF101F2B),
    superficieSecundaria = Color(0xFF172A38),
    bordaSuave = Color(0xFF2A3D4B),
    primaria = AzulGremio,
    primariaPressionada = AzulGremioClaro,
    primariaSuave = Color(0xFF123D56),
    sobrePrimaria = BrancoPuro,
    textoPrincipal = BrancoPuro,
    textoSecundario = PrataGremio,
    prata = PrataGremio,
    bronze = BronzeGremio,
    reservadoFundo = Color(0xFF123D56),
    reservadoTexto = Color(0xFF7DD3FC),
    bloqueadoFundo = Color(0xFF3B1618),
    bloqueadoTexto = Color(0xFFF04438),
    hojeBorda = DouradoGremio,
    livreFundo = Color(0xFF172A38),
    livreTexto = BrancoPuro,
    pagoFundo = Color(0xFF123528),
    pagoTexto = Color(0xFF4ADE80),
    pendenteFundo = Color(0xFF3A2F08),
    pendenteTexto = DouradoGremio,
    erroFundo = Color(0xFF3B1926),
    erroTexto = Color(0xFFF87171),
    semInformacaoFundo = Color(0xFF172A38),
    semInformacaoTexto = PrataGremio,
)
