package com.chacara.diarias.telas.componentes

import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.PathFillType
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.graphics.vector.path
import androidx.compose.ui.unit.dp

object IconesDoApp {

    val Adicionar: ImageVector by lazy {
        criarIcone("Adicionar") {
            moveTo(19f, 13f)
            horizontalLineTo(13f)
            verticalLineTo(19f)
            horizontalLineTo(11f)
            verticalLineTo(13f)
            horizontalLineTo(5f)
            verticalLineTo(11f)
            horizontalLineTo(11f)
            verticalLineTo(5f)
            horizontalLineTo(13f)
            verticalLineTo(11f)
            horizontalLineTo(19f)
            close()
        }
    }

    val SetaEsquerda: ImageVector by lazy {
        criarIcone("SetaEsquerda") {
            moveTo(15.41f, 16.59f)
            lineTo(10.83f, 12f)
            lineTo(15.41f, 7.41f)
            lineTo(14f, 6f)
            lineTo(8f, 12f)
            lineTo(14f, 18f)
            close()
        }
    }

    val SetaDireita: ImageVector by lazy {
        criarIcone("SetaDireita") {
            moveTo(8.59f, 16.59f)
            lineTo(13.17f, 12f)
            lineTo(8.59f, 7.41f)
            lineTo(10f, 6f)
            lineTo(16f, 12f)
            lineTo(10f, 18f)
            close()
        }
    }

    val Cadeado: ImageVector by lazy {
        criarIcone("Cadeado") {
            moveTo(18f, 8f)
            horizontalLineTo(17f)
            verticalLineTo(6f)
            curveTo(17f, 3.24f, 14.76f, 1f, 12f, 1f)
            reflectiveCurveTo(7f, 3.24f, 7f, 6f)
            verticalLineTo(8f)
            horizontalLineTo(6f)
            curveTo(4.9f, 8f, 4f, 8.9f, 4f, 10f)
            verticalLineTo(20f)
            curveTo(4f, 21.1f, 4.9f, 22f, 6f, 22f)
            horizontalLineTo(18f)
            curveTo(19.1f, 22f, 20f, 21.1f, 20f, 20f)
            verticalLineTo(10f)
            curveTo(20f, 8.9f, 19.1f, 8f, 18f, 8f)
            close()
            moveTo(9f, 6f)
            curveTo(9f, 4.34f, 10.34f, 3f, 12f, 3f)
            reflectiveCurveTo(15f, 4.34f, 15f, 6f)
            verticalLineTo(8f)
            horizontalLineTo(9f)
            verticalLineTo(6f)
            close()
            moveTo(12f, 17f)
            curveTo(10.9f, 17f, 10f, 16.1f, 10f, 15f)
            reflectiveCurveTo(10.9f, 13f, 12f, 13f)
            reflectiveCurveTo(14f, 13.9f, 14f, 15f)
            reflectiveCurveTo(13.1f, 17f, 12f, 17f)
            close()
        }
    }

    val Calendario: ImageVector by lazy {
        criarIcone("Calendario") {
            moveTo(19f, 4f)
            horizontalLineTo(18f)
            verticalLineTo(2f)
            horizontalLineTo(16f)
            verticalLineTo(4f)
            horizontalLineTo(8f)
            verticalLineTo(2f)
            horizontalLineTo(6f)
            verticalLineTo(4f)
            horizontalLineTo(5f)
            curveTo(3.89f, 4f, 3f, 4.9f, 3f, 6f)
            verticalLineTo(20f)
            curveTo(3f, 21.1f, 3.89f, 22f, 5f, 22f)
            horizontalLineTo(19f)
            curveTo(20.1f, 22f, 21f, 21.1f, 21f, 20f)
            verticalLineTo(6f)
            curveTo(21f, 4.9f, 20.1f, 4f, 19f, 4f)
            close()
            moveTo(19f, 20f)
            horizontalLineTo(5f)
            verticalLineTo(9f)
            horizontalLineTo(19f)
            verticalLineTo(20f)
            close()
        }
    }

    val Pessoa: ImageVector by lazy {
        criarIcone("Pessoa") {
            moveTo(12f, 12f)
            curveTo(14.21f, 12f, 16f, 10.21f, 16f, 8f)
            reflectiveCurveTo(14.21f, 4f, 12f, 4f)
            reflectiveCurveTo(8f, 5.79f, 8f, 8f)
            reflectiveCurveTo(9.79f, 12f, 12f, 12f)
            close()
            moveTo(12f, 14f)
            curveTo(9.33f, 14f, 4f, 15.34f, 4f, 18f)
            verticalLineTo(20f)
            horizontalLineTo(20f)
            verticalLineTo(18f)
            curveTo(20f, 15.34f, 14.67f, 14f, 12f, 14f)
            close()
        }
    }

