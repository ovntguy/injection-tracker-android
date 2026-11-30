package com.deeeelay.injectiontracker.ui.screens.logdone

import androidx.activity.compose.BackHandler
import androidx.activity.compose.LocalOnBackPressedDispatcherOwner
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.ScrollState
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.heightIn
import androidx.compose.ui.draw.drawWithContent
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.semantics.LiveRegionMode
import androidx.compose.ui.semantics.liveRegion
import androidx.compose.ui.semantics.semantics
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material3.Button
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.layout.Layout
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.deeeelay.injectiontracker.R
import com.deeeelay.injectiontracker.domain.BodySide
import com.deeeelay.injectiontracker.ui.components.SaveFailedSnackbarHost
import com.deeeelay.injectiontracker.domain.InjectionSite
import com.deeeelay.injectiontracker.domain.ZoneReadout
import com.deeeelay.injectiontracker.ui.components.DateTimeFields
import com.deeeelay.injectiontracker.ui.silhouette.InjectionSilhouette
import com.deeeelay.injectiontracker.ui.silhouette.SilhouetteMode
import com.deeeelay.injectiontracker.ui.silhouette.ZoneGeometry
import com.deeeelay.injectiontracker.ui.silhouette.thighName
import kotlinx.coroutines.launch
import java.time.ZoneId
import java.time.format.DateTimeFormatter
import java.time.LocalDate
import java.time.LocalTime

private val ScreenPadding = 24.dp
private val HitPadding = ZoneGeometry.HIT_PADDING_DP.dp
private val ScrollBottom = 8.dp
private val BarMargin = 16.dp
private val ReadoutTop = 12.dp
private val ReadoutToSave = 12.dp

/** Line 1 keeps one height whether it shows a zone (titleMedium) or the hint, so taps don't resize the figure. */
private val ReadoutLabelMinHeight = 24.dp

