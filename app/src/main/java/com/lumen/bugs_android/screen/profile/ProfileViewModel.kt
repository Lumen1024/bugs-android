package com.lumen.bugs_android.screen.profile

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.lumen.bugs_android.model.Profile
import com.lumen.bugs_android.repository.ProfileRepository
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch

class ProfileViewModel(
    private val profileRepository: ProfileRepository,
) : ViewModel() {
    val profiles: StateFlow<List<Profile>> = profileRepository.profiles

    fun onProfileSelected(profile: Profile) {
        viewModelScope.launch {
            profileRepository.selectProfile(profile.id)
        }
    }
}
