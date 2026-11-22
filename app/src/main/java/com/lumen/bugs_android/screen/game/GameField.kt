package com.lumen.bugs_android.screen.game

import androidx.compose.foundation.Image
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.size
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import com.lumen.bugs_android.R
import kotlin.math.roundToInt

private val BASE_BUG_SIZE = 56.dp
private val BONUS_SIZE = 64.dp

@Composable
fun GameField(
    bugs: List<Bug>,
    bonus: Bonus?,
    enabled: Boolean,
    onBugHit: (Long) -> Unit,
    onBonusHit: () -> Unit,
    onMiss: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val currentBugs by rememberUpdatedState(bugs)
    val currentBonus by rememberUpdatedState(bonus)
    val currentEnabled by rememberUpdatedState(enabled)
    val currentOnBonusHit by rememberUpdatedState(onBonusHit)
    val density = LocalDensity.current

    BoxWithConstraints(modifier = modifier) {
        val area = FieldArea(
            widthPx = constraints.maxWidth.toFloat(),
            heightPx = constraints.maxHeight.toFloat(),
            baseBugSizePx = with(density) { BASE_BUG_SIZE.toPx() },
            bonusSizePx = with(density) { BONUS_SIZE.toPx() },
        )

        bugs.forEach { bug -> BugIcon(bug, area) }
        bonus?.let { BonusIcon(it, area) }

        Box(
            modifier = Modifier
                .fillMaxSize()
                .pointerInput(Unit) {
                    detectTapGestures { tap ->
                        if (!currentEnabled) return@detectTapGestures
                        val bonus = currentBonus
                        if (bonus != null && area.isBonusHit(bonus, tap)) {
                            currentOnBonusHit()
                            return@detectTapGestures
                        }
                        val hit = area.tryHit(currentBugs, tap)
                        if (hit != null) onBugHit(hit.id) else onMiss()
                    }
                },
        )
    }
}

@Composable
private fun BugIcon(bug: Bug, area: FieldArea) {
    val topLeft = area.topLeft(bug)
    val size = with(LocalDensity.current) { area.sizePx(bug).toDp() }
    Image(
        painter = painterResource(bug.iconRes),
        contentDescription = null,
        modifier = Modifier
            .offset { IntOffset(topLeft.x.roundToInt(), topLeft.y.roundToInt()) }
            .size(size),
    )
}

@Composable
private fun BonusIcon(bonus: Bonus, area: FieldArea) {
    val topLeft = area.bonusTopLeft(bonus)
    val size = with(LocalDensity.current) { area.bonusSizePx.toDp() }
    Image(
        painter = painterResource(bonus.iconRes),
        contentDescription = stringResource(R.string.game_bonus),
        modifier = Modifier
            .offset { IntOffset(topLeft.x.roundToInt(), topLeft.y.roundToInt()) }
            .size(size),
    )
}

private class FieldArea(
    private val widthPx: Float,
    private val heightPx: Float,
    private val baseBugSizePx: Float,
    val bonusSizePx: Float,
) {
    fun sizePx(bug: Bug): Float = baseBugSizePx * bug.sizeFactor

    fun topLeft(bug: Bug): Offset {
        val size = sizePx(bug)
        return Offset(
            bug.position.x * (widthPx - size).coerceAtLeast(0f),
            bug.position.y * (heightPx - size).coerceAtLeast(0f),
        )
    }

    fun bonusTopLeft(bonus: Bonus): Offset = Offset(
        bonus.position.x * (widthPx - bonusSizePx).coerceAtLeast(0f),
        bonus.position.y * (heightPx - bonusSizePx).coerceAtLeast(0f),
    )

    fun isBonusHit(bonus: Bonus, tap: Offset): Boolean {
        val topLeft = bonusTopLeft(bonus)
        return tap.x in topLeft.x..(topLeft.x + bonusSizePx) &&
            tap.y in topLeft.y..(topLeft.y + bonusSizePx)
    }

    fun tryHit(bugs: List<Bug>, tap: Offset): Bug? = bugs.firstOrNull { bug ->
        val topLeft = topLeft(bug)
        val size = sizePx(bug)
        tap.x in topLeft.x..(topLeft.x + size) &&
            tap.y in topLeft.y..(topLeft.y + size)
    }
}
