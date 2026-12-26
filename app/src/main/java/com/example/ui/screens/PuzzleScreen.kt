package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.gestures.awaitEachGesture
import androidx.compose.foundation.gestures.awaitFirstDown
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AutoFixHigh
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material.icons.rounded.WorkspacePremium
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.scale
import androidx.compose.ui.graphics.drawscope.translate
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.input.pointer.positionChange
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.IntSize
import androidx.compose.ui.unit.dp
import androidx.compose.ui.zIndex
import com.example.R
import com.example.data.local.ParentSettingsEntity
import com.example.model.AnimalCatalog
import com.example.model.PuzzleDifficulty
import com.example.ui.components.BirchTableBackground
import com.example.ui.components.DifficultyPegChip
import com.example.ui.components.HoldToExitButton
import com.example.ui.components.WoodenButton
import com.example.ui.jigsaw.JigsawGeometry
import com.example.ui.jigsaw.PreparedPuzzleSet
import com.example.ui.theme.BerryCoral
import com.example.ui.theme.BirchLight
import com.example.ui.theme.BirchWarm
import com.example.ui.theme.CocoaMuted
import com.example.ui.theme.EspressoText
import com.example.ui.theme.HoneyAmber
import com.example.ui.theme.HoneyDeep
import com.example.ui.theme.HoneyGlow
import com.example.ui.theme.OakDeep
import com.example.ui.theme.OakLine
import com.example.ui.theme.OakRecessed
import com.example.ui.theme.PureWhite
import com.example.ui.theme.SageDeep
import com.example.ui.theme.SageLeaf
import com.example.ui.theme.SkyToy
import com.example.ui.theme.WalnutDark
import com.example.ui.theme.WalnutFrame
import com.example.ui.viewmodel.PieceRuntimeState
import com.example.ui.viewmodel.PuzzleSessionState
import kotlinx.coroutines.delay
import kotlin.math.ceil
import kotlin.math.cos
import kotlin.math.min
import kotlin.math.roundToInt
import kotlin.math.sin
import kotlin.random.Random

