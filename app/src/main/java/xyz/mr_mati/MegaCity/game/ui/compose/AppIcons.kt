package xyz.mr_mati.MegaCity.game.ui.compose

import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Menu
import androidx.compose.material.icons.filled.Settings
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.PathFillType
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.graphics.vector.path
import androidx.compose.ui.unit.dp

object AppIcons {

    val Menu = Icons.Default.Menu
    val Close = Icons.Default.Close
    val Settings = Icons.Default.Settings

    val Camera: ImageVector by lazy {
        ImageVector.Builder(
            name = "Camera",
            defaultWidth = 24.dp,
            defaultHeight = 24.dp,
            viewportWidth = 24f,
            viewportHeight = 24f
        ).path(
            fill = SolidColor(Color.White),
            pathFillType = PathFillType.NonZero
        ) {
            moveTo(9f, 2f)
            lineTo(7.17f, 4f)
            lineTo(4f, 4f)
            curveTo(2.9f, 4f, 2f, 4.9f, 2f, 6f)
            lineTo(2f, 18f)
            curveTo(2f, 19.1f, 2.9f, 20f, 4f, 20f)
            lineTo(20f, 20f)
            curveTo(21.1f, 20f, 22f, 19.1f, 22f, 18f)
            lineTo(22f, 6f)
            curveTo(22f, 4.9f, 21.1f, 4f, 20f, 4f)
            lineTo(16.83f, 4f)
            lineTo(15f, 2f)
            lineTo(9f, 2f)
            close()
            moveTo(12f, 17f)
            curveTo(9.24f, 17f, 7f, 14.76f, 7f, 12f)
            curveTo(7f, 9.24f, 9.24f, 7f, 12f, 7f)
            curveTo(14.76f, 7f, 17f, 9.24f, 17f, 12f)
            curveTo(17f, 14.76f, 14.76f, 17f, 12f, 17f)
            close()
        }.build()
    }

    val Car: ImageVector by lazy {
        ImageVector.Builder(
            name = "Car",
            defaultWidth = 24.dp,
            defaultHeight = 24.dp,
            viewportWidth = 24f,
            viewportHeight = 24f
        ).path(
            fill = SolidColor(Color.White),
            pathFillType = PathFillType.NonZero
        ) {
            moveTo(18.92f, 6.01f)
            curveTo(18.72f, 5.42f, 18.16f, 5f, 17.5f, 5f)
            lineTo(6.5f, 5f)
            curveTo(5.84f, 5f, 5.28f, 5.42f, 5.08f, 6.01f)
            lineTo(3f, 12f)
            lineTo(3f, 20f)
            curveTo(3f, 20.55f, 3.45f, 21f, 4f, 21f)
            lineTo(5f, 21f)
            curveTo(5.55f, 21f, 6f, 20.55f, 6f, 20f)
            lineTo(6f, 19f)
            lineTo(18f, 19f)
            lineTo(18f, 20f)
            curveTo(18f, 20.55f, 18.45f, 21f, 19f, 21f)
            lineTo(20f, 21f)
            curveTo(20.55f, 21f, 21f, 20.55f, 21f, 20f)
            lineTo(21f, 12f)
            lineTo(18.92f, 6.01f)
            close()
            moveTo(6.5f, 16f)
            curveTo(5.67f, 16f, 5f, 15.33f, 5f, 14.5f)
            curveTo(5f, 13.67f, 5.67f, 13f, 6.5f, 13f)
            curveTo(7.33f, 13f, 8f, 13.67f, 8f, 14.5f)
            curveTo(8f, 15.33f, 7.33f, 16f, 6.5f, 16f)
            close()
            moveTo(17.5f, 16f)
            curveTo(16.67f, 16f, 16f, 15.33f, 16f, 14.5f)
            curveTo(16f, 13.67f, 16.67f, 13f, 17.5f, 13f)
            curveTo(18.33f, 13f, 19f, 13.67f, 19f, 14.5f)
            curveTo(19f, 15.33f, 18.33f, 16f, 17.5f, 16f)
            close()
            moveTo(5f, 11f)
            lineTo(6.5f, 6.5f)
            lineTo(17.5f, 6.5f)
            lineTo(19f, 11f)
            lineTo(5f, 11f)
            close()
        }.build()
    }

