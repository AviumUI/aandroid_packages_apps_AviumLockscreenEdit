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

import android.text.format.DateFormat
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.scaleOut
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.LocalIndication
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectDragGestures
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.displayCutoutPadding
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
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
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.ExperimentalMaterial3ExpressiveApi
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.FilledTonalIconButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButtonDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.Saver
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavController
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import kotlin.math.PI
import kotlin.math.atan2
import kotlin.math.min
import kotlin.math.pow
import kotlin.math.sqrt
import org.avium.lockscreenedit.R
import org.avium.lockscreenedit.utils.SystemSettingsManager
import org.avium.lockscreenedit.viewmodel.LockscreenViewModel

private val LockscreenColorSaver: Saver<Color, Int> = Saver(
    save = { it.toArgb() },
    restore = { Color(it) },
)

@OptIn(ExperimentalMaterial3ExpressiveApi::class)
@Composable
fun LockscreenEditScreen(
    navController: NavController,
    styleId: Int,
    onApplied: () -> Unit,
    viewModel: LockscreenViewModel = viewModel(),
) {
    val context = LocalContext.current

    val appearance = remember(styleId) { SystemSettingsManager.getAppearance(context, styleId) }
    var hourColor by rememberSaveable(styleId, stateSaver = LockscreenColorSaver) {
        mutableStateOf(Color(appearance.hour))
    }
    var minuteColor by rememberSaveable(styleId, stateSaver = LockscreenColorSaver) {
        mutableStateOf(Color(appearance.minute))
    }
    var dayColor by rememberSaveable(styleId, stateSaver = LockscreenColorSaver) {
        mutableStateOf(Color(appearance.day))
    }
    var dotColor by rememberSaveable(styleId, stateSaver = LockscreenColorSaver) {
        mutableStateOf(Color(appearance.dot))
    }
    var showHourColorPicker by remember { mutableStateOf(false) }
    var showMinuteColorPicker by remember { mutableStateOf(false) }
    var showDayColorPicker by remember { mutableStateOf(false) }
    var showDotColorPicker by remember { mutableStateOf(false) }
    var showBlurDialog by remember { mutableStateOf(false) }
    var isBlurEnabled by rememberSaveable(styleId) { mutableStateOf(appearance.blur) }

    val now = remember { Date() }
    val currentTime = remember(context) {
        val pattern = if (DateFormat.is24HourFormat(context)) "HH:mm" else "hh:mm"
        SimpleDateFormat(pattern, Locale.getDefault()).format(now)
    }
    val formattedDate = remember {
        val skeleton = DateFormat.getBestDateTimePattern(Locale.getDefault(), "MMMdEEE")
        DateFormat.format(skeleton, now).toString()
    }

    Box(modifier = Modifier.fillMaxSize()) {
        Image(
            painter = painterResource(id = R.drawable.setting_bg),
            contentDescription = null,
            modifier = Modifier.fillMaxSize(),
            contentScale = ContentScale.Crop,
        )

        Row(
            modifier = Modifier
                .fillMaxWidth()
                .align(Alignment.TopCenter)
                .statusBarsPadding()
                .displayCutoutPadding()
                .padding(horizontal = 16.dp, vertical = 12.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically,
        ) {
            FilledTonalIconButton(
                onClick = { navController.popBackStack() },
                shape = CircleShape,
                colors = IconButtonDefaults.filledTonalIconButtonColors(
                    containerColor = MaterialTheme.colorScheme.surfaceContainerHighest,
                    contentColor = MaterialTheme.colorScheme.onSurface,
                ),
                modifier = Modifier.size(40.dp),
            ) {
                Icon(
                    imageVector = Icons.AutoMirrored.Rounded.ArrowBack,
                    contentDescription = stringResource(id = R.string.cancel),
                )
            }

            Button(
                onClick = {
                    val applied = viewModel.onApplyWithColors(
                        context = context,
                        styleId = styleId,
                        hourColor = hourColor,
                        minuteColor = minuteColor,
                        dayColor = dayColor,
                        dotColor = dotColor,
                        isBlurEnabled = isBlurEnabled,
                    )
                    if (applied) onApplied()
                },
                shapes = ButtonDefaults.shapes(),
            ) {
                Text(
                    text = stringResource(id = R.string.apply),
                    style = MaterialTheme.typography.labelLargeEmphasized,
                )
            }
        }

        Column(
            modifier = Modifier
                .fillMaxWidth()
                .align(Alignment.TopCenter)
                .padding(top = (LocalConfiguration.current.screenHeightDp * 0.18f).dp)
                .padding(horizontal = 32.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            Text(
                text = formattedDate,
                color = if (isBlurEnabled) dayColor.copy(alpha = 0.6f) else dayColor,
                style = MaterialTheme.typography.titleMedium,
            )

            Spacer(modifier = Modifier.height(12.dp))

            val timeParts = currentTime.split(":")
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text(
                    text = timeParts.getOrElse(0) { "00" },
                    color = if (isBlurEnabled) hourColor.copy(alpha = 0.6f) else hourColor,
                    fontSize = 96.sp,
                    fontWeight = FontWeight.Bold,
                )
                Text(
                    text = ":",
                    color = if (isBlurEnabled) dotColor.copy(alpha = 0.6f) else dotColor,
                    fontSize = 96.sp,
                    fontWeight = FontWeight.Bold,
                    modifier = Modifier.padding(horizontal = 8.dp),
                )
                Text(
                    text = timeParts.getOrElse(1) { "00" },
                    color = if (isBlurEnabled) minuteColor.copy(alpha = 0.6f) else minuteColor,
                    fontSize = 96.sp,
                    fontWeight = FontWeight.Bold,
                )
            }
        }

        Surface(
            color = MaterialTheme.colorScheme.surfaceContainerHigh.copy(alpha = 0.92f),
            shape = RoundedCornerShape(28.dp),
            modifier = Modifier
                .fillMaxWidth()
                .align(Alignment.BottomCenter)
                .navigationBarsPadding()
                .padding(horizontal = 16.dp, vertical = 16.dp),
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(12.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    EditOption(
                        text = stringResource(id = R.string.hour_color),
                        swatchColor = hourColor,
                        onClick = { showHourColorPicker = true },
                        modifier = Modifier.weight(1f),
                    )
                    EditOption(
                        text = stringResource(id = R.string.minute_color),
                        swatchColor = minuteColor,
                        onClick = { showMinuteColorPicker = true },
                        modifier = Modifier.weight(1f),
                    )
                }
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    EditOption(
                        text = stringResource(id = R.string.day_color),
                        swatchColor = dayColor,
                        onClick = { showDayColorPicker = true },
                        modifier = Modifier.weight(1f),
                    )
                    EditOption(
                        text = stringResource(id = R.string.dot_color),
                        swatchColor = dotColor,
                        onClick = { showDotColorPicker = true },
                        modifier = Modifier.weight(1f),
                    )
                }
                if (SystemSettingsManager.supportsBlur(styleId)) {
                    EditOption(
                        text = stringResource(id = R.string.blur_clock),
                        swatchColor = null,
                        onClick = { showBlurDialog = true },
                        modifier = Modifier.fillMaxWidth(),
                    )
                }
            }
        }
    }

    if (showHourColorPicker) {
        ColorPickerDialog(
            initialColor = hourColor,
            onColorSelected = { color ->
                hourColor = color
                showHourColorPicker = false
            },
            onDismiss = { showHourColorPicker = false },
        )
    }

    if (showMinuteColorPicker) {
        ColorPickerDialog(
            initialColor = minuteColor,
            onColorSelected = { color ->
                minuteColor = color
                showMinuteColorPicker = false
            },
            onDismiss = { showMinuteColorPicker = false },
        )
    }

    if (showDayColorPicker) {
        ColorPickerDialog(
            initialColor = dayColor,
            onColorSelected = { color ->
                dayColor = color
                showDayColorPicker = false
            },
            onDismiss = { showDayColorPicker = false },
        )
    }

    if (showDotColorPicker) {
        ColorPickerDialog(
            initialColor = dotColor,
            onColorSelected = { color ->
                dotColor = color
                showDotColorPicker = false
            },
            onDismiss = { showDotColorPicker = false },
        )
    }

    if (showBlurDialog) {
        BlurClockDialog(
            isEnabled = isBlurEnabled,
            onToggle = { isBlurEnabled = it },
            onDismiss = { showBlurDialog = false },
        )
    }
}

