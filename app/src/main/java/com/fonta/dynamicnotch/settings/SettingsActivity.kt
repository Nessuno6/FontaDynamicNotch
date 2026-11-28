package com.fonta.dynamicnotch.settings

import android.Manifest
import android.app.NotificationManager
import android.content.ComponentName
import android.content.Context
import android.content.Intent
import android.media.RingtoneManager
import android.net.Uri
import android.os.Bundle
import android.provider.Settings
import androidx.activity.ComponentActivity
import androidx.activity.compose.BackHandler
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.asPaddingValues
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyListScope
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.painter.Painter
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.core.app.NotificationManagerCompat
import androidx.core.view.WindowCompat
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.lifecycle.compose.LocalLifecycleOwner
import com.fonta.dynamicnotch.data.Alarm
import com.fonta.dynamicnotch.data.AnimationSettings
import com.fonta.dynamicnotch.data.AppSettings
import com.fonta.dynamicnotch.data.BorderColorMode
import com.fonta.dynamicnotch.data.CodableColor
import com.fonta.dynamicnotch.data.KnobShape
import com.fonta.dynamicnotch.data.SettingsStore
import com.fonta.dynamicnotch.data.SliderFillStyle
import com.fonta.dynamicnotch.data.SpringSetting
import com.fonta.dynamicnotch.data.Theme
import com.fonta.dynamicnotch.data.ToolsStore
import com.fonta.dynamicnotch.data.TopModule
import com.fonta.dynamicnotch.notch.NotchService
import com.fonta.dynamicnotch.notch.NotchState
import com.fonta.dynamicnotch.oneui.OneUi
import com.fonta.dynamicnotch.oneui.OneUiAccentButton
import com.fonta.dynamicnotch.oneui.OneUiAction
import com.fonta.dynamicnotch.oneui.OneUiAdaptiveSettingsHubScaffold
import com.fonta.dynamicnotch.oneui.OneUiBottomEdgeVeil
import com.fonta.dynamicnotch.oneui.OneUiCapsuleButton
import com.fonta.dynamicnotch.oneui.OneUiCardGroup
import com.fonta.dynamicnotch.oneui.OneUiChip
import com.fonta.dynamicnotch.oneui.OneUiColors
import com.fonta.dynamicnotch.oneui.OneUiDialog
import com.fonta.dynamicnotch.oneui.OneUiDimens
import com.fonta.dynamicnotch.oneui.OneUiDuration
import com.fonta.dynamicnotch.oneui.OneUiEasing
import com.fonta.dynamicnotch.oneui.OneUiGray
import com.fonta.dynamicnotch.oneui.OneUiHairlineDivider
import com.fonta.dynamicnotch.oneui.OneUiListRow
import com.fonta.dynamicnotch.oneui.OneUiLookingForCard
import com.fonta.dynamicnotch.oneui.OneUiRadioRow
import com.fonta.dynamicnotch.oneui.OneUiSearchPill
import com.fonta.dynamicnotch.oneui.OneUiSectionLabel
import com.fonta.dynamicnotch.oneui.OneUiShapes
import com.fonta.dynamicnotch.oneui.OneUiSliderRow
import com.fonta.dynamicnotch.oneui.OneUiSubpageScaffold
import com.fonta.dynamicnotch.oneui.OneUiSuggestionCard
import com.fonta.dynamicnotch.oneui.OneUiSwitch
import com.fonta.dynamicnotch.oneui.OneUiSwitchRow
import com.fonta.dynamicnotch.oneui.OneUiTextButton
import com.fonta.dynamicnotch.oneui.OneUiTextField
import com.fonta.dynamicnotch.oneui.OneUiTheme
import com.fonta.dynamicnotch.oneui.OneUiTopEdgeVeil
import com.fonta.dynamicnotch.oneui.RecoilKind
import com.fonta.dynamicnotch.oneui.oneUiBottomInsetPadding
import com.fonta.dynamicnotch.oneui.oneUiGlass
import com.fonta.dynamicnotch.oneui.oneUiPageTransform
import com.fonta.dynamicnotch.oneui.oneUiTopInsetPadding
import com.fonta.dynamicnotch.oneui.recoilClickable
import com.fonta.dynamicnotch.oneui.rememberReducedMotion
import com.fonta.dynamicnotch.services.BentoRepo
import com.fonta.dynamicnotch.services.BrightnessRepo
import com.fonta.dynamicnotch.services.MediaRepo
import com.fonta.dynamicnotch.services.NowBarControl
import com.fonta.dynamicnotch.services.Updates
import com.fonta.dynamicnotch.ui.Ic
import dev.chrisbanes.haze.HazeState
import dev.chrisbanes.haze.hazeSource
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import rikka.shizuku.Shizuku
import kotlin.math.roundToInt

class SettingsActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        enableEdgeToEdge()
        super.onCreate(savedInstanceState)
        setContent {
            val dark = isSystemInDarkTheme()
            OneUiTheme(darkTheme = dark) {
                val bgArgb = OneUi.colors.background.toArgb()
                DisposableEffect(dark, bgArgb) {
                    window.decorView.setBackgroundColor(bgArgb)
                    WindowCompat.getInsetsController(window, window.decorView).apply {
                        isAppearanceLightStatusBars = !dark
                        isAppearanceLightNavigationBars = !dark
                    }
                    onDispose { }
                }
                SettingsRoot()
            }
        }
    }
}

private const val SHIZUKU_REQ_NOW_BAR = 1001

private enum class SettingsCategory(val title: String, val group: Int) {
    General("General", 0),
    Appearance("Appearance", 1),
    Layout("Layout", 1),
    Animations("Animations", 1),
    Music("Music", 2),
    Timers("Timers", 2),
    Counters("Counters", 2),
    Advanced("Advanced", 3),
}

private val categoryGroups = listOf(
    listOf(SettingsCategory.General),
    listOf(SettingsCategory.Appearance, SettingsCategory.Layout, SettingsCategory.Animations),
    listOf(SettingsCategory.Music, SettingsCategory.Timers, SettingsCategory.Counters),
    listOf(SettingsCategory.Advanced),
)

private data class SearchIndexEntry(
    val title: String,
    val subtitle: String,
    val category: SettingsCategory,
)

private val settingsSearchIndex = listOf(
    SearchIndexEntry("Setup & Permissions", "Accessibility, music, brightness, notifications", SettingsCategory.General),
    SearchIndexEntry("Notch on & Idle visibility", "Quick Settings tile, idle state, full-screen auto-hide", SettingsCategory.General),
    SearchIndexEntry("Live blur behind the notch", "Frosted glass effect, closed blur, tint strength, status bar text color", SettingsCategory.General),
    SearchIndexEntry("Border & Screen corners", "Border width, border color, match device corners", SettingsCategory.General),
    SearchIndexEntry("Live notifications & Now Bar", "Live updates, Shizuku Now Bar hide, hidden packages", SettingsCategory.General),
    SearchIndexEntry("BentoBar integration", "Show BentoBar, closed wings beside notch", SettingsCategory.General),
    SearchIndexEntry("Mouse & S Pen hover delays", "Hover open delay, close delay", SettingsCategory.General),
    SearchIndexEntry("Themes", "Select, duplicate, import, export, rename, delete themes", SettingsCategory.Appearance),
    SearchIndexEntry("Colors & Album artwork tint", "Fallback background, text, accent, icons, sliders", SettingsCategory.Appearance),
    SearchIndexEntry("Corner rounding & Shadow", "Top fillets, open/closed corners, cover radius, shadow", SettingsCategory.Appearance),
    SearchIndexEntry("Icons & Sliders style", "Icon sizes, slider height, knob shape and visibility", SettingsCategory.Appearance),
    SearchIndexEntry("Notch modules order", "Reorder or toggle left and right notch modules", SettingsCategory.Layout),
    SearchIndexEntry("Notch dimensions", "Notch width, extra height, wing width, open width and height", SettingsCategory.Layout),
    SearchIndexEntry("Preview & Spring physics", "Tune open, close, wings, brightness, tab, alarm springs", SettingsCategory.Animations),
    SearchIndexEntry("Synced lyrics & LRCLIB", "Lyrics in notch, closed notch line, delay offset", SettingsCategory.Music),
    SearchIndexEntry("One UI 9 music waves", "Wave visualizer, bar count, speed, album cover color", SettingsCategory.Music),
    SearchIndexEntry("Timer presets", "Edit timer names and H/M/S preset durations", SettingsCategory.Timers),
    SearchIndexEntry("Alarm sound & volume", "Choose ringtone, preview alarm, set volume", SettingsCategory.Timers),
    SearchIndexEntry("Counters", "Add, rename, reorder, and delete notch counters", SettingsCategory.Counters),
    SearchIndexEntry("Device capabilities", "Check overlay, music, brightness, cutout support", SettingsCategory.Advanced),
    SearchIndexEntry("App updates & GitHub", "Daily update check, check now, install release", SettingsCategory.Advanced),
    SearchIndexEntry("Debug geometry & Reset", "Outlines overlay, screen metrics, reset all settings", SettingsCategory.Advanced),
)

private fun categoryIconRes(category: SettingsCategory): Int = when (category) {
    SettingsCategory.General -> Ic.setting
    SettingsCategory.Appearance -> Ic.edit
    SettingsCategory.Layout -> Ic.layout
    SettingsCategory.Animations -> Ic.speed
    SettingsCategory.Music -> Ic.music
    SettingsCategory.Timers -> Ic.timer
    SettingsCategory.Counters -> Ic.counter
    SettingsCategory.Advanced -> Ic.info // ONEUI-FALLBACK: info (Material Symbols Rounded wght300)
}

