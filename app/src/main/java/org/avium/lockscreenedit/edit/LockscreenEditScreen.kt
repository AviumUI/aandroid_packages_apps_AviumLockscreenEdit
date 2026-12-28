/*
 * Copyright (C) 2025-2026 The AviumUI Project
 *
 * Licensed under the Apache License, Version 2.0 (the "License");
 * you may not use this file except in compliance with the License.
 * You may obtain a copy of the License at
 *
 *      http://www.apache.org/licenses/LICENSE-2.0
 *
 * Unless required by applicable law or agreed to in writing, software
 * distributed under the License is distributed on an "AS IS" BASIS,
 * WITHOUT WARRANTIES OR CONDITIONS OF ANY KIND, either express or implied.
 * See the License for the specific language governing permissions and
 * limitations under the License.
 */

package org.avium.lockscreenedit.edit

import android.content.res.Configuration
import android.graphics.Color as AndroidColor
import android.text.format.DateFormat
import android.view.HapticFeedbackConstants
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.scaleOut
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectDragGestures
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.selection.toggleable
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.rounded.BlurOn
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.FormatColorFill
import androidx.compose.material.icons.rounded.Opacity
import androidx.compose.material.icons.rounded.RestartAlt
import androidx.compose.material.icons.rounded.WbSunny
import androidx.compose.material3.BottomSheetDefaults
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.ButtonGroupDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CenterAlignedTopAppBar
import androidx.compose.material3.ElevatedCard
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ExperimentalMaterial3ExpressiveApi
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.Icon
import androidx.compose.material3.ListItem
import androidx.compose.material3.ListItemDefaults
import androidx.compose.material3.LocalContentColor
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Slider
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.ToggleButtonDefaults
import androidx.compose.material3.TonalToggleButton
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.Saver
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.blur
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.input.KeyboardCapitalization
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Density
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavController
import java.util.Calendar
import java.util.Locale
import kotlin.math.PI
import kotlin.math.atan2
import kotlin.math.cos
import kotlin.math.min
import kotlin.math.pow
import kotlin.math.roundToInt
import kotlin.math.sin
import kotlin.math.sqrt
import kotlinx.coroutines.delay
import org.avium.lockscreenedit.R
import org.avium.lockscreenedit.config.StyleConfig
import org.avium.lockscreenedit.ui.components.ColorSwatchCircle
import org.avium.lockscreenedit.ui.components.ExpressiveTonalIconButton
import org.avium.lockscreenedit.ui.components.SystemBarsAppearanceEffect
import org.avium.lockscreenedit.utils.SystemSettingsManager
import org.avium.lockscreenedit.viewmodel.LockscreenViewModel

private val LockscreenColorSaver: Saver<Color, Int> = Saver(
    save = { it.toArgb() },
    restore = { Color(it) },
)

