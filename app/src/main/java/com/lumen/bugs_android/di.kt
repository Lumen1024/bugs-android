package com.lumen.bugs_android

import androidx.room3.Room
import androidx.sqlite.driver.AndroidSQLiteDriver
import com.lumen.bugs_android.audio.AndroidSoundPlayer
import com.lumen.bugs_android.audio.SoundPlayer
import com.lumen.bugs_android.data.local.BugsDatabase
import com.lumen.bugs_android.repository.GameResultRepository
import com.lumen.bugs_android.repository.ProfileRepository
import com.lumen.bugs_android.repository.RoomGameResultRepository
import com.lumen.bugs_android.repository.RoomProfileRepository
import com.lumen.bugs_android.repository.RoomSettingsRepository
import com.lumen.bugs_android.repository.SettingsRepository
import com.lumen.bugs_android.screen.create_profile.CreateProfileViewModel
import com.lumen.bugs_android.screen.game.GameViewModel
import com.lumen.bugs_android.screen.profile.ProfileViewModel
import com.lumen.bugs_android.screen.records.RecordsViewModel
import com.lumen.bugs_android.screen.settings.SettingsScreenViewModel
import com.lumen.bugs_android.sensor.AndroidTiltSource
import com.lumen.bugs_android.sensor.TiltSource
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import org.koin.android.ext.koin.androidContext
import org.koin.core.module.dsl.viewModelOf
import org.koin.dsl.module

val appModule = module {
    single {
        Room.databaseBuilder(
            androidContext(),
            BugsDatabase::class.java,
            "bugs.db",
        )
            .setDriver(AndroidSQLiteDriver())
            .setQueryCoroutineContext(Dispatchers.IO)
            .fallbackToDestructiveMigration()
            .build()
    }

    single { get<BugsDatabase>().profileDao() }
    single { get<BugsDatabase>().settingsDao() }
    single { get<BugsDatabase>().sessionDao() }
    single { get<BugsDatabase>().gameResultDao() }

    single<CoroutineScope> { CoroutineScope(SupervisorJob() + Dispatchers.Default) }

    single<SettingsRepository> { RoomSettingsRepository(get(), get()) }
    single<ProfileRepository> { RoomProfileRepository(get(), get(), get()) }
    single<GameResultRepository> { RoomGameResultRepository(get(), get()) }

    single<TiltSource> { AndroidTiltSource(androidContext()) }
    single<SoundPlayer> { AndroidSoundPlayer(androidContext()) }

    viewModelOf(::CreateProfileViewModel)
    viewModelOf(::ProfileViewModel)
    viewModelOf(::MainViewModel)
    viewModelOf(::GameViewModel)
    viewModelOf(::RecordsViewModel)
    viewModelOf(::SettingsScreenViewModel)
}