private fun categoryCircleColor(category: SettingsCategory, c: OneUiColors): Color = when (category) {
    SettingsCategory.General -> c.accent
    SettingsCategory.Appearance -> c.violet
    SettingsCategory.Layout -> c.positive
    SettingsCategory.Animations -> c.cyan
    SettingsCategory.Music -> c.negative
    SettingsCategory.Timers -> c.warning
    SettingsCategory.Counters -> c.positive
    SettingsCategory.Advanced -> OneUiGray.G60
}

private fun categorySummary(
    category: SettingsCategory,
    s: AppSettings,
    context: Context,
    installedVersion: String,
): String = when (category) {
    SettingsCategory.General -> {
        val overlayReady = accessibilityOn(context) || NotchState.serviceRunning
        when {
            !overlayReady -> "Setup needed"
            !s.notchEnabled -> "Turned off"
            else -> "Active"
        }
    }
    SettingsCategory.Appearance -> SettingsStore.theme.name
    SettingsCategory.Layout -> {
        val left = AppSettings.cleaned(s.leftModules, TopModule.defaultLeft).count { s.isVisible(it) }
        val right = AppSettings.cleaned(s.rightModules, TopModule.defaultRight).count { s.isVisible(it) }
        "$left left · $right right"
    }
    SettingsCategory.Animations -> "%.2f s open".format(s.animations.open.response)
    SettingsCategory.Music -> when {
        !MediaRepo.hasAccess -> "Allow notification access"
        s.showLyrics -> "Synced lyrics on"
        s.oneUiWaves -> "One UI 9 waves"
        else -> "Ready"
    }
    SettingsCategory.Timers -> ToolsStore.state.timers.size.let { if (it == 1) "1 preset" else "$it presets" }
    SettingsCategory.Counters -> ToolsStore.state.counters.size.let { if (it == 1) "1 counter" else "$it counters" }
    SettingsCategory.Advanced -> "Version $installedVersion"
}

