package com.mathquiz.rewards.ui.components

import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.graphics.vector.path
import androidx.compose.ui.unit.dp

object VectorIcons {
    /** Lucide-style Eye icon for showing password */
    val Eye: ImageVector by lazy {
        ImageVector.Builder(
            name = "Eye",
            defaultWidth = 24.dp,
            defaultHeight = 24.dp,
            viewportWidth = 24f,
            viewportHeight = 24f
        ).apply {
            path(
                stroke = SolidColor(Color.Black),
                strokeLineWidth = 2f,
                strokeLineCap = StrokeCap.Round,
                strokeLineJoin = StrokeJoin.Round
            ) {
                moveTo(2.062f, 12.348f)
                arcTo(1f, 1f, 0f, false, true, 2.062f, 11.652f)
                curveTo(3.5f, 8.2f, 7.4f, 5f, 12f, 5f)
                curveTo(16.6f, 5f, 20.5f, 8.2f, 21.938f, 11.652f)
                arcTo(1f, 1f, 0f, false, true, 21.938f, 12.348f)
                curveTo(20.5f, 15.8f, 16.6f, 19f, 12f, 19f)
                curveTo(7.4f, 19f, 3.5f, 15.8f, 2.062f, 12.348f)
                close()
            }
            path(
                stroke = SolidColor(Color.Black),
                strokeLineWidth = 2f,
                strokeLineCap = StrokeCap.Round,
                strokeLineJoin = StrokeJoin.Round
            ) {
                moveTo(12f, 9f)
                arcTo(3f, 3f, 0f, true, false, 12f, 15f)
                arcTo(3f, 3f, 0f, true, false, 12f, 9f)
                close()
            }
        }.build()
    }

    /** Lucide-style EyeOff icon for hiding password */
    val EyeOff: ImageVector by lazy {
        ImageVector.Builder(
            name = "EyeOff",
            defaultWidth = 24.dp,
            defaultHeight = 24.dp,
            viewportWidth = 24f,
            viewportHeight = 24f
        ).apply {
            path(
                stroke = SolidColor(Color.Black),
                strokeLineWidth = 2f,
                strokeLineCap = StrokeCap.Round,
                strokeLineJoin = StrokeJoin.Round
            ) {
                moveTo(9.88f, 9.88f)
                arcTo(3f, 3f, 0f, true, false, 14.12f, 14.12f)
            }
            path(
                stroke = SolidColor(Color.Black),
                strokeLineWidth = 2f,
                strokeLineCap = StrokeCap.Round,
                strokeLineJoin = StrokeJoin.Round
            ) {
                moveTo(10.73f, 5.08f)
                arcTo(10.43f, 10.43f, 0f, false, true, 12f, 5f)
                curveTo(16.6f, 5f, 20.5f, 8.2f, 21.94f, 11.65f)
                arcTo(1f, 1f, 0f, false, true, 21.94f, 12.35f)
                curveTo(21.2f, 14.12f, 19.95f, 15.72f, 18.35f, 16.93f)
            }
            path(
                stroke = SolidColor(Color.Black),
                strokeLineWidth = 2f,
                strokeLineCap = StrokeCap.Round,
                strokeLineJoin = StrokeJoin.Round
            ) {
                moveTo(6.61f, 6.61f)
                curveTo(4.6f, 7.96f, 3.0f, 9.82f, 2.06f, 11.65f)
                arcTo(1f, 1f, 0f, false, false, 2.06f, 12.35f)
                curveTo(3.5f, 15.8f, 7.4f, 19f, 12f, 19f)
                curveTo(13.92f, 19f, 15.73f, 18.45f, 17.27f, 17.51f)
            }
            path(
                stroke = SolidColor(Color.Black),
                strokeLineWidth = 2f,
                strokeLineCap = StrokeCap.Round,
                strokeLineJoin = StrokeJoin.Round
            ) {
                moveTo(2f, 2f)
                lineTo(22f, 22f)
            }
        }.build()
    }

    val Trophy: ImageVector by lazy {
        ImageVector.Builder("Trophy", 24.dp, 24.dp, 24f, 24f).apply {
            path(
                stroke = SolidColor(Color.Black),
                strokeLineWidth = 2f,
                strokeLineCap = StrokeCap.Round,
                strokeLineJoin = StrokeJoin.Round
            ) {
                moveTo(6f, 9f)
                horizontalLineTo(4.5f)
                arcTo(2.5f, 2.5f, 0f, false, true, 4.5f, 4f)
                horizontalLineTo(6f)
                moveTo(18f, 9f)
                horizontalLineTo(19.5f)
                arcTo(2.5f, 2.5f, 0f, false, false, 19.5f, 4f)
                horizontalLineTo(18f)
                moveTo(6f, 4f)
                horizontalLineTo(18f)
                verticalLineTo(10f)
                arcTo(6f, 6f, 0f, false, true, 6f, 10f)
                close()
                moveTo(12f, 16f)
                verticalLineTo(20f)
                moveTo(8f, 20f)
                horizontalLineTo(16f)
            }
        }.build()
    }

