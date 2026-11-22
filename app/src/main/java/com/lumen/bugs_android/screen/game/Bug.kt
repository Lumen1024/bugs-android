package com.lumen.bugs_android.screen.game

import androidx.annotation.DrawableRes
import androidx.compose.ui.geometry.Offset

data class Bug(
    val id: Long,
    val type: BugType,
    val position: Offset,
    val velocity: Offset,
    val sizeFactor: Float = type.sizeFactor,
    val points: Int = type.points,
    @DrawableRes val iconRes: Int = type.iconRes,
) {
    fun advance(dt: Float, speedMultiplier: Float): Bug {
        var vx = velocity.x
        var vy = velocity.y
        var x = position.x + vx * dt * speedMultiplier
        var y = position.y + vy * dt * speedMultiplier
        if (x !in 0f..1f) {
            vx = -vx
            x = x.coerceIn(0f, 1f)
        }
        if (y !in 0f..1f) {
            vy = -vy
            y = y.coerceIn(0f, 1f)
        }
        return copy(position = Offset(x, y), velocity = Offset(vx, vy))
    }
}
