package com.finddiff.presentation.ui.components

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.onSizeChanged
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.IntSize
import androidx.compose.ui.unit.dp
import com.finddiff.R
import com.finddiff.domain.model.FindDiffGame
import com.finddiff.domain.model.SceneElement
import com.finddiff.domain.model.ShapeType
import com.finddiff.engine.FindDiffPalette

@Composable
fun FindDiffBoard(
    game: FindDiffGame,
    reducedMotion: Boolean,
    onTap: (Float, Float) -> Unit,
    modifier: Modifier = Modifier
) {
    val boardDescription = stringResource(R.string.color_sort)

    Column(
        modifier = modifier
            .fillMaxSize()
            .padding(8.dp)
            .semantics { contentDescription = boardDescription },
        verticalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .weight(1f),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            ScenePanel(
                label = stringResource(R.string.scene_left),
                elements = game.level.leftScene,
                foundDiffIds = game.foundDiffIds,
                hintDiffId = null,
                diffSpots = game.level.diffSpots,
                onTap = onTap,
                modifier = Modifier.weight(1f)
            )
            ScenePanel(
                label = stringResource(R.string.scene_right),
                elements = game.level.rightScene,
                foundDiffIds = game.foundDiffIds,
                hintDiffId = game.hintDiffId,
                diffSpots = game.level.diffSpots,
                onTap = onTap,
                modifier = Modifier.weight(1f)
            )
        }
        Text(
            text = stringResource(R.string.diffs_remaining, game.remainingDiffs),
            style = MaterialTheme.typography.labelLarge,
            modifier = Modifier.align(Alignment.CenterHorizontally)
        )
    }
}

@Composable
private fun ScenePanel(
    label: String,
    elements: List<SceneElement>,
    foundDiffIds: Set<Int>,
    hintDiffId: Int?,
    diffSpots: List<com.finddiff.domain.model.DiffSpot>,
    onTap: (Float, Float) -> Unit,
    modifier: Modifier = Modifier
) {
    var panelSize = IntSize.Zero

    Column(modifier = modifier) {
        Text(
            text = label,
            style = MaterialTheme.typography.labelMedium,
            modifier = Modifier.padding(bottom = 4.dp)
        )
        Box(
            modifier = Modifier
                .fillMaxSize()
                .clip(RoundedCornerShape(12.dp))
                .border(2.dp, MaterialTheme.colorScheme.outline, RoundedCornerShape(12.dp))
                .background(MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.4f))
                .onSizeChanged { panelSize = it }
                .pointerInput(panelSize) {
                    detectTapGestures { offset ->
                        if (panelSize.width <= 0 || panelSize.height <= 0) return@detectTapGestures
                        val x = offset.x / panelSize.width
                        val y = offset.y / panelSize.height
                        onTap(x.coerceIn(0f, 1f), y.coerceIn(0f, 1f))
                    }
                }
        ) {
            Canvas(modifier = Modifier.fillMaxSize()) {
                val w = size.width
                val h = size.height
                elements.forEach { element ->
                    drawSceneElement(element, w, h)
                }
                diffSpots.forEach { spot ->
                    if (spot.id in foundDiffIds) {
                        val cx = spot.x * w
                        val cy = spot.y * h
                        val r = spot.radius * w.coerceAtMost(h)
                        drawCircle(
                            color = androidx.compose.ui.graphics.Color(0xFF4CAF50),
                            radius = r,
                            center = Offset(cx, cy),
                            style = Stroke(width = 3f)
                        )
                    }
                }
                if (hintDiffId != null) {
                    val hintSpot = diffSpots.find { it.id == hintDiffId }
                    if (hintSpot != null && hintSpot.id !in foundDiffIds) {
                        val cx = hintSpot.x * w
                        val cy = hintSpot.y * h
                        val r = hintSpot.radius * w.coerceAtMost(h) * 1.3f
                        drawCircle(
                            color = androidx.compose.ui.graphics.Color(0xFFFFC107),
                            radius = r,
                            center = Offset(cx, cy),
                            style = Stroke(width = 4f)
                        )
                    }
                }
            }
        }
    }
}

private fun androidx.compose.ui.graphics.drawscope.DrawScope.drawSceneElement(
    element: SceneElement,
    panelWidth: Float,
    panelHeight: Float
) {
    val cx = element.x * panelWidth
    val cy = element.y * panelHeight
    val ew = element.width * panelWidth
    val eh = element.height * panelHeight
    val color = FindDiffPalette.colorForIndex(element.colorIndex)

    rotate(element.rotation, Offset(cx, cy)) {
        when (element.type) {
            ShapeType.CIRCLE -> drawCircle(color = color, radius = ew / 2f, center = Offset(cx, cy))
            ShapeType.RECT -> drawRoundRect(
                color = color,
                topLeft = Offset(cx - ew / 2f, cy - eh / 2f),
                size = Size(ew, eh),
                cornerRadius = CornerRadius(6f, 6f)
            )
            ShapeType.TRIANGLE -> {
                val path = Path().apply {
                    moveTo(cx, cy - eh / 2f)
                    lineTo(cx - ew / 2f, cy + eh / 2f)
                    lineTo(cx + ew / 2f, cy + eh / 2f)
                    close()
                }
                drawPath(path, color)
            }
            ShapeType.STAR -> drawStar(cx, cy, ew / 2f, color)
            ShapeType.DIAMOND -> {
                val path = Path().apply {
                    moveTo(cx, cy - eh / 2f)
                    lineTo(cx + ew / 2f, cy)
                    lineTo(cx, cy + eh / 2f)
                    lineTo(cx - ew / 2f, cy)
                    close()
                }
                drawPath(path, color)
            }
        }
    }
}

private fun androidx.compose.ui.graphics.drawscope.DrawScope.drawStar(
    cx: Float,
    cy: Float,
    radius: Float,
    color: androidx.compose.ui.graphics.Color
) {
    val path = Path()
    val points = 5
    val inner = radius * 0.45f
    for (i in 0 until points * 2) {
        val r = if (i % 2 == 0) radius else inner
        val angle = Math.PI / 2 + i * Math.PI / points
        val x = cx + (r * kotlin.math.cos(angle)).toFloat()
        val y = cy - (r * kotlin.math.sin(angle)).toFloat()
        if (i == 0) path.moveTo(x, y) else path.lineTo(x, y)
    }
    path.close()
    drawPath(path, color)
}

@Composable
fun GameStatChip(label: String, value: String, modifier: Modifier = Modifier) {
    Text(
        text = "$label: $value",
        style = MaterialTheme.typography.labelLarge,
        modifier = modifier
    )
}
