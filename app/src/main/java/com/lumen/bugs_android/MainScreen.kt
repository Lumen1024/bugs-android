package com.lumen.bugs_android

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawingPadding
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Scaffold
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.lifecycle.ProcessLifecycleOwner
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.lumen.bugs_android.navigation.AppBottomBar
import com.lumen.bugs_android.navigation.BottomTab
import com.lumen.bugs_android.screen.authors.AuthorsScreenRoot
import com.lumen.bugs_android.screen.game.GameAction
import com.lumen.bugs_android.screen.game.GameScreenRoot
import com.lumen.bugs_android.screen.game.GameViewModel
import com.lumen.bugs_android.screen.profile.ProfileSelectScreenRoot
import com.lumen.bugs_android.screen.records.RecordsScreenRoot
import com.lumen.bugs_android.screen.rules.RulesScreenRoot
import com.lumen.bugs_android.screen.settings.SettingsScreenRoot
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.launch
import org.koin.androidx.compose.koinViewModel

@Composable
fun MainScreen(
    modifier: Modifier = Modifier,
    viewModel: MainViewModel = koinViewModel(),
) {
    val currentProfile by viewModel.currentProfile.collectAsStateWithLifecycle()
    val isLoaded by viewModel.isLoaded.collectAsStateWithLifecycle()

    when {
        !isLoaded -> LoadingScreen(
            modifier = modifier
                .fillMaxSize()
                .safeDrawingPadding(),
        )

        currentProfile == null -> ProfileSelectScreenRoot(
            modifier = modifier
                .fillMaxSize()
                .safeDrawingPadding(),
        )

        else -> MainTabs(modifier = modifier)
    }
}

@Composable
private fun LoadingScreen(modifier: Modifier = Modifier) {
    Box(
        modifier = modifier,
        contentAlignment = Alignment.Center,
    ) {
        CircularProgressIndicator()
    }
}

@Composable
private fun MainTabs(
    modifier: Modifier = Modifier,
    gameViewModel: GameViewModel = koinViewModel(),
) {
    val pagerState = rememberPagerState(
        initialPage = BottomTab.Game.ordinal,
        pageCount = { BottomTab.entries.size },
    )
    val scope = rememberCoroutineScope()
    val isRoundActive by remember(gameViewModel) {
        gameViewModel.state
            .map { it.isPlaying || it.isPaused }
            .distinctUntilChanged()
    }.collectAsStateWithLifecycle(initialValue = false)

    val processLifecycle = ProcessLifecycleOwner.get().lifecycle
    DisposableEffect(processLifecycle, gameViewModel) {
        val observer = LifecycleEventObserver { _, event ->
            if (event == Lifecycle.Event.ON_STOP) {
                gameViewModel.onAction(GameAction.OnPause)
            }
        }
        processLifecycle.addObserver(observer)
        onDispose { processLifecycle.removeObserver(observer) }
    }

    fun selectTab(tab: BottomTab) {
        if (tab != BottomTab.Game && gameViewModel.state.value.isPlaying) {
            gameViewModel.onAction(GameAction.OnPause)
        }
        scope.launch { pagerState.animateScrollToPage(tab.ordinal) }
    }

    val selectedTab = BottomTab.entries[pagerState.currentPage]

    Scaffold(
        modifier = modifier.fillMaxSize(),
        bottomBar = {
            AppBottomBar(
                selectedTab = selectedTab,
                onSelectTab = ::selectTab,
            )
        },
    ) { innerPadding ->
        HorizontalPager(
            state = pagerState,
            userScrollEnabled = !isRoundActive,
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding),
        ) { page ->
            when (BottomTab.entries[page]) {
                BottomTab.Records -> RecordsScreenRoot()
                BottomTab.Authors -> AuthorsScreenRoot()
                BottomTab.Game -> GameScreenRoot(viewModel = gameViewModel)
                BottomTab.Rules -> RulesScreenRoot()
                BottomTab.Settings -> SettingsScreenRoot()
            }
        }
    }
}
