package com.example.data.local

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import kotlinx.coroutines.flow.Flow

@Dao
interface PuzzleDao {
    @Query("SELECT * FROM puzzle_progress ORDER BY lastCompletedAt DESC")
    fun observeAllProgress(): Flow<List<PuzzleProgressEntity>>

    @Query("SELECT * FROM puzzle_progress WHERE animalId = :animalId AND difficultyId = :difficultyId LIMIT 1")
    suspend fun getProgress(animalId: String, difficultyId: Int): PuzzleProgressEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertProgress(entity: PuzzleProgressEntity)

    @Query("DELETE FROM puzzle_progress")
    suspend fun clearAllProgress()

    @Query("SELECT * FROM parent_settings WHERE id = 0 LIMIT 1")
    fun observeSettings(): Flow<ParentSettingsEntity?>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertSettings(entity: ParentSettingsEntity)
}
