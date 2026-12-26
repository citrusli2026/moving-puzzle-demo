package com.example.data

import com.example.data.local.ParentSettingsEntity
import com.example.data.local.PuzzleDao
import com.example.data.local.PuzzleProgressEntity
import com.example.model.PuzzleDifficulty
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

class PuzzleRepository(private val dao: PuzzleDao) {

    val allProgress: Flow<List<PuzzleProgressEntity>> = dao.observeAllProgress()

    val settings: Flow<ParentSettingsEntity> = dao.observeSettings().map {
        it ?: ParentSettingsEntity()
    }

    suspend fun recordCompletion(
        animalId: String,
        difficulty: PuzzleDifficulty,
        elapsedSeconds: Int,
    ) {
        val safeSeconds = elapsedSeconds.coerceAtLeast(1)
        val existing = dao.getProgress(animalId, difficulty.id)
        val bestSeconds = if (existing == null || existing.bestTimeSeconds <= 0) {
            safeSeconds
        } else {
            minOf(existing.bestTimeSeconds, safeSeconds)
        }
        dao.upsertProgress(
            PuzzleProgressEntity(
                animalId = animalId,
                difficultyId = difficulty.id,
                completed = true,
                bestTimeSeconds = bestSeconds,
                playCount = (existing?.playCount ?: 0) + 1,
                lastCompletedAt = System.currentTimeMillis(),
            ),
        )
    }

    suspend fun updateSettings(settings: ParentSettingsEntity) {
        dao.upsertSettings(settings.copy(id = 0))
    }

    suspend fun clearAllProgress() {
        dao.clearAllProgress()
    }
}
