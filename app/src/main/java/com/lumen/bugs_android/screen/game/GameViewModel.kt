package com.lumen.bugs_android.screen.game

import androidx.compose.ui.geometry.Offset
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.lumen.bugs_android.audio.SoundPlayer
import com.lumen.bugs_android.model.Profile
import com.lumen.bugs_android.repository.GameResultRepository
import com.lumen.bugs_android.repository.ProfileRepository
import com.lumen.bugs_android.repository.SettingsRepository
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.roundToInt
import kotlin.math.sin
import kotlin.random.Random
import kotlin.time.Duration.Companion.milliseconds
import kotlin.time.Duration.Companion.seconds

private const val FRAME_DELAY_MS = 16L
private const val BUG_MIN_SPEED = 0.08f
private const val BUG_MAX_SPEED = 0.20f
private const val MISS_PENALTY = 1
private const val BONUS_INTERVAL_SECONDS = 15
private const val BONUS_LIFETIME_SECONDS = 5

enum class GameStatus {
    Idle,
    Playing,
    Paused,
    Finished,
}

data class GameState(
    val status: GameStatus = GameStatus.Idle,
    val score: Int = 0,
    val timeLeftSeconds: Int = 0,
    val bugs: List<Bug> = emptyList(),
    val bonus: Bonus? = null,
    val caught: Map<BugType, Int> = emptyMap(),
    val misses: Int = 0,
    val resultSaved: Boolean = false,
    val resultSaveFailed: Boolean = false,
) {
    val isIdle: Boolean get() = status == GameStatus.Idle
    val isPlaying: Boolean get() = status == GameStatus.Playing
    val isPaused: Boolean get() = status == GameStatus.Paused
    val isFinished: Boolean get() = status == GameStatus.Finished

    val hits: Int get() = caught.values.sum()
    val accuracyPercent: Int
        get() = if (hits + misses == 0) 0 else (hits * 100f / (hits + misses)).roundToInt()
}

sealed class GameAction {
    data object OnStart : GameAction()
    data object OnPause : GameAction()
    data object OnResume : GameAction()
    data object OnRestart : GameAction()
    data object OnExit : GameAction()
    data object OnSwitchProfile : GameAction()
    data class OnBugHit(val bugId: Long) : GameAction()
    data object OnBonusHit : GameAction()
    data object OnMiss : GameAction()
}