@OptIn(ExperimentalMaterial3ExpressiveApi::class)
@Composable
private fun EditOption(
    text: String,
    swatchColor: Color?,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Surface(
        color = MaterialTheme.colorScheme.surfaceBright,
        shape = RoundedCornerShape(18.dp),
        modifier = modifier
            .clip(RoundedCornerShape(18.dp))
            .clickable(onClick = onClick),
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .defaultMinSize(minHeight = 48.dp)
                .padding(horizontal = 14.dp, vertical = 10.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.Center,
        ) {
            if (swatchColor != null) {
                Box(
                    modifier = Modifier
                        .size(18.dp)
                        .clip(CircleShape)
                        .background(swatchColor)
                        .border(1.dp, MaterialTheme.colorScheme.outlineVariant, CircleShape),
                )
            } else {
                Icon(
                    imageVector = Icons.Rounded.BlurOn,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.primary,
                    modifier = Modifier.size(18.dp),
                )
            }
            Spacer(modifier = Modifier.width(8.dp))
            Text(
                text = text,
                color = MaterialTheme.colorScheme.onSurface,
                style = MaterialTheme.typography.labelLargeEmphasized,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
        }
    }
}

@OptIn(ExperimentalMaterial3ExpressiveApi::class)
@Composable
private fun ColorPickerDialog(
    initialColor: Color,
    defaultColor: Color = Color.White,
    onColorSelected: (Color) -> Unit,
    onDismiss: () -> Unit,
) {
    var hexInput by remember(initialColor) {
        mutableStateOf(String.format("%06X", initialColor.toArgb() and 0xFFFFFF))
    }
    var selectedColor by remember(initialColor) { mutableStateOf(initialColor) }

    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = MaterialTheme.colorScheme.surfaceContainerHigh,
        shape = RoundedCornerShape(28.dp),
        title = {
            Text(
                text = stringResource(id = R.string.select_color),
                style = MaterialTheme.typography.headlineSmallEmphasized,
                color = MaterialTheme.colorScheme.onSurface,
            )
        },
        text = {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .verticalScroll(rememberScrollState()),
                horizontalAlignment = Alignment.CenterHorizontally,
            ) {
                ColorWheel(
                    modifier = Modifier
                        .size(196.dp)
                        .padding(bottom = 16.dp),
                    onColorSelected = { color ->
                        selectedColor = color
                        hexInput = String.format("%06X", color.toArgb() and 0xFFFFFF)
                    },
                )

                Surface(
                    color = MaterialTheme.colorScheme.surfaceBright,
                    shape = RoundedCornerShape(20.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(bottom = 12.dp),
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 16.dp, vertical = 12.dp),
                        horizontalArrangement = Arrangement.spacedBy(12.dp),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Box(
                            modifier = Modifier
                                .size(36.dp)
                                .clip(CircleShape)
                                .background(selectedColor)
                                .border(1.dp, MaterialTheme.colorScheme.outlineVariant, CircleShape),
                        )
                        Text(
                            text = "#${hexInput.takeLast(6)}",
                            style = MaterialTheme.typography.titleMediumEmphasized,
                            color = MaterialTheme.colorScheme.onSurface,
                        )
                    }
                }

                OutlinedTextField(
                    value = hexInput.takeLast(6),
                    onValueChange = { input ->
                        val filtered = input.filter { it.isDigit() || it.uppercaseChar() in 'A'..'F' }
                        if (filtered.length <= 6) {
                            hexInput = filtered.uppercase(Locale.ROOT)
                            if (filtered.length == 6) {
                                runCatching {
                                    val colorValue = "FF$filtered".toLong(16)
                                    selectedColor = Color(colorValue)
                                }
                            }
                        }
                    },
                    label = { Text(stringResource(id = R.string.hex_color_input)) },
                    placeholder = { Text(stringResource(id = R.string.hex_color_placeholder)) },
                    leadingIcon = { Text("#") },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Ascii),
                    shape = RoundedCornerShape(16.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(bottom = 12.dp),
                    singleLine = true,
                )

                FilledTonalButton(
                    onClick = { onColorSelected(defaultColor) },
                    shapes = ButtonDefaults.shapes(),
                    modifier = Modifier.fillMaxWidth(),
                ) {
                    Text(stringResource(id = R.string.reset_default))
                }
            }
        },
        dismissButton = {
            OutlinedButton(
                onClick = onDismiss,
                shapes = ButtonDefaults.shapes(),
            ) {
                Text(stringResource(id = R.string.cancel))
            }
        },
        confirmButton = {
            Button(
                onClick = { onColorSelected(selectedColor) },
                shapes = ButtonDefaults.shapes(),
            ) {
                Text(stringResource(id = R.string.confirm))
            }
        },
    )
}