    val Engine: ImageVector by lazy {
        ImageVector.Builder(
            name = "Engine",
            defaultWidth = 24.dp,
            defaultHeight = 24.dp,
            viewportWidth = 24f,
            viewportHeight = 24f
        ).path(
            fill = SolidColor(Color.White),
            pathFillType = PathFillType.NonZero
        ) {
            moveTo(7f, 4f)
            lineTo(10f, 4f)
            lineTo(10f, 6f)
            lineTo(14f, 6f)
            lineTo(14f, 4f)
            lineTo(17f, 4f)
            lineTo(17f, 7f)
            lineTo(20f, 7f)
            lineTo(20f, 10f)
            lineTo(22f, 10f)
            lineTo(22f, 15f)
            lineTo(20f, 15f)
            lineTo(20f, 19f)
            lineTo(17f, 19f)
            lineTo(17f, 21f)
            lineTo(7f, 21f)
            lineTo(7f, 19f)
            lineTo(4f, 19f)
            lineTo(4f, 15f)
            lineTo(2f, 15f)
            lineTo(2f, 10f)
            lineTo(4f, 10f)
            lineTo(4f, 7f)
            lineTo(7f, 7f)
            close()
            moveTo(9f, 9f)
            lineTo(15f, 9f)
            lineTo(15f, 16f)
            lineTo(9f, 16f)
            close()
        }.build()
    }

    val Light: ImageVector by lazy {
        ImageVector.Builder(
            name = "Light",
            defaultWidth = 24.dp,
            defaultHeight = 24.dp,
            viewportWidth = 24f,
            viewportHeight = 24f
        ).path(
            fill = SolidColor(Color.White),
            pathFillType = PathFillType.NonZero
        ) {
            moveTo(12f, 2f)
            curveTo(8.14f, 2f, 5f, 5.14f, 5f, 9f)
            curveTo(5f, 11.38f, 6.19f, 13.47f, 8f, 14.74f)
            lineTo(8f, 17f)
            curveTo(8f, 17.55f, 8.45f, 18f, 9f, 18f)
            lineTo(15f, 18f)
            curveTo(15.55f, 18f, 16f, 17.55f, 16f, 17f)
            lineTo(16f, 14.74f)
            curveTo(17.81f, 13.47f, 19f, 11.38f, 19f, 9f)
            curveTo(19f, 5.14f, 15.86f, 2f, 12f, 2f)
            close()
            moveTo(9f, 20f)
            lineTo(15f, 20f)
            lineTo(15f, 21f)
            curveTo(15f, 21.55f, 14.55f, 22f, 14f, 22f)
            lineTo(10f, 22f)
            curveTo(9.45f, 22f, 9f, 21.55f, 9f, 21f)
            close()
        }.build()
    }

    val Key: ImageVector by lazy {
        ImageVector.Builder(
            name = "Key",
            defaultWidth = 24.dp,
            defaultHeight = 24.dp,
            viewportWidth = 24f,
            viewportHeight = 24f
        ).path(
            fill = SolidColor(Color.White),
            pathFillType = PathFillType.NonZero
        ) {
            moveTo(12.65f, 10f)
            curveTo(11.83f, 7.67f, 9.61f, 6f, 7f, 6f)
            curveTo(3.69f, 6f, 1f, 8.69f, 1f, 12f)
            curveTo(1f, 15.31f, 3.69f, 18f, 7f, 18f)
            curveTo(9.61f, 18f, 11.83f, 16.33f, 12.65f, 14f)
            lineTo(17f, 14f)
            lineTo(17f, 18f)
            lineTo(21f, 18f)
            lineTo(21f, 14f)
            lineTo(23f, 14f)
            lineTo(23f, 10f)
            lineTo(12.65f, 10f)
            close()
            moveTo(7f, 14f)
            curveTo(5.9f, 14f, 5f, 13.1f, 5f, 12f)
            curveTo(5f, 10.9f, 5.9f, 10f, 7f, 10f)
            curveTo(8.1f, 10f, 9f, 10.9f, 9f, 12f)
            curveTo(9f, 13.1f, 8.1f, 14f, 7f, 14f)
            close()
        }.build()
    }

