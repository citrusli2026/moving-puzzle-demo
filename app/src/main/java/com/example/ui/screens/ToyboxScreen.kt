package com.example.ui.screens

import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.Extension
import androidx.compose.material.icons.rounded.Lock
import androidx.compose.material.icons.rounded.RotateRight
import androidx.compose.material.icons.rounded.WorkspacePremium
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalInspectionMode
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import coil.compose.AsyncImage
import com.example.R
import com.example.data.local.ParentSettingsEntity
import com.example.data.local.PuzzleProgressEntity
import com.example.model.AnimalCatalog
import com.example.model.AnimalItem
import com.example.model.PuzzleDifficulty
import com.example.ui.components.BirchTableBackground
import com.example.ui.components.DifficultyPegChip
import com.example.ui.components.StampStarsRow
import com.example.ui.components.WoodenButton
import com.example.ui.theme.BirchLight
import com.example.ui.theme.BirchWarm
import com.example.ui.theme.CocoaMuted
import com.example.ui.theme.EspressoText
import com.example.ui.theme.HoneyAmber
import com.example.ui.theme.HoneyDeep
import com.example.ui.theme.OakDeep
import com.example.ui.theme.OakRecessed
import com.example.ui.theme.PureWhite
import com.example.ui.theme.SageDeep
import com.example.ui.theme.SageLeaf
import com.example.ui.theme.WalnutDark
import com.example.ui.theme.WalnutFrame

@Composable
fun ToyboxScreen(
    selectedDifficulty: PuzzleDifficulty,
    progressList: List<PuzzleProgressEntity>,
    settings: ParentSettingsEntity,
    onSelectDifficulty: (PuzzleDifficulty) -> Unit,
    onOpenAnimal: (AnimalItem) -> Unit,
    onOpenAlbum: () -> Unit,
    onOpenParentCorner: () -> Unit,
) {
    val totalPossibleStamps = AnimalCatalog.all.size * PuzzleDifficulty.entries.size
    val totalEarnedStamps = remember(progressList) {
        progressList.count { it.completed }
    }

    BirchTableBackground {
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            modifier = Modifier
                .fillMaxSize()
                .windowInsetsPadding(WindowInsets.safeDrawing)
                .padding(horizontal = 16.dp, vertical = 12.dp),
        ) {
            // Top wooden workshop header
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween,
                modifier = Modifier
                    .fillMaxWidth()
                    .widthIn(max = 880.dp),
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                    modifier = Modifier.weight(1f),
                ) {
                    Box(
                        contentAlignment = Alignment.Center,
                        modifier = Modifier
                            .size(48.dp)
                            .shadow(4.dp, RoundedCornerShape(14.dp))
                            .clip(RoundedCornerShape(14.dp))
                            .background(HoneyAmber)
                            .border(2.dp, PureWhite.copy(alpha = 0.5f), RoundedCornerShape(14.dp)),
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Extension,
                            contentDescription = null,
                            tint = PureWhite,
                            modifier = Modifier.size(28.dp),
                        )
                    }
                    Column {
                        Text(
                            text = stringResource(R.string.app_name),
                            style = MaterialTheme.typography.headlineSmall,
                            color = WalnutDark,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                        )
                        Text(
                            text = stringResource(R.string.home_subtitle),
                            style = MaterialTheme.typography.bodyMedium,
                            color = CocoaMuted,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                        )
                    }
                }

                Spacer(modifier = Modifier.width(8.dp))

                Row(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    WoodenButton(
                        onClick = onOpenAlbum,
                        containerColor = SageLeaf,
                        edgeColor = SageDeep,
                        cornerRadius = 16.dp,
                        depth = 3.dp,
                        modifier = Modifier.testTag("open_album_button"),
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(4.dp),
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.WorkspacePremium,
                                contentDescription = stringResource(R.string.stamp_album_label),
                                tint = PureWhite,
                                modifier = Modifier.size(20.dp),
                            )
                            Text(
                                text = "$totalEarnedStamps/$totalPossibleStamps",
                                style = MaterialTheme.typography.labelLarge,
                                color = PureWhite,
                            )
                        }
                    }

                    Surface(
                        onClick = onOpenParentCorner,
                        shape = CircleShape,
                        color = BirchLight,
                        shadowElevation = 3.dp,
                        modifier = Modifier
                            .size(48.dp)
                            .border(1.5.dp, OakDeep, CircleShape)
                            .testTag("open_parent_corner_button"),
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            Icon(
                                imageVector = Icons.Rounded.Lock,
                                contentDescription = stringResource(R.string.parent_corner_label),
                                tint = WalnutFrame,
                                modifier = Modifier.size(22.dp),
                            )
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(14.dp))

            // Difficulty tray bar + mode badges
            Surface(
                shape = RoundedCornerShape(20.dp),
                color = OakRecessed.copy(alpha = 0.55f),
                modifier = Modifier
                    .fillMaxWidth()
                    .widthIn(max = 880.dp)
                    .border(1.5.dp, OakDeep.copy(alpha = 0.6f), RoundedCornerShape(20.dp)),
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween,
                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 8.dp),
                ) {
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        PuzzleDifficulty.entries.forEach { diff ->
                            DifficultyPegChip(
                                difficulty = diff,
                                selected = diff == selectedDifficulty,
                                onClick = { onSelectDifficulty(diff) },
                            )
                        }
                    }

                    if (settings.rotationModeEnabled || settings.freeBoardModeEnabled) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(4.dp),
                            modifier = Modifier
                                .clip(RoundedCornerShape(12.dp))
                                .background(WalnutFrame.copy(alpha = 0.14f))
                                .padding(horizontal = 8.dp, vertical = 6.dp),
                        ) {
                            Icon(
                                imageVector = if (settings.rotationModeEnabled) {
                                    Icons.Rounded.RotateRight
                                } else {
                                    Icons.Rounded.AutoAwesome
                                },
                                contentDescription = null,
                                tint = WalnutDark,
                                modifier = Modifier.size(16.dp),
                            )
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(14.dp))

            // Responsive wooden animal card shelf
            BoxWithConstraints(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxWidth()
                    .widthIn(max = 880.dp),
            ) {
                val columns = if (maxWidth >= 620.dp) 4 else 2
                LazyVerticalGrid(
                    columns = GridCells.Fixed(columns),
                    verticalArrangement = Arrangement.spacedBy(14.dp),
                    horizontalArrangement = Arrangement.spacedBy(14.dp),
                    contentPadding = PaddingValues(bottom = 18.dp),
                    modifier = Modifier.fillMaxSize(),
                ) {
                    items(AnimalCatalog.all, key = { it.id }) { animal ->
                        val earnedCount = remember(progressList, animal.id) {
                            progressList.count { it.animalId == animal.id && it.completed }
                        }
                        val currentDiffDone = remember(progressList, animal.id, selectedDifficulty) {
                            progressList.any {
                                it.animalId == animal.id &&
                                    it.difficultyId == selectedDifficulty.id &&
                                    it.completed
                            }
                        }
                        WoodenAnimalCard(
                            animal = animal,
                            earnedCount = earnedCount,
                            currentDiffDone = currentDiffDone,
                            onClick = { onOpenAnimal(animal) },
                        )
                    }
                }
            }

            // Wooden workshop status footer pill
            Surface(
                shape = RoundedCornerShape(16.dp),
                color = BirchLight.copy(alpha = 0.78f),
                modifier = Modifier
                    .widthIn(max = 520.dp)
                    .border(1.dp, OakDeep.copy(alpha = 0.5f), RoundedCornerShape(16.dp)),
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    modifier = Modifier.padding(horizontal = 16.dp, vertical = 8.dp),
                ) {
                    Icon(
                        imageVector = Icons.Rounded.WorkspacePremium,
                        contentDescription = null,
                        tint = HoneyDeep,
                        modifier = Modifier.size(18.dp),
                    )
                    Text(
                        text = stringResource(
                            R.string.stamps_count_format,
                            totalEarnedStamps,
                            totalPossibleStamps,
                        ),
                        style = MaterialTheme.typography.bodyMedium,
                        color = EspressoText,
                    )
                }
            }
        }
    }
}