@Composable
fun PuzzleScreen(
    session: PuzzleSessionState,
    settings: ParentSettingsEntity,
    onBackHome: () -> Unit,
    onBriefTapBack: () -> Unit,
    onSwitchDifficulty: (PuzzleDifficulty) -> Unit,
    onPeekChange: (Boolean) -> Unit,
    onTidyTray: () -> Unit,
    onPieceTap: (Int) -> Unit,
    onBoardSlotTap: (Int, Int) -> Boolean,
    onPieceDropped: (
        pieceId: Int,
        dropCenterX: Float,
        dropCenterY: Float,
        slotCenterX: Float,
        slotCenterY: Float,
        snapThresholdPx: Float,
        keepLooseIfInsidePlayfield: Boolean,
        clampedX: Float,
        clampedY: Float,
    ) -> Boolean,
    onInteraction: () -> Unit,
    onPlayAgain: () -> Unit,
    onNextAnimal: () -> Unit,
) {
    BackHandler(onBack = onBackHome)

    val animal = remember(session.animalId) { AnimalCatalog.byId(session.animalId) }
    val haptics = LocalHapticFeedback.current

    BirchTableBackground {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .windowInsetsPadding(WindowInsets.safeDrawing)
                .padding(horizontal = 12.dp, vertical = 10.dp),
        ) {
            // Top workshop toolbar
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween,
                modifier = Modifier.fillMaxWidth(),
            ) {
                HoldToExitButton(
                    onExitConfirmed = onBackHome,
                    onBriefTap = onBriefTapBack,
                )

                Row(
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    PuzzleDifficulty.entries.forEach { diff ->
                        DifficultyPegChip(
                            difficulty = diff,
                            selected = diff == session.difficulty,
                            onClick = { onSwitchDifficulty(diff) },
                        )
                    }
                }

                Row(
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    HoldMagnifierButton(
                        onPeekChange = onPeekChange,
                    )
                    Surface(
                        onClick = onTidyTray,
                        shape = RoundedCornerShape(14.dp),
                        color = BirchLight,
                        shadowElevation = 3.dp,
                        modifier = Modifier
                            .size(48.dp)
                            .border(1.5.dp, OakDeep, RoundedCornerShape(14.dp))
                            .testTag("tidy_tray_button"),
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            Icon(
                                imageVector = Icons.Rounded.AutoFixHigh,
                                contentDescription = stringResource(R.string.cd_tidy_tray),
                                tint = WalnutDark,
                                modifier = Modifier.size(22.dp),
                            )
                        }
                    }
                }
            }

            // Friendly transient tip pill
            Box(
                contentAlignment = Alignment.Center,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(28.dp),
            ) {
                val tipText = when {
                    session.showHoldExitHint -> stringResource(R.string.hold_to_exit_tip)
                    settings.rotationModeEnabled -> stringResource(R.string.rotate_mode_tip)
                    else -> stringResource(R.string.pieces_left_format, session.remainingCount)
                }
                Text(
                    text = "${stringResource(animal.nameZhRes)} · $tipText",
                    style = MaterialTheme.typography.labelLarge,
                    color = if (session.showHoldExitHint) BerryCoral else CocoaMuted,
                )
            }

            // Main adaptive interactive puzzle stage (single coordinate space — zero clipping!)
            BoxWithConstraints(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxWidth(),
            ) {
                val prepared = session.prepared
                if (session.isLoading || prepared == null) {
                    Box(
                        contentAlignment = Alignment.Center,
                        modifier = Modifier.fillMaxSize(),
                    ) {
                        CircularProgressIndicator(color = HoneyAmber)
                    }
                } else {
                    val density = LocalDensity.current
                    val stageW = with(density) { maxWidth.toPx() }
                    val stageH = with(density) { maxHeight.toPx() }
                    val isWide = maxWidth > maxHeight * 1.15f

                    val cols = session.difficulty.cols
                    val rows = session.difficulty.rows
                    val frameThickness = with(density) { 14.dp.toPx() }
                    val gapPx = with(density) { 14.dp.toPx() }

                    // Compute exact board & cell sizes dynamically so both board + tray fit cleanly
                    val boardLayout = remember(stageW, stageH, isWide, cols, rows) {
                        computeStageLayout(
                            stageW = stageW,
                            stageH = stageH,
                            isWide = isWide,
                            cols = cols,
                            rows = rows,
                            framePx = frameThickness,
                            gapPx = gapPx,
                        )
                    }

                    // Gentle breathing hint pulse (8s idle glow)
                    val infiniteTransition = rememberInfiniteTransition(label = "hintGlow")
                    val hintPulse by infiniteTransition.animateFloat(
                        initialValue = 0.25f,
                        targetValue = 0.95f,
                        animationSpec = infiniteRepeatable(
                            animation = tween(850, easing = FastOutSlowInEasing),
                            repeatMode = RepeatMode.Reverse,
                        ),
                        label = "hintAlpha",
                    )

                    val winBounce by animateFloatAsState(
                        targetValue = if (session.isCompleted) 1.035f else 1f,
                        animationSpec = spring(
                            dampingRatio = Spring.DampingRatioMediumBouncy,
                            stiffness = Spring.StiffnessLow,
                        ),
                        label = "winBoardBounce",
                    )

                    Box(modifier = Modifier.fillMaxSize()) {
                        // 1) Wooden puzzle tray background panel
                        Canvas(modifier = Modifier.fillMaxSize()) {
                            // Recessed tray box
                            drawRoundRect(
                                color = OakDeep.copy(alpha = 0.35f),
                                topLeft = Offset(boardLayout.trayLeft, boardLayout.trayTop + 4f),
                                size = Size(boardLayout.trayW, boardLayout.trayH),
                                cornerRadius = CornerRadius(24.dp.toPx(), 24.dp.toPx()),
                            )
                            drawRoundRect(
                                color = BirchWarm.copy(alpha = 0.85f),
                                topLeft = Offset(boardLayout.trayLeft, boardLayout.trayTop),
                                size = Size(boardLayout.trayW, boardLayout.trayH),
                                cornerRadius = CornerRadius(24.dp.toPx(), 24.dp.toPx()),
                            )
                            drawRoundRect(
                                color = OakDeep.copy(alpha = 0.65f),
                                topLeft = Offset(boardLayout.trayLeft, boardLayout.trayTop),
                                size = Size(boardLayout.trayW, boardLayout.trayH),
                                cornerRadius = CornerRadius(24.dp.toPx(), 24.dp.toPx()),
                                style = Stroke(width = 2.dp.toPx()),
                            )
                        }

                        // 2) Carved Oak Puzzle Board
                        Box(
                            modifier = Modifier
                                .offset {
                                    IntOffset(
                                        (boardLayout.boardLeft - frameThickness).roundToInt(),
                                        (boardLayout.boardTop - frameThickness).roundToInt(),
                                    )
                                }
                                .size(
                                    width = with(density) { (boardLayout.boardW + frameThickness * 2).toDp() },
                                    height = with(density) { (boardLayout.boardH + frameThickness * 2).toDp() },
                                )
                                .graphicsLayer {
                                    scaleX = winBounce
                                    scaleY = winBounce
                                }
                                .pointerInput(session.selectedPieceId, boardLayout) {
                                    detectTapGestures { localOffset ->
                                        val innerX = localOffset.x - frameThickness
                                        val innerY = localOffset.y - frameThickness
                                        if (innerX in 0f..boardLayout.boardW && innerY in 0f..boardLayout.boardH) {
                                            val tapCol = (innerX / boardLayout.cellSize).toInt().coerceIn(0, cols - 1)
                                            val tapRow = (innerY / boardLayout.cellSize).toInt().coerceIn(0, rows - 1)
                                            val snapped = onBoardSlotTap(tapRow, tapCol)
                                            if (snapped && settings.hapticsEnabled) {
                                                haptics.performHapticFeedback(HapticFeedbackType.LongPress)
                                            }
                                        } else {
                                            onInteraction()
                                        }
                                    }
                                },
                        ) {
                            WoodenBoardFrame(
                                prepared = prepared,
                                pieces = session.pieces,
                                cellSize = boardLayout.cellSize,
                                frameThickness = frameThickness,
                                showGhostImage = !settings.freeBoardModeEnabled,
                                showPeekImage = session.showPeekImage,
                                hintPieceId = session.hintPieceId,
                                hintPulse = hintPulse,
                                selectedPieceId = session.selectedPieceId,
                                isCompleted = session.isCompleted,
                            )
                        }

                        // 3) Placed pieces locked flush inside the board cavity
                        session.pieces.filter { it.placed }.forEach { piece ->
                            val sliced = prepared.pieces[piece.id]
                            val padDraw = boardLayout.cellSize * JigsawGeometry.TAB_PAD_RATIO
                            val depthDraw = boardLayout.cellSize * JigsawGeometry.WOOD_DEPTH_RATIO
                            val drawW = boardLayout.cellSize + padDraw * 2
                            val drawH = boardLayout.cellSize + padDraw * 2 + depthDraw
                            val left = boardLayout.boardLeft + piece.col * boardLayout.cellSize - padDraw
                            val top = boardLayout.boardTop + piece.row * boardLayout.cellSize - padDraw

                            Canvas(
                                modifier = Modifier
                                    .offset { IntOffset(left.roundToInt(), top.roundToInt()) }
                                    .size(
                                        width = with(density) { drawW.toDp() },
                                        height = with(density) { drawH.toDp() },
                                    )
                                    .graphicsLayer {
                                        scaleX = if (session.isCompleted) winBounce else 1f
                                        scaleY = if (session.isCompleted) winBounce else 1f
                                        alpha = if (session.isCompleted) 0f else 1f
                                    },
                            ) {
                                drawImage(
                                    image = sliced.pieceBitmap,
                                    dstSize = IntSize(size.width.roundToInt(), size.height.roundToInt()),
                                )
                            }
                        }

                        // When completed, show crisp seamless painting inside the frame so seams vanish softly
                        if (session.isCompleted) {
                            Canvas(
                                modifier = Modifier
                                    .offset {
                                        IntOffset(
                                            boardLayout.boardLeft.roundToInt(),
                                            boardLayout.boardTop.roundToInt(),
                                        )
                                    }
                                    .size(
                                        width = with(density) { boardLayout.boardW.toDp() },
                                        height = with(density) { boardLayout.boardH.toDp() },
                                    )
                                    .graphicsLayer {
                                        scaleX = winBounce
                                        scaleY = winBounce
                                    }
                                    .clip(RoundedCornerShape(10.dp)),
                            ) {
                                drawImage(
                                    image = prepared.fullImage,
                                    dstSize = IntSize(size.width.roundToInt(), size.height.roundToInt()),
                                )
                            }
                        }

                        // 4) Interactive unplaced wooden pieces (either neatly seated in tray or loose on table)
                        val loosePieces = session.pieces.filter { !it.placed }
                        val trayCount = loosePieces.size.coerceAtLeast(1)
                        val traySlots = remember(boardLayout, session.pieces.size, isWide) {
                            computeTraySlotCenters(boardLayout, session.pieces.size, isWide)
                        }

                        var activeDragPieceId by remember { mutableIntStateOf(-1) }

                        loosePieces.forEach { piece ->
                            val sliced = prepared.pieces[piece.id]
                            val traySlot = traySlots[piece.trayOrder.coerceIn(0, traySlots.lastIndex)]
                            val restCenterX = if (piece.inTray) traySlot.x else piece.stageX
                            val restCenterY = if (piece.inTray) traySlot.y else piece.stageY
                            val slotCenterX = boardLayout.boardLeft + (piece.col + 0.5f) * boardLayout.cellSize
                            val slotCenterY = boardLayout.boardTop + (piece.row + 0.5f) * boardLayout.cellSize

                            // Pieces shrink gently inside tray so all fit comfortably; lift to full board scale on drag!
                            val restScale = if (piece.inTray) {
                                (traySlot.maxPieceSpan / (boardLayout.cellSize * 1.48f)).coerceIn(0.46f, 0.90f)
                            } else {
                                0.88f
                            }

                            val isHinted = session.hintPieceId == piece.id
                            val isSelected = session.selectedPieceId == piece.id
                            val isDragged = activeDragPieceId == piece.id

                            DraggableWoodenPiece(
                                piece = piece,
                                pieceBitmap = sliced.pieceBitmap,
                                cellSize = boardLayout.cellSize,
                                restCenterX = restCenterX,
                                restCenterY = restCenterY,
                                restScale = restScale,
                                stageW = stageW,
                                stageH = stageH,
                                slotCenterX = slotCenterX,
                                slotCenterY = slotCenterY,
                                isHinted = isHinted,
                                hintPulse = hintPulse,
                                isSelected = isSelected,
                                zOrder = if (isDragged) 20f else if (isSelected) 12f else if (isHinted) 8f else (2f + piece.trayOrder * 0.05f),
                                hapticsEnabled = settings.hapticsEnabled,
                                onDragStateChange = { dragging ->
                                    if (dragging) {
                                        activeDragPieceId = piece.id
                                        onInteraction()
                                    } else if (activeDragPieceId == piece.id) {
                                        activeDragPieceId = -1
                                    }
                                },
                                onTap = {
                                    onPieceTap(piece.id)
                                },
                                onDrop = { dropCx, dropCy ->
                                    val margin = boardLayout.cellSize * 0.42f
                                    val clampedX = dropCx.coerceIn(margin, (stageW - margin).coerceAtLeast(margin))
                                    val clampedY = dropCy.coerceIn(margin, (stageH - margin).coerceAtLeast(margin))
                                    val insideBoardZone = dropCy <= boardLayout.trayTop - boardLayout.cellSize * 0.05f ||
                                        (isWide && dropCx <= boardLayout.trayLeft - boardLayout.cellSize * 0.05f)
                                    val snapped = onPieceDropped(
                                        piece.id,
                                        dropCx,
                                        dropCy,
                                        slotCenterX,
                                        slotCenterY,
                                        boardLayout.cellSize * 0.42f,
                                        insideBoardZone,
                                        clampedX,
                                        clampedY,
                                    )
                                    if (snapped && settings.hapticsEnabled) {
                                        haptics.performHapticFeedback(HapticFeedbackType.LongPress)
                                    }
                                    snapped
                                },
                            )
                        }

                        // 5) Tactile wooden star confetti burst on victory
                        if (session.isCompleted) {
                            WoodenConfettiOverlay(modifier = Modifier.fillMaxSize())
                        }
                    }
                }
            }
        }

        // Victory wooden stamp celebration dialog overlay
        AnimatedVisibility(
            visible = session.isCompleted,
            enter = fadeIn(tween(240)) + scaleIn(
                initialScale = 0.84f,
                animationSpec = spring(dampingRatio = Spring.DampingRatioMediumBouncy),
            ),
            exit = fadeOut(tween(150)),
            modifier = Modifier.fillMaxSize(),
        ) {
            Box(
                contentAlignment = Alignment.BottomCenter,
                modifier = Modifier
                    .fillMaxSize()
                    .background(WalnutDark.copy(alpha = 0.25f))
                    .windowInsetsPadding(WindowInsets.safeDrawing)
                    .padding(horizontal = 20.dp, vertical = 22.dp),
            ) {
                Surface(
                    shape = RoundedCornerShape(30.dp),
                    color = BirchLight,
                    shadowElevation = 14.dp,
                    modifier = Modifier
                        .fillMaxWidth()
                        .border(3.dp, HoneyAmber, RoundedCornerShape(30.dp)),
                ) {
                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally,
                        modifier = Modifier.padding(horizontal = 20.dp, vertical = 18.dp),
                    ) {
                        Box(
                            contentAlignment = Alignment.Center,
                            modifier = Modifier
                                .size(58.dp)
                                .shadow(5.dp, RoundedCornerShape(18.dp))
                                .clip(RoundedCornerShape(18.dp))
                                .background(HoneyAmber)
                                .border(2.dp, PureWhite, RoundedCornerShape(18.dp)),
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.WorkspacePremium,
                                contentDescription = null,
                                tint = PureWhite,
                                modifier = Modifier.size(34.dp),
                            )
                        }
                        Spacer(modifier = Modifier.height(8.dp))
                        Text(
                            text = stringResource(R.string.win_title),
                            style = MaterialTheme.typography.headlineMedium,
                            color = WalnutDark,
                        )
                        Text(
                            text = stringResource(
                                R.string.win_stamp_earned,
                                stringResource(animal.nameZhRes),
                                stringResource(session.difficulty.labelRes),
                            ),
                            style = MaterialTheme.typography.bodyLarge,
                            color = EspressoText,
                        )
                        Text(
                            text = stringResource(
                                R.string.win_time_format,
                                session.elapsedSeconds.coerceAtLeast(1),
                            ),
                            style = MaterialTheme.typography.bodyMedium,
                            color = CocoaMuted,
                        )
                        Spacer(modifier = Modifier.height(16.dp))

                        WoodenButton(
                            onClick = onNextAnimal,
                            containerColor = SageLeaf,
                            edgeColor = SageDeep,
                            cornerRadius = 18.dp,
                            depth = 4.dp,
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("win_next_animal_button"),
                        ) {
                            Text(
                                text = stringResource(R.string.action_next_animal),
                                style = MaterialTheme.typography.titleLarge,
                                color = PureWhite,
                            )
                        }
                        Spacer(modifier = Modifier.height(10.dp))

                        Row(
                            horizontalArrangement = Arrangement.spacedBy(10.dp),
                            modifier = Modifier.fillMaxWidth(),
                        ) {
                            WoodenButton(
                                onClick = onPlayAgain,
                                containerColor = HoneyAmber,
                                edgeColor = HoneyDeep,
                                cornerRadius = 16.dp,
                                depth = 3.dp,
                                modifier = Modifier
                                    .weight(1f)
                                    .testTag("win_play_again_button"),
                            ) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(4.dp),
                                ) {
                                    Icon(
                                        imageVector = Icons.Rounded.Refresh,
                                        contentDescription = null,
                                        tint = PureWhite,
                                        modifier = Modifier.size(18.dp),
                                    )
                                    Text(
                                        text = stringResource(R.string.action_play_again),
                                        style = MaterialTheme.typography.labelLarge,
                                        color = PureWhite,
                                    )
                                }
                            }
                            WoodenButton(
                                onClick = onBackHome,
                                containerColor = BirchWarm,
                                edgeColor = OakDeep,
                                cornerRadius = 16.dp,
                                depth = 3.dp,
                                modifier = Modifier
                                    .weight(1f)
                                    .testTag("win_back_toybox_button"),
                            ) {
                                Text(
                                    text = stringResource(R.string.action_back_toybox),
                                    style = MaterialTheme.typography.labelLarge,
                                    color = WalnutDark,
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun HoldMagnifierButton(
    onPeekChange: (Boolean) -> Unit,
) {
    val desc = stringResource(R.string.cd_peek_image)
    var pressed by remember { mutableStateOf(false) }

    Box(
        contentAlignment = Alignment.Center,
        modifier = Modifier
            .size(48.dp)
            .shadow(3.dp, RoundedCornerShape(14.dp))
            .clip(RoundedCornerShape(14.dp))
            .background(if (pressed) HoneyAmber else BirchLight)
            .border(1.5.dp, if (pressed) HoneyDeep else OakDeep, RoundedCornerShape(14.dp))
            .semantics { contentDescription = desc }
            .testTag("peek_magnifier_button")
            .pointerInput(Unit) {
                detectTapGestures(
                    onPress = {
                        pressed = true
                        onPeekChange(true)
                        tryAwaitRelease()
                        pressed = false
                        onPeekChange(false)
                    },
                )
            },
    ) {
        Icon(
            imageVector = Icons.Rounded.Search,
            contentDescription = null,
            tint = if (pressed) PureWhite else WalnutDark,
            modifier = Modifier.size(22.dp),
        )
    }
}

@Composable
private fun WoodenBoardFrame(
    prepared: PreparedPuzzleSet,
    pieces: List<PieceRuntimeState>,
    cellSize: Float,
    frameThickness: Float,
    showGhostImage: Boolean,
    showPeekImage: Boolean,
    hintPieceId: Int?,
    hintPulse: Float,
    selectedPieceId: Int?,
    isCompleted: Boolean,
) {
    Canvas(modifier = Modifier.fillMaxSize()) {
        val boardW = cellSize * prepared.difficulty.cols
        val boardH = cellSize * prepared.difficulty.rows
        val frameR = 22.dp.toPx()
        val innerR = 12.dp.toPx()

        // Outer shadow under the wooden frame
        drawRoundRect(
            color = WalnutDark.copy(alpha = 0.25f),
            topLeft = Offset(0f, 8.dp.toPx()),
            size = Size(size.width, size.height),
            cornerRadius = CornerRadius(frameR, frameR),
        )
        // Rich walnut outer wooden board frame
        drawRoundRect(
            color = WalnutFrame,
            topLeft = Offset.Zero,
            size = Size(size.width, size.height),
            cornerRadius = CornerRadius(frameR, frameR),
        )
        drawRoundRect(
            color = Color.White.copy(alpha = 0.14f),
            topLeft = Offset(1.dp.toPx(), 1.dp.toPx()),
            size = Size(size.width - 2.dp.toPx(), size.height - 2.dp.toPx()),
            cornerRadius = CornerRadius(frameR, frameR),
            style = Stroke(width = 2.dp.toPx()),
        )

        // Four decorative wooden dowel pegs in the corners
        val pegInset = frameThickness * 0.48f
        val pegR = (frameThickness * 0.18f).coerceAtLeast(3f)
        val corners = listOf(
            Offset(pegInset, pegInset),
            Offset(size.width - pegInset, pegInset),
            Offset(pegInset, size.height - pegInset),
            Offset(size.width - pegInset, size.height - pegInset),
        )
        corners.forEach { pt ->
            drawCircle(color = OakRecessed.copy(alpha = 0.72f), radius = pegR, center = pt)
            drawCircle(color = WalnutDark.copy(alpha = 0.45f), radius = pegR, center = pt, style = Stroke(1.2f))
        }

        // Recessed oak cavity inside the walnut frame
        drawRoundRect(
            color = OakRecessed,
            topLeft = Offset(frameThickness, frameThickness),
            size = Size(boardW, boardH),
            cornerRadius = CornerRadius(innerR, innerR),
        )
        // Inner top-left shadow lip to convey carved depth
        drawRoundRect(
            color = WalnutDark.copy(alpha = 0.24f),
            topLeft = Offset(frameThickness, frameThickness),
            size = Size(boardW, boardH),
            cornerRadius = CornerRadius(innerR, innerR),
            style = Stroke(width = 4.dp.toPx()),
        )

        // Ghost reference art (soft low-alpha) or full bright art while holding Magnifier
        if (showPeekImage || (showGhostImage && !isCompleted)) {
            translate(left = frameThickness, top = frameThickness) {
                drawImage(
                    image = prepared.fullImage,
                    dstSize = IntSize(boardW.roundToInt(), boardH.roundToInt()),
                    alpha = if (showPeekImage) 0.96f else 0.22f,
                )
            }
        }

        // Exact carved jigsaw socket outlines inside the oak cavity
        if (!isCompleted) {
            val activeSelection = selectedPieceId != null
            prepared.pieces.forEachIndexed { idx, sliced ->
                val runtime = pieces.firstOrNull { it.id == idx }
                val isPlaced = runtime?.placed == true
                if (!isPlaced) {
                    val slotLeft = frameThickness + sliced.col * cellSize
                    val slotTop = frameThickness + sliced.row * cellSize
                    val isHintSlot = hintPieceId == idx

                    translate(left = slotLeft, top = slotTop) {
                        scale(scaleX = cellSize, scaleY = cellSize, pivot = Offset.Zero) {
                            if (isHintSlot) {
                                drawPath(
                                    path = sliced.socketPath,
                                    color = HoneyGlow.copy(alpha = hintPulse * 0.48f),
                                )
                                drawPath(
                                    path = sliced.socketPath,
                                    color = HoneyAmber.copy(alpha = hintPulse),
                                    style = Stroke(
                                        width = 5.5.dp.toPx() / cellSize,
                                        cap = StrokeCap.Round,
                                        join = StrokeJoin.Round,
                                    ),
                                )
                            } else {
                                drawPath(
                                    path = sliced.socketPath,
                                    color = if (activeSelection) {
                                        WalnutFrame.copy(alpha = 0.58f)
                                    } else {
                                        OakLine.copy(alpha = 0.72f)
                                    },
                                    style = Stroke(
                                        width = (if (activeSelection) 2.6.dp.toPx() else 2.dp.toPx()) / cellSize,
                                        cap = StrokeCap.Round,
                                        join = StrokeJoin.Round,
                                    ),
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun DraggableWoodenPiece(
    piece: PieceRuntimeState,
    pieceBitmap: androidx.compose.ui.graphics.ImageBitmap,
    cellSize: Float,
    restCenterX: Float,
    restCenterY: Float,
    restScale: Float,
    stageW: Float,
    stageH: Float,
    slotCenterX: Float,
    slotCenterY: Float,
    isHinted: Boolean,
    hintPulse: Float,
    isSelected: Boolean,
    zOrder: Float,
    hapticsEnabled: Boolean,
    onDragStateChange: (Boolean) -> Unit,
    onTap: () -> Unit,
    onDrop: (Float, Float) -> Boolean,
) {
    val density = LocalDensity.current
    val haptics = LocalHapticFeedback.current
    val fingerLiftPx = with(density) { 28.dp.toPx() }

    val padDraw = cellSize * JigsawGeometry.TAB_PAD_RATIO
    val depthDraw = cellSize * JigsawGeometry.WOOD_DEPTH_RATIO
    val drawW = cellSize + padDraw * 2
    val drawH = cellSize + padDraw * 2 + depthDraw
    val visualCenterOffsetY = (drawH - depthDraw) / 2f

    var isDragging by remember(piece.id) { mutableStateOf(false) }
    var dragX by remember(piece.id) { mutableFloatStateOf(restCenterX) }
    var dragY by remember(piece.id) { mutableFloatStateOf(restCenterY) }
    var velocityTilt by remember(piece.id) { mutableFloatStateOf(0f) }

    // Smoothly spring back to resting position whenever not dragging
    val displayX by animateFloatAsState(
        targetValue = if (isDragging) dragX else restCenterX,
        animationSpec = spring(dampingRatio = 0.72f, stiffness = if (isDragging) 2500f else 360f),
        label = "pieceX_${piece.id}",
    )
    val displayY by animateFloatAsState(
        targetValue = if (isDragging) dragY else restCenterY,
        animationSpec = spring(dampingRatio = 0.72f, stiffness = if (isDragging) 2500f else 360f),
        label = "pieceY_${piece.id}",
    )
    val displayScale by animateFloatAsState(
        targetValue = when {
            isDragging -> 1.08f
            isSelected -> (restScale * 1.15f).coerceAtMost(1.06f)
            else -> restScale
        },
        animationSpec = spring(dampingRatio = 0.65f, stiffness = 450f),
        label = "pieceScale_${piece.id}",
    )
    val displayRotation by animateFloatAsState(
        targetValue = piece.rotationDeg.toFloat() + if (isDragging) velocityTilt else 0f,
        animationSpec = spring(dampingRatio = 0.68f, stiffness = 360f),
        label = "pieceRot_${piece.id}",
    )

    val latestRestX by rememberUpdatedState(restCenterX)
    val latestRestY by rememberUpdatedState(restCenterY)
    val latestRotation by rememberUpdatedState(displayRotation)
    val latestScale by rememberUpdatedState(displayScale)
    val latestOnTap by rememberUpdatedState(onTap)
    val latestOnDrop by rememberUpdatedState(onDrop)
    val latestOnDragChange by rememberUpdatedState(onDragStateChange)
    val latestHapticsEnabled by rememberUpdatedState(hapticsEnabled)

    // Ensure touch target is always generous (>= 48dp visual)
    val leftPx = displayX - drawW / 2f
    val topPx = displayY - visualCenterOffsetY

    Box(
        modifier = Modifier
            .zIndex(zOrder)
            .offset { IntOffset(leftPx.roundToInt(), topPx.roundToInt()) }
            .size(
                width = with(density) { drawW.toDp() },
                height = with(density) { drawH.toDp() },
            )
            .graphicsLayer {
                scaleX = displayScale
                scaleY = displayScale
                rotationZ = displayRotation
            }
            .pointerInput(piece.id) {
                awaitEachGesture {
                    val down = awaitFirstDown(requireUnconsumed = false)
                    val touchSlop = viewConfiguration.touchSlop
                    var dragged = false
                    var totalStageDx = 0f
                    var totalStageDy = 0f
                    var currentCx = latestRestX
                    var currentCy = latestRestY

                    while (true) {
                        val event = awaitPointerEvent()
                        val change = event.changes.firstOrNull { it.id == down.id } ?: break
                        if (!change.pressed) {
                            change.consume()
                            break
                        }
                        val localDelta = change.positionChange()
                        val rad = Math.toRadians(latestRotation.toDouble())
                        val cosA = cos(rad).toFloat()
                        val sinA = sin(rad).toFloat()
                        val stageDx = (localDelta.x * cosA - localDelta.y * sinA) * latestScale
                        val stageDy = (localDelta.x * sinA + localDelta.y * cosA) * latestScale

                        totalStageDx += stageDx
                        totalStageDy += stageDy

                        if (!dragged && kotlin.math.hypot(totalStageDx, totalStageDy) > touchSlop) {
                            dragged = true
                            isDragging = true
                            latestOnDragChange(true)
                            if (latestHapticsEnabled) {
                                haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                            }
                            currentCx = latestRestX + totalStageDx
                            currentCy = latestRestY + totalStageDy - fingerLiftPx
                            dragX = currentCx
                            dragY = currentCy
                            change.consume()
                        } else if (dragged) {
                            currentCx += stageDx
                            currentCy += stageDy
                            dragX = currentCx.coerceIn(0f, stageW)
                            dragY = currentCy.coerceIn(0f, stageH)
                            velocityTilt = (stageDx * 0.45f).coerceIn(-5f, 5f)
                            change.consume()
                        }
                    }

                    velocityTilt = 0f
                    if (dragged) {
                        val snapped = latestOnDrop(dragX, dragY)
                        isDragging = false
                        latestOnDragChange(false)
                        if (!snapped) {
                            dragX = latestRestX
                            dragY = latestRestY
                        }
                    } else {
                        latestOnTap()
                    }
                }
            },
    ) {
        Canvas(modifier = Modifier.fillMaxSize()) {
            // Soft floating shadow when lifted or selected
            if (isDragging || isSelected) {
                drawCircle(
                    color = WalnutDark.copy(alpha = if (isDragging) 0.28f else 0.18f),
                    radius = size.minDimension * 0.36f,
                    center = Offset(size.width / 2f, size.height / 2f + if (isDragging) 14f else 8f),
                )
            }
            // Honey glow ring when idle-hinted or tap-selected
            if (isHinted || isSelected) {
                val glowAlpha = if (isSelected) 0.55f else hintPulse * 0.52f
                drawCircle(
                    color = HoneyGlow.copy(alpha = glowAlpha),
                    radius = size.minDimension * 0.44f,
                    center = Offset(size.width / 2f, size.height / 2f - depthDraw * 0.3f),
                )
            }
            drawImage(
                image = pieceBitmap,
                dstSize = IntSize(size.width.roundToInt(), size.height.roundToInt()),
            )
        }
    }
}

private data class StageLayout(
    val boardLeft: Float,
    val boardTop: Float,
    val boardW: Float,
    val boardH: Float,
    val cellSize: Float,
    val trayLeft: Float,
    val trayTop: Float,
    val trayW: Float,
    val trayH: Float,
)

private data class TraySlot(
    val x: Float,
    val y: Float,
    val maxPieceSpan: Float,
)

private fun computeStageLayout(
    stageW: Float,
    stageH: Float,
    isWide: Boolean,
    cols: Int,
    rows: Int,
    framePx: Float,
    gapPx: Float,
): StageLayout {
    return if (isWide) {
        // Side-by-side landscape / tablet workshop
        val maxBoardW = stageW * 0.58f - framePx * 2
        val maxBoardH = stageH - framePx * 2 - gapPx
        val cell = min(maxBoardW / cols, maxBoardH / rows).coerceAtLeast(48f)
        val boardW = cell * cols
        val boardH = cell * rows
        val trayLeft = framePx * 2 + boardW + gapPx
        val trayW = (stageW - trayLeft).coerceAtLeast(120f)
        val totalW = boardW + framePx * 2 + gapPx + trayW
        val startX = ((stageW - totalW) / 2f).coerceAtLeast(0f)
        StageLayout(
            boardLeft = startX + framePx,
            boardTop = (stageH - boardH) / 2f,
            boardW = boardW,
            boardH = boardH,
            cellSize = cell,
            trayLeft = startX + framePx * 2 + boardW + gapPx,
            trayTop = gapPx * 0.5f,
            trayW = trayW,
            trayH = (stageH - gapPx).coerceAtLeast(120f),
        )
    } else {
        // Portrait handheld: generous carved oak board above, organized wooden tray below
        val maxBoardW = stageW - framePx * 2 - 8f
        val trayRatio = if (cols * rows <= 4) 0.28f else 0.34f
        val maxBoardH = stageH * (1f - trayRatio) - framePx * 2 - gapPx
        val cell = min(maxBoardW / cols, maxBoardH / rows).coerceAtLeast(48f)
        val boardW = cell * cols
        val boardH = cell * rows
        val boardOuterH = boardH + framePx * 2
        val trayTop = boardOuterH + gapPx
        val trayH = (stageH - trayTop).coerceAtLeast(120f)
        val verticalSlack = ((stageH - (boardOuterH + gapPx + trayH)) / 2f).coerceAtLeast(0f)
        StageLayout(
            boardLeft = (stageW - boardW) / 2f,
            boardTop = verticalSlack + framePx,
            boardW = boardW,
            boardH = boardH,
            cellSize = cell,
            trayLeft = 4f,
            trayTop = verticalSlack + trayTop,
            trayW = (stageW - 8f).coerceAtLeast(160f),
            trayH = trayH,
        )
    }
}

private fun computeTraySlotCenters(
    layout: StageLayout,
    pieceCount: Int,
    isWide: Boolean,
): List<TraySlot> {
    val cols: Int
    val rows: Int
    if (isWide) {
        cols = if (pieceCount <= 6) 2 else 3
        rows = ceil(pieceCount.toFloat() / cols).toInt().coerceAtLeast(1)
    } else {
        rows = if (pieceCount <= 4) 1 else if (pieceCount <= 6) 2 else 2
        cols = ceil(pieceCount.toFloat() / rows).toInt().coerceAtLeast(1)
    }
    val cellW = layout.trayW / cols
    val cellH = layout.trayH / rows
    val maxSpan = min(cellW, cellH) * 0.90f

    return List(pieceCount) { index ->
        val r = index / cols
        val c = index % cols
        TraySlot(
            x = layout.trayLeft + (c + 0.5f) * cellW,
            y = layout.trayTop + (r + 0.5f) * cellH,
            maxPieceSpan = maxSpan,
        )
    }
}

private data class ConfettiStar(
    val startX: Float,
    val speedY: Float,
    val driftX: Float,
    val radius: Float,
    val spinSpeed: Float,
    val color: Color,
    val delayFraction: Float,
)

@Composable
private fun WoodenConfettiOverlay(modifier: Modifier = Modifier) {
    val stars = remember {
        val colors = listOf(HoneyAmber, HoneyGlow, SageLeaf, BerryCoral, SkyToy, PureWhite)
        val rng = Random(42)
        List(28) {
            ConfettiStar(
                startX = rng.nextFloat(),
                speedY = 0.55f + rng.nextFloat() * 0.65f,
                driftX = (rng.nextFloat() - 0.5f) * 0.22f,
                radius = 9f + rng.nextFloat() * 10f,
                spinSpeed = (rng.nextFloat() - 0.5f) * 320f,
                color = colors[it % colors.size],
                delayFraction = rng.nextFloat() * 0.35f,
            )
        }
    }

    var progress by remember { mutableFloatStateOf(0f) }
    LaunchedEffect(Unit) {
        val steps = 90
        for (i in 0..steps) {
            progress = i.toFloat() / steps
            delay(20L)
        }
    }

    Canvas(modifier = modifier) {
        stars.forEach { star ->
            val localT = ((progress - star.delayFraction) / (1f - star.delayFraction)).coerceIn(0f, 1f)
            if (localT > 0f && localT < 1f) {
                val x = (star.startX + star.driftX * localT) * size.width
                val y = (-0.08f + star.speedY * localT * 1.15f) * size.height
                val alpha = (1f - localT * localT).coerceIn(0f, 1f)
                val starPath = buildStarPath(
                    cx = x,
                    cy = y,
                    outerR = star.radius,
                    innerR = star.radius * 0.48f,
                    angleDeg = star.spinSpeed * localT,
                )
                drawPath(path = starPath, color = star.color.copy(alpha = alpha))
            }
        }
    }
}

private fun buildStarPath(
    cx: Float,
    cy: Float,
    outerR: Float,
    innerR: Float,
    angleDeg: Float,
): Path {
    val path = Path()
    val radOffset = Math.toRadians(angleDeg.toDouble())
    for (i in 0 until 10) {
        val r = if (i % 2 == 0) outerR else innerR
        val angle = radOffset + i * Math.PI / 5.0
        val x = cx + (r * cos(angle)).toFloat()
        val y = cy + (r * sin(angle)).toFloat()
        if (i == 0) path.moveTo(x, y) else path.lineTo(x, y)
    }
    path.close()
    return path
}
