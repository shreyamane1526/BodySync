package com.bodysync.app.utils

object ProgressUtils {

    fun xpForExercise(count: Int) = count * 10

    fun dailyStreak(previous: Int, didWorkout: Boolean) =
        if (didWorkout) previous + 1 else previous
}
