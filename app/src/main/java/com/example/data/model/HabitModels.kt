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

enum class RepeatFrequency(@StringRes val labelRes: Int) {
    ONCE(R.string.repeat_once),
    DAILY(R.string.repeat_daily),
    EVERY_2_DAYS(R.string.repeat_every_2_days),
    WEEKDAYS(R.string.repeat_weekdays)
}

enum class HabitFilter {
    ALL,
    POSITIVE,
    NEUTRAL,
    NEGATIVE,
    COMPLETED
}

enum class SortMode(@StringRes val labelRes: Int) {
    TIME(R.string.sort_by_time),
    SCORE(R.string.sort_by_score),
    TITLE(R.string.sort_by_title)
}
