package com.example.model

import androidx.annotation.DrawableRes
import androidx.annotation.StringRes
import androidx.compose.ui.graphics.Color
import com.example.R
import com.example.ui.theme.FoxAccent
import com.example.ui.theme.FoxTint
import com.example.ui.theme.LionAccent
import com.example.ui.theme.LionTint
import com.example.ui.theme.PandaAccent
import com.example.ui.theme.PandaTint
import com.example.ui.theme.WhaleAccent
import com.example.ui.theme.WhaleTint

enum class PuzzleDifficulty(
    val id: Int,
    val cols: Int,
    val rows: Int,
    @param:StringRes val labelRes: Int,
    @param:StringRes val descRes: Int,
    val pegCount: Int,
) {
    EASY_4(
        id = 4,
        cols = 2,
        rows = 2,
        labelRes = R.string.difficulty_4,
        descRes = R.string.difficulty_4_desc,
        pegCount = 1,
    ),
    MEDIUM_6(
        id = 6,
        cols = 3,
        rows = 2,
        labelRes = R.string.difficulty_6,
        descRes = R.string.difficulty_6_desc,
        pegCount = 2,
    ),
    HARD_9(
        id = 9,
        cols = 3,
        rows = 3,
        labelRes = R.string.difficulty_9,
        descRes = R.string.difficulty_9_desc,
        pegCount = 3,
    );

    val pieceCount: Int get() = cols * rows

    companion object {
        fun fromId(id: Int): PuzzleDifficulty =
            entries.firstOrNull { it.id == id } ?: EASY_4
    }
}

data class AnimalItem(
    val id: String,
    @param:StringRes val nameZhRes: Int,
    @param:StringRes val nameEnRes: Int,
    @param:DrawableRes val imageRes: Int,
    val tintColor: Color,
    val accentColor: Color,
)

object AnimalCatalog {
    val all: List<AnimalItem> = listOf(
        AnimalItem(
            id = "fox",
            nameZhRes = R.string.animal_fox_zh,
            nameEnRes = R.string.animal_fox_en,
            imageRes = R.drawable.img_animal_fox,
            tintColor = FoxTint,
            accentColor = FoxAccent,
        ),
        AnimalItem(
            id = "panda",
            nameZhRes = R.string.animal_panda_zh,
            nameEnRes = R.string.animal_panda_en,
            imageRes = R.drawable.img_animal_panda,
            tintColor = PandaTint,
            accentColor = PandaAccent,
        ),
        AnimalItem(
            id = "lion",
            nameZhRes = R.string.animal_lion_zh,
            nameEnRes = R.string.animal_lion_en,
            imageRes = R.drawable.img_animal_lion,
            tintColor = LionTint,
            accentColor = LionAccent,
        ),
        AnimalItem(
            id = "whale",
            nameZhRes = R.string.animal_whale_zh,
            nameEnRes = R.string.animal_whale_en,
            imageRes = R.drawable.img_animal_whale,
            tintColor = WhaleTint,
            accentColor = WhaleAccent,
        ),
    )

    fun byId(id: String): AnimalItem = all.firstOrNull { it.id == id } ?: all.first()

    fun nextAfter(id: String): AnimalItem {
        val index = all.indexOfFirst { it.id == id }.takeIf { it >= 0 } ?: 0
        return all[(index + 1) % all.size]
    }
}

sealed interface AppScreen {
    data object Toybox : AppScreen
    data class Puzzle(val animalId: String, val difficulty: PuzzleDifficulty) : AppScreen
    data object Album : AppScreen
}
