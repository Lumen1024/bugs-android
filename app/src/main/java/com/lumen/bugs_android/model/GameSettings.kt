package com.lumen.bugs_android.model

data class GameSettings(
    val gameSpeed: Float = 1f,
    val maxBugsCount: Int = 10,
    val bonusIntervalSeconds: Int = 10,
    val roundDurationSeconds: Int = 60,
)
