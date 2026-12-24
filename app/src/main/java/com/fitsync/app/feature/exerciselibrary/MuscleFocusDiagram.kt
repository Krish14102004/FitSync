package com.fitsync.app.feature.exerciselibrary

import androidx.compose.foundation.Canvas
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.scale
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import com.fitsync.app.R
import com.fitsync.app.domain.model.MuscleGroup

@Composable
internal fun MuscleFocusDiagram(
    selectedGroup: MuscleGroup,
    isFront: Boolean,
    description: String,
    modifier: Modifier = Modifier,
) {
    val lineColor = androidx.compose.material3.MaterialTheme.colorScheme.onSurfaceVariant
    val highlightColor = androidx.compose.material3.MaterialTheme.colorScheme.primary
    val bodyFill = androidx.compose.material3.MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.35f)

    Canvas(modifier = modifier.semantics { contentDescription = description }) {
        scale(
            scaleX = size.width / 100f,
            scaleY = size.height / 170f,
            pivot = Offset.Zero,
        ) {
            val silhouette = Path().apply {
                moveTo(42f, 27f)
                cubicTo(36f, 28f, 31f, 30f, 27f, 33f)
                lineTo(21f, 36f)
                lineTo(13f, 52f)
                lineTo(18f, 55f)
                lineTo(28f, 41f)
                lineTo(31f, 76f)
                cubicTo(32f, 83f, 36f, 88f, 39f, 91f)
                lineTo(36f, 112f)
                lineTo(30f, 148f)
                lineTo(38f, 149f)
                lineTo(48f, 116f)
                lineTo(50f, 91f)
                lineTo(52f, 116f)
                lineTo(62f, 149f)
                lineTo(70f, 148f)
                lineTo(64f, 112f)
                lineTo(61f, 91f)
                cubicTo(64f, 88f, 68f, 83f, 69f, 76f)
                lineTo(72f, 41f)
                lineTo(82f, 55f)
                lineTo(87f, 52f)
                lineTo(79f, 36f)
                lineTo(73f, 33f)
                cubicTo(69f, 30f, 64f, 28f, 58f, 27f)
                close()
            }

            drawPath(path = silhouette, color = bodyFill)

            when (selectedGroup) {
                MuscleGroup.CHEST -> {
                    if (isFront) {
                        drawOval(highlightColor, Offset(38f, 39f), Size(11f, 9f))
                        drawOval(highlightColor, Offset(51f, 39f), Size(11f, 9f))
                    }
                }
                MuscleGroup.BACK -> {
                    if (!isFront) {
                        drawOval(highlightColor, Offset(33f, 39f), Size(15f, 33f))
                        drawOval(highlightColor, Offset(52f, 39f), Size(15f, 33f))
                    }
                }
                MuscleGroup.SHOULDERS -> {
                    drawCircle(highlightColor, 6f, Offset(31f, 35f))
                    drawCircle(highlightColor, 6f, Offset(69f, 35f))
                }
                MuscleGroup.ARMS -> {
                    drawOval(highlightColor, Offset(21f, 42f), Size(8f, 19f))
                    drawOval(highlightColor, Offset(71f, 42f), Size(8f, 19f))
                }
                MuscleGroup.LEGS -> {
                    val legY = if (isFront) 96f else 101f
                    drawOval(highlightColor, Offset(36f, legY), Size(12f, 24f))
                    drawOval(highlightColor, Offset(52f, legY), Size(12f, 24f))
                }
                MuscleGroup.CORE -> {
                    if (isFront) {
                        drawRoundRect(
                            color = highlightColor,
                            topLeft = Offset(43f, 51f),
                            size = Size(14f, 28f),
                            cornerRadius = CornerRadius(4f, 4f),
                        )
                    }
                }
                MuscleGroup.REST -> Unit
            }

            drawPath(
                path = silhouette,
                color = lineColor,
                style = Stroke(width = 1.5f),
            )
            drawCircle(
                color = bodyFill,
                radius = 8f,
                center = Offset(50f, 16f),
            )
            drawCircle(
                color = lineColor,
                radius = 8f,
                center = Offset(50f, 16f),
                style = Stroke(width = 1.5f),
            )
            drawLine(
                color = lineColor.copy(alpha = 0.65f),
                start = Offset(50f, 28f),
                end = Offset(50f, 88f),
                strokeWidth = 1f,
            )
        }
    }
}

@Composable
internal fun MuscleGroup.labelResource(): Int = when (this) {
    MuscleGroup.CHEST -> R.string.muscle_chest
    MuscleGroup.BACK -> R.string.muscle_back
    MuscleGroup.SHOULDERS -> R.string.muscle_shoulders
    MuscleGroup.ARMS -> R.string.muscle_arms
    MuscleGroup.LEGS -> R.string.muscle_legs
    MuscleGroup.CORE -> R.string.muscle_core
    MuscleGroup.REST -> R.string.muscle_rest
}
