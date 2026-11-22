package com.lumen.bugs_android.repository

import com.lumen.bugs_android.model.Profile
import kotlinx.coroutines.flow.StateFlow

/**
 * Хранилище профилей и состояние выбранного (текущего) профиля.
 *
 * Текущий профиль хранится в отдельной таблице `session` и наблюдается как
 * производное значение от списка профилей, поэтому оба потока всегда согласованы.
 */
interface ProfileRepository {
    /** Все сохранённые профили, отсортированные по имени. */
    val profiles: StateFlow<List<Profile>>

    /** Профиль, выбранный в текущей сессии, либо `null`, если выбор сброшен. */
    val currentProfile: StateFlow<Profile?>

    /** `true`, когда профили и сессия впервые прочитаны из хранилища. */
    val isLoaded: StateFlow<Boolean>

    suspend fun createProfile(profile: Profile): Result<Profile>

    /** Выбирает текущим профиль с указанным [id]. */
    suspend fun selectProfile(id: Long)

    /** Сбрасывает выбор текущего профиля. */
    suspend fun clearSelection()
}