@OptIn(ExperimentalMaterial3Api::class, ExperimentalMaterial3ExpressiveApi::class)
@Composable
fun LockscreenEditScreen(
    navController: NavController,
    styleId: Int,
    onApplied: () -> Unit,
    viewModel: LockscreenViewModel = viewModel(),
) {
    val isDark = isSystemInDarkTheme()
    SystemBarsAppearanceEffect(darkIcons = !isDark)

    val context = LocalContext.current
    val view = LocalView.current
    val configuration = LocalConfiguration.current
    val isLandscape = configuration.orientation == Configuration.ORIENTATION_LANDSCAPE

    // Allows seamless switching between sibling variants (e.g. stretched height 5<->6, Apple 11..16)
    var activeStyleId by rememberSaveable(styleId) { mutableIntStateOf(styleId) }
    val style = remember(activeStyleId) { StyleConfig.getStyleById(activeStyleId) }
    val supportsBlur = remember(activeStyleId) { SystemSettingsManager.supportsBlur(activeStyleId) }
    val supportsColon = remember(activeStyleId) { LockscreenStyleMeta.supportsColon(activeStyleId) }
    val variantFamily = remember(activeStyleId) { LockscreenStyleMeta.variantFamily(activeStyleId) }

    val initialAppearance = remember(activeStyleId) {
        SystemSettingsManager.getAppearance(context, activeStyleId)
    }
    var hourColorArgb by rememberSaveable(styleId) { mutableIntStateOf(initialAppearance.hour) }
    var minuteColorArgb by rememberSaveable(styleId) { mutableIntStateOf(initialAppearance.minute) }
    var dayColorArgb by rememberSaveable(styleId) { mutableIntStateOf(initialAppearance.day) }
    var dotColorArgb by rememberSaveable(styleId) { mutableIntStateOf(initialAppearance.dot) }
    val hourColor = Color(hourColorArgb)
    val minuteColor = Color(minuteColorArgb)
    val dayColor = Color(dayColorArgb)
    val dotColor = Color(dotColorArgb)
    var isBlurEnabled by rememberSaveable(styleId) { mutableStateOf(initialAppearance.blur) }
    var activeTarget by remember { mutableStateOf<ClockColorTarget?>(null) }

    // Live updating clock preview
    var clockTick by remember { mutableStateOf(System.currentTimeMillis()) }
    LaunchedEffect(Unit) {
        while (true) {
            delay(15_000L)
            clockTick = System.currentTimeMillis()
        }
    }
    val calendar = remember(clockTick) { Calendar.getInstance() }
    val dateText = rememberLocalizedDate(calendar)
    val userWallpaper = rememberLockscreenWallpaperBitmap()

    val effectiveBlur = supportsBlur && isBlurEnabled

    Scaffold(
        containerColor = MaterialTheme.colorScheme.surfaceContainer,
        contentWindowInsets = WindowInsets.safeDrawing,
        topBar = {
            CenterAlignedTopAppBar(
                expandedHeight = if (isLandscape) 56.dp else TopAppBarDefaults.TopAppBarExpandedHeight,
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = MaterialTheme.colorScheme.surfaceContainer,
                    navigationIconContentColor = MaterialTheme.colorScheme.onSurface,
                    titleContentColor = MaterialTheme.colorScheme.onSurface,
                    actionIconContentColor = MaterialTheme.colorScheme.onSurface,
                ),
                navigationIcon = {
                    ExpressiveTonalIconButton(
                        icon = Icons.AutoMirrored.Rounded.ArrowBack,
                        contentDescription = stringResource(id = R.string.cancel),
                        onClick = { navController.popBackStack() },
                        modifier = Modifier.padding(start = 8.dp),
                    )
                },
                title = {
                    if (style != null) {
                        Text(
                            text = stringResource(id = style.nameResId),
                            style = MaterialTheme.typography.titleLargeEmphasized,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                        )
                    }
                },
                actions = {
                    Button(
                        onClick = {
                            view.performHapticFeedback(HapticFeedbackConstants.CONFIRM)
                            val applied = viewModel.onApplyWithColors(
                                context = context,
                                styleId = activeStyleId,
                                hourColor = hourColor,
                                minuteColor = minuteColor,
                                dayColor = dayColor,
                                dotColor = dotColor,
                                isBlurEnabled = effectiveBlur,
                            )
                            if (applied) onApplied()
                        },
                        shapes = ButtonDefaults.shapes(),
                        contentPadding = PaddingValues(horizontal = 18.dp, vertical = 10.dp),
                        modifier = Modifier.padding(end = 12.dp),
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Check,
                            contentDescription = null,
                            modifier = Modifier.size(18.dp),
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(
                            text = stringResource(id = R.string.apply),
                            style = MaterialTheme.typography.labelLargeEmphasized,
                        )
                    }
                },
            )
        },
    ) { paddingValues ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingValues),
        ) {
            if (isLandscape) {
                Row(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(horizontal = 16.dp, vertical = 6.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(16.dp),
                ) {
                    Box(
                        modifier = Modifier
                            .weight(1f)
                            .fillMaxHeight(),
                        contentAlignment = Alignment.Center,
                    ) {
                        LockscreenPhonePreviewFrame(
                            styleId = activeStyleId,
                            userWallpaper = userWallpaper,
                            calendar = calendar,
                            localizedDate = dateText,
                            hourColor = hourColor,
                            minuteColor = minuteColor,
                            dayColor = dayColor,
                            dotColor = dotColor,
                            isBlurEnabled = effectiveBlur,
                            activeTarget = activeTarget,
                            onSelectTarget = { target ->
                                view.performHapticFeedback(HapticFeedbackConstants.CLOCK_TICK)
                                activeTarget = target
                            },
                            modifier = Modifier.fillMaxSize(),
                        )
                    }

                    Box(
                        modifier = Modifier
                            .weight(1f)
                            .verticalScroll(rememberScrollState()),
                        contentAlignment = Alignment.Center,
                    ) {
                        UnifiedEditorStudioCard(
                            variantIds = variantFamily,
                            selectedStyleId = activeStyleId,
                            hourColor = hourColor,
                            minuteColor = minuteColor,
                            dayColor = dayColor,
                            dotColor = dotColor,
                            supportsColon = supportsColon,
                            supportsBlur = supportsBlur,
                            isBlurEnabled = effectiveBlur,
                            activeTarget = activeTarget,
                            onSelectVariant = { nextId ->
                                view.performHapticFeedback(HapticFeedbackConstants.CLOCK_TICK)
                                activeStyleId = nextId
                                if (!SystemSettingsManager.supportsBlur(nextId)) {
                                    isBlurEnabled = false
                                }
                            },
                            onToggleBlur = { next ->
                                view.performHapticFeedback(HapticFeedbackConstants.CLOCK_TICK)
                                isBlurEnabled = next
                            },
                            onSelectTarget = { target ->
                                view.performHapticFeedback(HapticFeedbackConstants.CLOCK_TICK)
                                activeTarget = target
                            },
                        )
                    }
                }
            } else {
                // Portrait: Framed non-fullscreen phone lockscreen preview + bottom MD3E card
                LockscreenPhonePreviewFrame(
                    styleId = activeStyleId,
                    userWallpaper = userWallpaper,
                    calendar = calendar,
                    localizedDate = dateText,
                    hourColor = hourColor,
                    minuteColor = minuteColor,
                    dayColor = dayColor,
                    dotColor = dotColor,
                    isBlurEnabled = effectiveBlur,
                    activeTarget = activeTarget,
                    onSelectTarget = { target ->
                        view.performHapticFeedback(HapticFeedbackConstants.CLOCK_TICK)
                        activeTarget = target
                    },
                    modifier = Modifier
                        .fillMaxWidth()
                        .weight(1f)
                        .padding(horizontal = 24.dp, vertical = 8.dp),
                )

                UnifiedEditorStudioCard(
                    variantIds = variantFamily,
                    selectedStyleId = activeStyleId,
                    hourColor = hourColor,
                    minuteColor = minuteColor,
                    dayColor = dayColor,
                    dotColor = dotColor,
                    supportsColon = supportsColon,
                    supportsBlur = supportsBlur,
                    isBlurEnabled = effectiveBlur,
                    activeTarget = activeTarget,
                    onSelectVariant = { nextId ->
                        view.performHapticFeedback(HapticFeedbackConstants.CLOCK_TICK)
                        activeStyleId = nextId
                        if (!SystemSettingsManager.supportsBlur(nextId)) {
                            isBlurEnabled = false
                        }
                    },
                    onToggleBlur = { next ->
                        view.performHapticFeedback(HapticFeedbackConstants.CLOCK_TICK)
                        isBlurEnabled = next
                    },
                    onSelectTarget = { target ->
                        view.performHapticFeedback(HapticFeedbackConstants.CLOCK_TICK)
                        activeTarget = target
                    },
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp)
                        .padding(top = 4.dp, bottom = 12.dp),
                )
            }
        }
    }

    // MD3E Color Picker ModalBottomSheet
    val currentTarget = activeTarget
    if (currentTarget != null) {
        val (targetTitleRes, initialColor) = when (currentTarget) {
            ClockColorTarget.Hour -> R.string.hour_color to hourColor
            ClockColorTarget.Minute -> R.string.minute_color to minuteColor
            ClockColorTarget.Day -> R.string.day_color to dayColor
            ClockColorTarget.Dot -> R.string.dot_color to dotColor
        }
        ColorPickerBottomSheet(
            targetLabel = stringResource(id = targetTitleRes),
            initialColor = initialColor,
            defaultColor = Color.White,
            onColorSelected = { selected ->
                val selectedArgb = selected.toArgb()
                when (currentTarget) {
                    ClockColorTarget.Hour -> {
                        hourColorArgb = selectedArgb
                        isBlurEnabled = false
                    }
                    ClockColorTarget.Minute -> {
                        minuteColorArgb = selectedArgb
                        isBlurEnabled = false
                    }
                    ClockColorTarget.Day -> dayColorArgb = selectedArgb
                    ClockColorTarget.Dot -> {
                        dotColorArgb = selectedArgb
                        isBlurEnabled = false
                    }
                }
                activeTarget = null
            },
            onApplyToAll = { selected ->
                val selectedArgb = selected.toArgb()
                hourColorArgb = selectedArgb
                minuteColorArgb = selectedArgb
                dayColorArgb = selectedArgb
                dotColorArgb = selectedArgb
                isBlurEnabled = false
                activeTarget = null
            },
            onDismiss = { activeTarget = null },
        )
    }
}