@Composable
private fun ColorWheel(modifier: Modifier = Modifier, onColorSelected: (Color) -> Unit) {
    var selectedPosition by remember { mutableStateOf(Offset.Zero) }
    val ringOuterColor = MaterialTheme.colorScheme.surfaceBright
    val ringInnerColor = MaterialTheme.colorScheme.onSurface

    Canvas(
        modifier = modifier
            .pointerInput(Unit) {
                detectDragGestures(
                    onDragStart = { offset ->
                        val center = Offset(size.width / 2f, size.height / 2f)
                        val radius = min(size.width, size.height) / 2f
                        val distance =
                            sqrt((offset.x - center.x).pow(2) + (offset.y - center.y).pow(2))
                        if (distance <= radius) {
                            selectedPosition = offset
                            val angle = atan2(offset.y - center.y, offset.x - center.x)
                            val saturation = min(distance / radius, 1f)
                            val hue = (angle * 180f / PI.toFloat() + 360f) % 360f
                            onColorSelected(Color.hsv(hue, saturation, 1f))
                        }
                    },
                    onDrag = { change, _ ->
                        val center = Offset(size.width / 2f, size.height / 2f)
                        val radius = min(size.width, size.height) / 2f
                        val offset = change.position
                        val distance =
                            sqrt((offset.x - center.x).pow(2) + (offset.y - center.y).pow(2))
                        if (distance <= radius) {
                            selectedPosition = offset
                            val angle = atan2(offset.y - center.y, offset.x - center.x)
                            val saturation = min(distance / radius, 1f)
                            val hue = (angle * 180f / PI.toFloat() + 360f) % 360f
                            onColorSelected(Color.hsv(hue, saturation, 1f))
                        }
                    },
                )
            }
            .pointerInput(Unit) {
                detectTapGestures { offset ->
                    val center = Offset(size.width / 2f, size.height / 2f)
                    val radius = min(size.width, size.height) / 2f
                    val distance =
                        sqrt((offset.x - center.x).pow(2) + (offset.y - center.y).pow(2))
                    if (distance <= radius) {
                        selectedPosition = offset
                        val angle = atan2(offset.y - center.y, offset.x - center.x)
                        val saturation = min(distance / radius, 1f)
                        val hue = (angle * 180f / PI.toFloat() + 360f) % 360f
                        onColorSelected(Color.hsv(hue, saturation, 1f))
                    }
                }
            },
    ) {
        val center = Offset(size.width / 2f, size.height / 2f)
        val radius = min(size.width, size.height) / 2f

        val colors = (0 until 360 step 30).map { hue ->
            Color.hsv(hue.toFloat(), 1f, 1f)
        }

        drawCircle(
            brush = Brush.sweepGradient(colors = colors, center = center),
            radius = radius,
            center = center,
        )

        drawCircle(
            brush = Brush.radialGradient(
                colors = listOf(Color.White.copy(alpha = 1f), Color.White.copy(alpha = 0f)),
                center = center,
                radius = radius,
            ),
            radius = radius,
            center = center,
        )

        if (selectedPosition != Offset.Zero) {
            drawCircle(
                color = ringOuterColor,
                radius = 8.dp.toPx(),
                center = selectedPosition,
                style = Stroke(width = 2.dp.toPx()),
            )
            drawCircle(
                color = ringInnerColor,
                radius = 6.dp.toPx(),
                center = selectedPosition,
                style = Stroke(width = 1.dp.toPx()),
            )
        }
    }
}

