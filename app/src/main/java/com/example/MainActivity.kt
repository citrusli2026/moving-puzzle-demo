package com.example

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.animation.Crossfade
import androidx.compose.animation.core.tween
import androidx.compose.runtime.getValue
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.model.AppScreen
import com.example.ui.screens.AlbumScreen
import com.example.ui.screens.ParentGateDialog
import com.example.ui.screens.ParentSettingsDialog
import com.example.ui.screens.PuzzleScreen
import com.example.ui.screens.ToyboxScreen
import com.example.ui.theme.WoodPuzzleTheme
import com.example.ui.viewmodel.WoodPuzzleViewModel

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            WoodPuzzleTheme {
                val vm: WoodPuzzleViewModel = viewModel()
                val screen by vm.currentScreen.collectAsStateWithLifecycle()
                val selectedDifficulty by vm.selectedHomeDifficulty.collectAsStateWithLifecycle()
                val progressList by vm.allProgress.collectAsStateWithLifecycle()
                val settings by vm.settings.collectAsStateWithLifecycle()
                val session by vm.session.collectAsStateWithLifecycle()
                val mathGate by vm.mathGate.collectAsStateWithLifecycle()
                val showParentSettings by vm.showParentSettings.collectAsStateWithLifecycle()

                Crossfade(
                    targetState = screen,
                    animationSpec = tween(durationMillis = 220),
                    label = "screenCrossfade",
                ) { activeScreen ->
                    when (activeScreen) {
                        is AppScreen.Toybox -> {
                            ToyboxScreen(
                                selectedDifficulty = selectedDifficulty,
                                progressList = progressList,
                                settings = settings,
                                onSelectDifficulty = vm::selectHomeDifficulty,
                                onOpenAnimal = { animal -> vm.openPuzzle(animal.id) },
                                onOpenAlbum = vm::openAlbum,
                                onOpenParentCorner = vm::requestOpenParentCorner,
                            )
                        }

                        is AppScreen.Puzzle -> {
                            PuzzleScreen(
                                session = session,
                                settings = settings,
                                onBackHome = vm::backToToybox,
                                onBriefTapBack = vm::triggerBriefExitHint,
                                onSwitchDifficulty = vm::switchDifficultyInPuzzle,
                                onPeekChange = vm::setPeekImage,
                                onTidyTray = vm::tidyTray,
                                onPieceTap = vm::onPieceTap,
                                onBoardSlotTap = vm::onBoardSlotTap,
                                onPieceDropped = vm::onPieceDropped,
                                onInteraction = vm::registerInteraction,
                                onPlayAgain = vm::restartCurrentPuzzle,
                                onNextAnimal = vm::openNextAnimal,
                            )
                        }

                        is AppScreen.Album -> {
                            AlbumScreen(
                                progressList = progressList,
                                onBack = vm::backToToybox,
                                onPlayAnimal = vm::openPuzzle,
                            )
                        }
                    }
                }

                ParentGateDialog(
                    state = mathGate,
                    onAnswer = vm::submitParentGateAnswer,
                    onDismiss = vm::dismissParentGate,
                )

                if (showParentSettings) {
                    ParentSettingsDialog(
                        settings = settings,
                        onUpdate = vm::updateSettings,
                        onClearProgress = vm::clearAllProgress,
                        onDismiss = vm::dismissParentSettings,
                    )
                }
            }
        }
    }
}
