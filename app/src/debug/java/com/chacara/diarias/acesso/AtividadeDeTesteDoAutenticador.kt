package com.chacara.diarias.acesso

import androidx.fragment.app.FragmentActivity

/**
 * Só existe no build de depuração, para testes instrumentados.
 * Reproduz o tipo de Activity exigido pelo [AutenticadorDoAparelho] (FragmentActivity),
 * o mesmo da MainActivity, sem depender das telas.
 */
class AtividadeDeTesteDoAutenticador : FragmentActivity()
