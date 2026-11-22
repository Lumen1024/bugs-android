package com.lumen.bugs_android.screen.game

import androidx.annotation.DrawableRes
import androidx.compose.ui.geometry.Offset
import com.lumen.bugs_android.R

data class Bonus(
    val position: Offset,
    @DrawableRes val iconRes: Int = R.drawable.bonus_tilt,
)