    val Financeiro: ImageVector by lazy {
        criarIcone("Financeiro") {
            moveTo(3f, 13f)
            horizontalLineTo(7f)
            verticalLineTo(20f)
            horizontalLineTo(3f)
            close()
            moveTo(10f, 8f)
            horizontalLineTo(14f)
            verticalLineTo(20f)
            horizontalLineTo(10f)
            close()
            moveTo(17f, 4f)
            horizontalLineTo(21f)
            verticalLineTo(20f)
            horizontalLineTo(17f)
            close()
        }
    }

    val Configuracoes: ImageVector by lazy {
        criarIcone("Configuracoes") {
            moveTo(19.14f, 12.94f)
            curveTo(19.18f, 12.64f, 19.2f, 12.33f, 19.2f, 12f)
            curveTo(19.2f, 11.68f, 19.18f, 11.36f, 19.13f, 11.06f)
            lineTo(21.16f, 9.48f)
            lineTo(19.16f, 6.02f)
            lineTo(16.77f, 6.98f)
            curveTo(16.25f, 6.58f, 15.69f, 6.26f, 15.08f, 6.02f)
            lineTo(14.72f, 3.48f)
            horizontalLineTo(10.72f)
            lineTo(10.36f, 6.02f)
            curveTo(9.75f, 6.26f, 9.19f, 6.58f, 8.67f, 6.98f)
            lineTo(6.28f, 6.02f)
            lineTo(4.28f, 9.48f)
            lineTo(6.31f, 11.06f)
            curveTo(6.26f, 11.36f, 6.24f, 11.69f, 6.24f, 12f)
            curveTo(6.24f, 12.31f, 6.26f, 12.64f, 6.31f, 12.94f)
            lineTo(4.28f, 14.52f)
            lineTo(6.28f, 17.98f)
            lineTo(8.67f, 17.02f)
            curveTo(9.19f, 17.42f, 9.75f, 17.74f, 10.36f, 17.98f)
            lineTo(10.72f, 20.52f)
            horizontalLineTo(14.72f)
            lineTo(15.08f, 17.98f)
            curveTo(15.69f, 17.74f, 16.25f, 17.42f, 16.77f, 17.02f)
            lineTo(19.16f, 17.98f)
            lineTo(21.16f, 14.52f)
            close()
            moveTo(12.72f, 15.5f)
            curveTo(10.79f, 15.5f, 9.22f, 13.93f, 9.22f, 12f)
            reflectiveCurveTo(10.79f, 8.5f, 12.72f, 8.5f)
            reflectiveCurveTo(16.22f, 10.07f, 16.22f, 12f)
            reflectiveCurveTo(14.65f, 15.5f, 12.72f, 15.5f)
            close()
        }
    }

    val Busca: ImageVector by lazy {
        criarIcone("Busca") {
            moveTo(15.5f, 14f)
            horizontalLineTo(14.71f)
            lineTo(14.43f, 13.73f)
            curveTo(15.41f, 12.59f, 16f, 11.11f, 16f, 9.5f)
            curveTo(16f, 5.91f, 13.09f, 3f, 9.5f, 3f)
            reflectiveCurveTo(3f, 5.91f, 3f, 9.5f)
            reflectiveCurveTo(5.91f, 16f, 9.5f, 16f)
            curveTo(11.11f, 16f, 12.59f, 15.41f, 13.73f, 14.43f)
            lineTo(14f, 14.71f)
            verticalLineTo(15.5f)
            lineTo(19f, 20.49f)
            lineTo(20.49f, 19f)
            close()
            moveTo(9.5f, 14f)
            curveTo(7.01f, 14f, 5f, 11.99f, 5f, 9.5f)
            reflectiveCurveTo(7.01f, 5f, 9.5f, 5f)
            reflectiveCurveTo(14f, 7.01f, 14f, 9.5f)
            reflectiveCurveTo(11.99f, 14f, 9.5f, 14f)
            close()
        }
    }

