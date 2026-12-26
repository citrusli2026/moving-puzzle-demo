package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.rounded.Lock
import androidx.compose.material.icons.rounded.WorkspacePremium
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalInspectionMode
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import coil.compose.AsyncImage
import com.example.R
import com.example.data.local.PuzzleProgressEntity
import com.example.model.AnimalCatalog
import com.example.model.PuzzleDifficulty
import com.example.ui.components.BirchTableBackground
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
import com.example.ui.theme.SageSoft
import com.example.ui.theme.WalnutDark
import com.example.ui.theme.WalnutFrame

@Composable
fun AlbumScreen(
    progressList: List<PuzzleProgressEntity>,
    onBack: () -> Unit,
    onPlayAnimal: (String, PuzzleDifficulty) -> Unit,
) {
    BackHandler(onBack = onBack)

    val totalPossible = AnimalCatalog.all.size * PuzzleDifficulty.entries.size
    val totalEarned = remember(progressList) { progressList.count { it.completed } }

    BirchTableBackground {
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            modifier = Modifier
                .fillMaxSize()
                .windowInsetsPadding(WindowInsets.safeDrawing)
                .padding(horizontal = 16.dp, vertical = 12.dp),
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier
                    .fillMaxWidth()
                    .widthIn(max = 820.dp),
            ) {
                Surface(
                    onClick = onBack,
                    shape = CircleShape,
                    color = BirchLight,
                    shadowElevation = 3.dp,
                    modifier = Modifier
                        .size(48.dp)
                        .border(1.5.dp, OakDeep, CircleShape)
                        .testTag("album_back_button"),
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Rounded.ArrowBack,
                            contentDescription = stringResource(R.string.action_back_toybox),
                            tint = WalnutDark,
                        )
                    }
                }

                Spacer(modifier = Modifier.width(12.dp))

                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = stringResource(R.string.album_title),
                        style = MaterialTheme.typography.headlineSmall,
                        color = WalnutDark,
                    )
                    Text(
                        text = stringResource(R.string.album_subtitle),
                        style = MaterialTheme.typography.bodyMedium,
                        color = CocoaMuted,
                    )
                }

                Surface(
                    shape = RoundedCornerShape(14.dp),
                    color = HoneyAmber,
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(4.dp),
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.WorkspacePremium,
                            contentDescription = null,
                            tint = PureWhite,
                            modifier = Modifier.size(18.dp),
                        )
                        Text(
                            text = "$totalEarned/$totalPossible",
                            style = MaterialTheme.typography.labelLarge,
                            color = PureWhite,
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(14.dp))

            if (totalEarned == 0) {
                Surface(
                    shape = RoundedCornerShape(20.dp),
                    color = SageSoft,
                    modifier = Modifier
                        .fillMaxWidth()
                        .widthIn(max = 820.dp)
                        .border(1.5.dp, SageLeaf.copy(alpha = 0.45f), RoundedCornerShape(20.dp)),
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(10.dp),
                        modifier = Modifier.padding(horizontal = 16.dp, vertical = 12.dp),
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.WorkspacePremium,
                            contentDescription = null,
                            tint = SageDeep,
                            modifier = Modifier.size(26.dp),
                        )
                        Text(
                            text = stringResource(R.string.album_empty_hint),
                            style = MaterialTheme.typography.bodyLarge,
                            color = SageDeep,
                        )
                    }
                }
                Spacer(modifier = Modifier.height(12.dp))
            }

            LazyColumn(
                verticalArrangement = Arrangement.spacedBy(14.dp),
                contentPadding = PaddingValues(bottom = 24.dp),
                modifier = Modifier
                    .weight(1f)
                    .fillMaxWidth()
                    .widthIn(max = 820.dp),
            ) {
                items(AnimalCatalog.all, key = { it.id }) { animal ->
                    val previewPainter = if (LocalInspectionMode.current) {
                        painterResource(animal.imageRes)
                    } else {
                        null
                    }
                    val animalRecords = remember(progressList, animal.id) {
                        progressList.filter { it.animalId == animal.id }.associateBy { it.difficultyId }
                    }

                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .shadow(5.dp, RoundedCornerShape(22.dp))
                            .clip(RoundedCornerShape(22.dp))
                            .background(WalnutFrame)
                            .padding(bottom = 4.dp)
                            .clip(RoundedCornerShape(20.dp))
                            .background(BirchLight)
                            .border(1.5.dp, OakDeep.copy(alpha = 0.65f), RoundedCornerShape(20.dp)),
                    ) {
                        Column(modifier = Modifier.padding(14.dp)) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                modifier = Modifier.fillMaxWidth(),
                            ) {
                                Box(
                                    modifier = Modifier
                                        .size(72.dp)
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
                                        modifier = Modifier
                                            .fillMaxSize()
                                            .alpha(if (animalRecords.isEmpty()) 0.55f else 1f),
                                    )
                                }

                                Spacer(modifier = Modifier.width(12.dp))

                                Column(modifier = Modifier.weight(1f)) {
                                    Text(
                                        text = stringResource(animal.nameZhRes),
                                        style = MaterialTheme.typography.titleLarge,
                                        color = EspressoText,
                                    )
                                    Text(
                                        text = stringResource(animal.nameEnRes),
                                        style = MaterialTheme.typography.bodyMedium,
                                        color = animal.accentColor,
                                    )
                                }

                                WoodenButton(
                                    onClick = { onPlayAnimal(animal.id, PuzzleDifficulty.EASY_4) },
                                    containerColor = animal.accentColor,
                                    edgeColor = WalnutDark,
                                    cornerRadius = 14.dp,
                                    depth = 3.dp,
                                    modifier = Modifier.testTag("album_play_${animal.id}"),
                                ) {
                                    Text(
                                        text = stringResource(R.string.album_play_now),
                                        style = MaterialTheme.typography.labelLarge,
                                        color = PureWhite,
                                    )
                                }
                            }

                            Spacer(modifier = Modifier.height(12.dp))

                            Row(
                                horizontalArrangement = Arrangement.spacedBy(8.dp),
                                modifier = Modifier.fillMaxWidth(),
                            ) {
                                PuzzleDifficulty.entries.forEach { diff ->
                                    val rec = animalRecords[diff.id]
                                    val earned = rec != null && rec.completed
                                    Column(
                                        horizontalAlignment = Alignment.CenterHorizontally,
                                        modifier = Modifier
                                            .weight(1f)
                                            .clip(RoundedCornerShape(14.dp))
                                            .background(if (earned) animal.tintColor else BirchWarm.copy(alpha = 0.7f))
                                            .border(
                                                width = 1.5.dp,
                                                color = if (earned) HoneyAmber else OakDeep.copy(alpha = 0.45f),
                                                shape = RoundedCornerShape(14.dp),
                                            )
                                            .clickable { onPlayAnimal(animal.id, diff) }
                                            .padding(vertical = 8.dp, horizontal = 6.dp),
                                    ) {
                                        Icon(
                                            imageVector = if (earned) {
                                                Icons.Rounded.WorkspacePremium
                                            } else {
                                                Icons.Rounded.Lock
                                            },
                                            contentDescription = null,
                                            tint = if (earned) HoneyDeep else OakDeep,
                                            modifier = Modifier.size(22.dp),
                                        )
                                        Spacer(modifier = Modifier.height(2.dp))
                                        Text(
                                            text = stringResource(diff.labelRes),
                                            style = MaterialTheme.typography.labelLarge,
                                            color = if (earned) EspressoText else CocoaMuted,
                                        )
                                        if (earned) {
                                            Text(
                                                text = stringResource(
                                                    R.string.album_best_time_format,
                                                    rec.bestTimeSeconds,
                                                ),
                                                style = MaterialTheme.typography.labelMedium,
                                                color = animal.accentColor,
                                            )
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}