/**
 * Clean, non-fullscreen phone-ratio lockscreen preview card showing only the wallpaper and
 * the live top-weighted clock style without distracting fake device chrome.
 */
@Composable
private fun LockscreenPhonePreviewFrame(
    styleId: Int,
    userWallpaper: ImageBitmap?,
    calendar: Calendar,
    localizedDate: String,
    hourColor: Color,
    minuteColor: Color,
    dayColor: Color,
    dotColor: Color,
    isBlurEnabled: Boolean,
    activeTarget: ClockColorTarget?,
    onSelectTarget: (ClockColorTarget) -> Unit,
    modifier: Modifier = Modifier,
) {
    val configuration = LocalConfiguration.current
    val phoneAspect = remember(configuration.screenWidthDp, configuration.screenHeightDp) {
        val shortSide = min(configuration.screenWidthDp, configuration.screenHeightDp).toFloat()
        val longSide = maxOf(configuration.screenWidthDp, configuration.screenHeightDp).toFloat()
        if (longSide > 0f) (shortSide / longSide).coerceIn(0.44f, 0.52f) else 9f / 19.5f
    }

    BoxWithConstraints(
        modifier = modifier,
        contentAlignment = Alignment.Center,
    ) {
        val availW = maxWidth
        val availH = maxHeight
        val frameW: Dp
        val frameH: Dp
        if (availH * phoneAspect <= availW) {
            frameH = availH
            frameW = availH * phoneAspect
        } else {
            frameW = availW
            frameH = availW / phoneAspect
        }

        val frameScale = (frameW.value / 240f).coerceIn(0.65f, 1.2f)
        val cornerRadius = (28f * frameScale).coerceIn(20f, 32f).dp

        Surface(
            shape = RoundedCornerShape(cornerRadius),
            color = Color.Black,
            border = BorderStroke(
                width = 1.dp,
                color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.55f),
            ),
            shadowElevation = 10.dp,
            modifier = Modifier
                .width(frameW)
                .height(frameH),
        ) {
            Box(modifier = Modifier.fillMaxSize()) {
                val wallpaperModifier = Modifier
                    .fillMaxSize()
                    .then(
                        if (LockscreenStyleMeta.usesBlurredWallpaper(styleId)) {
                            Modifier.blur(18.dp)
                        } else {
                            Modifier
                        },
                    )
                if (userWallpaper != null) {
                    Image(
                        bitmap = userWallpaper,
                        contentDescription = null,
                        modifier = wallpaperModifier,
                        contentScale = ContentScale.Crop,
                    )
                } else {
                    Image(
                        painter = painterResource(id = R.drawable.setting_bg),
                        contentDescription = null,
                        modifier = wallpaperModifier,
                        contentScale = ContentScale.Crop,
                    )
                }

                // Clean top-weighted live per-style clock preview
                LiveLockscreenStylePreview(
                    styleId = styleId,
                    calendar = calendar,
                    localizedDate = localizedDate,
                    hourColor = hourColor,
                    minuteColor = minuteColor,
                    dayColor = dayColor,
                    dotColor = dotColor,
                    isBlurEnabled = isBlurEnabled,
                    activeTarget = activeTarget,
                    onSelectTarget = onSelectTarget,
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(vertical = (12 * frameScale).dp),
                )
            }
        }
    }
}

private data class ColorChannelItem(
    val target: ClockColorTarget,
    val labelRes: Int,
    val color: Color,
    val overriddenByBlur: Boolean,
)

/**
 * Single unified MD3E Expressive Studio Card anchored cleanly at the bottom of the customizer.
 * Built with official MD3E ElevatedCard, TonalToggleButton + ButtonGroupDefaults connected shapes,
 * ListItem, and Switch.
 */
