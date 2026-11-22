package com.lumen.bugs_android.audio

import android.content.Context
import android.media.AudioAttributes
import android.media.SoundPool
import com.lumen.bugs_android.R

class AndroidSoundPlayer(context: Context) : SoundPlayer {
    private val soundPool = SoundPool.Builder()
        .setMaxStreams(2)
        .setAudioAttributes(
            AudioAttributes.Builder()
                .setUsage(AudioAttributes.USAGE_GAME)
                .setContentType(AudioAttributes.CONTENT_TYPE_SONIFICATION)
                .build(),
        )
        .build()

    private val screamId = soundPool.load(context.applicationContext, R.raw.bugs_scream, 1)
    private var isScreamLoaded = false

    init {
        soundPool.setOnLoadCompleteListener { _, sampleId, status ->
            if (sampleId == screamId && status == 0) {
                isScreamLoaded = true
            }
        }
    }

    override fun playScream() {
        if (!isScreamLoaded) return
        soundPool.play(screamId, 1f, 1f, 0, 0, 1f)
    }
}