    val History: ImageVector by lazy {
        ImageVector.Builder("History", 24.dp, 24.dp, 24f, 24f).apply {
            path(
                stroke = SolidColor(Color.Black),
                strokeLineWidth = 2f,
                strokeLineCap = StrokeCap.Round,
                strokeLineJoin = StrokeJoin.Round
            ) {
                moveTo(3f, 12f)
                arcTo(9f, 9f, 0f, true, false, 6f, 5.3f)
                lineTo(3f, 8f)
                moveTo(3f, 3f)
                verticalLineTo(8f)
                horizontalLineTo(8f)
                moveTo(12f, 7f)
                verticalLineTo(12f)
                lineTo(15f, 14f)
            }
        }.build()
    }

    val User: ImageVector by lazy {
        ImageVector.Builder("User", 24.dp, 24.dp, 24f, 24f).apply {
            path(
                stroke = SolidColor(Color.Black),
                strokeLineWidth = 2f,
                strokeLineCap = StrokeCap.Round,
                strokeLineJoin = StrokeJoin.Round
            ) {
                moveTo(19f, 21f)
                verticalLineTo(19f)
                arcTo(4f, 4f, 0f, false, false, 15f, 15f)
                horizontalLineTo(9f)
                arcTo(4f, 4f, 0f, false, false, 5f, 19f)
                verticalLineTo(21f)
                moveTo(12f, 3f)
                arcTo(4f, 4f, 0f, true, false, 12f, 11f)
                arcTo(4f, 4f, 0f, true, false, 12f, 3f)
                close()
            }
        }.build()
    }

    val Support: ImageVector by lazy {
        ImageVector.Builder("Support", 24.dp, 24.dp, 24f, 24f).apply {
            path(
                stroke = SolidColor(Color.Black),
                strokeLineWidth = 2f,
                strokeLineCap = StrokeCap.Round,
                strokeLineJoin = StrokeJoin.Round
            ) {
                moveTo(3f, 18f)
                verticalLineTo(12f)
                arcTo(9f, 9f, 0f, false, true, 21f, 12f)
                verticalLineTo(18f)
                moveTo(21f, 19f)
                arcTo(2f, 2f, 0f, false, true, 19f, 21f)
                horizontalLineTo(18f)
                arcTo(2f, 2f, 0f, false, true, 16f, 19f)
                verticalLineTo(16f)
                arcTo(2f, 2f, 0f, false, true, 18f, 14f)
                horizontalLineTo(21f)
                moveTo(3f, 19f)
                arcTo(2f, 2f, 0f, false, false, 5f, 21f)
                horizontalLineTo(6f)
                arcTo(2f, 2f, 0f, false, false, 8f, 19f)
                verticalLineTo(16f)
                arcTo(2f, 2f, 0f, false, false, 6f, 14f)
                horizontalLineTo(3f)
            }
        }.build()
    }

    val PlayStore: ImageVector by lazy {
        ImageVector.Builder("PlayStore", 24.dp, 24.dp, 24f, 24f).apply {
            path(
                stroke = SolidColor(Color.Black),
                strokeLineWidth = 2f,
                strokeLineCap = StrokeCap.Round,
                strokeLineJoin = StrokeJoin.Round
            ) {
                moveTo(4f, 3.5f)
                lineTo(20.5f, 12f)
                lineTo(4f, 20.5f)
                close()
                moveTo(4.5f, 4f)
                lineTo(14.5f, 14.5f)
                moveTo(4.5f, 20f)
                lineTo(14.5f, 9.5f)
            }
        }.build()
    }

    val Coin: ImageVector by lazy {
        ImageVector.Builder("Coin", 24.dp, 24.dp, 24f, 24f).apply {
            path(
                stroke = SolidColor(Color.Black),
                strokeLineWidth = 2f,
                strokeLineCap = StrokeCap.Round,
                strokeLineJoin = StrokeJoin.Round
            ) {
                moveTo(12f, 2f)
                arcTo(10f, 10f, 0f, true, false, 12f, 22f)
                arcTo(10f, 10f, 0f, true, false, 12f, 2f)
                close()
                moveTo(12f, 7f)
                verticalLineTo(17f)
                moveTo(9f, 9.5f)
                horizontalLineTo(15f)
                moveTo(9f, 14.5f)
                horizontalLineTo(15f)
            }
        }.build()
    }

