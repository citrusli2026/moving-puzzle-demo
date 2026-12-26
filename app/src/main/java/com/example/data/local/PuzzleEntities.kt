package com.example.data.local

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(
    tableName = "puzzle_progress",
    primaryKeys = ["animalId", "difficultyId"],
)
data class PuzzleProgressEntity(
    val animalId: String,
    val difficultyId: Int,
    val completed: Boolean = true,
    val bestTimeSeconds: Int = 0,
    val playCount: Int = 1,
    val lastCompletedAt: Long = System.currentTimeMillis(),
)

@Entity(tableName = "parent_settings")
data class ParentSettingsEntity(
    @PrimaryKey val id: Int = 0,
    val soundEnabled: Boolean = true,
    val hapticsEnabled: Boolean = true,
    val idleHintEnabled: Boolean = true,
    val rotationModeEnabled: Boolean = false,
    val freeBoardModeEnabled: Boolean = false,
)
