package uz.turgunboyevjurabek.muslimapp.feature.presentation.ui.components

import uz.turgunboyevjurabek.muslimapp.core.utils.UiMessage
import uz.turgunboyevjurabek.muslimapp.R
import androidx.compose.ui.res.stringResource
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Button
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.material3.pulltorefresh.PullToRefreshBox
import androidx.compose.material3.pulltorefresh.PullToRefreshDefaults
import androidx.compose.material3.pulltorefresh.rememberPullToRefreshState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.produceState
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import kotlinx.coroutines.delay
import uz.turgunboyevjurabek.muslimapp.feature.data.network.InternetConnection
import uz.turgunboyevjurabek.muslimapp.feature.presentation.ui.animation.AnimatedValueText
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import uz.turgunboyevjurabek.muslimapp.feature.domain.repository.PrayerScheduleSource
import uz.turgunboyevjurabek.muslimapp.feature.presentation.state.toScheduleLoad
import uz.turgunboyevjurabek.muslimapp.feature.presentation.state.ScheduleLoad
import uz.turgunboyevjurabek.muslimapp.feature.presentation.state.prayerZone
import java.time.ZonedDateTime

@Composable
internal fun rememberPrayerClock() = produceState(initialValue = ZonedDateTime.now(prayerZone)) {
    while (true) {
        value = ZonedDateTime.now(prayerZone)
        delay(60_000L - value.second * 1_000L - value.nano / 1_000_000L)
    }
}

@Composable
internal fun <K : Any, T : Any> rememberPrayerTimes(
    cache: PrayerScheduleSource<K, T>,
    key: K?,
    connection: InternetConnection,
): ScheduleLoad<T> {
    LaunchedEffect(cache, key, connection) { key?.let { cache.load(it) } }
    val states = cache.states.collectAsStateWithLifecycle()
    return key?.let { states.value[it] }.toScheduleLoad()
}

@Composable
internal fun ConfirmRegionSchedule(
    pendingRegion: String?, region: String?, displayedPeriod: String?, requestedPeriod: String,
    onReady: (String) -> Unit,
) {
    val ready = pendingRegion?.takeIf { it == region && displayedPeriod == requestedPeriod }
    LaunchedEffect(ready) { ready?.let(onReady) }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
internal fun ScheduleRefresh(
    state: ScheduleLoad<*>,
    onRefresh: () -> Unit,
    topPadding: Dp,
    bottomPadding: Dp,
    content: @Composable () -> Unit,
) {
    val pullState = rememberPullToRefreshState()
    val snackbar = remember { SnackbarHostState() }
    val refreshError = state.refreshError?.let { messageText(it) }
    LaunchedEffect(refreshError) {
        refreshError?.let { snackbar.showSnackbar(it) }
    }
    Box(Modifier.fillMaxSize()) {
        PullToRefreshBox(
            isRefreshing = state.refreshing,
            onRefresh = onRefresh,
            modifier = Modifier.fillMaxSize(),
            state = pullState,
            indicator = {
                if (!state.refreshing) {
                    PullToRefreshDefaults.Indicator(
                        modifier = Modifier.align(Alignment.TopCenter).padding(top = topPadding),
                        state = pullState,
                        isRefreshing = false,
                        containerColor = MaterialTheme.colorScheme.surfaceContainerHigh,
                        color = MaterialTheme.colorScheme.tertiary,
                    )
                }
            },
        ) {
            content()
        }
        SnackbarHost(
            hostState = snackbar,
            modifier = Modifier.align(Alignment.BottomCenter).padding(bottom = bottomPadding + 8.dp),
        )
    }
}

@Composable
internal fun PrayerTimesError(message: String, onRetry: () -> Unit) {
    Column(
        modifier = Modifier.fillMaxWidth().padding(24.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        AnimatedValueText(text = message, textAlign = TextAlign.Center)
        val interactionSource = remember { MutableInteractionSource() }
        Button(
            onClick = onRetry,
            interactionSource = interactionSource,
            modifier = Modifier.pressScale(rememberPressScale(interactionSource)),
        ) {
            Text(stringResource(R.string.retry))
        }
    }
}

@Composable
internal fun messageText(message: UiMessage?): String = when {
    message == null -> stringResource(R.string.schedule_read_error)
    message.argument == null -> stringResource(message.resource)
    else -> stringResource(message.resource, message.argument)
}