@Composable
fun LogDoneScreen(
    viewModel: LogDoneViewModel,
    onBack: () -> Unit,
) {
    val state by viewModel.state.collectAsStateWithLifecycle()
    LaunchedEffect(state.saved) {
        if (state.saved) onBack()
    }
    LogDoneContent(
        state = state,
        onBack = onBack,
        onDateChange = viewModel::updateDate,
        onTimeChange = viewModel::updateTime,
        onSiteSelected = viewModel::selectSite,
        onSave = viewModel::save,
        maxDate = viewModel.today(),
        snackbarHost = { SaveFailedSnackbarHost(state.saveFailed, onShown = viewModel::clearSaveFailed) },
    )
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun LogDoneContent(
    state: LogDoneState,
    onBack: () -> Unit,
    onDateChange: (LocalDate) -> Unit,
    onTimeChange: (LocalTime) -> Unit,
    onSiteSelected: (InjectionSite) -> Unit,
    onSave: () -> Unit,
    zone: ZoneId = ZoneId.systemDefault(),
    scrollState: ScrollState = rememberScrollState(),
    maxDate: LocalDate? = null,
    snackbarHost: @Composable () -> Unit = {},
    title: String = stringResource(R.string.log_done_title),
    saveLabel: String = stringResource(R.string.action_save_log),
    actions: @Composable RowScope.() -> Unit = {},
    initialThigh: BodySide? = null,
) {
    // The enlarged thigh in view, or null for the overview.
    var thigh by rememberSaveable { mutableStateOf(initialThigh) }
    val scope = rememberCoroutineScope()
    fun show(side: BodySide?) {
        thigh = side
        scope.launch { scrollState.scrollTo(0) }
    }
    // Screenshot tests have no back dispatcher.
    if (LocalOnBackPressedDispatcherOwner.current != null) {
        BackHandler(enabled = thigh != null) { show(null) }
    }
    Scaffold(
        snackbarHost = snackbarHost,
        topBar = {
            TopAppBar(
                title = { Text(title) },
                actions = actions,
                navigationIcon = {
                    IconButton(onClick = { if (thigh != null) show(null) else onBack() }) {
                        Icon(
                            Icons.AutoMirrored.Filled.ArrowBack,
                            contentDescription = stringResource(R.string.action_back),
                        )
                    }
                },
            )
        },
        bottomBar = {
            LogBottomBar(
                state = state,
                zone = zone,
                contentUnderneath = scrollState.canScrollForward,
                onSave = onSave,
                saveLabel = saveLabel,
            )
        },
    ) { padding ->
        BoxWithConstraints(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding),
        ) {
            val viewportHeight = maxHeight
            val figureMaxWidth = maxWidth - (ScreenPadding + HitPadding) * 2
            FigureFillColumn(
                viewportHeight = viewportHeight,
                modifier = Modifier
                    .fillMaxWidth()
                    .verticalScroll(scrollState)
                    .padding(horizontal = ScreenPadding),
                top = {
                    Column(verticalArrangement = Arrangement.spacedBy(16.dp)) {
                        // The enlarged thigh takes the date fields' room.
                        if (thigh == null) {
                            DateTimeFields(
                                date = state.date,
                                time = state.time,
                                onDateChange = onDateChange,
                                onTimeChange = onTimeChange,
                                maxDate = maxDate,
                            )
                        }
                        if (state.inFuture) {
                            Text(
                                stringResource(R.string.log_done_future_error),
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.error,
                            )
                        }
                        val zoomed = thigh
                        if (zoomed == null) {
                            Text(
                                stringResource(R.string.log_done_tap_site),
                                style = MaterialTheme.typography.titleMedium,
                            )
                        } else {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Column(Modifier.weight(1f)) {
                                    Text(
                                        stringResource(thighName(zoomed)),
                                        style = MaterialTheme.typography.titleMedium,
                                    )
                                    Text(
                                        stringResource(R.string.log_done_tap_spot),
                                        style = MaterialTheme.typography.bodyMedium,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                                    )
                                }
                                TextButton(onClick = { show(null) }) {
                                    Text(stringResource(R.string.log_full_view))
                                }
                            }
                        }
                    }
                },
                figure = { availableHeight ->
                    val scale = ZoneGeometry.logFigureScale(availableHeight.value, figureMaxWidth.value, thigh)
                    val crop = thigh?.let(ZoneGeometry::thighCrop) ?: ZoneGeometry.LOG_CROP
                    InjectionSilhouette(
                        modifier = Modifier.size(
                            width = (crop.width * scale).dp + HitPadding * 2,
                            height = (crop.height * scale).dp + HitPadding * 2,
                        ),
                        window = crop,
                        mode = SilhouetteMode.Select,
                        markedSite = state.site,
                        lastSite = state.lastSite,
                        hitPadding = HitPadding,
                        onSiteSelected = onSiteSelected,
                        thighZoom = thigh,
                        onThighSelected = ::show,
                    )
                },
                // The figure's 16 dp hit padding is the gap above the pinned bar.
                bottom = { Spacer(Modifier.height(ScrollBottom)) },
            )
        }
    }
}

/**
 * Pinned bottom bar: the zone readout directly above Save log, so the selection confirmation is
 * visible at every screen size (Design Critique round 2, P1 fix 1). A 1 dp outlineVariant divider
 * shows only while scrollable content sits under the bar (fix 3); it is drawn, not laid out, so
 * toggling it never moves anything.
 */
@Composable
private fun LogBottomBar(
    state: LogDoneState,
    zone: ZoneId,
    contentUnderneath: Boolean,
    onSave: () -> Unit,
    saveLabel: String,
) {
    val divider = MaterialTheme.colorScheme.outlineVariant
    Surface(
        color = MaterialTheme.colorScheme.surface,
        modifier = Modifier.drawWithContent {
            drawContent()
            if (contentUnderneath) {
                drawRect(divider, size = Size(size.width, 1.dp.toPx()))
            }
        },
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .navigationBarsPadding()
                .padding(start = BarMargin, end = BarMargin, top = ReadoutTop, bottom = BarMargin),
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            ZoneReadoutBlock(state, zone)
            Spacer(Modifier.height(ReadoutToSave))
            Button(
                onClick = onSave,
                enabled = state.canSave,
                modifier = Modifier.fillMaxWidth(),
            ) {
                Text(saveLabel)
            }
        }
    }
}