@Composable
private fun WoodenAnimalCard(
    animal: AnimalItem,
    earnedCount: Int,
    currentDiffDone: Boolean,
    onClick: () -> Unit,
) {
    val interaction = remember { MutableInteractionSource() }
    val pressed by interaction.collectIsPressedAsState()
    val scale by animateFloatAsState(
        targetValue = if (pressed) 0.96f else 1f,
        animationSpec = spring(stiffness = Spring.StiffnessMediumLow),
        label = "animalCardScale",
    )

    val previewPainter = if (LocalInspectionMode.current) {
        painterResource(animal.imageRes)
    } else {
        null
    }

    Box(
        modifier = Modifier
            .scale(scale)
            .shadow(elevation = 6.dp, shape = RoundedCornerShape(24.dp))
            .clip(RoundedCornerShape(24.dp))
            .background(WalnutFrame)
            .padding(bottom = 5.dp)
            .clip(RoundedCornerShape(22.dp))
            .background(BirchLight)
            .border(2.dp, OakDeep.copy(alpha = 0.65f), RoundedCornerShape(22.dp))
            .clickable(interactionSource = interaction, indication = null, onClick = onClick)
            .testTag("animal_card_${animal.id}"),
    ) {
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            modifier = Modifier
                .fillMaxWidth()
                .padding(10.dp),
        ) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .aspectRatio(1f)
                    .clip(RoundedCornerShape(16.dp))
                    .background(animal.tintColor)
                    .border(2.dp, OakRecessed, RoundedCornerShape(16.dp)),
            ) {
                AsyncImage(
                    model = animal.imageRes,
                    contentDescription = stringResource(animal.nameZhRes),
                    placeholder = previewPainter,
                    error = previewPainter,
                    contentScale = ContentScale.Crop,
                    modifier = Modifier.fillMaxSize(),
                )

                // Completed stamp corner badge for the active difficulty
                if (currentDiffDone) {
                    Box(
                        contentAlignment = Alignment.Center,
                        modifier = Modifier
                            .align(Alignment.TopEnd)
                            .padding(8.dp)
                            .size(32.dp)
                            .shadow(3.dp, CircleShape)
                            .clip(CircleShape)
                            .background(HoneyAmber)
                            .border(2.dp, PureWhite, CircleShape),
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.WorkspacePremium,
                            contentDescription = null,
                            tint = PureWhite,
                            modifier = Modifier.size(18.dp),
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(10.dp))

            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween,
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 4.dp),
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = stringResource(animal.nameZhRes),
                        style = MaterialTheme.typography.titleLarge,
                        color = EspressoText,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                    Text(
                        text = stringResource(animal.nameEnRes),
                        style = MaterialTheme.typography.labelMedium,
                        color = animal.accentColor,
                    )
                }

                Surface(
                    shape = RoundedCornerShape(12.dp),
                    color = BirchWarm,
                ) {
                    StampStarsRow(
                        earnedCount = earnedCount,
                        totalCount = 3,
                        starSize = 15.dp,
                        modifier = Modifier.padding(horizontal = 6.dp, vertical = 4.dp),
                    )
                }
            }
        }
    }
}
