package com.example.data.model

import androidx.annotation.StringRes
import com.example.R

enum class HabitType(
    val scoreDelta: Int,
    val symbol: String,
    @StringRes val labelRes: Int
) {
    POSITIVE(1, "+", R.string.type_positive_label),
    NEUTRAL(0, "=", R.string.type_neutral_label),
    NEGATIVE(-1, "−", R.string.type_negative_label);

    fun next(): HabitType = when (this) {
        POSITIVE -> NEUTRAL
        NEUTRAL -> NEGATIVE
        NEGATIVE -> POSITIVE
    }
}

enum class HabitFilter {
    ALL,
    POSITIVE,
    NEUTRAL,
    NEGATIVE,
    COMPLETED
}
