package com.lumen.bugs_android.sensor

import androidx.compose.ui.geometry.Offset
import kotlinx.coroutines.flow.Flow

/**
 * Источник наклона устройства.
 *
 * Значения приходят в экранных координатах и нормализованы в диапазон `-1..1`,
 * где `x` растёт вправо, а `y` — вниз.
 */
interface TiltSource {
    val tilt: Flow<Offset>
}