    val Copy: ImageVector by lazy {
        ImageVector.Builder("Copy", 24.dp, 24.dp, 24f, 24f).apply {
            path(
                stroke = SolidColor(Color.Black),
                strokeLineWidth = 2f,
                strokeLineCap = StrokeCap.Round,
                strokeLineJoin = StrokeJoin.Round
            ) {
                moveTo(9f, 9f)
                horizontalLineTo(20f)
                verticalLineTo(20f)
                horizontalLineTo(9f)
                close()
                moveTo(5f, 15f)
                horizontalLineTo(4f)
                arcTo(1f, 1f, 0f, false, true, 3f, 14f)
                verticalLineTo(4f)
                arcTo(1f, 1f, 0f, false, true, 4f, 3f)
                horizontalLineTo(14f)
                arcTo(1f, 1f, 0f, false, true, 15f, 4f)
                verticalLineTo(5f)
            }
        }.build()
    }

    val ArrowBack: ImageVector by lazy {
        ImageVector.Builder("ArrowBack", 24.dp, 24.dp, 24f, 24f).apply {
            path(
                stroke = SolidColor(Color.Black),
                strokeLineWidth = 2f,
                strokeLineCap = StrokeCap.Round,
                strokeLineJoin = StrokeJoin.Round
            ) {
                moveTo(19f, 12f)
                horizontalLineTo(5f)
                moveTo(12f, 19f)
                lineTo(5f, 12f)
                lineTo(12f, 5f)
            }
        }.build()
    }

    val Shield: ImageVector by lazy {
        ImageVector.Builder("Shield", 24.dp, 24.dp, 24f, 24f).apply {
            path(
                stroke = SolidColor(Color.Black),
                strokeLineWidth = 2f,
                strokeLineCap = StrokeCap.Round,
                strokeLineJoin = StrokeJoin.Round
            ) {
                moveTo(12f, 2f)
                lineTo(20f, 5f)
                verticalLineTo(11f)
                curveTo(20f, 16.5f, 16.5f, 20.5f, 12f, 22f)
                curveTo(7.5f, 20.5f, 4f, 16.5f, 4f, 11f)
                verticalLineTo(5f)
                close()
            }
        }.build()
    }

    val Settings: ImageVector by lazy {
        ImageVector.Builder("Settings", 24.dp, 24.dp, 24f, 24f).apply {
            path(
                stroke = SolidColor(Color.Black),
                strokeLineWidth = 2f,
                strokeLineCap = StrokeCap.Round,
                strokeLineJoin = StrokeJoin.Round
            ) {
                moveTo(12f, 9f)
                arcTo(3f, 3f, 0f, true, false, 12f, 15f)
                arcTo(3f, 3f, 0f, true, false, 12f, 9f)
                close()
                moveTo(12f, 2f)
                verticalLineTo(5f)
                moveTo(12f, 19f)
                verticalLineTo(22f)
                moveTo(4.93f, 4.93f)
                lineTo(7.05f, 7.05f)
                moveTo(16.95f, 16.95f)
                lineTo(19.07f, 19.07f)
                moveTo(2f, 12f)
                horizontalLineTo(5f)
                moveTo(19f, 12f)
                horizontalLineTo(22f)
                moveTo(4.93f, 19.07f)
                lineTo(7.05f, 16.95f)
                moveTo(16.95f, 7.05f)
                lineTo(19.07f, 4.93f)
            }
        }.build()
    }

    val Delete: ImageVector by lazy {
        ImageVector.Builder("Delete", 24.dp, 24.dp, 24f, 24f).apply {
            path(
                stroke = SolidColor(Color.Black),
                strokeLineWidth = 2f,
                strokeLineCap = StrokeCap.Round,
                strokeLineJoin = StrokeJoin.Round
            ) {
                moveTo(3f, 6f)
                horizontalLineTo(21f)
                moveTo(8f, 6f)
                verticalLineTo(4f)
                horizontalLineTo(16f)
                verticalLineTo(6f)
                moveTo(6f, 6f)
                verticalLineTo(20f)
                horizontalLineTo(18f)
                verticalLineTo(6f)
            }
        }.build()
    }

    val Add: ImageVector by lazy {
        ImageVector.Builder("Add", 24.dp, 24.dp, 24f, 24f).apply {
            path(
                stroke = SolidColor(Color.Black),
                strokeLineWidth = 2f,
                strokeLineCap = StrokeCap.Round,
                strokeLineJoin = StrokeJoin.Round
            ) {
                moveTo(12f, 5f)
                verticalLineTo(19f)
                moveTo(5f, 12f)
                horizontalLineTo(19f)
            }
        }.build()
    }

    val Check: ImageVector by lazy {
        ImageVector.Builder("Check", 24.dp, 24.dp, 24f, 24f).apply {
            path(
                stroke = SolidColor(Color.Black),
                strokeLineWidth = 2.2f,
                strokeLineCap = StrokeCap.Round,
                strokeLineJoin = StrokeJoin.Round
            ) {
                moveTo(20f, 6f)
                lineTo(9f, 17f)
                lineTo(4f, 12f)
            }
        }.build()
    }
}