@OptIn(ExperimentalMaterial3ExpressiveApi::class)
@Composable
private fun UnifiedEditorStudioCard(
    variantIds: List<Int>,
    selectedStyleId: Int,
    hourColor: Color,
    minuteColor: Color,
    dayColor: Color,
    dotColor: Color,
    supportsColon: Boolean,
    supportsBlur: Boolean,
    isBlurEnabled: Boolean,
    activeTarget: ClockColorTarget?,
    onSelectVariant: (Int) -> Unit,
    onToggleBlur: (Boolean) -> Unit,
    onSelectTarget: (ClockColorTarget) -> Unit,
    modifier: Modifier = Modifier,
) {
    val channels = remember(hourColor, minuteColor, dayColor, dotColor, supportsColon, isBlurEnabled) {
        buildList {
            add(ColorChannelItem(ClockColorTarget.Hour, R.string.hour_color_short, hourColor, isBlurEnabled))
            add(ColorChannelItem(ClockColorTarget.Minute, R.string.minute_color_short, minuteColor, isBlurEnabled))
            if (supportsColon) {
                add(ColorChannelItem(ClockColorTarget.Dot, R.string.dot_color_short, dotColor, isBlurEnabled))
            }
            add(ColorChannelItem(ClockColorTarget.Day, R.string.day_color_short, dayColor, false))
        }
    }

    val variantToggleColors = ToggleButtonDefaults.tonalToggleButtonColors(
        containerColor = MaterialTheme.colorScheme.surfaceBright,
        contentColor = MaterialTheme.colorScheme.onSurfaceVariant,
        checkedContainerColor = MaterialTheme.colorScheme.primaryContainer,
        checkedContentColor = MaterialTheme.colorScheme.onPrimaryContainer,
    )

    ElevatedCard(
        shape = RoundedCornerShape(28.dp),
        colors = CardDefaults.elevatedCardColors(
            containerColor = MaterialTheme.colorScheme.surfaceContainerHigh,
        ),
        elevation = CardDefaults.elevatedCardElevation(defaultElevation = 4.dp),
        modifier = modifier,
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(12.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp),
        ) {
            // Row 1: Connected MD3E Variant TonalToggleButton Group & Blur Control
            when {
                variantIds.size == 2 -> {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Row(
                            modifier = Modifier.weight(if (supportsBlur) 1.45f else 1f),
                            horizontalArrangement = Arrangement.spacedBy(
                                ButtonGroupDefaults.ConnectedSpaceBetween,
                            ),
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            variantIds.forEachIndexed { index, variantId ->
                                val labelRes = LockscreenStyleMeta.variantLabelRes(variantId)
                                    ?: StyleConfig.getStyleById(variantId)?.nameResId
                                    ?: return@forEachIndexed
                                val isSelected = variantId == selectedStyleId
                                val shapes = if (index == 0) {
                                    ButtonGroupDefaults.connectedLeadingButtonShapes()
                                } else {
                                    ButtonGroupDefaults.connectedTrailingButtonShapes()
                                }
                                TonalToggleButton(
                                    checked = isSelected,
                                    onCheckedChange = { if (!isSelected) onSelectVariant(variantId) },
                                    shapes = shapes,
                                    colors = variantToggleColors,
                                    contentPadding = PaddingValues(horizontal = 8.dp, vertical = 6.dp),
                                    modifier = Modifier
                                        .weight(1f)
                                        .height(44.dp),
                                ) {
                                    Text(
                                        text = stringResource(id = labelRes),
                                        style = MaterialTheme.typography.labelMedium,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis,
                                    )
                                }
                            }
                        }

                        if (supportsBlur) {
                            BlurToggleButton(
                                checked = isBlurEnabled,
                                onCheckedChange = onToggleBlur,
                                modifier = Modifier.weight(0.95f),
                            )
                        }
                    }
                }

                variantIds.size > 2 -> {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        LazyRow(
                            modifier = Modifier.weight(1f),
                            horizontalArrangement = Arrangement.spacedBy(
                                ButtonGroupDefaults.ConnectedSpaceBetween,
                            ),
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            itemsIndexed(variantIds, key = { _, id -> id }) { index, variantId ->
                                val variantStyle =
                                    StyleConfig.getStyleById(variantId) ?: return@itemsIndexed
                                val isSelected = variantId == selectedStyleId
                                val shapes = when (index) {
                                    0 -> ButtonGroupDefaults.connectedLeadingButtonShapes()
                                    variantIds.lastIndex ->
                                        ButtonGroupDefaults.connectedTrailingButtonShapes()
                                    else -> ButtonGroupDefaults.connectedMiddleButtonShapes()
                                }
                                TonalToggleButton(
                                    checked = isSelected,
                                    onCheckedChange = { if (!isSelected) onSelectVariant(variantId) },
                                    shapes = shapes,
                                    colors = variantToggleColors,
                                    contentPadding = PaddingValues(horizontal = 14.dp, vertical = 6.dp),
                                    modifier = Modifier.height(44.dp),
                                ) {
                                    Text(
                                        text = stringResource(id = variantStyle.nameResId),
                                        style = MaterialTheme.typography.labelMedium,
                                        maxLines = 1,
                                    )
                                }
                            }
                        }

                        if (supportsBlur) {
                            BlurToggleButton(
                                checked = isBlurEnabled,
                                onCheckedChange = onToggleBlur,
                            )
                        }
                    }
                }

                supportsBlur -> {
                    // Official MD3E grouped Card + ListItem + Switch for standalone Blur toggle
                    Card(
                        shape = RoundedCornerShape(20.dp),
                        colors = CardDefaults.cardColors(
                            containerColor = MaterialTheme.colorScheme.surfaceBright,
                        ),
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(20.dp))
                            .toggleable(
                                value = isBlurEnabled,
                                role = Role.Switch,
                                onValueChange = onToggleBlur,
                            ),
                    ) {
                        ListItem(
                            headlineContent = {
                                Text(
                                    text = stringResource(id = R.string.blur_clock),
                                    style = MaterialTheme.typography.titleSmall,
                                )
                            },
                            leadingContent = {
                                Icon(
                                    imageVector = Icons.Rounded.BlurOn,
                                    contentDescription = null,
                                    tint = if (isBlurEnabled) {
                                        MaterialTheme.colorScheme.primary
                                    } else {
                                        MaterialTheme.colorScheme.onSurfaceVariant
                                    },
                                )
                            },
                            trailingContent = {
                                val fastEffects = MaterialTheme.motionScheme.fastEffectsSpec<Float>()
                                val fastSpatial = MaterialTheme.motionScheme.fastSpatialSpec<Float>()
                                Switch(
                                    checked = isBlurEnabled,
                                    onCheckedChange = null,
                                    thumbContent = {
                                        AnimatedContent(
                                            targetState = isBlurEnabled,
                                            transitionSpec = {
                                                (fadeIn(fastEffects) + scaleIn(initialScale = 0.6f, animationSpec = fastSpatial)) togetherWith
                                                    (fadeOut(fastEffects) + scaleOut(targetScale = 0.6f, animationSpec = fastSpatial))
                                            },
                                            label = "blurSwitchThumb",
                                        ) { checked ->
                                            Icon(
                                                imageVector = if (checked) {
                                                    Icons.Rounded.Check
                                                } else {
                                                    Icons.Rounded.Close
                                                },
                                                contentDescription = null,
                                                tint = if (checked) {
                                                    MaterialTheme.colorScheme.primary
                                                } else {
                                                    LocalContentColor.current
                                                },
                                                modifier = Modifier.size(SwitchDefaults.IconSize),
                                            )
                                        }
                                    },
                                )
                            },
                            colors = ListItemDefaults.colors(
                                containerColor = Color.Transparent,
                                headlineColor = MaterialTheme.colorScheme.onSurface,
                            ),
                        )
                    }
                }
            }

            // Row 2: Connected MD3E Color Swatch TonalToggleButton Group
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(
                    ButtonGroupDefaults.ConnectedSpaceBetween,
                ),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                channels.forEachIndexed { index, item ->
                    val isSelected = activeTarget == item.target
                    val shapes = when {
                        channels.size == 1 -> ToggleButtonDefaults.shapes()
                        index == 0 -> ButtonGroupDefaults.connectedLeadingButtonShapes()
                        index == channels.lastIndex -> ButtonGroupDefaults.connectedTrailingButtonShapes()
                        else -> ButtonGroupDefaults.connectedMiddleButtonShapes()
                    }
                    TonalToggleButton(
                        checked = isSelected,
                        onCheckedChange = { onSelectTarget(item.target) },
                        shapes = shapes,
                        colors = ToggleButtonDefaults.tonalToggleButtonColors(
                            containerColor = MaterialTheme.colorScheme.surfaceBright,
                            contentColor = if (item.overriddenByBlur) {
                                MaterialTheme.colorScheme.onSurfaceVariant
                            } else {
                                MaterialTheme.colorScheme.onSurface
                            },
                            checkedContainerColor = MaterialTheme.colorScheme.primaryContainer,
                            checkedContentColor = MaterialTheme.colorScheme.onPrimaryContainer,
                        ),
                        border = if (isSelected) {
                            BorderStroke(1.5.dp, MaterialTheme.colorScheme.primary)
                        } else {
                            null
                        },
                        contentPadding = PaddingValues(horizontal = 8.dp, vertical = 10.dp),
                        modifier = Modifier
                            .weight(1f)
                            .height(52.dp),
                    ) {
                        if (item.overriddenByBlur) {
                            Box(
                                modifier = Modifier
                                    .size(22.dp)
                                    .clip(CircleShape)
                                    .background(MaterialTheme.colorScheme.surfaceContainerHighest)
                                    .border(
                                        BorderStroke(
                                            1.5.dp,
                                            MaterialTheme.colorScheme.primary.copy(alpha = 0.55f),
                                        ),
                                        CircleShape,
                                    ),
                                contentAlignment = Alignment.Center,
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.BlurOn,
                                    contentDescription = null,
                                    tint = MaterialTheme.colorScheme.primary,
                                    modifier = Modifier.size(14.dp),
                                )
                            }
                        } else {
                            ColorSwatchCircle(color = item.color, size = 22.dp)
                        }
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(
                            text = stringResource(id = item.labelRes),
                            style = MaterialTheme.typography.labelLargeEmphasized,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                        )
                    }
                }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3ExpressiveApi::class)
