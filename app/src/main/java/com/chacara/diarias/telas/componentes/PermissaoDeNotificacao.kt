package com.chacara.diarias.telas.componentes

import android.Manifest
import android.content.pm.PackageManager
import android.os.Build
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.ui.platform.LocalContext
import androidx.core.content.ContextCompat

/**
 * Solicita a permissão POST_NOTIFICATIONS em tempo de execução (API 33+).
 * Sem a permissão, o lembrete não aparece, mas o app continua funcionando normalmente.
 */
@Composable
fun SolicitadorDePermissaoDeNotificacao() {
    if (Build.VERSION.SDK_INT < Build.VERSION_CODES.TIRAMISU) return
    val contexto = LocalContext.current
    val lancador = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission(),
        onResult = {},
    )
    LaunchedEffect(Unit) {
        val situacao = ContextCompat.checkSelfPermission(
            contexto,
            Manifest.permission.POST_NOTIFICATIONS,
        )
        if (situacao != PackageManager.PERMISSION_GRANTED) {
            lancador.launch(Manifest.permission.POST_NOTIFICATIONS)
        }
    }
}