    val Mic: ImageVector by lazy {
        ImageVector.Builder(
            name = "Mic",
            defaultWidth = 24.dp,
            defaultHeight = 24.dp,
            viewportWidth = 24f,
            viewportHeight = 24f
        ).path(
            fill = SolidColor(Color.White),
            pathFillType = PathFillType.NonZero
        ) {
            moveTo(12f, 14f)
            curveTo(13.66f, 14f, 15f, 12.66f, 15f, 11f)
            lineTo(15f, 5f)
            curveTo(15f, 3.34f, 13.66f, 2f, 12f, 2f)
            curveTo(10.34f, 2f, 9f, 3.34f, 9f, 5f)
            lineTo(9f, 11f)
            curveTo(9f, 12.66f, 10.34f, 14f, 12f, 14f)
            close()
            moveTo(17f, 11f)
            curveTo(17f, 13.76f, 14.76f, 16f, 12f, 16f)
            curveTo(9.24f, 16f, 7f, 13.76f, 7f, 11f)
            lineTo(5f, 11f)
            curveTo(5f, 14.42f, 7.72f, 17.23f, 11f, 17.72f)
            lineTo(11f, 21f)
            lineTo(13f, 21f)
            lineTo(13f, 17.72f)
            curveTo(16.28f, 17.23f, 19f, 14.42f, 19f, 11f)
            lineTo(17f, 11f)
            close()
        }.build()
    }

    val MicOff: ImageVector by lazy {
        ImageVector.Builder(
            name = "MicOff",
            defaultWidth = 24.dp,
            defaultHeight = 24.dp,
            viewportWidth = 24f,
            viewportHeight = 24f
        ).path(
            fill = SolidColor(Color.White),
            pathFillType = PathFillType.NonZero
        ) {
            moveTo(19f, 11f)
            lineTo(17.3f, 11f)
            curveTo(17.3f, 11.74f, 17.12f, 12.43f, 16.8f, 13.05f)
            lineTo(18.27f, 14.52f)
            curveTo(18.73f, 13.46f, 19f, 12.26f, 19f, 11f)
            close()
            moveTo(12f, 14f)
            curveTo(12.38f, 14f, 12.74f, 13.93f, 13.08f, 13.8f)
            lineTo(9.2f, 9.92f)
            curveTo(9.07f, 10.26f, 9f, 10.62f, 9f, 11f)
            curveTo(9f, 12.66f, 10.34f, 14f, 12f, 14f)
            close()
            moveTo(4.27f, 3f)
            lineTo(3f, 4.27f)
            lineTo(9.01f, 10.28f)
            lineTo(9.01f, 11f)
            curveTo(9.01f, 12.65f, 10.35f, 13.99f, 12f, 13.99f)
            curveTo(12.35f, 13.99f, 12.69f, 13.93f, 13f, 13.82f)
            lineTo(15.73f, 16.55f)
            curveTo(14.65f, 17.46f, 13.38f, 18f, 12f, 18f)
            curveTo(8.13f, 18f, 5f, 14.87f, 5f, 11f)
            lineTo(3.3f, 11f)
            curveTo(3.3f, 15.34f, 6.43f, 18.89f, 10.5f, 19.59f)
            lineTo(10.5f, 22f)
            lineTo(13.5f, 22f)
            lineTo(13.5f, 19.59f)
            curveTo(14.73f, 19.38f, 15.89f, 18.87f, 16.91f, 18.13f)
            lineTo(19.73f, 20.95f)
            lineTo(21f, 19.68f)
            lineTo(4.27f, 3f)
            close()
        }.build()
    }

