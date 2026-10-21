package com.lumen.bugs_android.repository

import com.lumen.bugs_android.data.local.ProfileDao
import com.lumen.bugs_android.data.local.ProfileEntity
import com.lumen.bugs_android.data.local.SessionDao
import com.lumen.bugs_android.data.local.SessionEntity
import com.lumen.bugs_android.model.Difficulty
import com.lumen.bugs_android.model.Gender
import com.lumen.bugs_android.model.Profile
import com.lumen.bugs_android.model.Zodiac
import com.lumen.bugs_android.util.runCatchingSuspend
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.collect
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.launch

class RoomProfileRepository(
    private val profileDao: ProfileDao,
    private val sessionDao: SessionDao,
    scope: CoroutineScope,
) : ProfileRepository {
    private val _profiles = MutableStateFlow<List<Profile>>(emptyList())
    private val _currentProfile = MutableStateFlow<Profile?>(null)
    private val _isLoaded = MutableStateFlow(false)

    override val profiles: StateFlow<List<Profile>> = _profiles.asStateFlow()
    override val currentProfile: StateFlow<Profile?> = _currentProfile.asStateFlow()
    override val isLoaded: StateFlow<Boolean> = _isLoaded.asStateFlow()

    init {
        scope.launch {
            combine(
                profileDao.observeAll().map { list -> list.map { it.toModel() } },
                sessionDao.observe(),
            ) { profiles, session ->
                ProfilesSnapshot(
                    profiles = profiles,
                    profile = profiles.firstOrNull { it.id == session?.profileId },
                )
            }
                .catch { emit(ProfilesSnapshot(profiles = emptyList(), profile = null)) }
                .collect { snapshot ->
                    _profiles.value = snapshot.profiles
                    _currentProfile.value = snapshot.profile
                    _isLoaded.value = true
                }
        }
    }

    override suspend fun createProfile(profile: Profile): Result<Profile> = runCatchingSuspend {
        require(profile.name.isNotBlank()) { "Profile name must not be blank" }
        val id = profileDao.insert(profile.toEntity())
        profile.copy(id = id)
    }

    override suspend fun selectProfile(id: Long) {
        sessionDao.upsert(SessionEntity(profileId = id))
    }

    override suspend fun clearSelection() {
        sessionDao.upsert(SessionEntity(profileId = null))
    }
}

private data class ProfilesSnapshot(
    val profiles: List<Profile>,
    val profile: Profile?,
)

private fun ProfileEntity.toModel(): Profile = Profile(
    id = id,
    name = name,
    gender = Gender.valueOf(gender),
    course = course,
    difficulty = Difficulty.valueOf(difficulty),
    birthDate = birthDate,
    zodiac = zodiac?.let(Zodiac::valueOf),
)

private fun Profile.toEntity(): ProfileEntity = ProfileEntity(
    id = id,
    name = name,
    gender = gender.name,
    course = course,
    difficulty = difficulty.name,
    birthDate = birthDate,
    zodiac = zodiac?.name,
)
