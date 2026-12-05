package com.byrne.stopwatch

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.layout.Layout
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.unit.Constraints
import com.thelightphone.sdk.InitialScreen
import com.thelightphone.sdk.LightScreen
import com.thelightphone.sdk.SealedLightActivity
import com.thelightphone.sdk.ui.LightBarButton
import com.thelightphone.sdk.ui.LightBottomBar
import com.thelightphone.sdk.ui.LightText
import com.thelightphone.sdk.ui.LightTextVariant
import com.thelightphone.sdk.ui.LightTheme
import com.thelightphone.sdk.ui.LightThemeController
import com.thelightphone.sdk.ui.LightThemeTokens
import com.thelightphone.sdk.ui.LightTopBar
import com.thelightphone.sdk.ui.LightTopBarCenter
import kotlin.math.roundToInt

@InitialScreen
class StopwatchScreen(sealedActivity: SealedLightActivity) :
    LightScreen<Unit, StopwatchViewModel>(sealedActivity) {

    override val viewModelClass: Class<StopwatchViewModel>
        get() = StopwatchViewModel::class.java

    override fun createViewModel() = StopwatchViewModel(lightContext.dataStore)

    @Composable
    override fun Content() {
        val colors by LightThemeController.colors.collectAsState()
        val uiState by viewModel.uiState.collectAsState()

        LightTheme(colors = colors) {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .background(LightThemeTokens.colors.background),
            ) {
                LightTopBar(center = LightTopBarCenter.Text("Stopwatch"))

                Box(
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxWidth(),
                    contentAlignment = Alignment.Center,
                ) {
                    if (uiState.isReady) {
                        ElapsedTime(uiState.elapsedText)
                    } else {
                        LightText(
                            text = "Loading...",
                            variant = LightTextVariant.Copy,
                            lighten = true,
                            maxLines = 1,
                        )
                    }
                }

                LightBottomBar(items = bottomBarItems(uiState))
            }
        }
    }

    private fun bottomBarItems(uiState: StopwatchUiState): List<LightBarButton?> {
        if (!uiState.isReady) return emptyList()

        return when (uiState.stopwatchState) {
            StopwatchState.Idle -> listOf(
                LightBarButton.Text(
                    text = "START",
                    contentDescription = "Start stopwatch",
                    onClick = viewModel::start,
                ),
            )
            is StopwatchState.Running -> listOf(
                LightBarButton.Text(
                    text = "PAUSE",
                    contentDescription = "Pause stopwatch",
                    onClick = viewModel::pause,
                ),
            )
            is StopwatchState.Paused -> listOf(
                LightBarButton.Text(
                    text = "RESET",
                    contentDescription = "Reset stopwatch",
                    onClick = viewModel::reset,
                ),
                LightBarButton.Text(
                    text = "RESUME",
                    contentDescription = "Resume stopwatch",
                    onClick = viewModel::resume,
                ),
            )
        }
    }
}

/**
 * The elapsed time in Light's Title style with tabular figures. Under an hour it is placed as is
 * (shrunk only if it could not fit the screen). With hours the string is longer (`1:00:00.0`), so
 * it is scaled down to the width of the minutes display, keeping the Title weight, instead of
 * dropping to a smaller, heavier style. A hidden `00:00.0` measures that width with the current
 * font and screen.
 */
@Composable
private fun ElapsedTime(text: String) {
    Layout(
        contents = listOf(
            { TimeText(MINUTES_WIDTH_REFERENCE, Modifier.clearAndSetSemantics {}) },
            { TimeText(text) },
        ),
    ) { (referenceMeasurables, timeMeasurables), constraints ->
        val unbounded = Constraints()
        val time = timeMeasurables.single().measure(unbounded)
        val availableWidth = if (constraints.hasBoundedWidth) constraints.maxWidth else time.width
        val targetWidth = if (text.hasHours()) {
            minOf(referenceMeasurables.single().measure(unbounded).width, availableWidth)
        } else {
            availableWidth
        }
        val scale = fitScale(time.width, targetWidth)
        if (scale == 1f) {
            layout(time.width, time.height) { time.place(0, 0) }
        } else {
            val width = (time.width * scale).roundToInt()
            val height = (time.height * scale).roundToInt()
            // A transform, not a bitmap: the text is still drawn as glyphs at the final size.
            layout(width, height) {
                time.placeWithLayer((width - time.width) / 2, (height - time.height) / 2) {
                    scaleX = scale
                    scaleY = scale
                }
            }
        }
    }
}

@Composable
private fun TimeText(text: String, modifier: Modifier = Modifier) {
    LightText(
        text = text,
        variant = LightTextVariant.Title,
        modifier = modifier,
        monospace = true,
        maxLines = 1,
    )
}

private val MINUTES_WIDTH_REFERENCE = formatElapsedTime(0L)

private fun String.hasHours(): Boolean = count { it == ':' } > 1

/** Uniform scale that fits [contentWidth] into [targetWidth]; never enlarges. */
internal fun fitScale(contentWidth: Int, targetWidth: Int): Float =
    if (contentWidth <= targetWidth || contentWidth <= 0) {
        1f
    } else {
        targetWidth.coerceAtLeast(0).toFloat() / contentWidth
    }