    val Editar: ImageVector by lazy {
        criarIcone("Editar") {
            moveTo(3f, 17.25f)
            verticalLineTo(21f)
            horizontalLineTo(6.75f)
            lineTo(17.81f, 9.94f)
            lineTo(14.06f, 6.19f)
            close()
            moveTo(20.71f, 7.04f)
            curveTo(21.1f, 6.65f, 21.1f, 6.02f, 20.71f, 5.63f)
            lineTo(18.37f, 3.29f)
            curveTo(17.98f, 2.9f, 17.35f, 2.9f, 16.96f, 3.29f)
            lineTo(15.13f, 5.12f)
            lineTo(18.88f, 8.87f)
            close()
        }
    }

    val Excluir: ImageVector by lazy {
        criarIcone("Excluir") {
            moveTo(6f, 19f)
            curveTo(6f, 20.1f, 6.9f, 21f, 8f, 21f)
            horizontalLineTo(16f)
            curveTo(17.1f, 21f, 18f, 20.1f, 18f, 19f)
            verticalLineTo(7f)
            horizontalLineTo(6f)
            close()
            moveTo(19f, 4f)
            horizontalLineTo(15.5f)
            lineTo(14.5f, 3f)
            horizontalLineTo(9.5f)
            lineTo(8.5f, 4f)
            horizontalLineTo(5f)
            verticalLineTo(6f)
            horizontalLineTo(19f)
            close()
        }
    }

    val Compartilhar: ImageVector by lazy {
        criarIcone("Compartilhar") {
            moveTo(18f, 16.08f)
            curveTo(17.24f, 16.08f, 16.56f, 16.38f, 16.04f, 16.85f)
            lineTo(8.91f, 12.7f)
            curveTo(8.96f, 12.47f, 9f, 12.24f, 9f, 12f)
            reflectiveCurveTo(8.96f, 11.53f, 8.91f, 11.3f)
            lineTo(15.96f, 7.19f)
            curveTo(16.5f, 7.69f, 17.21f, 8f, 18f, 8f)
            curveTo(19.66f, 8f, 21f, 6.66f, 21f, 5f)
            reflectiveCurveTo(19.66f, 2f, 18f, 2f)
            reflectiveCurveTo(15f, 3.34f, 15f, 5f)
            curveTo(15f, 5.24f, 15.04f, 5.47f, 15.09f, 5.7f)
            lineTo(8.04f, 9.81f)
            curveTo(7.5f, 9.31f, 6.79f, 9f, 6f, 9f)
            curveTo(4.34f, 9f, 3f, 10.34f, 3f, 12f)
            reflectiveCurveTo(4.34f, 15f, 6f, 15f)
            curveTo(6.79f, 15f, 7.5f, 14.69f, 8.04f, 14.19f)
            lineTo(15.16f, 18.35f)
            curveTo(15.11f, 18.56f, 15.08f, 18.78f, 15.08f, 19f)
            curveTo(15.08f, 20.61f, 16.39f, 21.92f, 18f, 21.92f)
            reflectiveCurveTo(20.92f, 20.61f, 20.92f, 19f)
            reflectiveCurveTo(19.61f, 16.08f, 18f, 16.08f)
            close()
        }
    }

    val WhatsApp: ImageVector by lazy {
        criarIcone("WhatsApp") {
            moveTo(20f, 2f)
            horizontalLineTo(4f)
            curveTo(2.9f, 2f, 2f, 2.9f, 2f, 4f)
            verticalLineTo(22f)
            lineTo(6f, 18f)
            horizontalLineTo(20f)
            curveTo(21.1f, 18f, 22f, 17.1f, 22f, 16f)
            verticalLineTo(4f)
            curveTo(22f, 2.9f, 21.1f, 2f, 20f, 2f)
            close()
            moveTo(20f, 16f)
            horizontalLineTo(5.17f)
            lineTo(4f, 17.17f)
            verticalLineTo(4f)
            horizontalLineTo(20f)
            verticalLineTo(16f)
            close()
        }
    }

    private fun criarIcone(
        nome: String,
        construir: androidx.compose.ui.graphics.vector.PathBuilder.() -> Unit,
    ): ImageVector = ImageVector.Builder(
        name = nome,
        defaultWidth = 24.dp,
        defaultHeight = 24.dp,
        viewportWidth = 24f,
        viewportHeight = 24f,
    ).apply {
        path(
            fill = SolidColor(Color.Black),
            pathFillType = PathFillType.EvenOdd,
            pathBuilder = construir,
        )
    }.build()
}
