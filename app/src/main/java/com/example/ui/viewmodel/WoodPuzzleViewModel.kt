package com.example.ui.viewmodel

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.audio.WoodSoundEngine
import com.example.data.PuzzleRepository
import com.example.data.local.AppDatabase
import com.example.data.local.ParentSettingsEntity
import com.example.data.local.PuzzleProgressEntity
import com.example.model.AnimalCatalog
import com.example.model.AppScreen
import com.example.model.PuzzleDifficulty
import com.example.ui.jigsaw.JigsawGeometry
import com.example.ui.jigsaw.PreparedPuzzleSet
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import kotlin.random.Random

/**
 * Runtime state for a single interactive wooden jigsaw piece.
 * Position (normX, normY) is expressed in normalized board-space coordinates
 * inside the full PuzzlePlayfield canvas when placed in the workspace,
 * or arranged neatly inside the tray when [inTray] is true.
 */
data class PieceRuntimeState(
    val id: Int,
    val row: Int,
    val col: Int,
    val trayOrder: Int,
    val placed: Boolean = false,
    val inTray: Boolean = true,
    /** Offset in px relative to the full puzzle stage top-left (used when loose outside tray). */
    val stageX: Float = 0f,
    val stageY: Float = 0f,
    /** Rotation angle in degrees: 0, 90, 180, or 270. */
    val rotationDeg: Int = 0,
)

data class MathGateState(
    val visible: Boolean = false,
    val a: Int = 2,
    val b: Int = 3,
    val wrongFeedback: Boolean = false,
) {
    val answer: Int get() = a + b
    val choices: List<Int> get() = listOf(answer - 1, answer, answer + 2, answer + 1).sorted()
}

data class PuzzleSessionState(
    val isLoading: Boolean = true,
    val animalId: String = "fox",
    val difficulty: PuzzleDifficulty = PuzzleDifficulty.EASY_4,
    val prepared: PreparedPuzzleSet? = null,
    val pieces: List<PieceRuntimeState> = emptyList(),
    val selectedPieceId: Int? = null,
    val hintPieceId: Int? = null,
    val elapsedSeconds: Int = 0,
    val isCompleted: Boolean = false,
    val showPeekImage: Boolean = false,
    val showHoldExitHint: Boolean = false,
) {
    val remainingCount: Int get() = pieces.count { !it.placed }
}

class WoodPuzzleViewModel(application: Application) : AndroidViewModel(application) {
    private val repository = PuzzleRepository(AppDatabase.getInstance(application).puzzleDao())
    val soundEngine = WoodSoundEngine()