@Composable
private fun BlurToggleButton(
    checked: Boolean,
    onCheckedChange: (Boolean) -> Unit,
    modifier: Modifier = Modifier,
) {
    TonalToggleButton(
        checked = checked,
        onCheckedChange = onCheckedChange,
        shapes = ToggleButtonDefaults.shapes(),
        colors = ToggleButtonDefaults.tonalToggleButtonColors(
            containerColor = MaterialTheme.colorScheme.surfaceBright,
            contentColor = MaterialTheme.colorScheme.onSurfaceVariant,
            checkedContainerColor = MaterialTheme.colorScheme.primary,
            checkedContentColor = MaterialTheme.colorScheme.onPrimary,
        ),
        contentPadding = PaddingValues(horizontal = 12.dp, vertical = 6.dp),
        modifier = modifier.height(44.dp),
    ) {
        Icon(
            imageVector = Icons.Rounded.BlurOn,
            contentDescription = null,
            modifier = Modifier.size(18.dp),
        )
        Spacer(modifier = Modifier.width(6.dp))
        Text(
            text = stringResource(id = R.string.blur_clock),
            style = MaterialTheme.typography.labelMedium,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
        )
    }
}

@Composable
private fun rememberLocalizedDate(calendar: Calendar): String {
    val locale = LocalConfiguration.current.locales[0] ?: Locale.getDefault()
    return remember(calendar.timeInMillis / 60_000L, locale) {
        val skeleton = DateFormat.getBestDateTimePattern(locale, "MMMdEEE")
        DateFormat.format(skeleton, calendar.time).toString()
    }
}

