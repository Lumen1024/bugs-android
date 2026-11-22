package com.lumen.bugs_android.screen.game

import androidx.annotation.DrawableRes
import androidx.annotation.StringRes
import androidx.compose.ui.graphics.Color
import com.lumen.bugs_android.R
import kotlin.random.Random

enum class BugType(
    val points: Int,
    val speedFactor: Float,
    val sizeFactor: Float,
    val spawnWeight: Int,
    @DrawableRes val iconRes: Int,
    val color: Color,
    @StringRes val labelRes: Int,
) {
    Common(
        points = 1,
        speedFactor = 1.0f,
        sizeFactor = 1.0f,
        spawnWeight = 6,
        iconRes = R.drawable.bug_common,
        color = Color(0xFF4E342E),
        labelRes = R.string.bug_common,
    ),
    Fast(
        points = 2,
        speedFactor = 1.6f,
        sizeFactor = 0.85f,
        spawnWeight = 3,
        iconRes = R.drawable.bug_fast,
        color = Color(0xFF0277BD),
        labelRes = R.string.bug_fast,
    ),
    Rare(
        points = 5,
        speedFactor = 0.9f,
        sizeFactor = 0.7f,
        spawnWeight = 1,
        iconRes = R.drawable.bug_rare,
        color = Color(0xFFB8860B),
        labelRes = R.string.bug_rare,
    );

    companion object {
        private val totalWeight = entries.sumOf { it.spawnWeight }

        fun random(): BugType {
            var roll = Random.nextInt(totalWeight)
            for (type in entries) {
                if (roll < type.spawnWeight) return type
                roll -= type.spawnWeight
            }
            return Common
        }
    }
}
