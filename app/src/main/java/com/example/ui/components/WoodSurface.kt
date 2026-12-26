package com.example.ui.components

import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.rounded.Star
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.role
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.model.PuzzleDifficulty
import com.example.ui.theme.BirchCream
import com.example.ui.theme.BirchLight
import com.example.ui.theme.BirchWarm
import com.example.ui.theme.EspressoText
import com.example.ui.theme.HoneyAmber
import com.example.ui.theme.HoneyDeep
import com.example.ui.theme.OakDeep
import com.example.ui.theme.OakLine
import com.example.ui.theme.PureWhite
import com.example.ui.theme.WalnutDark
import com.example.ui.theme.WalnutFrame
import kotlinx.coroutines.delay

/**
 * Full-bleed warm birchwood tabletop background with subtle organic grain lines.
 */
@Composable
fun BirchTableBackground(
    modifier: Modifier = Modifier,
    content: @Composable BoxScope.() -> Unit,
) {
    Box(
        modifier = modifier
            .fillMaxSize()
            .background(
                Brush.verticalGradient(
                    colors = listOf(BirchLight, BirchCream, BirchWarm),
                ),
            ),
    ) {
        Canvas(modifier = Modifier.fillMaxSize()) {
            val w = size.width
            val h = size.height
            val grainColor = OakLine.copy(alpha = 0.16f)
            val step = (h / 18f).coerceAtLeast(36f)
            var y = step * 0.4f
            var index = 0
            while (y < h) {
                val amp = if (index % 3 == 0) 14f else 8f
                val phase = (index * 47f) % w
                val path = Path().apply {
                    moveTo(0f, y)
                    cubicTo(
                        w * 0.25f, y - amp,
                        w * 0.55f, y + amp * 1.1f,
                        w, y - amp * 0.4f,
                    )
                }
                drawPath(
                    path = path,
                    color = grainColor,
                    style = Stroke(width = if (index % 4 == 0) 2.2f else 1.2f, cap = StrokeCap.Round),
                )
                // Occasional gentle wood knot ellipse
                if (index % 7 == 3) {
                    drawOval(
                        color = OakDeep.copy(alpha = 0.08f),
                        topLeft = Offset(phase * 0.7f + w * 0.1f, y - 6f),
                        size = androidx.compose.ui.geometry.Size(34f, 12f),
                    )
                }
                y += step
                index++
            }
        }
        content()
    }
}

/**
 * Tactile chunky wooden button with a raised bottom edge that physically depresses on press.
 */
@Composable
fun WoodenButton(
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    containerColor: Color = HoneyAmber,
    edgeColor: Color = HoneyDeep,
    cornerRadius: Dp = 20.dp,
    depth: Dp = 4.dp,
    enabled: Boolean = true,
    interactionSource: MutableInteractionSource = remember { MutableInteractionSource() },
    content: @Composable BoxScope.() -> Unit,
) {
    val pressed by interactionSource.collectIsPressedAsState()
    val offsetY by animateDpAsState(
        targetValue = if (pressed && enabled) depth - 1.dp else 0.dp,
        animationSpec = spring(stiffness = 700f),
        label = "woodButtonPress",
    )

    Box(
        propagateMinConstraints = true,
        modifier = modifier
            .defaultMinSize(minWidth = 48.dp, minHeight = 48.dp)
            .padding(bottom = depth),
    ) {
        // Bottom wooden thickness lip matching the painted surface
        Box(
            modifier = Modifier
                .matchParentSize()
                .offset(y = depth)
                .clip(RoundedCornerShape(cornerRadius))
                .background(if (enabled) edgeColor else OakDeep.copy(alpha = 0.55f)),
        )
        // Top painted surface drives natural width/height measurement
        Surface(
            onClick = onClick,
            enabled = enabled,
            interactionSource = interactionSource,
            shape = RoundedCornerShape(cornerRadius),
            color = if (enabled) containerColor else BirchWarm,
            modifier = Modifier
                .offset(y = offsetY)
                .defaultMinSize(minWidth = 48.dp, minHeight = 48.dp)
                .border(
                    width = 1.5.dp,
                    color = Color.White.copy(alpha = 0.40f),
                    shape = RoundedCornerShape(cornerRadius),
                ),
        ) {
            Box(
                contentAlignment = Alignment.Center,
                modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp),
                content = content,
            )
        }
    }
}