@OptIn(ExperimentalMaterial3Api::class, ExperimentalMaterial3ExpressiveApi::class)
@Composable
private fun ColorPickerBottomSheet(
    targetLabel: String,
    initialColor: Color,
    defaultColor: Color = Color.White,
    onColorSelected: (Color) -> Unit,
    onApplyToAll: (Color) -> Unit,
    onDismiss: () -> Unit,
) {
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    val view = LocalView.current

    val initialHsv = remember(initialColor) { colorToHsv(initialColor) }
    var hue by remember(initialColor) { mutableFloatStateOf(initialHsv[0]) }
    var saturation by remember(initialColor) { mutableFloatStateOf(initialHsv[1]) }
    var brightness by remember(initialColor) { mutableFloatStateOf(initialHsv[2]) }
    var alpha by remember(initialColor) { mutableFloatStateOf(initialColor.alpha) }
    var hexInput by remember(initialColor) { mutableStateOf(formatColorHex(initialColor)) }
    var isHexInvalid by remember(initialColor) { mutableStateOf(false) }

    val selectedColor = remember(hue, saturation, brightness, alpha) {
        Color.hsv(
            hue = hue.coerceIn(0f, 360f) % 360f,
            saturation = saturation.coerceIn(0f, 1f),
            value = brightness.coerceIn(0f, 1f),
            alpha = alpha.coerceIn(0f, 1f),
        )
    }

    val colorScheme = MaterialTheme.colorScheme
    val presetColors = remember(colorScheme) {
        listOf(
            Color.White,
            colorScheme.primary,
            colorScheme.secondary,
            colorScheme.tertiary,
            colorScheme.primaryContainer,
            colorScheme.tertiaryContainer,
            Color(0xFFFFD54F),
            Color(0xFFFF8A65),
            Color(0xFFF06292),
            Color(0xFF4FC3F7),
            Color(0xFF81C784),
            Color(0xFF212121),
        ).distinctBy { it.toArgb() }
    }

    fun applyPickedColor(color: Color) {
        val hsv = colorToHsv(color)
        hue = hsv[0]
        saturation = hsv[1]
        brightness = hsv[2]
        alpha = color.alpha
        hexInput = formatColorHex(color)
        isHexInvalid = false
    }

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState,
        dragHandle = { BottomSheetDefaults.DragHandle() },
        containerColor = MaterialTheme.colorScheme.surfaceContainerHigh,
        shape = RoundedCornerShape(topStart = 28.dp, topEnd = 28.dp),
        contentWindowInsets = { WindowInsets(0, 0, 0, 0) },
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .navigationBarsPadding()
                .imePadding()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 24.dp)
                .padding(bottom = 24.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(16.dp),
        ) {
            // Sheet Header with Target Pill & Live Preview
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween,
            ) {
                Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                    Text(
                        text = stringResource(id = R.string.select_color),
                        style = MaterialTheme.typography.headlineSmallEmphasized,
                        color = MaterialTheme.colorScheme.onSurface,
                    )
                    Text(
                        text = targetLabel,
                        style = MaterialTheme.typography.labelLargeEmphasized,
                        color = MaterialTheme.colorScheme.primary,
                    )
                }

                Surface(
                    shape = CircleShape,
                    color = MaterialTheme.colorScheme.surfaceBright,
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                ) {
                    Row(
                        modifier = Modifier.padding(
                            start = 6.dp,
                            end = 12.dp,
                            top = 6.dp,
                            bottom = 6.dp,
                        ),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                    ) {
                        ColorSwatchCircle(color = selectedColor, size = 28.dp)
                        Text(
                            text = "#${formatColorHex(selectedColor)}",
                            style = MaterialTheme.typography.labelMedium.copy(
                                fontFamily = FontFamily.Monospace,
                            ),
                            color = MaterialTheme.colorScheme.onSurface,
                        )
                    }
                }
            }

            // Quick Preset Swatches (including Material You Dynamic accents)
            Column(
                modifier = Modifier.fillMaxWidth(),
                verticalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                Text(
                    text = stringResource(id = R.string.preset_colors),
                    style = MaterialTheme.typography.labelLargeEmphasized,
                    color = MaterialTheme.colorScheme.primary,
                )
                LazyRow(
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                    contentPadding = PaddingValues(horizontal = 2.dp),
                ) {
                    items(presetColors) { preset ->
                        val isMatch = preset.toArgb() == selectedColor.toArgb()
                        val ringColor by animateColorAsState(
                            targetValue = if (isMatch) {
                                MaterialTheme.colorScheme.primary
                            } else {
                                Color.Transparent
                            },
                            animationSpec = MaterialTheme.motionScheme.fastEffectsSpec(),
                            label = "presetRing",
                        )
                        Box(
                            modifier = Modifier
                                .size(40.dp)
                                .clip(CircleShape)
                                .border(BorderStroke(2.5.dp, ringColor), CircleShape)
                                .padding(4.dp)
                                .clickable {
                                    view.performHapticFeedback(HapticFeedbackConstants.CLOCK_TICK)
                                    applyPickedColor(preset)
                                },
                            contentAlignment = Alignment.Center,
                        ) {
                            ColorSwatchCircle(color = preset, size = 32.dp)
                        }
                    }
                }
            }

            // Seamless HSV Color Wheel synced with selected hue/saturation/brightness
            ExpressiveColorWheel(
                hue = hue,
                saturation = saturation,
                brightness = brightness,
                selectedColor = selectedColor,
                modifier = Modifier.size(204.dp),
                onHueSaturationChanged = { newHue, newSat ->
                    hue = newHue
                    saturation = newSat
                    val updated = Color.hsv(
                        hue = newHue.coerceIn(0f, 360f) % 360f,
                        saturation = newSat.coerceIn(0f, 1f),
                        value = brightness.coerceIn(0f, 1f),
                        alpha = alpha.coerceIn(0f, 1f),
                    )
                    hexInput = formatColorHex(updated)
                    isHexInvalid = false
                },
            )

            // Brightness & Opacity Sliders inside official MD3 Card
            Card(
                shape = RoundedCornerShape(20.dp),
                colors = CardDefaults.cardColors(
                    containerColor = MaterialTheme.colorScheme.surfaceBright,
                ),
                modifier = Modifier.fillMaxWidth(),
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp, vertical = 12.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(6.dp),
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.WbSunny,
                                    contentDescription = null,
                                    tint = MaterialTheme.colorScheme.onSurfaceVariant,
                                    modifier = Modifier.size(16.dp),
                                )
                                Text(
                                    text = stringResource(id = R.string.brightness),
                                    style = MaterialTheme.typography.labelLargeEmphasized,
                                    color = MaterialTheme.colorScheme.onSurface,
                                )
                            }
                            Text(
                                text = "${(brightness * 100f).roundToInt()}%",
                                style = MaterialTheme.typography.labelMedium,
                                color = MaterialTheme.colorScheme.primary,
                            )
                        }
                        Slider(
                            value = brightness,
                            onValueChange = { newValue ->
                                brightness = newValue
                                val updated = Color.hsv(
                                    hue = hue.coerceIn(0f, 360f) % 360f,
                                    saturation = saturation.coerceIn(0f, 1f),
                                    value = newValue.coerceIn(0f, 1f),
                                    alpha = alpha.coerceIn(0f, 1f),
                                )
                                hexInput = formatColorHex(updated)
                                isHexInvalid = false
                            },
                            valueRange = 0f..1f,
                        )
                    }

                    Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(6.dp),
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.Opacity,
                                    contentDescription = null,
                                    tint = MaterialTheme.colorScheme.onSurfaceVariant,
                                    modifier = Modifier.size(16.dp),
                                )
                                Text(
                                    text = stringResource(id = R.string.opacity),
                                    style = MaterialTheme.typography.labelLargeEmphasized,
                                    color = MaterialTheme.colorScheme.onSurface,
                                )
                            }
                            Text(
                                text = "${(alpha * 100f).roundToInt()}%",
                                style = MaterialTheme.typography.labelMedium,
                                color = MaterialTheme.colorScheme.primary,
                            )
                        }
                        Slider(
                            value = alpha,
                            onValueChange = { newAlpha ->
                                alpha = newAlpha
                                val updated = Color.hsv(
                                    hue = hue.coerceIn(0f, 360f) % 360f,
                                    saturation = saturation.coerceIn(0f, 1f),
                                    value = brightness.coerceIn(0f, 1f),
                                    alpha = newAlpha.coerceIn(0f, 1f),
                                )
                                hexInput = formatColorHex(updated)
                                isHexInvalid = false
                            },
                            valueRange = 0.1f..1f,
                        )
                    }
                }
            }

            // Hex Input supporting both RRGGBB (6) and AARRGGBB (8)
            OutlinedTextField(
                value = hexInput,
                onValueChange = { rawInput ->
                    val cleaned = rawInput
                        .removePrefix("#")
                        .uppercase(Locale.US)
                        .filter { it in '0'..'9' || it in 'A'..'F' }
                        .take(8)
                    hexInput = cleaned
                    val parsed = parseHexColorOrNull(cleaned)
                    if (parsed != null) {
                        val hsv = colorToHsv(parsed)
                        hue = hsv[0]
                        saturation = hsv[1]
                        brightness = hsv[2]
                        alpha = parsed.alpha
                        isHexInvalid = false
                    } else {
                        isHexInvalid = cleaned.isNotEmpty()
                    }
                },
                label = { Text(stringResource(id = R.string.hex_color_input)) },
                placeholder = { Text(stringResource(id = R.string.hex_color_placeholder)) },
                prefix = {
                    Text(
                        text = "#",
                        style = MaterialTheme.typography.bodyLarge.copy(
                            fontFamily = FontFamily.Monospace,
                        ),
                    )
                },
                isError = isHexInvalid,
                shape = RoundedCornerShape(16.dp),
                textStyle = MaterialTheme.typography.bodyLarge.copy(
                    fontFamily = FontFamily.Monospace,
                ),
                keyboardOptions = KeyboardOptions(
                    capitalization = KeyboardCapitalization.Characters,
                    keyboardType = KeyboardType.Ascii,
                ),
                singleLine = true,
                modifier = Modifier.fillMaxWidth(),
            )

            // Secondary Quick Actions: Restore Default & Apply to All
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp),
            ) {
                FilledTonalButton(
                    onClick = {
                        view.performHapticFeedback(HapticFeedbackConstants.CLOCK_TICK)
                        onColorSelected(defaultColor)
                    },
                    shapes = ButtonDefaults.shapes(),
                    colors = ButtonDefaults.filledTonalButtonColors(
                        containerColor = MaterialTheme.colorScheme.secondaryContainer,
                        contentColor = MaterialTheme.colorScheme.onSecondaryContainer,
                    ),
                    modifier = Modifier.weight(1f),
                ) {
                    Icon(
                        imageVector = Icons.Rounded.RestartAlt,
                        contentDescription = null,
                        modifier = Modifier.size(18.dp),
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(
                        text = stringResource(id = R.string.reset_default),
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                }

                FilledTonalButton(
                    onClick = {
                        view.performHapticFeedback(HapticFeedbackConstants.CONFIRM)
                        onApplyToAll(selectedColor)
                    },
                    shapes = ButtonDefaults.shapes(),
                    colors = ButtonDefaults.filledTonalButtonColors(
                        containerColor = MaterialTheme.colorScheme.tertiaryContainer,
                        contentColor = MaterialTheme.colorScheme.onTertiaryContainer,
                    ),
                    modifier = Modifier.weight(1f),
                ) {
                    Icon(
                        imageVector = Icons.Rounded.FormatColorFill,
                        contentDescription = null,
                        modifier = Modifier.size(18.dp),
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(
                        text = stringResource(id = R.string.apply_to_all),
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                }
            }

            // Primary Cancel / Confirm Row
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp),
            ) {
                OutlinedButton(
                    onClick = onDismiss,
                    shapes = ButtonDefaults.shapes(),
                    modifier = Modifier.weight(1f),
                ) {
                    Text(text = stringResource(id = R.string.cancel))
                }
                Button(
                    onClick = {
                        view.performHapticFeedback(HapticFeedbackConstants.CONFIRM)
                        onColorSelected(selectedColor)
                    },
                    shapes = ButtonDefaults.shapes(),
                    modifier = Modifier.weight(1f),
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Check,
                        contentDescription = null,
                        modifier = Modifier.size(18.dp),
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(text = stringResource(id = R.string.confirm))
                }
            }
        }
    }
}