/**
 * Lays out [top], the figure and [bottom], giving the figure the vertical space left in
 * [viewportHeight] (Design: fill between the prompt and the pinned readout bar). The figure may make
 * the column taller than the viewport, in which case the parent scrolls.
 */
@Composable
private fun FigureFillColumn(
    viewportHeight: Dp,
    modifier: Modifier,
    top: @Composable () -> Unit,
    figure: @Composable (availableHeight: Dp) -> Unit,
    bottom: @Composable () -> Unit,
) {
    androidx.compose.ui.layout.SubcomposeLayout(modifier) { constraints ->
        val loose = constraints.copy(minWidth = 0, minHeight = 0, maxHeight = androidx.compose.ui.unit.Constraints.Infinity)
        val topP = subcompose("top", top).map { it.measure(loose) }
        val bottomP = subcompose("bottom", bottom).map { it.measure(loose) }
        // The figure's 16 dp hit padding provides the visual gap above and below it.
        val gap = 0
        val used = topP.sumOf { it.height } + bottomP.sumOf { it.height } + gap
        val availablePx = (viewportHeight.roundToPx() - used).coerceAtLeast(0)
        // The figure box carries 16 dp hit padding on each side; give the viewBox the rest.
        val availableFigure = (availablePx - (HitPadding * 2).roundToPx()).coerceAtLeast(0).toDp()
        val figP = subcompose("figure") { figure(availableFigure) }.map { it.measure(loose) }
        val width = constraints.maxWidth
        val height = topP.sumOf { it.height } + gap + figP.sumOf { it.height } + bottomP.sumOf { it.height }
        layout(width, height) {
            var y = 0
            topP.forEach { it.placeRelative(0, y); y += it.height }
            y += gap
            figP.forEach { it.placeRelative((width - it.width) / 2, y); y += it.height }
            bottomP.forEach { it.placeRelative(0, y); y += it.height }
        }
    }
}

private val ReadoutDate: DateTimeFormatter = DateTimeFormatter.ofPattern("MMM d")

@Composable
private fun ZoneReadoutBlock(state: LogDoneState, zone: ZoneId) {
    val selected = state.site
    Box(
        modifier = Modifier
            .heightIn(min = ReadoutLabelMinHeight)
            .semantics { liveRegion = LiveRegionMode.Polite },
        contentAlignment = Alignment.Center,
    ) {
        if (selected != null) {
            Text(
                ZoneReadout.label(selected),
                style = MaterialTheme.typography.titleMedium,
                color = MaterialTheme.colorScheme.onSurface,
                textAlign = TextAlign.Center,
            )
        } else {
            Text(
                stringResource(R.string.log_readout_empty),
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                textAlign = TextAlign.Center,
            )
        }
    }
    val last = state.lastSite
    val lastAt = state.lastSiteAt
    if (last != null && lastAt != null) {
        Spacer(Modifier.height(4.dp))
        Row(verticalAlignment = Alignment.CenterVertically) {
            // The glyph is a legend for the marker on the figure; a retired arm zone has none.
            if (last in InjectionSite.LOG_SITES) {
                LastSiteLegendGlyph()
                Spacer(Modifier.width(6.dp))
            }
            Text(
                stringResource(
                    R.string.log_readout_last_time,
                    ZoneReadout.label(last),
                    ReadoutDate.format(lastAt.atZone(zone)),
                ),
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
        }
    }
}

/** Copy of the last-site dot; doubles as the legend. */
@Composable
private fun LastSiteLegendGlyph() {
    val dot = MaterialTheme.colorScheme.onSurfaceVariant
    Canvas(Modifier.size(ZoneGeometry.LAST_SITE_DOT_DP.dp)) { drawCircle(dot) }
}

