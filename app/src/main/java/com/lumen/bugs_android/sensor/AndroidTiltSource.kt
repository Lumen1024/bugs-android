package com.lumen.bugs_android.sensor

import android.content.Context
import android.hardware.Sensor
import android.hardware.SensorEvent
import android.hardware.SensorEventListener
import android.hardware.SensorManager
import android.view.Surface
import android.view.WindowManager
import androidx.compose.ui.geometry.Offset
import kotlinx.coroutines.channels.awaitClose
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.callbackFlow

private const val GRAVITY_EARTH = 9.81f
private const val LOW_PASS_ALPHA = 0.2f

class AndroidTiltSource(context: Context) : TiltSource {
    private val appContext = context.applicationContext
    private val sensorManager = appContext.getSystemService(SensorManager::class.java)
    private val windowManager = appContext.getSystemService(WindowManager::class.java)

    override val tilt: Flow<Offset> = callbackFlow {
        val sensor = sensorManager.getDefaultSensor(Sensor.TYPE_GRAVITY)
            ?: sensorManager.getDefaultSensor(Sensor.TYPE_ACCELEROMETER)

        if (sensor == null) {
            close()
            return@callbackFlow
        }

        var filtered = Offset.Zero
        val listener = object : SensorEventListener {
            override fun onSensorChanged(event: SensorEvent) {
                val raw = Offset(
                    event.values[0] / GRAVITY_EARTH,
                    event.values[1] / GRAVITY_EARTH,
                )
                val alpha = if (sensor.type == Sensor.TYPE_GRAVITY) 1f else LOW_PASS_ALPHA
                filtered = Offset(
                    filtered.x + alpha * (raw.x - filtered.x),
                    filtered.y + alpha * (raw.y - filtered.y),
                )
                trySend(toScreenTilt(filtered))
            }

            override fun onAccuracyChanged(sensor: Sensor?, accuracy: Int) = Unit
        }

        sensorManager.registerListener(listener, sensor, SensorManager.SENSOR_DELAY_GAME)
        awaitClose { sensorManager.unregisterListener(listener) }
    }

    private fun toScreenTilt(raw: Offset): Offset {
        val natural = Offset(raw.x, -raw.y)
        val screen = when (displayRotation()) {
            Surface.ROTATION_90 -> Offset(natural.y, -natural.x)
            Surface.ROTATION_180 -> Offset(-natural.x, -natural.y)
            Surface.ROTATION_270 -> Offset(-natural.y, natural.x)
            else -> natural
        }
        return Offset(
            screen.x.coerceIn(-1f, 1f),
            screen.y.coerceIn(-1f, 1f),
        )
    }

    @Suppress("DEPRECATION")
    private fun displayRotation(): Int = windowManager.defaultDisplay.rotation
}