    val allProgress: StateFlow<List<PuzzleProgressEntity>> = repository.allProgress
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = emptyList(),
        )

    val settings: StateFlow<ParentSettingsEntity> = repository.settings
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = ParentSettingsEntity(),
        )

    private val _currentScreen = MutableStateFlow<AppScreen>(AppScreen.Toybox)
    val currentScreen: StateFlow<AppScreen> = _currentScreen.asStateFlow()

    private val _selectedHomeDifficulty = MutableStateFlow(PuzzleDifficulty.EASY_4)
    val selectedHomeDifficulty: StateFlow<PuzzleDifficulty> = _selectedHomeDifficulty.asStateFlow()

    private val _session = MutableStateFlow(PuzzleSessionState())
    val session: StateFlow<PuzzleSessionState> = _session.asStateFlow()

    private val _mathGate = MutableStateFlow(MathGateState())
    val mathGate: StateFlow<MathGateState> = _mathGate.asStateFlow()

    private val _showParentSettings = MutableStateFlow(false)
    val showParentSettings: StateFlow<Boolean> = _showParentSettings.asStateFlow()

    private var timerJob: Job? = null
    private var idleHintJob: Job? = null
    private var exitHintJob: Job? = null
    private var prepareJob: Job? = null
    private var lastInteractionMillis: Long = System.currentTimeMillis()

    init {
        viewModelScope.launch {
            settings.collect { current ->
                soundEngine.enabled = current.soundEnabled
                if (!current.idleHintEnabled) {
                    _session.update { it.copy(hintPieceId = null) }
                }
            }
        }
    }

    fun selectHomeDifficulty(difficulty: PuzzleDifficulty) {
        _selectedHomeDifficulty.value = difficulty
        soundEngine.playPickup()
    }

    fun openPuzzle(animalId: String, difficulty: PuzzleDifficulty = _selectedHomeDifficulty.value) {
        _selectedHomeDifficulty.value = difficulty
        _currentScreen.value = AppScreen.Puzzle(animalId, difficulty)
        startPuzzleSession(animalId, difficulty)
    }

    fun openNextAnimal() {
        val current = _session.value
        val next = AnimalCatalog.nextAfter(current.animalId)
        openPuzzle(next.id, current.difficulty)
    }

    fun restartCurrentPuzzle() {
        val current = _session.value
        startPuzzleSession(current.animalId, current.difficulty)
    }

    fun switchDifficultyInPuzzle(difficulty: PuzzleDifficulty) {
        val current = _session.value
        if (current.difficulty == difficulty && !current.isCompleted) return
        soundEngine.playPickup()
        _selectedHomeDifficulty.value = difficulty
        _currentScreen.value = AppScreen.Puzzle(current.animalId, difficulty)
        startPuzzleSession(current.animalId, difficulty)
    }

    fun openAlbum() {
        stopTimers()
        _currentScreen.value = AppScreen.Album
        soundEngine.playPickup()
    }

    fun backToToybox() {
        stopTimers()
        _currentScreen.value = AppScreen.Toybox
        _session.update { it.copy(showPeekImage = false, showHoldExitHint = false) }
    }

    fun startPuzzleSession(animalId: String, difficulty: PuzzleDifficulty) {
        stopTimers()
        prepareJob?.cancel()
        val animal = AnimalCatalog.byId(animalId)
        val rotationEnabled = settings.value.rotationModeEnabled

        _session.value = PuzzleSessionState(
            isLoading = true,
            animalId = animal.id,
            difficulty = difficulty,
        )

        prepareJob = viewModelScope.launch {
            val cellPx = when (difficulty) {
                PuzzleDifficulty.EASY_4 -> 320
                PuzzleDifficulty.MEDIUM_6 -> 260
                PuzzleDifficulty.HARD_9 -> 240
            }
            val prepared = JigsawGeometry.preparePuzzleSet(
                context = getApplication(),
                animalId = animal.id,
                imageRes = animal.imageRes,
                difficulty = difficulty,
                cellSizePx = cellPx,
            )

            val rng = Random(System.currentTimeMillis())
            val shuffledIndices = prepared.pieces.indices.shuffled(rng)
            val pieces = prepared.pieces.mapIndexed { idx, piece ->
                val initialRot = if (rotationEnabled) {
                    // Guarantee a fun mix of rotated pieces while keeping 0° possible on some
                    listOf(90, 180, 270, 0).random(rng)
                } else {
                    0
                }
                PieceRuntimeState(
                    id = idx,
                    row = piece.row,
                    col = piece.col,
                    trayOrder = shuffledIndices.indexOf(idx),
                    placed = false,
                    inTray = true,
                    rotationDeg = initialRot,
                )
            }.let { list ->
                // Make sure at least one piece is rotated if rotation mode is enabled
                if (rotationEnabled && list.all { it.rotationDeg == 0 } && list.isNotEmpty()) {
                    list.mapIndexed { i, p -> if (i == 0) p.copy(rotationDeg = 90) else p }
                } else {
                    list
                }
            }

            _session.value = PuzzleSessionState(
                isLoading = false,
                animalId = animal.id,
                difficulty = difficulty,
                prepared = prepared,
                pieces = pieces,
            )
            registerInteraction()
            startTimers()
        }
    }

    fun registerInteraction() {
        lastInteractionMillis = System.currentTimeMillis()
        if (_session.value.hintPieceId != null) {
            _session.update { it.copy(hintPieceId = null) }
        }
    }

    fun setPeekImage(show: Boolean) {
        if (show) registerInteraction()
        _session.update { it.copy(showPeekImage = show) }
    }

    fun triggerBriefExitHint() {
        exitHintJob?.cancel()
        exitHintJob = viewModelScope.launch {
            _session.update { it.copy(showHoldExitHint = true) }
            delay(1800L)
            _session.update { it.copy(showHoldExitHint = false) }
        }
    }

    fun tidyTray() {
        registerInteraction()
        soundEngine.playPickup()
        _session.update { state ->
            state.copy(
                selectedPieceId = null,
                pieces = state.pieces.map { p ->
                    if (p.placed) p else p.copy(inTray = true, stageX = 0f, stageY = 0f)
                },
            )
        }
    }

    fun onPieceTap(pieceId: Int) {
        registerInteraction()
        val state = _session.value
        val piece = state.pieces.firstOrNull { it.id == pieceId } ?: return
        if (piece.placed || state.isCompleted) return

        if (settings.value.rotationModeEnabled) {
            val nextRot = (piece.rotationDeg + 90) % 360
            soundEngine.playRotate()
            _session.update { s ->
                s.copy(
                    pieces = s.pieces.map {
                        if (it.id == pieceId) it.copy(rotationDeg = nextRot) else it
                    },
                )
            }
        } else {
            // Toddler-friendly tap-to-select mode
            soundEngine.playPickup()
            _session.update { s ->
                s.copy(selectedPieceId = if (s.selectedPieceId == pieceId) null else pieceId)
            }
        }
    }

    /**
     * Allows tapping the matching carved slot on the board to fly the currently selected piece in.
     * Returns true if the piece snapped in.
     */
    fun onBoardSlotTap(targetRow: Int, targetCol: Int): Boolean {
        registerInteraction()
        val state = _session.value
        val selectedId = state.selectedPieceId ?: return false
        val piece = state.pieces.firstOrNull { it.id == selectedId } ?: return false
        if (piece.placed || state.isCompleted) return false

        if (piece.row == targetRow && piece.col == targetCol && piece.rotationDeg == 0) {
            placePiece(piece.id)
            return true
        } else {
            soundEngine.playBounce()
            return false
        }
    }

    /**
     * Called when a piece is dropped after dragging.
     * Returns true when snapped into its matching oak cavity.
     */
    fun onPieceDropped(
        pieceId: Int,
        dropCenterX: Float,
        dropCenterY: Float,
        slotCenterX: Float,
        slotCenterY: Float,
        snapThresholdPx: Float,
        keepLooseIfInsidePlayfield: Boolean,
        clampedX: Float,
        clampedY: Float,
    ): Boolean {
        registerInteraction()
        val state = _session.value
        val piece = state.pieces.firstOrNull { it.id == pieceId } ?: return false
        if (piece.placed || state.isCompleted) return false

        val dist = kotlin.math.hypot(dropCenterX - slotCenterX, dropCenterY - slotCenterY)
        val rotationOk = !settings.value.rotationModeEnabled || piece.rotationDeg == 0

        return if (dist <= snapThresholdPx && rotationOk) {
            placePiece(pieceId)
            true
        } else {
            soundEngine.playBounce()
            _session.update { s ->
                s.copy(
                    selectedPieceId = null,
                    pieces = s.pieces.map { p ->
                        if (p.id == pieceId) {
                            if (keepLooseIfInsidePlayfield) {
                                p.copy(inTray = false, stageX = clampedX, stageY = clampedY)
                            } else {
                                p.copy(inTray = true, stageX = 0f, stageY = 0f)
                            }
                        } else {
                            p
                        }
                    },
                )
            }
            false
        }
    }

    private fun placePiece(pieceId: Int) {
        soundEngine.playSnap()
        var newlyCompleted = false
        var finishedAnimalId = ""
        var finishedDifficulty = PuzzleDifficulty.EASY_4
        var finishedSeconds = 0

        _session.update { s ->
            val updated = s.pieces.map { p ->
                if (p.id == pieceId) {
                    p.copy(placed = true, inTray = false, rotationDeg = 0)
                } else {
                    p
                }
            }
            val done = updated.isNotEmpty() && updated.all { it.placed }
            if (done && !s.isCompleted) {
                newlyCompleted = true
                finishedAnimalId = s.animalId
                finishedDifficulty = s.difficulty
                finishedSeconds = s.elapsedSeconds.coerceAtLeast(1)
            }
            s.copy(
                pieces = updated,
                selectedPieceId = null,
                hintPieceId = null,
                isCompleted = done,
            )
        }

        if (newlyCompleted) {
            stopTimers()
            viewModelScope.launch {
                repository.recordCompletion(
                    animalId = finishedAnimalId,
                    difficulty = finishedDifficulty,
                    elapsedSeconds = finishedSeconds,
                )
                delay(180L)
                soundEngine.playWin()
            }
        }
    }

    // ---- Parent Gate & Settings ----

    fun requestOpenParentCorner() {
        val a = Random.nextInt(2, 6)
        val b = Random.nextInt(1, 5)
        _mathGate.value = MathGateState(visible = true, a = a, b = b, wrongFeedback = false)
    }

    fun dismissParentGate() {
        _mathGate.value = _mathGate.value.copy(visible = false, wrongFeedback = false)
    }

    fun submitParentGateAnswer(value: Int) {
        val gate = _mathGate.value
        if (value == gate.answer) {
            _mathGate.value = gate.copy(visible = false, wrongFeedback = false)
            _showParentSettings.value = true
            soundEngine.playPickup()
        } else {
            _mathGate.value = gate.copy(wrongFeedback = true)
            soundEngine.playBounce()
        }
    }

    fun dismissParentSettings() {
        _showParentSettings.value = false
    }

    fun updateSettings(transform: (ParentSettingsEntity) -> ParentSettingsEntity) {
        viewModelScope.launch {
            val next = transform(settings.value)
            repository.updateSettings(next)
            soundEngine.enabled = next.soundEnabled
            // If rotation mode toggled mid-puzzle, refresh session cleanly
            if (next.rotationModeEnabled != settings.value.rotationModeEnabled &&
                _currentScreen.value is AppScreen.Puzzle
            ) {
                val p = _currentScreen.value as AppScreen.Puzzle
                startPuzzleSession(p.animalId, p.difficulty)
            }
        }
    }

    fun clearAllProgress() {
        viewModelScope.launch {
            repository.clearAllProgress()
            soundEngine.playBounce()
        }
    }

    private fun startTimers() {
        timerJob?.cancel()
        timerJob = viewModelScope.launch {
            while (true) {
                delay(1000L)
                _session.update { s ->
                    if (!s.isLoading && !s.isCompleted) {
                        s.copy(elapsedSeconds = s.elapsedSeconds + 1)
                    } else {
                        s
                    }
                }
            }
        }

        idleHintJob?.cancel()
        idleHintJob = viewModelScope.launch {
            while (true) {
                delay(1000L)
                val s = _session.value
                if (!s.isLoading && !s.isCompleted && settings.value.idleHintEnabled) {
                    val idleMs = System.currentTimeMillis() - lastInteractionMillis
                    if (idleMs >= 8000L && s.hintPieceId == null) {
                        val candidate = s.pieces.firstOrNull { !it.placed }?.id
                        if (candidate != null) {
                            _session.update { it.copy(hintPieceId = candidate) }
                        }
                    }
                }
            }
        }
    }

    private fun stopTimers() {
        timerJob?.cancel()
        idleHintJob?.cancel()
    }

    override fun onCleared() {
        super.onCleared()
        stopTimers()
        soundEngine.release()
    }
}