class GameViewModel(
    private val settingsRepository: SettingsRepository,
    private val profileRepository: ProfileRepository,
    private val gameResultRepository: GameResultRepository,
    private val soundPlayer: SoundPlayer,
) : ViewModel() {
    private val _state = MutableStateFlow(GameState())
    val state = _state.asStateFlow()

    val currentProfile: StateFlow<Profile?> = profileRepository.currentProfile

    private var roundJob: Job? = null
    private var movementJob: Job? = null
    private var bonusJob: Job? = null
    private var bonusLifetimeJob: Job? = null

    private var roundId = 0
    private var nextBugId = 0L

    fun onAction(action: GameAction) {
        when (action) {
            GameAction.OnStart -> start()
            GameAction.OnPause -> pause()
            GameAction.OnResume -> resume()
            GameAction.OnRestart -> start()
            GameAction.OnExit -> exit()
            GameAction.OnSwitchProfile -> switchProfile()
            is GameAction.OnBugHit -> hitBug(action.bugId)
            GameAction.OnBonusHit -> hitBonus()
            GameAction.OnMiss -> miss()
        }
    }

    private fun start() {
        cancelJobs()
        roundId++
        _state.value = GameState(
            status = GameStatus.Playing,
            timeLeftSeconds = roundDuration(),
            bugs = spawnBugs(),
        )
        startRoundTimer()
        startMovement()
        startBonusLoop()
    }

    private fun startRoundTimer() {
        roundJob = viewModelScope.launch {
            while (_state.value.timeLeftSeconds > 0) {
                delay(1_000.milliseconds)
                _state.update { it.copy(timeLeftSeconds = (it.timeLeftSeconds - 1).coerceAtLeast(0)) }
            }
            finishRound()
        }
    }

    private fun startMovement() {
        movementJob?.cancel()
        movementJob = viewModelScope.launch {
            val dt = FRAME_DELAY_MS / 1000f
            while (true) {
                delay(FRAME_DELAY_MS.milliseconds)
                val gameSpeed = settingsRepository.settings.value.gameSpeed
                _state.update { state ->
                    state.copy(
                        bugs = state.bugs.map { it.advance(dt, gameSpeed * it.type.speedFactor) },
                    )
                }
            }
        }
    }

    private fun startBonusLoop() {
        bonusJob?.cancel()
        bonusJob = viewModelScope.launch {
            while (true) {
                delay(BONUS_INTERVAL_SECONDS.seconds)
                spawnBonus()
            }
        }
    }

    private fun spawnBonus() {
        if (_state.value.status != GameStatus.Playing) return
        _state.update { it.copy(bonus = Bonus(position = randomBonusPosition())) }
        startBonusLifetime()
    }

    private fun startBonusLifetime() {
        bonusLifetimeJob?.cancel()
        bonusLifetimeJob = viewModelScope.launch {
            delay(BONUS_LIFETIME_SECONDS.seconds)
            _state.update { it.copy(bonus = null) }
        }
    }

    private fun randomBonusPosition(): Offset = Offset(
        Random.nextFloat().coerceIn(0.08f, 0.92f),
        Random.nextFloat().coerceIn(0.08f, 0.92f),
    )

    private fun pause() {
        if (_state.value.status != GameStatus.Playing) return
        roundJob?.cancel()
        movementJob?.cancel()
        bonusJob?.cancel()
        bonusLifetimeJob?.cancel()
        _state.update { it.copy(status = GameStatus.Paused) }
    }

    private fun resume() {
        if (_state.value.status != GameStatus.Paused) return
        _state.update { it.copy(status = GameStatus.Playing) }
        startRoundTimer()
        startMovement()
        startBonusLoop()
        if (_state.value.bonus != null) {
            startBonusLifetime()
        }
    }

    private fun finishRound() {
        movementJob?.cancel()
        bonusJob?.cancel()
        bonusLifetimeJob?.cancel()
        _state.update { it.copy(status = GameStatus.Finished, bonus = null) }
        saveResult()
    }

    private fun saveResult() {
        val profile = currentProfile.value ?: return
        val score = _state.value.score
        val difficulty = profile.difficulty
        val round = roundId
        viewModelScope.launch {
            gameResultRepository.saveResult(profile.id, score, difficulty)
                .onSuccess { applySaveResult(round) { it.copy(resultSaved = true) } }
                .onFailure { applySaveResult(round) { it.copy(resultSaveFailed = true) } }
        }
    }

    private fun applySaveResult(round: Int, transform: (GameState) -> GameState) {
        _state.update { state ->
            if (round == roundId && state.status == GameStatus.Finished) transform(state) else state
        }
    }

    private fun exit() {
        cancelJobs()
        roundId++
        _state.value = GameState()
    }

    private fun switchProfile() {
        viewModelScope.launch { profileRepository.clearSelection() }
    }

    private fun hitBug(id: Long) {
        if (_state.value.status != GameStatus.Playing) return
        _state.update { state ->
            val hit = state.bugs.firstOrNull { it.id == id } ?: return@update state
            state.copy(
                score = state.score + hit.points,
                caught = state.caught + (hit.type to (state.caught[hit.type] ?: 0) + 1),
                bugs = state.bugs.filterNot { it.id == id } + createBug(),
            )
        }
    }

    private fun hitBonus() {
        if (_state.value.status != GameStatus.Playing) return
        if (_state.value.bonus == null) return
        bonusLifetimeJob?.cancel()
        soundPlayer.playScream()
        _state.update { it.copy(bonus = null) }
    }

    private fun miss() {
        if (_state.value.status != GameStatus.Playing) return
        _state.update {
            it.copy(
                score = (it.score - MISS_PENALTY).coerceAtLeast(0),
                misses = it.misses + 1,
            )
        }
    }

    private fun spawnBugs(): List<Bug> {
        val count = settingsRepository.settings.value.maxBugsCount
        return List(count) { createBug() }
    }

    private fun createBug(): Bug {
        val angle = Random.nextFloat() * 2f * PI.toFloat()
        val speed = BUG_MIN_SPEED + Random.nextFloat() * (BUG_MAX_SPEED - BUG_MIN_SPEED)
        return Bug(
            id = nextBugId++,
            type = BugType.random(),
            position = Offset(Random.nextFloat(), Random.nextFloat()),
            velocity = Offset(cos(angle) * speed, sin(angle) * speed),
        )
    }

    private fun roundDuration(): Int = settingsRepository.settings.value.roundDurationSeconds

    private fun cancelJobs() {
        roundJob?.cancel()
        movementJob?.cancel()
        bonusJob?.cancel()
        bonusLifetimeJob?.cancel()
    }

    override fun onCleared() {
        cancelJobs()
    }
}