@OptIn(ExperimentalMaterial3ExpressiveApi::class)
@Composable
private fun BlurClockDialog(
    isEnabled: Boolean,
    onToggle: (Boolean) -> Unit,
    onDismiss: () -> Unit,
) {
    val interactionSource = remember { MutableInteractionSource() }
    val fastEffects = MaterialTheme.motionScheme.fastEffectsSpec<Float>()
    val fastSpatial = MaterialTheme.motionScheme.fastSpatialSpec<Float>()

    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = MaterialTheme.colorScheme.surfaceContainerHigh,
        shape = RoundedCornerShape(28.dp),
        title = {
            Text(
                text = stringResource(id = R.string.blur_clock),
                style = MaterialTheme.typography.headlineSmallEmphasized,
                color = MaterialTheme.colorScheme.onSurface,
            )
        },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(16.dp)) {
                Text(
                    text = stringResource(id = R.string.blur_description),
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )

                Surface(
                    color = MaterialTheme.colorScheme.surfaceBright,
                    shape = RoundedCornerShape(20.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(20.dp))
                        .toggleable(
                            value = isEnabled,
                            interactionSource = interactionSource,
                            indication = LocalIndication.current,
                            role = Role.Switch,
                            onValueChange = onToggle,
                        ),
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .defaultMinSize(minHeight = 72.dp)
                            .padding(horizontal = 16.dp, vertical = 12.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Text(
                            text = stringResource(id = R.string.blur_effect),
                            style = MaterialTheme.typography.titleMedium,
                            color = MaterialTheme.colorScheme.onSurface,
                            modifier = Modifier.weight(1f),
                        )
                        Spacer(modifier = Modifier.width(12.dp))
                        Switch(
                            checked = isEnabled,
                            onCheckedChange = null,
                            interactionSource = interactionSource,
                            thumbContent = {
                                AnimatedContent(
                                    targetState = isEnabled,
                                    transitionSpec = {
                                        (fadeIn(fastEffects) + scaleIn(initialScale = 0.6f, animationSpec = fastSpatial)) togetherWith
                                            (fadeOut(fastEffects) + scaleOut(targetScale = 0.6f, animationSpec = fastSpatial))
                                    },
                                    label = "blurSwitchThumb",
                                ) { checked ->
                                    Icon(
                                        imageVector = if (checked) Icons.Rounded.Check else Icons.Rounded.Close,
                                        contentDescription = null,
                                        tint = if (checked) {
                                            MaterialTheme.colorScheme.primary
                                        } else {
                                            MaterialTheme.colorScheme.surfaceContainerHighest
                                        },
                                        modifier = Modifier.size(SwitchDefaults.IconSize),
                                    )
                                }
                            },
                        )
                    }
                }
            }
        },
        confirmButton = {
            Button(
                onClick = onDismiss,
                shapes = ButtonDefaults.shapes(),
            ) {
                Text(stringResource(id = R.string.confirm))
            }
        },
    )
}