@Composable
private fun ExpressiveColorWheel(
    hue: Float,
    saturation: Float,
    brightness: Float,
    selectedColor: Color,
    modifier: Modifier = Modifier,
    onHueSaturationChanged: (hue: Float, saturation: Float) -> Unit,
) {
    fun Density.handleTouch(offset: Offset, width: Float, height: Float) {
        val center = Offset(width / 2f, height / 2f)
        val radius = min(width, height) / 2f - 6.dp.toPx()
        if (radius <= 0f) return

        val dx = offset.x - center.x
        val dy = offset.y - center.y
        val distance = sqrt(dx.pow(2) + dy.pow(2))
        val clampedDistance = min(distance, radius)
        val newSaturation = (clampedDistance / radius).coerceIn(0f, 1f)
        val angleRad = atan2(dy, dx)
        val newHue = ((angleRad * 180f / PI.toFloat()) + 360f) % 360f

        onHueSaturationChanged(newHue, newSaturation)
    }

    val ringBorderColor = MaterialTheme.colorScheme.outlineVariant

    Canvas(
        modifier = modifier
            .pointerInput(Unit) {
                detectDragGestures(
                    onDragStart = { offset ->
                        handleTouch(offset, size.width.toFloat(), size.height.toFloat())
                    },
                    onDrag = { change, _ ->
                        change.consume()
                        handleTouch(change.position, size.width.toFloat(), size.height.toFloat())
                    },
                )
            }
            .pointerInput(Unit) {
                detectTapGestures { offset ->
                    handleTouch(offset, size.width.toFloat(), size.height.toFloat())
                }
            },
    ) {
        val center = Offset(size.width / 2f, size.height / 2f)
        val radius = min(size.width, size.height) / 2f - 6.dp.toPx()

        val sweepColors = (0..360 step 30).map { angle ->
            Color.hsv((angle % 360).toFloat(), 1f, 1f)
        }

        drawCircle(
            brush = Brush.sweepGradient(colors = sweepColors, center = center),
            radius = radius,
            center = center,
        )

        drawCircle(
            brush = Brush.radialGradient(
                colors = listOf(
                    Color.White.copy(alpha = 1f),
                    Color.White.copy(alpha = 0f),
                ),
                center = center,
                radius = radius,
            ),
            radius = radius,
            center = center,
        )

        if (brightness < 1f) {
            drawCircle(
                color = Color.Black.copy(alpha = (1f - brightness).coerceIn(0f, 0.92f)),
                radius = radius,
                center = center,
            )
        }

        drawCircle(
            color = ringBorderColor,
            radius = radius,
            center = center,
            style = Stroke(width = 1.5.dp.toPx()),
        )

        val angleRad = hue * PI.toFloat() / 180f
        val indicatorRadius = saturation.coerceIn(0f, 1f) * radius
        val thumbCenter = Offset(
            x = center.x + cos(angleRad) * indicatorRadius,
            y = center.y + sin(angleRad) * indicatorRadius,
        )

        drawCircle(
            color = Color.Black.copy(alpha = 0.25f),
            radius = 12.dp.toPx(),
            center = thumbCenter,
        )
        drawCircle(
            color = selectedColor.copy(alpha = 1f),
            radius = 9.5.dp.toPx(),
            center = thumbCenter,
        )
        drawCircle(
            color = Color.White,
            radius = 10.dp.toPx(),
            center = thumbCenter,
            style = Stroke(width = 2.5.dp.toPx()),
        )
        drawCircle(
            color = Color.Black.copy(alpha = 0.45f),
            radius = 11.2.dp.toPx(),
            center = thumbCenter,
            style = Stroke(width = 1.dp.toPx()),
        )
    }
}

private fun colorToHsv(color: Color): FloatArray {
    val hsv = FloatArray(3)
    AndroidColor.colorToHSV(color.toArgb(), hsv)
    return hsv
}

private fun formatColorHex(color: Color): String {
    val argb = color.toArgb()
    val alphaByte = (argb ushr 24) and 0xFF
    return if (alphaByte == 0xFF) {
        String.format(Locale.US, "%06X", argb and 0xFFFFFF)
    } else {
        String.format(Locale.US, "%08X", argb)
    }
}

private fun parseHexColorOrNull(hex: String): Color? {
    return when (hex.length) {
        6 -> hex.toLongOrNull(16)?.let { Color(0xFF000000L or it) }
        8 -> hex.toLongOrNull(16)?.let { Color(it) }
        else -> null
    }
}
