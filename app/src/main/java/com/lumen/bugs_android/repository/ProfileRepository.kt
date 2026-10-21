package com.lumen.bugs_android.repository

import com.lumen.bugs_android.model.Profile
import kotlinx.coroutines.flow.StateFlow

interface ProfileRepository {
    val profiles: StateFlow<List<Profile>>

    val currentProfile: StateFlow<Profile?>

    /** `true`, когда профили и сессия впервые прочитаны из хранилища. */
    val isLoaded: StateFlow<Boolean>

    suspend fun createProfile(profile: Profile): Result<Profile>

    suspend fun selectProfile(id: Long)

    suspend fun clearSelection()
}
