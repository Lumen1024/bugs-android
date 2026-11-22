package com.lumen.bugs_android

import androidx.lifecycle.ViewModel
import com.lumen.bugs_android.model.Profile
import com.lumen.bugs_android.repository.ProfileRepository
import kotlinx.coroutines.flow.StateFlow

class MainViewModel(
    profileRepository: ProfileRepository,
) : ViewModel() {
    val currentProfile: StateFlow<Profile?> = profileRepository.currentProfile
    val isLoaded: StateFlow<Boolean> = profileRepository.isLoaded
}