@Composable
private fun SettingsRoot() {
    val context = LocalContext.current
    var resumes by remember { mutableIntStateOf(0) }
    val owner = LocalLifecycleOwner.current
    DisposableEffect(owner) {
        val o = LifecycleEventObserver { _, e ->
            if (e == Lifecycle.Event.ON_RESUME) {
                resumes++
                BrightnessRepo.refresh()
                BentoRepo.refresh()
            }
        }
        owner.lifecycle.addObserver(o)
        onDispose { owner.lifecycle.removeObserver(o) }
    }
    LaunchedEffect(Unit) { Updates.load(context) }

    var selectedOrd by rememberSaveable { mutableIntStateOf(0) }
    var compactInSubpage by rememberSaveable { mutableStateOf(false) }
    var searching by rememberSaveable { mutableStateOf(false) }
    var searchQuery by rememberSaveable { mutableStateOf("") }
    var dismissedUpdate by rememberSaveable { mutableStateOf<String?>(null) }
    val reducedMotion = rememberReducedMotion()
    val s = SettingsStore.settings
    val selectedCategory = SettingsCategory.entries[selectedOrd.coerceIn(0, SettingsCategory.entries.lastIndex)]
    val installedVersion = remember { Updates.installed(context) }

    fun openCategory(cat: SettingsCategory) {
        selectedOrd = cat.ordinal
        compactInSubpage = true
        searching = false
    }

    BackHandler(enabled = searching || compactInSubpage) {
        if (searching) {
            searching = false
            searchQuery = ""
        } else {
            compactInSubpage = false
        }
    }

    BoxWithConstraints(Modifier.fillMaxSize().background(OneUi.colors.background)) {
        val isWide = maxWidth >= 600.dp
        val railWidth = if (maxWidth >= 840.dp) 304.dp else 250.dp
        val outerMargin = if (maxWidth >= 840.dp) 16.dp else if (isWide) 12.dp else OneUiDimens.PageMargin

        AnimatedContent(
            targetState = searching,
            transitionSpec = {
                if (reducedMotion) {
                    fadeIn(tween(OneUiDuration.Short, easing = LinearEasing)) togetherWith
                        fadeOut(tween(OneUiDuration.Short, easing = LinearEasing))
                } else {
                    (fadeIn(tween(OneUiDuration.Dialog, easing = OneUiEasing.Default)) +
                        scaleIn(tween(OneUiDuration.Dialog, easing = OneUiEasing.Default), initialScale = 0.96f)) togetherWith
                        fadeOut(tween(OneUiDuration.Short, easing = OneUiEasing.Exit))
                }
            },
            label = "settingsSearchTransition",
        ) { inSearch ->
            if (inSearch) {
                SettingsSearchScreen(
                    query = searchQuery,
                    onQueryChange = { searchQuery = it },
                    onBack = {
                        searching = false
                        searchQuery = ""
                    },
                    onPickCategory = { openCategory(it) },
                )
            } else if (isWide) {
                Row(Modifier.fillMaxSize()) {
                    SettingsRailPane(
                        selected = selectedCategory,
                        resumes = resumes,
                        installedVersion = installedVersion,
                        settings = s,
                        outerMargin = outerMargin,
                        onSelect = { openCategory(it) },
                        onOpenSearch = { searching = true },
                        modifier = Modifier.width(railWidth).fillMaxHeight(),
                    )
                    SettingsDetailPane(
                        category = selectedCategory,
                        settings = s,
                        resumes = resumes,
                        onBack = null,
                        horizontalMargin = outerMargin,
                        modifier = Modifier.weight(1f).fillMaxHeight(),
                    )
                }
            } else {
                AnimatedContent(
                    targetState = if (compactInSubpage) selectedCategory else null,
                    transitionSpec = { oneUiPageTransform(forward = targetState != null, reducedMotion = reducedMotion) },
                    label = "settingsCompactNav",
                ) { page ->
                    if (page == null) {
                        SettingsHubScreen(
                            settings = s,
                            resumes = resumes,
                            installedVersion = installedVersion,
                            dismissedUpdate = dismissedUpdate,
                            onDismissUpdate = { dismissedUpdate = it },
                            onOpenCategory = { openCategory(it) },
                            onOpenSearch = { searching = true },
                        )
                    } else {
                        SettingsDetailPane(
                            category = page,
                            settings = s,
                            resumes = resumes,
                            onBack = { compactInSubpage = false },
                            horizontalMargin = OneUiDimens.PageMargin,
                            modifier = Modifier.fillMaxSize(),
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun SettingsHubScreen(
    settings: AppSettings,
    resumes: Int,
    installedVersion: String,
    dismissedUpdate: String?,
    onDismissUpdate: (String) -> Unit,
    onOpenCategory: (SettingsCategory) -> Unit,
    onOpenSearch: () -> Unit,
) {
    val context = LocalContext.current
    @Suppress("UNUSED_EXPRESSION") resumes
    val hazeState = remember { HazeState() }
    val c = OneUi.colors
    val scope = rememberCoroutineScope()
    val overlayReady = accessibilityOn(context) || NotchState.serviceRunning
    val updateAvailable = Updates.available
    val speedIcon = painterResource(Ic.speed)
    val settingIcon = painterResource(Ic.setting)
    val actions = remember(NotchState.serviceRunning, speedIcon, settingIcon) {
        buildList {
            if (NotchState.serviceRunning) {
                add(
                    OneUiAction(speedIcon, "Preview notch") {
                        scope.launch {
                            NotchState.open()
                            delay(1400)
                            NotchState.close()
                        }
                    },
                )
            }
            add(
                OneUiAction(settingIcon, "Setup") {
                    onOpenCategory(SettingsCategory.General)
                },
            )
        }
    }

    OneUiAdaptiveSettingsHubScaffold(
        title = "Fonta's Notch",
        subtitle = if (overlayReady) (if (settings.notchEnabled) "Active on screen" else "Turned off") else "Setup required",
        actions = actions,
        upIcon = painterResource(Ic.up),
        hazeState = hazeState,
        bottomChrome = { m ->
            // ONEUI-FALLBACK: search
            OneUiSearchPill("Search settings", painterResource(Ic.search), hazeState, m, onClick = onOpenSearch)
        },
    ) {
        if (!overlayReady) {
            item(key = "hub-setup-suggestion") {
                Column(Modifier.widthIn(max = OneUiDimens.ReadableColumnMax).fillMaxWidth()) {
                    OneUiSuggestionCard(
                        title = "Turn on the notch overlay",
                        body = "Enable the accessibility service in General to show the notch over the status bar.",
                        cta = "Open setup",
                        accentCta = true,
                        onCta = { onOpenCategory(SettingsCategory.General) },
                    )
                    Spacer(Modifier.height(12.dp))
                }
            }
        } else if (updateAvailable != null && dismissedUpdate != updateAvailable.version) {
            item(key = "hub-update-suggestion") {
                Column(Modifier.widthIn(max = OneUiDimens.ReadableColumnMax).fillMaxWidth()) {
                    OneUiSuggestionCard(
                        title = "Version ${updateAvailable.version} is available",
                        body = "A newer release of Fonta's Dynamic Notch is ready to download.",
                        cta = "Update now",
                        closeIcon = painterResource(Ic.close),
                        onDismiss = { onDismissUpdate(updateAvailable.version) },
                        onCta = { Updates.open(context, updateAvailable) },
                        accentCta = true,
                    )
                    Spacer(Modifier.height(12.dp))
                }
            }
        }

        categoryGroups.forEachIndexed { groupIdx, group ->
            item(key = "hub-group-$groupIdx") {
                Column(Modifier.widthIn(max = OneUiDimens.ReadableColumnMax).fillMaxWidth()) {
                    if (groupIdx > 0) Spacer(Modifier.height(12.dp))
                    OneUiCardGroup {
                        group.forEachIndexed { idx, cat ->
                            OneUiListRow(
                                title = cat.title,
                                value = categorySummary(cat, settings, context, installedVersion),
                                leadingIcon = painterResource(categoryIconRes(cat)),
                                leadingCircleColor = categoryCircleColor(cat, c),
                                showDivider = idx < group.lastIndex,
                                onClick = { onOpenCategory(cat) },
                            )
                        }
                    }
                }
            }
        }

        item(key = "hub-looking-for") {
            Column(Modifier.widthIn(max = OneUiDimens.ReadableColumnMax).fillMaxWidth()) {
                Spacer(Modifier.height(14.dp))
                OneUiLookingForCard(
                    links = listOf(
                        "Permissions & Setup" to { onOpenCategory(SettingsCategory.General) },
                        "Themes & Colors" to { onOpenCategory(SettingsCategory.Appearance) },
                        "Check for updates" to { onOpenCategory(SettingsCategory.Advanced) },
                    ),
                )
            }
        }
    }
}

@Composable
private fun SettingsRailPane(
    selected: SettingsCategory,
    resumes: Int,
    installedVersion: String,
    settings: AppSettings,
    outerMargin: androidx.compose.ui.unit.Dp,
    onSelect: (SettingsCategory) -> Unit,
    onOpenSearch: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val context = LocalContext.current
    @Suppress("UNUSED_EXPRESSION") resumes
    val c = OneUi.colors
    val hazeState = remember { HazeState() }
    val listState = rememberLazyListState()
    val scrolled by remember { derivedStateOf { listState.firstVisibleItemIndex > 0 || listState.firstVisibleItemScrollOffset > 12 } }
    val navBottom = WindowInsets.navigationBars.asPaddingValues().calculateBottomPadding()

    Box(modifier.background(c.background)) {
        LazyColumn(
            state = listState,
            modifier = Modifier.fillMaxSize().hazeSource(hazeState),
            contentPadding = PaddingValues(
                start = outerMargin,
                end = 6.dp,
                bottom = navBottom + OneUiDimens.InputPillHeight + OneUiDimens.BottomNavOffset + 20.dp,
            ),
        ) {
            item(key = "rail-header") {
                Box(
                    Modifier
                        .fillMaxWidth()
                        .oneUiTopInsetPadding()
                        .height(OneUiDimens.ToolbarHeight)
                        .padding(horizontal = 12.dp),
                    contentAlignment = Alignment.CenterStart,
                ) {
                    Text("Fonta's Notch", style = OneUi.type.toolbarTitle, color = c.onSurface, maxLines = 1, overflow = TextOverflow.Ellipsis)
                }
            }
            categoryGroups.forEachIndexed { groupIdx, group ->
                item(key = "rail-group-$groupIdx") {
                    if (groupIdx > 0) Spacer(Modifier.height(12.dp))
                    OneUiCardGroup {
                        group.forEachIndexed { idx, cat ->
                            OneUiListRow(
                                title = cat.title,
                                value = categorySummary(cat, settings, context, installedVersion),
                                leadingIcon = painterResource(categoryIconRes(cat)),
                                leadingCircleColor = categoryCircleColor(cat, c),
                                selected = cat == selected,
                                showDivider = idx < group.lastIndex && cat != selected && group[idx + 1] != selected,
                                onClick = { onSelect(cat) },
                            )
                        }
                    }
                }
            }
        }

        OneUiTopEdgeVeil(hazeState, Modifier.align(Alignment.TopCenter), visible = scrolled)
        OneUiBottomEdgeVeil(hazeState, Modifier.align(Alignment.BottomCenter))
        // ONEUI-FALLBACK: search
        OneUiSearchPill(
            placeholder = "Search",
            searchIcon = painterResource(Ic.search),
            hazeState = hazeState,
            widthFraction = 0.88f,
            modifier = Modifier.align(Alignment.BottomCenter).oneUiBottomInsetPadding().padding(bottom = OneUiDimens.BottomNavOffset),
            onClick = onOpenSearch,
        )
    }
}

@Composable
private fun SettingsDetailPane(
    category: SettingsCategory,
    settings: AppSettings,
    resumes: Int,
    onBack: (() -> Unit)?,
    horizontalMargin: androidx.compose.ui.unit.Dp = OneUiDimens.PageMargin,
    modifier: Modifier = Modifier,
) {
    val hazeState = remember(category) { HazeState() }
    val listState = rememberLazyListState()
    LaunchedEffect(category) { listState.scrollToItem(0) }
    val scope = rememberCoroutineScope()
    val speedIcon = painterResource(Ic.speed)
    val actions = remember(NotchState.serviceRunning, speedIcon) {
        if (!NotchState.serviceRunning) emptyList()
        else listOf(
            OneUiAction(speedIcon, "Preview notch") {
                scope.launch {
                    NotchState.open()
                    delay(1400)
                    NotchState.close()
                }
            },
        )
    }

    Box(modifier) {
        OneUiSubpageScaffold(
            title = category.title,
            upIcon = painterResource(Ic.up),
            onBack = onBack,
            backIcon = if (onBack != null) painterResource(Ic.left) else null,
            actions = actions,
            horizontalMargin = horizontalMargin,
            hazeState = hazeState,
            listState = listState,
        ) {
            when (category) {
                SettingsCategory.General -> generalItems(settings, resumes)
                SettingsCategory.Appearance -> appearanceItems(settings)
                SettingsCategory.Layout -> layoutItems(settings)
                SettingsCategory.Animations -> animationsItems(settings)
                SettingsCategory.Music -> musicItems(settings)
                SettingsCategory.Timers -> timersItems(settings)
                SettingsCategory.Counters -> countersItems()
                SettingsCategory.Advanced -> advancedItems(settings, resumes)
            }
        }
    }
}

@Composable
private fun SettingsSearchScreen(
    query: String,
    onQueryChange: (String) -> Unit,
    onBack: () -> Unit,
    onPickCategory: (SettingsCategory) -> Unit,
) {
    val c = OneUi.colors
    val hazeState = remember { HazeState() }
    val focusRequester = remember { FocusRequester() }
    LaunchedEffect(Unit) { runCatching { focusRequester.requestFocus() } }

    val results = remember(query) {
        val q = query.trim().lowercase()
        if (q.isEmpty()) settingsSearchIndex
        else settingsSearchIndex.filter {
            it.title.lowercase().contains(q) || it.subtitle.lowercase().contains(q) || it.category.title.lowercase().contains(q)
        }
    }

    Box(Modifier.fillMaxSize().background(c.background)) {
        val listState = rememberLazyListState()
        val scrolled by remember { derivedStateOf { listState.firstVisibleItemIndex > 0 || listState.firstVisibleItemScrollOffset > 12 } }
        LazyColumn(
            state = listState,
            modifier = Modifier.fillMaxSize().hazeSource(hazeState),
            horizontalAlignment = Alignment.CenterHorizontally,
            contentPadding = PaddingValues(start = OneUiDimens.PageMargin, end = OneUiDimens.PageMargin, bottom = 96.dp),
        ) {
            item(key = "search-header") {
                Row(
                    Modifier
                        .widthIn(max = OneUiDimens.ReadableColumnMax)
                        .fillMaxWidth()
                        .oneUiTopInsetPadding()
                        .height(OneUiDimens.ToolbarHeight)
                        .padding(start = 2.dp, end = 12.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    OneUiIconButton(painterResource(Ic.left), "Back", onClick = onBack)
                    Spacer(Modifier.width(4.dp))
                    Text("Search settings", style = OneUi.type.subpageTitle, color = c.onSurface)
                }
            }

            if (results.isEmpty()) {
                item(key = "search-empty") {
                    Column(Modifier.widthIn(max = OneUiDimens.ReadableColumnMax).fillMaxWidth()) {
                        Spacer(Modifier.height(12.dp))
                        OneUiCardGroup {
                            Column(Modifier.fillMaxWidth().padding(24.dp), horizontalAlignment = Alignment.CenterHorizontally) {
                                Text("No matching settings", style = OneUi.type.listPrimary, color = c.onSurface)
                                Spacer(Modifier.height(4.dp))
                                Text("Try another keyword such as blur, lyrics, timer, or theme.", style = OneUi.type.listSecondary, color = c.onSurfaceVariant)
                            }
                        }
                    }
                }
            } else {
                item(key = "search-results") {
                    Column(Modifier.widthIn(max = OneUiDimens.ReadableColumnMax).fillMaxWidth()) {
                        OneUiSectionLabel(if (query.isBlank()) "All settings" else "Results")
                        OneUiCardGroup {
                            results.forEachIndexed { idx, entry ->
                                OneUiListRow(
                                    title = entry.title,
                                    summary = entry.subtitle,
                                    value = entry.category.title,
                                    leadingIcon = painterResource(categoryIconRes(entry.category)),
                                    leadingCircleColor = categoryCircleColor(entry.category, c),
                                    showDivider = idx < results.lastIndex,
                                    onClick = { onPickCategory(entry.category) },
                                )
                            }
                        }
                    }
                }
            }
        }

        OneUiTopEdgeVeil(hazeState, Modifier.align(Alignment.TopCenter), visible = scrolled)
        OneUiBottomEdgeVeil(hazeState, Modifier.align(Alignment.BottomCenter))

        Row(
            Modifier
                .align(Alignment.BottomCenter)
                .navigationBarsPadding()
                .imePadding()
                .padding(horizontal = 16.dp, vertical = 12.dp)
                .widthIn(max = 520.dp)
                .fillMaxWidth()
                .height(OneUiDimens.InputPillHeight)
                .oneUiGlass(hazeState, CircleShape)
                .padding(horizontal = 16.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            // ONEUI-FALLBACK: search
            Icon(painterResource(Ic.search), null, tint = c.onSurfaceVariant, modifier = Modifier.size(20.dp))
            Spacer(Modifier.width(10.dp))
            Box(Modifier.weight(1f), contentAlignment = Alignment.CenterStart) {
                if (query.isEmpty()) Text("Search settings…", style = OneUi.type.body, color = c.onSurfaceTertiary)
                BasicTextField(
                    value = query,
                    onValueChange = onQueryChange,
                    singleLine = true,
                    textStyle = OneUi.type.body.copy(color = c.onSurface),
                    cursorBrush = SolidColor(c.accent),
                    modifier = Modifier.fillMaxWidth().focusRequester(focusRequester),
                )
            }
            if (query.isNotEmpty()) {
                OneUiIconButton(painterResource(Ic.close), "Clear", onClick = { onQueryChange("") })
            }
        }
    }
}

// ---------------------------------------------------------------------------------------------
// Building blocks
// ---------------------------------------------------------------------------------------------

private fun LazyListScope.sectionItem(
    key: String,
    title: String? = null,
    content: @Composable ColumnScope.() -> Unit,
) {
    item(key = key) {
        Column(Modifier.widthIn(max = OneUiDimens.ReadableColumnMax).fillMaxWidth()) {
            if (title != null) OneUiSectionLabel(title) else Spacer(Modifier.height(12.dp))
            OneUiCardGroup(content = content)
        }
    }
}

@Composable
private fun OneUiIconButton(
    icon: Painter,
    contentDescription: String?,
    enabled: Boolean = true,
    tint: Color = OneUi.colors.onSurface,
    onClick: () -> Unit,
) {
    Box(
        Modifier
            .size(48.dp)
            .recoilClickable(RecoilKind.Button, CircleShape, enabled = enabled, onClick = onClick),
        contentAlignment = Alignment.Center,
    ) {
        Icon(icon, contentDescription, tint = tint.copy(alpha = if (enabled) 1f else 0.35f), modifier = Modifier.size(20.dp))
    }
}

@Composable
private fun CardNote(text: String, color: Color = OneUi.colors.onSurfaceVariant, topPadding: Boolean = false) {
    Text(
        text = text,
        style = OneUi.type.listSecondary,
        color = color,
        modifier = Modifier.padding(
            start = 16.dp,
            end = 16.dp,
            top = if (topPadding) 12.dp else 8.dp,
            bottom = 14.dp,
        ),
    )
}

private val dp0: (Double) -> String = { "${it.roundToInt()} dp" }
private val pct: (Double) -> String = { "${(it * 100).roundToInt()}%" }
private val secs: (Double) -> String = { "%.2f s".format(it) }

@Composable
private fun ColorRow(
    title: String,
    value: CodableColor,
    showDivider: Boolean = true,
    onChange: (CodableColor) -> Unit,
) {
    var open by remember { mutableStateOf(false) }
    val c = OneUi.colors
    OneUiListRow(
        title = title,
        showDivider = showDivider,
        onClick = { open = true },
        trailing = {
            Box(
                Modifier
                    .size(28.dp)
                    .clip(CircleShape)
                    .border(1.dp, c.divider, CircleShape)
                    .background(Color.Black),
            ) {
                Box(Modifier.fillMaxSize().background(value.color))
            }
        },
    )
    if (open) {
        var edited by remember { mutableStateOf(value) }
        OneUiDialog(
            title = title,
            onDismiss = { open = false },
            confirmText = "Done",
            onConfirm = {
                onChange(edited)
                open = false
            },
        ) {
            Box(
                Modifier
                    .fillMaxWidth()
                    .height(48.dp)
                    .clip(OneUiShapes.TileSmall)
                    .border(1.dp, c.divider, OneUiShapes.TileSmall)
                    .background(Color.Black),
            ) {
                Box(Modifier.fillMaxSize().background(edited.color))
            }
            Spacer(Modifier.height(8.dp))
            OneUiSliderRow("Red", edited.r, 0f..1f, pct, showDivider = true) { edited = edited.copy(r = it) }
            OneUiSliderRow("Green", edited.g, 0f..1f, pct, showDivider = true) { edited = edited.copy(g = it) }
            OneUiSliderRow("Blue", edited.b, 0f..1f, pct, showDivider = true) { edited = edited.copy(b = it) }
            OneUiSliderRow("Opacity", edited.a, 0f..1f, pct, showDivider = false) { edited = edited.copy(a = it) }
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun <T> ChoiceRow(
    title: String,
    options: List<T>,
    selected: T,
    label: (T) -> String,
    showDivider: Boolean = true,
    onPick: (T) -> Unit,
) {
    val c = OneUi.colors
    Column(Modifier.fillMaxWidth()) {
        Column(Modifier.padding(horizontal = 16.dp, vertical = 12.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Text(title, style = OneUi.type.listPrimary, color = c.onSurface)
            FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                for (o in options) {
                    OneUiChip(text = label(o), selected = o == selected, onClick = { onPick(o) })
                }
            }
        }
        if (showDivider) OneUiHairlineDivider()
    }
}

@Composable
private fun TextPrompt(
    title: String,
    initial: String,
    onDismiss: () -> Unit,
    onDone: (String) -> Unit,
) {
    var text by remember { mutableStateOf(initial) }
    OneUiDialog(
        title = title,
        onDismiss = onDismiss,
        confirmText = "OK",
        onConfirm = {
            onDone(text.trim())
            onDismiss()
        },
    ) {
        OneUiTextField(value = text, onValueChange = { text = it }, placeholder = title)
    }
}

private fun set(f: (AppSettings) -> AppSettings) = SettingsStore.update(f)

private fun accessibilityOn(context: Context): Boolean {
    val enabled = Settings.Secure.getString(context.contentResolver, Settings.Secure.ENABLED_ACCESSIBILITY_SERVICES) ?: ""
    return enabled.split(':').any { ComponentName.unflattenFromString(it) == ComponentName(context, NotchService::class.java) }
}

private fun mediaAccessOn(context: Context) =
    NotificationManagerCompat.getEnabledListenerPackages(context).contains(context.packageName)

@Composable
private fun PermissionRow(
    title: String,
    why: String,
    granted: Boolean,
    button: String = "Allow",
    showDivider: Boolean = true,
    onClick: () -> Unit,
) {
    val c = OneUi.colors
    OneUiListRow(
        title = title,
        summary = why,
        leadingIcon = painterResource(if (granted) Ic.check else Ic.error),
        leadingCircleColor = if (granted) c.positive else c.negative,
        showDivider = showDivider,
        onClick = if (!granted) onClick else null,
        trailing = if (!granted) {
            { OneUiAccentButton(button, onClick = onClick) }
        } else null,
    )
}

// ---------------------------------------------------------------------------------------------
// General
// ---------------------------------------------------------------------------------------------

private fun LazyListScope.generalItems(s: AppSettings, resumes: Int) {
    sectionItem("gen-setup", "Setup") {
        val context = LocalContext.current
        @Suppress("UNUSED_EXPRESSION") resumes
        val notif = rememberLauncherForActivityResult(ActivityResultContracts.RequestPermission()) {}
        fun go(intent: Intent) = runCatching { context.startActivity(intent) }
        PermissionRow(
            "Show the notch",
            "Accessibility service: lets the notch sit on top of the status bar. Nothing on screen is read.",
            accessibilityOn(context) || NotchState.serviceRunning,
            "Turn on",
            showDivider = true,
        ) { go(Intent(Settings.ACTION_ACCESSIBILITY_SETTINGS)) }
        PermissionRow(
            "Music controls",
            "Notification access: the only way Android lets an app see what is playing.",
            mediaAccessOn(context),
            showDivider = true,
        ) { go(Intent(Settings.ACTION_NOTIFICATION_LISTENER_SETTINGS)) }
        PermissionRow(
            "Brightness slider",
            "Modify system settings: needed to change the screen brightness.",
            Settings.System.canWrite(context),
            showDivider = true,
        ) { go(Intent(Settings.ACTION_MANAGE_WRITE_SETTINGS, Uri.parse("package:${context.packageName}"))) }
        PermissionRow(
            "Timer notifications",
            "Used when a timer ends while the notch cannot show it.",
            context.getSystemService(NotificationManager::class.java).areNotificationsEnabled(),
            showDivider = false,
        ) { notif.launch(Manifest.permission.POST_NOTIFICATIONS) }
    }

    sectionItem("gen-notch", "Notch") {
        OneUiSwitchRow("Notch on", s.notchEnabled, "Also in Quick Settings: edit the tiles and add \"Dynamic Notch\".") { v -> set { it.copy(notchEnabled = v) } }
        OneUiSwitchRow("Show the notch when idle", s.showNotchWhenIdle, "Off: it stays invisible until music plays or a timer runs. Tapping the area still opens it.") { v -> set { it.copy(showNotchWhenIdle = v) } }
        OneUiSwitchRow("Hide in full-screen apps", s.hideWhenStatusBarHidden, "The notch disappears whenever the status bar does: full-screen videos, games, and apps that hide it.") { v -> set { it.copy(hideWhenStatusBarHidden = v) } }
        OneUiSwitchRow(
            "Live blur behind the notch",
            s.liveBlur,
            if (NotchState.glassAvailable || !NotchState.serviceRunning) "Frosted glass over whatever is on screen." else "This device does not let apps blur other windows.",
        ) { v -> set { it.copy(liveBlur = v) } }
        if (s.liveBlur) {
            OneUiSwitchRow("Blur the closed notch too", s.blurWhenClosed, "Off: the closed notch is solid black and blends with the camera.") { v -> set { it.copy(blurWhenClosed = v) } }
            OneUiSwitchRow("Match status bar text color", s.matchStatusBarText, "Uses black text and icons on light frosted glass whenever the status bar clock and date are black.") { v -> set { it.copy(matchStatusBarText = v) } }
            OneUiSliderRow("Glass tint", s.glassTint, 0.1f..0.9f, pct) { v -> set { it.copy(glassTint = v) } }
        }
        OneUiSliderRow(
            "Paused music stays visible",
            s.pausedMusicVisibleMinutes,
            1f..60f,
            { "${it.roundToInt()} min" },
            showDivider = false,
        ) { v -> set { it.copy(pausedMusicVisibleMinutes = v.roundToInt().toDouble()) } }
    }

    sectionItem("gen-border", "Border and corners") {
        OneUiSliderRow("Border width", s.borderWidth, 0f..4f, { if (it < 0.05) "Off" else "%.1f dp".format(it) }) { v -> set { it.copy(borderWidth = v) } }
        if (s.borderWidth >= 0.05) {
            ChoiceRow(
                "Border color mode",
                BorderColorMode.entries,
                s.borderColorMode,
                label = {
                    when (it) {
                        BorderColorMode.white -> "Always white"
                        BorderColorMode.black -> "Always black"
                        BorderColorMode.matchStatusBar -> "Match status bar"
                        BorderColorMode.oppositeStatusBar -> "Opposite"
                        BorderColorMode.custom -> "Custom"
                    }
                },
            ) { mode -> set { it.copy(borderColorMode = mode) } }
            if (s.borderColorMode == BorderColorMode.custom) {
                ColorRow("Custom border color", s.borderColor) { c -> set { it.copy(borderColor = c) } }
            }
        }
        OneUiSwitchRow(
            "Match the screen's corners",
            s.matchDeviceCorners,
            "The notch's corners follow this device's screen corners (${(NotchState.geometry.cornerPx / NotchState.geometry.density.coerceAtLeast(0.1f)).roundToInt()} dp here). Off: the theme's corner radii are used.",
            showDivider = false,
        ) { v -> set { it.copy(matchDeviceCorners = v) } }
    }

    sectionItem("gen-live", "Live notifications") {
        val c = OneUi.colors
        val context = LocalContext.current
        OneUiSwitchRow(
            "Show all live notifications in the notch",
            s.showLive,
            "Now Bar items, Live Updates, calls, timers, downloads. Uses the same notification access as the music controls.",
        ) { v -> set { it.copy(showLive = v) } }

        var nowBarError by remember { mutableStateOf<String?>(null) }
        var requestedHide by remember { mutableStateOf<Boolean?>(null) }
        var waitingPermission by remember { mutableStateOf<Boolean?>(null) }
        var applyingNowBar by remember { mutableStateOf(false) }
        var shizukuTick by remember { mutableIntStateOf(0) }

        fun applyNowBar(hide: Boolean, promptShizuku: Boolean) {
            if (applyingNowBar) return
            applyingNowBar = true
            requestedHide = hide
            val skipSu = promptShizuku && NowBarControl.shizukuState() == NowBarControl.ShizukuState.NeedsPermission
            NowBarControl.apply(context, hide = hide, skipSu = skipSu) { result ->
                applyingNowBar = false
                val shizuku = NowBarControl.shizukuState()
                if (result.problem != null && promptShizuku && shizuku == NowBarControl.ShizukuState.NeedsPermission) {
                    waitingPermission = hide
                    runCatching { Shizuku.requestPermission(SHIZUKU_REQ_NOW_BAR) }.onFailure {
                        waitingPermission = null
                        if (result.chipOk) set { it.copy(hideNowBar = hide) }
                        nowBarError = result.problem
                    }
                } else {
                    if (result.problem == null || result.chipOk) set { it.copy(hideNowBar = hide) }
                    nowBarError = result.problem
                    if (result.problem == null) requestedHide = null
                }
            }
        }

        DisposableEffect(Unit) {
            val permListener = Shizuku.OnRequestPermissionResultListener { requestCode, _ ->
                val pending = waitingPermission ?: return@OnRequestPermissionResultListener
                if (requestCode != SHIZUKU_REQ_NOW_BAR) return@OnRequestPermissionResultListener
                waitingPermission = null
                applyNowBar(pending, promptShizuku = false)
            }
            val binderListener = Shizuku.OnBinderReceivedListener { shizukuTick++ }
            val deadListener = Shizuku.OnBinderDeadListener { shizukuTick++ }
            Shizuku.addRequestPermissionResultListener(permListener)
            Shizuku.addBinderReceivedListenerSticky(binderListener)
            Shizuku.addBinderDeadListener(deadListener)
            onDispose {
                Shizuku.removeRequestPermissionResultListener(permListener)
                Shizuku.removeBinderReceivedListener(binderListener)
                Shizuku.removeBinderDeadListener(deadListener)
            }
        }

        LaunchedEffect(shizukuTick, resumes) {
            val pending = requestedHide
            if (pending != null && nowBarError != null && !applyingNowBar && NowBarControl.shizukuState() == NowBarControl.ShizukuState.Ready) {
                applyNowBar(pending, promptShizuku = false)
            }
        }

        OneUiSwitchRow(
            "Hide Now Bar",
            s.hideNowBar,
            "Turns off Samsung's Now Bar on the lock screen and its chip in the status bar, so nothing shows twice.",
            showDivider = s.showLive || nowBarError != null,
        ) { v -> applyNowBar(v, promptShizuku = true) }

        nowBarError?.let { err ->
            @Suppress("UNUSED_EXPRESSION") shizukuTick
            @Suppress("UNUSED_EXPRESSION") resumes
            Column(Modifier.padding(horizontal = 16.dp, vertical = 8.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                Text(err, style = OneUi.type.listSecondary, color = c.negative)
                when (NowBarControl.shizukuState()) {
                    NowBarControl.ShizukuState.NeedsPermission -> OneUiTextButton("Allow in Shizuku") {
                        val target = requestedHide ?: !s.hideNowBar
                        waitingPermission = target
                        runCatching { Shizuku.requestPermission(SHIZUKU_REQ_NOW_BAR) }.onFailure { waitingPermission = null }
                    }
                    NowBarControl.ShizukuState.Ready -> OneUiTextButton("Retry with Shizuku") {
                        applyNowBar(requestedHide ?: s.hideNowBar, promptShizuku = false)
                    }
                    NowBarControl.ShizukuState.PermissionDenied, NowBarControl.ShizukuState.Unavailable ->
                        if (NowBarControl.isShizukuInstalled(context)) {
                            OneUiTextButton("Open Shizuku") { NowBarControl.openShizuku(context) }
                        }
                }
            }
            if (s.showLive) OneUiHairlineDivider()
        }

        if (s.showLive) {
            OneUiSwitchRow(
                "Include ordinary ongoing notifications",
                s.liveIncludeOngoing,
                "Anything ongoing with a clock or a progress bar, not only Now Bar items.",
                showDivider = s.hiddenLivePackages.isNotEmpty(),
            ) { v -> set { it.copy(liveIncludeOngoing = v) } }
            s.hiddenLivePackages.forEachIndexed { idx, pkg ->
                OneUiListRow(
                    title = pkg,
                    showDivider = idx < s.hiddenLivePackages.lastIndex,
                    trailing = { OneUiTextButton("Show again") { set { it.copy(hiddenLivePackages = it.hiddenLivePackages - pkg) } } },
                )
            }
            CardNote("Press and hold a live item in the notch to hide that app. Changes apply to notifications posted from now on.")
        }
    }

    sectionItem("gen-bento", "BentoBar") {
        val c = OneUi.colors
        val context = LocalContext.current
        @Suppress("UNUSED_EXPRESSION") resumes
        val ask = rememberLauncherForActivityResult(ActivityResultContracts.RequestPermission()) { ok ->
            if (ok) BentoRepo.set(context, SettingsStore.settings.bentoInNotch)
        }
        OneUiSwitchRow(
            "Show BentoBar in the notch",
            s.bentoInNotch,
            "A tab with everything BentoBar's bar shows, and chosen items as small tiles beside the closed notch.",
            showDivider = s.bentoInNotch,
        ) { v ->
            set { it.copy(bentoInNotch = v) }
            if (v && !BentoRepo.granted(context)) ask.launch(BentoRepo.PERMISSION) else BentoRepo.set(context, v)
        }
        if (s.bentoInNotch) {
            OneUiSwitchRow(
                "Hide BentoBar's own bar",
                s.hideBentoBar,
                "BentoBar lives in the notch: its bar in the status bar is hidden, ‹ included. Its items are in the notch's BentoBar tab.",
            ) { v -> set { it.copy(hideBentoBar = v) } }
            val problem = when (BentoRepo.status) {
                BentoRepo.Status.notInstalled -> "BentoBar is not installed, or its version does not share its items yet."
                BentoRepo.Status.needsPermission -> "Android has not allowed the notch to read BentoBar's items yet."
                BentoRepo.Status.sharingOff -> "In BentoBar, turn on Look › Other apps › Share the bar's items with other apps."
                else -> null
            }
            if (problem != null) {
                Column(Modifier.padding(horizontal = 16.dp, vertical = 10.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    Text(problem, style = OneUi.type.listSecondary, color = c.negative)
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        if (BentoRepo.status == BentoRepo.Status.needsPermission) {
                            OneUiAccentButton("Allow") { ask.launch(BentoRepo.PERMISSION) }
                        }
                        OneUiCapsuleButton("Check again") { BentoRepo.refresh() }
                    }
                }
            } else {
                CardNote("Small tiles beside the closed notch. Tapping one opens its BentoBar menu. In each list the first tile is the one nearest the notch.")
                val (left, right) = s.bentoSides
                fun save(l: List<String>, r: List<String>) = set { it.copy(bentoLeft = l, bentoRight = r, bentoWingItems = emptyList()) }
                BentoTileList("Left of the notch", left, onChange = { save(it, right) }, otherSide = "Right", onOther = { id -> save(left - id, right + id) })
                OneUiHairlineDivider()
                BentoTileList("Right of the notch", right, onChange = { save(left, it) }, otherSide = "Left", onOther = { id -> save(left + id, right - id) })
                val unused = BentoRepo.items.filter { it.id !in left && it.id !in right }
                if (unused.isNotEmpty()) {
                    OneUiHairlineDivider()
                    Text("Add a tile", style = OneUi.type.sectionHeader, color = c.onSurface, modifier = Modifier.padding(start = 16.dp, top = 12.dp, bottom = 4.dp))
                    unused.forEachIndexed { idx, item ->
                        OneUiListRow(
                            title = item.title,
                            summary = item.words,
                            showDivider = idx < unused.lastIndex,
                            trailing = {
                                Row {
                                    OneUiTextButton("Left") { save(left + item.id, right) }
                                    OneUiTextButton("Right") { save(left, right + item.id) }
                                }
                            },
                        )
                    }
                }
                if (BentoRepo.items.isEmpty()) {
                    CardNote("BentoBar's bar is not showing anything right now.")
                }
            }
        }
    }

    sectionItem("gen-hover", "Mouse and S Pen hover") {
        OneUiSliderRow("Open delay", s.hoverOpenDelay, 0f..1f, secs) { v -> set { it.copy(hoverOpenDelay = v) } }
        OneUiSliderRow("Close delay", s.closeDelay, 0f..1f, secs, showDivider = false) { v -> set { it.copy(closeDelay = v) } }
        CardNote("With a finger: tap the notch to open it, tap anywhere else to close it. Press and hold the open notch to come back to these settings.")
    }
}

@Composable
private fun BentoTileList(
    title: String,
    ids: List<String>,
    onChange: (List<String>) -> Unit,
    otherSide: String,
    onOther: (String) -> Unit,
) {
    val c = OneUi.colors
    Column(Modifier.fillMaxWidth()) {
        Text(title, style = OneUi.type.sectionHeader, color = c.onSurface, modifier = Modifier.padding(start = 16.dp, top = 12.dp, bottom = 4.dp))
        if (ids.isEmpty()) {
            Text("No tiles", style = OneUi.type.listSecondary, color = c.onSurfaceVariant, modifier = Modifier.padding(start = 16.dp, bottom = 10.dp))
        }
        ids.forEachIndexed { i, id ->
            val item = BentoRepo.items.firstOrNull { it.id == id }
            OneUiListRow(
                title = item?.title ?: "Item $id",
                summary = item?.words ?: "Not in BentoBar's bar right now",
                showDivider = i < ids.lastIndex,
                trailing = {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        OneUiIconButton(painterResource(Ic.up), "Nearer the notch", enabled = i > 0) {
                            onChange(ids.toMutableList().apply { add(i - 1, removeAt(i)) })
                        }
                        OneUiIconButton(painterResource(Ic.down), "Further from the notch", enabled = i < ids.lastIndex) {
                            onChange(ids.toMutableList().apply { add(i + 1, removeAt(i)) })
                        }
                        OneUiTextButton("$otherSide side") { onOther(id) }
                        OneUiIconButton(painterResource(Ic.delete), "Remove", tint = c.negative) {
                            onChange(ids - id)
                        }
                    }
                },
            )
        }
    }
}

// ---------------------------------------------------------------------------------------------
// Appearance
// ---------------------------------------------------------------------------------------------

@OptIn(ExperimentalLayoutApi::class)
private fun LazyListScope.appearanceItems(s: AppSettings) {
    val theme = SettingsStore.theme
    sectionItem("app-themes", "Themes") {
        val c = OneUi.colors
        val context = LocalContext.current
        var rename by remember { mutableStateOf(false) }
        val export = rememberLauncherForActivityResult(ActivityResultContracts.CreateDocument("application/json")) { uri ->
            if (uri != null) runCatching {
                context.contentResolver.openOutputStream(uri)?.use { it.write(SettingsStore.exportTheme(SettingsStore.theme).toByteArray()) }
            }
        }
        val import = rememberLauncherForActivityResult(ActivityResultContracts.OpenDocument()) { uri ->
            if (uri != null) runCatching {
                context.contentResolver.openInputStream(uri)?.use { SettingsStore.importTheme(it.readBytes().decodeToString()) }
            }
        }
        val themes = SettingsStore.themes
        themes.forEachIndexed { idx, t ->
            OneUiRadioRow(
                title = t.name,
                selected = t.id == theme.id,
                summary = if (t.isBuiltIn) "Built in" else null,
                showDivider = idx < themes.lastIndex,
                onClick = { set { it.copy(selectedThemeID = t.id) } },
            )
        }
        OneUiHairlineDivider()
        FlowRow(
            Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 12.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            OneUiCapsuleButton("Duplicate") {
                SettingsStore.duplicate(theme, if (theme.isBuiltIn) "My theme" else "${theme.name} copy")
            }
            OneUiCapsuleButton("Import") { import.launch(arrayOf("application/json", "text/*", "*/*")) }
            OneUiCapsuleButton("Export") { export.launch(theme.name.replace(' ', '-') + ".json") }
            if (!theme.isBuiltIn) {
                OneUiCapsuleButton("Rename") { rename = true }
                OneUiTextButton("Delete", color = c.negative) { SettingsStore.deleteTheme(theme.id) }
            }
        }
        if (rename) {
            TextPrompt("Rename theme", theme.name, { rename = false }) { n ->
                if (n.isNotBlank()) SettingsStore.saveTheme(theme.copy(name = n))
            }
        }
    }

    if (theme.isBuiltIn) {
        sectionItem("app-readonly") {
            CardNote("The Default theme is read-only. Tap Duplicate above to create an editable copy.", topPadding = true)
        }
        return
    }

    fun edit(f: (Theme) -> Theme) = SettingsStore.saveTheme(f(SettingsStore.theme))

    sectionItem("app-colors", "Colors") {
        ColorRow("Background (no artwork)", theme.fallbackBackgroundColor) { c -> edit { it.copy(fallbackBackgroundColor = c) } }
        ColorRow("Primary text", theme.primaryTextColor) { c -> edit { it.copy(primaryTextColor = c) } }
        ColorRow("Secondary text", theme.secondaryTextColor) { c -> edit { it.copy(secondaryTextColor = c) } }
        ColorRow("Accent", theme.accentColor) { c -> edit { it.copy(accentColor = c) } }
        ColorRow("Icons", theme.iconTint) { c -> edit { it.copy(iconTint = c) } }
        ColorRow("Slider track", theme.sliderTrackColor) { c -> edit { it.copy(sliderTrackColor = c) } }
        ColorRow("Slider fill", theme.sliderFillColor) { c -> edit { it.copy(sliderFillColor = c) } }
        ColorRow("Slider knob", theme.sliderKnobColor) { c -> edit { it.copy(sliderKnobColor = c) } }
        OneUiSwitchRow("Background follows the album cover", theme.useArtworkColor) { v -> edit { it.copy(useArtworkColor = v) } }
        OneUiSliderRow("Artwork color intensity", theme.artworkIntensity, 0f..1f, pct) { v -> edit { it.copy(artworkIntensity = v) } }
        OneUiSliderRow("Max background brightness", theme.maxBackgroundLuminance, 0.02f..0.4f, showDivider = false) { v -> edit { it.copy(maxBackgroundLuminance = v) } }
    }

    sectionItem("app-rounding", "Corner rounding") {
        OneUiSliderRow("Top fillets", theme.topFilletRadius, 0f..24f, dp0) { v -> edit { it.copy(topFilletRadius = v) } }
        OneUiSliderRow("Open: bottom corners", theme.openBottomRadius, 0f..48f, dp0) { v -> edit { it.copy(openBottomRadius = v) } }
        OneUiSliderRow("Closed: bottom corners", theme.closedBottomRadius, 0f..24f, dp0) { v -> edit { it.copy(closedBottomRadius = v) } }
        OneUiSliderRow("Cover (open)", theme.coverRadiusOpen, 0f..40f, dp0) { v -> edit { it.copy(coverRadiusOpen = v) } }
        OneUiSliderRow("Cover (closed)", theme.coverRadiusClosed, 0f..16f, dp0) { v -> edit { it.copy(coverRadiusClosed = v) } }
        OneUiSliderRow("Buttons", theme.buttonRadius, 0f..20f, dp0, showDivider = false) { v -> edit { it.copy(buttonRadius = v) } }
    }

    sectionItem("app-shadow", "Shadow") {
        OneUiSwitchRow("Shadow under the open notch", theme.shadowEnabled) { v -> edit { it.copy(shadowEnabled = v) } }
        ColorRow("Color", theme.shadowTint) { c -> edit { it.copy(shadowTint = c) } }
        OneUiSliderRow("Opacity", theme.shadowOpacity, 0f..1f, pct) { v -> edit { it.copy(shadowOpacity = v) } }
        OneUiSliderRow("Blur", theme.shadowRadius, 0f..40f, dp0) { v -> edit { it.copy(shadowRadius = v) } }
        OneUiSliderRow("Vertical offset", theme.shadowYOffset, 0f..20f, dp0, showDivider = false) { v -> edit { it.copy(shadowYOffset = v) } }
    }

    sectionItem("app-icons", "Icons and sliders") {
        OneUiSliderRow("Top bar icon size", theme.topBarIconSize, 12f..24f, dp0) { v -> edit { it.copy(topBarIconSize = v) } }
        OneUiSliderRow("Control icon size", theme.controlIconSize, 16f..32f, dp0) { v -> edit { it.copy(controlIconSize = v) } }
        OneUiSliderRow("Slider height", theme.sliderHeight, 2f..12f, dp0) { v -> edit { it.copy(sliderHeight = v) } }
        OneUiSliderRow("Knob size", theme.knobSize, 6f..22f, dp0) { v -> edit { it.copy(knobSize = v) } }
        ChoiceRow("Knob shape", KnobShape.entries, theme.knobShape, { it.name.replaceFirstChar(Char::uppercase) }) { v -> edit { it.copy(knobShape = v) } }
        OneUiSwitchRow("Show the knob only while dragging", theme.knobOnlyWhileDragging) { v -> edit { it.copy(knobOnlyWhileDragging = v) } }
        ChoiceRow("Slider fill", SliderFillStyle.entries, theme.sliderFillStyle, { if (it == SliderFillStyle.solid) "Solid" else "Artwork color" }, showDivider = false) { v -> edit { it.copy(sliderFillStyle = v) } }
    }
}

// ---------------------------------------------------------------------------------------------
// Layout
// ---------------------------------------------------------------------------------------------

@Composable
private fun ModuleCardContent(list: List<TopModule>, s: AppSettings, save: (List<TopModule>) -> Unit) {
    list.forEachIndexed { i, m ->
        val visible = s.isVisible(m)
        fun toggle(on: Boolean) = set { it.copy(hiddenModules = if (on) it.hiddenModules - m else it.hiddenModules + m) }
        OneUiListRow(
            title = m.title,
            showDivider = i < list.lastIndex,
            onClick = { toggle(!visible) },
            trailing = {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    OneUiIconButton(painterResource(Ic.up), "Move up", enabled = i > 0) {
                        save(list.toMutableList().apply { add(i - 1, removeAt(i)) })
                    }
                    OneUiIconButton(painterResource(Ic.down), "Move down", enabled = i < list.lastIndex) {
                        save(list.toMutableList().apply { add(i + 1, removeAt(i)) })
                    }
                    Spacer(Modifier.width(4.dp))
                    OneUiSwitch(visible, ::toggle)
                }
            },
        )
    }
}

private fun LazyListScope.layoutItems(s: AppSettings) {
    sectionItem("lay-left", "Left of the notch") {
        ModuleCardContent(AppSettings.cleaned(s.leftModules, TopModule.defaultLeft), s) { l -> set { it.copy(leftModules = l) } }
    }
    sectionItem("lay-right", "Right of the notch") {
        ModuleCardContent(AppSettings.cleaned(s.rightModules, TopModule.defaultRight), s) { l -> set { it.copy(rightModules = l) } }
    }
    sectionItem("lay-sizes", "Sizes") {
        OneUiSliderRow("Notch width (phones use 60%)", s.notchWidth, 60f..220f, dp0) { v -> set { it.copy(notchWidth = v) } }
        OneUiSliderRow("Extra notch height", s.closedHeightExtra, 0f..16f, dp0) { v -> set { it.copy(closedHeightExtra = v) } }
        OneUiSliderRow("Closed wing width", s.closedWingWidth, 28f..64f, dp0) { v -> set { it.copy(closedWingWidth = v) } }
        OneUiSliderRow("Open width (wide screens)", s.openWidth, 520f..900f, dp0) { v -> set { it.copy(openWidth = v) } }
        OneUiSliderRow("Open height (wide screens)", s.openHeight, 190f..320f, dp0, showDivider = false) { v -> set { it.copy(openHeight = v) } }
        CardNote("Screens narrower than the open width (phones in portrait) use a stacked layout that fills the width.")
    }
}

// ---------------------------------------------------------------------------------------------
// Animations
// ---------------------------------------------------------------------------------------------

private fun LazyListScope.springSection(
    key: String,
    title: String,
    value: SpringSetting,
    default: SpringSetting,
    onChange: (SpringSetting) -> Unit,
) {
    sectionItem(key, title) {
        OneUiSliderRow("Response", value.response, 0.1f..1.2f, secs) { onChange(value.copy(response = it)) }
        OneUiSliderRow("Damping", value.dampingFraction, 0.3f..1.2f, showDivider = value != default) { onChange(value.copy(dampingFraction = it)) }
        if (value != default) {
            Row(Modifier.fillMaxWidth().padding(horizontal = 8.dp, vertical = 6.dp), horizontalArrangement = Arrangement.End) {
                OneUiTextButton("Reset to default") { onChange(default) }
            }
        }
    }
}

private fun LazyListScope.animationsItems(s: AppSettings) {
    val a = s.animations
    val d = AnimationSettings()
    fun anim(f: (AnimationSettings) -> AnimationSettings) = set { it.copy(animations = f(it.animations)) }

    item(key = "anim-preview") {
        val scope = rememberCoroutineScope()
        Column(Modifier.widthIn(max = OneUiDimens.ReadableColumnMax).fillMaxWidth()) {
            Spacer(Modifier.height(8.dp))
            OneUiSuggestionCard(
                title = "Spring preview",
                body = if (NotchState.serviceRunning) "Open and close the notch using your tuned spring timings." else "Turn on the notch in General first to preview motion live.",
                cta = "Preview open and close",
                accentCta = NotchState.serviceRunning,
                onCta = {
                    if (NotchState.serviceRunning) {
                        scope.launch {
                            NotchState.open()
                            delay(1400)
                            NotchState.close()
                        }
                    }
                },
            )
        }
    }

    springSection("anim-open", "Open", a.open, d.open) { v -> anim { it.copy(open = v) } }
    springSection("anim-close", "Close", a.close, d.close) { v -> anim { it.copy(close = v) } }
    springSection("anim-wings", "Closed wings appear / disappear", a.wings, d.wings) { v -> anim { it.copy(wings = v) } }
    springSection("anim-bright", "Brightness slider expand / collapse", a.brightness, d.brightness) { v -> anim { it.copy(brightness = v) } }
    springSection("anim-tabs", "Tab and tool switch", a.tabSwitch, d.tabSwitch) { v -> anim { it.copy(tabSwitch = v) } }
    springSection("anim-alarm", "Alarm auto-open", a.alarmOpen, d.alarmOpen) { v -> anim { it.copy(alarmOpen = v) } }
}

// ---------------------------------------------------------------------------------------------
// Music
// ---------------------------------------------------------------------------------------------

private fun LazyListScope.musicItems(s: AppSettings) {
    sectionItem("mus-now", "Now playing") {
        val context = LocalContext.current
        CardNote(
            if (MediaRepo.hasAccess) "Connected. The notch follows whichever app is playing (Spotify, YouTube Music, …)."
            else "Music controls are off. Allow notification access in General › Setup.",
            topPadding = true,
        )
        if (!MediaRepo.hasAccess && mediaAccessOn(context)) {
            Row(Modifier.padding(horizontal = 8.dp, vertical = 4.dp)) {
                OneUiTextButton("Reconnect") { MediaRepo.attach(context) }
            }
        }
        OneUiHairlineDivider()
        OneUiSwitchRow("Scroll long titles", s.marqueeEnabled) { v -> set { it.copy(marqueeEnabled = v) } }
        OneUiSwitchRow(
            "Show lyrics",
            s.showLyrics,
            "Synced lyrics between the cover and the progress bar, from LRCLIB (lrclib.net). The song's title, artist, album and length are sent there when you open the notch on a song, once per song: answers are kept on this device.",
            showDivider = s.showLyrics,
        ) { v -> set { it.copy(showLyrics = v) } }
        if (s.showLyrics) {
            OneUiSwitchRow(
                "Lyrics in the closed notch",
                s.lyricsInBar,
                "The line being sung beside the closed notch while music plays, instead of only when it's open. Lyrics are then fetched for every song that plays a few seconds, not only the ones you open the notch on.",
            ) { v -> set { it.copy(lyricsInBar = v) } }
            OneUiSliderRow(
                "Lyrics delay",
                s.lyricsDelaySeconds,
                -1.0f..3.0f,
                { v -> "%+.1f s".format(if (v > -0.05 && v < 0.05) 0.0 else v) },
                steps = 39,
                showDivider = false,
            ) { v ->
                set { it.copy(lyricsDelaySeconds = ((v * 10.0).roundToInt() / 10.0).let { d -> if (d == 0.0) 0.0 else d }) }
            }
            CardNote("Delays synced lyrics behind playback position. Increase if lines appear early (for example with Bluetooth audio).")
        }
    }

    sectionItem("mus-bars", "Music bars") {
        OneUiSwitchRow(
            "One UI 9 waves",
            s.oneUiWaves,
            "A moving wave instead of the bars beside the closed notch, and a wavy progress bar while music plays, as on One UI 9.",
        ) { v -> set { it.copy(oneUiWaves = v) } }
        OneUiSliderRow("Number of bars", s.musicBarCount.toDouble(), 3f..8f, { "${it.roundToInt()}" }, steps = 4) { v -> set { it.copy(musicBarCount = v.roundToInt()) } }
        OneUiSliderRow("Speed", s.musicBarSpeed, 0.3f..3f, { "%.1f×".format(it) }) { v -> set { it.copy(musicBarSpeed = v) } }
        OneUiSwitchRow("Use the album cover's color", s.musicBarsUseArtworkColor, showDivider = false) { v -> set { it.copy(musicBarsUseArtworkColor = v) } }
    }
}

// ---------------------------------------------------------------------------------------------
// Timers
// ---------------------------------------------------------------------------------------------

private fun LazyListScope.timersItems(s: AppSettings) {
    sectionItem("tim-presets", "Presets") {
        val timers = ToolsStore.state.timers
        timers.forEachIndexed { idx, t ->
            val total = t.duration.toInt()
            fun save(name: String = t.name, h: Int = total / 3600, m: Int = total % 3600 / 60, sec: Int = total % 60) =
                ToolsStore.editPreset(t.id, name, (h * 3600 + m * 60 + sec).toDouble())
            Column(Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 12.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                OneUiTextField(value = t.name, onValueChange = { save(name = it) }, label = "Timer ${t.id + 1}", placeholder = "Name")
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    OneUiTextField(
                        value = (total / 3600).let { if (it == 0) "" else it.toString() },
                        onValueChange = { str -> save(h = str.filter(Char::isDigit).take(2).toIntOrNull() ?: 0) },
                        modifier = Modifier.weight(1f),
                        label = "Hours",
                        placeholder = "0",
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    )
                    OneUiTextField(
                        value = (total % 3600 / 60).let { if (it == 0) "" else it.toString() },
                        onValueChange = { str -> save(m = (str.filter(Char::isDigit).take(2).toIntOrNull() ?: 0).coerceAtMost(59)) },
                        modifier = Modifier.weight(1f),
                        label = "Minutes",
                        placeholder = "0",
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    )
                    OneUiTextField(
                        value = (total % 60).let { if (it == 0) "" else it.toString() },
                        onValueChange = { str -> save(sec = (str.filter(Char::isDigit).take(2).toIntOrNull() ?: 0).coerceAtMost(59)) },
                        modifier = Modifier.weight(1f),
                        label = "Seconds",
                        placeholder = "0",
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    )
                }
            }
            if (idx < timers.lastIndex) OneUiHairlineDivider()
        }
        CardNote("Editing a preset resets that timer.")
    }

    sectionItem("tim-alarm", "Alarm") {
        val context = LocalContext.current
        val pick = rememberLauncherForActivityResult(ActivityResultContracts.StartActivityForResult()) { r ->
            val uri = r.data?.getParcelableExtra(RingtoneManager.EXTRA_RINGTONE_PICKED_URI, Uri::class.java)
            if (r.resultCode == android.app.Activity.RESULT_OK) set { it.copy(alarmSoundUri = uri?.toString() ?: "") }
        }
        val name = remember(s.alarmSoundUri) {
            runCatching { RingtoneManager.getRingtone(context, Alarm.soundUri())?.getTitle(context) }.getOrNull() ?: "Default alarm"
        }
        OneUiListRow(
            title = "Sound",
            value = name,
            showDivider = true,
            trailing = {
                Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    OneUiCapsuleButton("Choose") {
                        pick.launch(
                            Intent(RingtoneManager.ACTION_RINGTONE_PICKER)
                                .putExtra(RingtoneManager.EXTRA_RINGTONE_TYPE, RingtoneManager.TYPE_ALARM)
                                .putExtra(RingtoneManager.EXTRA_RINGTONE_SHOW_SILENT, false)
                                .putExtra(RingtoneManager.EXTRA_RINGTONE_EXISTING_URI, Alarm.soundUri()),
                        )
                    }
                    OneUiCapsuleButton("Preview") { Alarm.play(context, loop = false) }
                }
            },
        )
        OneUiSliderRow("Alarm volume", s.alarmVolume, 0.1f..1f, pct, showDivider = false) { v -> set { it.copy(alarmVolume = v) } }
    }
}

// ---------------------------------------------------------------------------------------------
// Counters
// ---------------------------------------------------------------------------------------------

private fun LazyListScope.countersItems() {
    sectionItem("cnt-list", "Counters") {
        val c = OneUi.colors
        var renaming by remember { mutableStateOf<String?>(null) }
        var adding by remember { mutableStateOf(false) }
        val counters = ToolsStore.state.counters
        counters.forEachIndexed { i, item ->
            OneUiListRow(
                title = item.name,
                summary = "Value ${item.value} · tap to rename",
                showDivider = true,
                onClick = { renaming = item.id },
                trailing = {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        OneUiIconButton(painterResource(Ic.up), "Move up", enabled = i > 0) { ToolsStore.moveCounter(i, -1) }
                        OneUiIconButton(painterResource(Ic.down), "Move down", enabled = i < counters.lastIndex) { ToolsStore.moveCounter(i, 1) }
                        OneUiIconButton(painterResource(Ic.delete), "Delete", enabled = counters.size > 1, tint = c.negative) {
                            ToolsStore.deleteCounter(item.id)
                        }
                    }
                },
            )
        }
        Row(Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 10.dp), horizontalArrangement = Arrangement.Start) {
            OneUiCapsuleButton("Add counter") { adding = true }
        }
        renaming?.let { id ->
            TextPrompt("Rename counter", counters.firstOrNull { it.id == id }?.name ?: "", { renaming = null }) { n ->
                if (n.isNotBlank()) ToolsStore.renameCounter(id, n)
            }
        }
        if (adding) TextPrompt("New counter", "", { adding = false }) { n -> ToolsStore.addCounter(n) }
    }
}

// ---------------------------------------------------------------------------------------------
// Advanced
// ---------------------------------------------------------------------------------------------

private fun LazyListScope.advancedItems(s: AppSettings, resumes: Int) {
    sectionItem("adv-device", "What works on this device") {
        val context = LocalContext.current
        @Suppress("UNUSED_EXPRESSION") resumes
        val c = OneUi.colors
        val g = NotchState.geometry
        @Composable
        fun capabilityRow(label: String, ok: Boolean, divider: Boolean = true) {
            OneUiListRow(
                title = label,
                value = if (ok) "Ready" else "Unavailable",
                showDivider = divider,
                trailing = {
                    Box(
                        Modifier.size(26.dp).background(if (ok) c.positive else c.negative, CircleShape),
                        contentAlignment = Alignment.Center,
                    ) {
                        Icon(
                            painterResource(if (ok) Ic.check else Ic.error),
                            null,
                            tint = Color.White,
                            modifier = Modifier.size(16.dp),
                        )
                    }
                },
            )
        }
        capabilityRow("Notch overlay running", NotchState.serviceRunning)
        capabilityRow("Music controls", MediaRepo.hasAccess)
        capabilityRow("Screen brightness", BrightnessRepo.available)
        capabilityRow("Notifications", context.getSystemService(NotificationManager::class.java).areNotificationsEnabled())
        capabilityRow("Camera cutout at the top", g.hasRealNotch, divider = false)
        CardNote("Keyboard backlight, picking the audio output inside the notch and AirDrop exist only on the Mac. Here the output button opens Android's own picker, and the shelf shares through the Android share sheet.")
    }

    sectionItem("adv-updates", "Updates") {
        val context = LocalContext.current
        val scope = rememberCoroutineScope()
        val installed = remember { Updates.installed(context) }
        OneUiSwitchRow(
            "Check for updates",
            s.checkUpdates,
            "Once a day, asks GitHub for this app's latest release, and tells you with a notification when there's a newer one. Nothing about your device is sent.",
        ) { v -> set { it.copy(checkUpdates = v) } }
        val status = when {
            Updates.checking -> "Checking…"
            Updates.available != null -> "Version ${Updates.available!!.version} is available (you have $installed)"
            Updates.lastFailed -> "Version $installed · couldn't reach GitHub"
            Updates.lastCheck > 0 -> "Version $installed · up to date (checked ${android.text.format.DateUtils.getRelativeTimeSpanString(Updates.lastCheck)})"
            else -> "Version $installed"
        }
        OneUiListRow(
            title = "Release status",
            value = status,
            showDivider = false,
            trailing = {
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    OneUiCapsuleButton("Check now", enabled = !Updates.checking) {
                        scope.launch { Updates.check(context, notify = false) }
                    }
                    Updates.available?.let { r ->
                        OneUiAccentButton("Update ${r.version}") { Updates.open(context, r) }
                    }
                }
            },
        )
    }

    sectionItem("adv-debug", "Debug") {
        val c = OneUi.colors
        val g = NotchState.geometry
        var confirmReset by remember { mutableStateOf(false) }
        OneUiSwitchRow("Show geometry outlines", s.showDebugOverlay, "Yellow: notch · green: closed shape · cyan: open shape") { v ->
            set { it.copy(showDebugOverlay = v) }
        }
        if (NotchState.serviceRunning) {
            OneUiListRow(
                title = "Active geometry",
                value = "Screen ${g.screenW}×${g.screenH} px · notch ${(g.notchW / g.density).roundToInt()}×${(g.notchH / g.density).roundToInt()} dp · ${if (g.compact) "stacked" else "wide"} layout",
                showDivider = true,
            )
        }
        Row(Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 10.dp), horizontalArrangement = Arrangement.Start) {
            OneUiTextButton("Reset all settings", color = c.negative) { confirmReset = true }
        }
        if (confirmReset) {
            OneUiDialog(
                title = "Reset all settings?",
                onDismiss = { confirmReset = false },
                confirmText = "Reset",
                onConfirm = {
                    SettingsStore.resetAll()
                    confirmReset = false
                },
            ) {
                Text("This restores all preferences, modules, and timers back to their defaults.", style = OneUi.type.body, color = c.onSurfaceVariant)
            }
        }
    }
}