    val Heart: ImageVector by lazy {
        ImageVector.Builder(
            name = "Heart",
            defaultWidth = 24.dp,
            defaultHeight = 24.dp,
            viewportWidth = 24f,
            viewportHeight = 24f
        ).path(
            fill = SolidColor(Color.White),
            pathFillType = PathFillType.NonZero
        ) {
            moveTo(12f, 21.35f)
            lineTo(10.55f, 20.03f)
            curveTo(5.4f, 15.36f, 2f, 12.28f, 2f, 8.5f)
            curveTo(2f, 5.42f, 4.42f, 3f, 7.5f, 3f)
            curveTo(9.24f, 3f, 10.91f, 3.81f, 12f, 5.09f)
            curveTo(13.09f, 3.81f, 14.76f, 3f, 16.5f, 3f)
            curveTo(19.58f, 3f, 22f, 5.42f, 22f, 8.5f)
            curveTo(22f, 12.28f, 18.6f, 15.36f, 13.45f, 20.04f)
            lineTo(12f, 21.35f)
            close()
        }.build()
    }

    val Shield: ImageVector by lazy {
        ImageVector.Builder(
            name = "Shield",
            defaultWidth = 24.dp,
            defaultHeight = 24.dp,
            viewportWidth = 24f,
            viewportHeight = 24f
        ).path(
            fill = SolidColor(Color.White),
            pathFillType = PathFillType.NonZero
        ) {
            moveTo(12f, 1f)
            lineTo(3f, 5f)
            verticalLineTo(11f)
            curveTo(3f, 16.55f, 6.84f, 21.74f, 12f, 23f)
            curveTo(17.16f, 21.74f, 21f, 16.55f, 21f, 11f)
            verticalLineTo(5f)
            lineTo(12f, 1f)
            close()
        }.build()
    }

    val Money: ImageVector by lazy {
        ImageVector.Builder(
            name = "Money",
            defaultWidth = 24.dp,
            defaultHeight = 24.dp,
            viewportWidth = 24f,
            viewportHeight = 24f
        ).path(
            fill = SolidColor(Color.White),
            pathFillType = PathFillType.NonZero
        ) {
            moveTo(11.8f, 10.9f)
            curveTo(9.53f, 10.31f, 8.8f, 9.7f, 8.8f, 8.75f)
            curveTo(8.8f, 7.66f, 9.81f, 6.9f, 11.5f, 6.9f)
            curveTo(13.28f, 6.9f, 13.94f, 7.75f, 14f, 9f)
            horizontalLineTo(16.21f)
            curveTo(16.13f, 7.28f, 15.09f, 5.7f, 13f, 5.19f)
            verticalLineTo(3f)
            horizontalLineTo(10f)
            verticalLineTo(5.16f)
            curveTo(8.06f, 5.58f, 6.5f, 6.84f, 6.5f, 8.77f)
            curveTo(6.5f, 11.08f, 8.41f, 12.23f, 11.2f, 12.9f)
            curveTo(13.7f, 13.5f, 14.2f, 14.3f, 14.2f, 15.25f)
            curveTo(14.2f, 15.87f, 13.68f, 17.1f, 11.5f, 17.1f)
            curveTo(9.34f, 17.1f, 8.52f, 16.14f, 8.39f, 15f)
            horizontalLineTo(6.17f)
            curveTo(6.32f, 17.1f, 7.94f, 18.42f, 10f, 18.83f)
            verticalLineTo(21f)
            horizontalLineTo(13f)
            verticalLineTo(18.85f)
            curveTo(15.01f, 18.46f, 16.5f, 17.22f, 16.5f, 15.23f)
            curveTo(16.5f, 12.5f, 14.07f, 11.49f, 11.8f, 10.9f)
            close()
        }.build()
    }

    val Water: ImageVector by lazy {
        ImageVector.Builder(
            name = "Water",
            defaultWidth = 24.dp,
            defaultHeight = 24.dp,
            viewportWidth = 24f,
            viewportHeight = 24f
        ).path(
            fill = SolidColor(Color.White),
            pathFillType = PathFillType.NonZero
        ) {
            moveTo(12f, 2.69f)
            lineTo(5.64f, 9.05f)
            curveTo(2.12f, 12.57f, 2.12f, 18.28f, 5.64f, 21.8f)
            curveTo(9.16f, 25.32f, 14.87f, 25.32f, 18.39f, 21.8f)
            curveTo(21.91f, 18.28f, 21.91f, 12.57f, 18.39f, 9.05f)
            lineTo(12f, 2.69f)
            close()
        }.build()
    }
}