/**
 * Anti-accidental-exit wooden home button. Requires holding ~0.7s with a visual progress ring,
 * or shows a gentle hint chip when briefly tapped.
 */
@Composable
fun HoldToExitButton(
    onExitConfirmed: () -> Unit,
    onBriefTap: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val desc = stringResource(R.string.cd_back_home)
    var isHolding by remember { mutableStateOf(false) }
    var progress by remember { mutableFloatStateOf(0f) }

    LaunchedEffect(isHolding) {
        if (isHolding) {
            val steps = 28
            for (i in 1..steps) {
                delay(25L)
                progress = i.toFloat() / steps
            }
            isHolding = false
            progress = 0f
            onExitConfirmed()
        } else {
            progress = 0f
        }
    }

    val scale by animateFloatAsState(
        targetValue = if (isHolding) 0.94f else 1f,
        animationSpec = spring(stiffness = 600f),
        label = "holdExitScale",
    )

    Box(
        contentAlignment = Alignment.Center,
        modifier = modifier
            .size(52.dp)
            .shadow(elevation = 4.dp, shape = CircleShape)
            .clip(CircleShape)
            .background(BirchLight)
            .border(2.dp, OakDeep, CircleShape)
            .semantics {
                contentDescription = desc
                role = Role.Button
            }
            .testTag("hold_back_button")
            .pointerInput(Unit) {
                detectTapGestures(
                    onPress = {
                        isHolding = true
                        val released = tryAwaitRelease()
                        val completed = progress >= 1f
                        isHolding = false
                        if (released && !completed && progress < 0.9f) {
                            onBriefTap()
                        }
                    },
                )
            },
    ) {
        if (progress > 0f) {
            Canvas(modifier = Modifier.fillMaxSize().padding(3.dp)) {
                drawArc(
                    color = HoneyAmber,
                    startAngle = -90f,
                    sweepAngle = 360f * progress,
                    useCenter = false,
                    style = Stroke(width = 5.dp.toPx(), cap = StrokeCap.Round),
                )
            }
        }
        Icon(
            imageVector = Icons.AutoMirrored.Rounded.ArrowBack,
            contentDescription = null,
            tint = WalnutDark,
            modifier = Modifier.size((24f * scale).dp),
        )
    }
}

/**
 * Wooden peg selector for 4 / 6 / 9 puzzle difficulty.
 */
@Composable
fun DifficultyPegChip(
    difficulty: PuzzleDifficulty,
    selected: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Surface(
        onClick = onClick,
        shape = RoundedCornerShape(16.dp),
        color = if (selected) WalnutFrame else BirchLight.copy(alpha = 0.92f),
        modifier = modifier
            .defaultMinSize(minWidth = 58.dp, minHeight = 48.dp)
            .border(
                width = if (selected) 2.dp else 1.5.dp,
                color = if (selected) WalnutDark else OakDeep.copy(alpha = 0.7f),
                shape = RoundedCornerShape(16.dp),
            )
            .testTag("difficulty_chip_${difficulty.id}"),
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(5.dp, Alignment.CenterHorizontally),
            modifier = Modifier.padding(horizontal = 10.dp, vertical = 8.dp),
        ) {
            Text(
                text = stringResource(difficulty.labelRes),
                style = MaterialTheme.typography.labelLarge,
                color = if (selected) PureWhite else EspressoText,
            )
        }
    }
}

@Composable
fun StampStarsRow(
    earnedCount: Int,
    totalCount: Int = 3,
    starSize: Dp = 18.dp,
    modifier: Modifier = Modifier,
) {
    Row(
        horizontalArrangement = Arrangement.spacedBy(2.dp),
        verticalAlignment = Alignment.CenterVertically,
        modifier = modifier,
    ) {
        for (i in 0 until totalCount) {
            val filled = i < earnedCount
            Icon(
                imageVector = Icons.Rounded.Star,
                contentDescription = null,
                tint = if (filled) HoneyAmber else OakDeep.copy(alpha = 0.45f),
                modifier = Modifier.size(starSize),
            )
        }
    }
}
