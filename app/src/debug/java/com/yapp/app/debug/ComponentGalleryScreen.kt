package com.yapp.app.debug

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawingPadding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.CallMissed
import androidx.compose.material.icons.rounded.PhoneDisabled
import androidx.compose.material.icons.rounded.PhoneInTalk
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.tooling.preview.Preview
import com.yapp.app.R
import com.yapp.app.core.designsystem.components.BrutalBottomSheet
import com.yapp.app.core.designsystem.components.BrutalButton
import com.yapp.app.core.designsystem.components.BrutalButtonVariant
import com.yapp.app.core.designsystem.components.BrutalCard
import com.yapp.app.core.designsystem.components.BrutalChip
import com.yapp.app.core.designsystem.components.BrutalDialog
import com.yapp.app.core.designsystem.components.BrutalTextField
import com.yapp.app.core.designsystem.components.BrutalToast
import com.yapp.app.core.designsystem.components.BrutalToastType
import com.yapp.app.core.designsystem.components.BrutalToggle
import com.yapp.app.core.designsystem.components.CircleIconButton
import com.yapp.app.core.designsystem.components.DotGridChart
import com.yapp.app.core.designsystem.components.FloatingNavBar
import com.yapp.app.core.designsystem.components.OtpField
import com.yapp.app.core.designsystem.components.StatusBanner
import com.yapp.app.core.designsystem.components.WaveformBars
import com.yapp.app.core.designsystem.components.YappNavTab
import com.yapp.app.core.designsystem.doodles.AsteriskDoodle
import com.yapp.app.core.designsystem.doodles.OnboardingCharacterDoodle
import com.yapp.app.core.designsystem.doodles.PhoneMascotDoodle
import com.yapp.app.core.designsystem.doodles.SparkleDoodle
import com.yapp.app.core.designsystem.doodles.SpeechBubbleDoodle
import com.yapp.app.core.designsystem.doodles.SquiggleDoodle
import com.yapp.app.core.designsystem.doodles.StarDoodle
import com.yapp.app.core.designsystem.theme.YappColors
import com.yapp.app.core.designsystem.theme.YappSpacing
import com.yapp.app.core.designsystem.theme.YappTextStyles
import com.yapp.app.core.designsystem.theme.YappTheme

@Composable
fun ComponentGalleryScreen(modifier: Modifier = Modifier) {
    var selectedChip by remember { mutableStateOf("English") }
    var toggleOn by remember { mutableStateOf(true) }
    var toggleOff by remember { mutableStateOf(false) }
    var fieldText by remember { mutableStateOf("Hey! I'm on another call, leave a quick note.") }
    var fieldShake by remember { mutableIntStateOf(0) }
    var otpCode by remember { mutableStateOf("123") }
    var otpShake by remember { mutableIntStateOf(0) }
    var waveformPlaying by remember { mutableStateOf(true) }
    var selectedTab by remember { mutableStateOf(YappNavTab.Home) }
    var showSheet by remember { mutableStateOf(false) }
    var showDialog by remember { mutableStateOf(false) }
    var toastVisible by remember { mutableStateOf(false) }
    var toastType by remember { mutableStateOf(BrutalToastType.Success) }

    Box(
        modifier = modifier
            .fillMaxSize()
            .background(YappColors.Cream)
            .safeDrawingPadding()
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = YappSpacing.ScreenHorizontal, vertical = YappSpacing.Base),
            verticalArrangement = Arrangement.spacedBy(YappSpacing.Lg)
        ) {
            Text(
                text = stringResource(R.string.debug_component_gallery_title),
                style = YappTextStyles.Display
            )

            // Status banners
            GallerySection("Status banners") {
                StatusBanner(isForwardingOn = true, onClick = {})
                StatusBanner(isForwardingOn = false, onClick = {})
            }

            // Circle shortcut row
            GallerySection("Circle icon buttons") {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    CircleIconButton(
                        icon = Icons.Rounded.PhoneInTalk,
                        label = "Busy",
                        contentDescription = "Busy scenario",
                        fillColor = YappColors.Lavender,
                        onClick = {}
                    )
                    CircleIconButton(
                        icon = Icons.AutoMirrored.Rounded.CallMissed,
                        label = "No answer",
                        contentDescription = "No answer scenario",
                        fillColor = YappColors.SoftYellow,
                        onClick = {}
                    )
                    CircleIconButton(
                        icon = Icons.Rounded.PhoneDisabled,
                        label = "Unreachable",
                        contentDescription = "Unreachable scenario",
                        fillColor = YappColors.Lime,
                        onClick = {}
                    )
                    CircleIconButton(
                        icon = Icons.Rounded.PlayArrow,
                        label = "Test",
                        contentDescription = "Test call",
                        fillColor = YappColors.Pink,
                        onClick = {}
                    )
                }
            }

            // Cards
            GallerySection("Cards (solid & dashed)") {
                BrutalCard(
                    modifier = Modifier.fillMaxWidth(),
                    color = YappColors.Orange,
                    shadowOffset = YappSpacing.HeroShadowOffset
                ) {
                    Column(
                        modifier = Modifier.padding(YappSpacing.Lg),
                        verticalArrangement = Arrangement.spacedBy(YappSpacing.Sm)
                    ) {
                        Text("Write a message", style = YappTextStyles.Title)
                        BrutalCard(color = YappColors.CardWhite) {
                            Text(
                                text = "Busy: Hey! I'm on another call right now.",
                                style = YappTextStyles.Body,
                                modifier = Modifier.padding(YappSpacing.Md)
                            )
                        }
                    }
                }
                BrutalCard(
                    modifier = Modifier.fillMaxWidth(),
                    color = YappColors.Yellow,
                    dashed = true
                ) {
                    Column(
                        modifier = Modifier.padding(YappSpacing.Lg),
                        verticalArrangement = Arrangement.spacedBy(YappSpacing.Sm)
                    ) {
                        Text("Calls greeted this month", style = YappTextStyles.Title)
                        Text("18", style = YappTextStyles.Number)
                        DotGridChart(filledCount = 18)
                    }
                }
            }

            // Buttons
            GallerySection("Buttons") {
                BrutalButton(
                    text = "Save message",
                    onClick = {},
                    modifier = Modifier.fillMaxWidth()
                )
                BrutalButton(
                    text = "Not now",
                    onClick = {},
                    variant = BrutalButtonVariant.Secondary,
                    modifier = Modifier.fillMaxWidth()
                )
                BrutalButton(
                    text = "Turn off all",
                    onClick = {},
                    variant = BrutalButtonVariant.Danger,
                    modifier = Modifier.fillMaxWidth()
                )
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(YappSpacing.Sm)
                ) {
                    BrutalButton(
                        text = "Loading",
                        onClick = {},
                        loading = true,
                        modifier = Modifier.weight(1f)
                    )
                    BrutalButton(
                        text = "Disabled",
                        onClick = {},
                        enabled = false,
                        modifier = Modifier.weight(1f)
                    )
                }
            }

            // Chips
            GallerySection("Chips") {
                Row(horizontalArrangement = Arrangement.spacedBy(YappSpacing.Sm)) {
                    listOf("English", "Hindi", "Hinglish").forEach { lang ->
                        BrutalChip(
                            label = lang,
                            selected = selectedChip == lang,
                            onClick = { selectedChip = lang }
                        )
                    }
                    BrutalChip(
                        label = "Disabled",
                        selected = false,
                        enabled = false,
                        onClick = {}
                    )
                }
            }

            // Toggles
            GallerySection("Toggles") {
                BrutalToggle(
                    checked = toggleOn,
                    onCheckedChange = { toggleOn = it },
                    label = "Busy forwarding"
                )
                BrutalToggle(
                    checked = toggleOff,
                    onCheckedChange = { toggleOff = it },
                    label = "No answer forwarding"
                )
                BrutalToggle(
                    checked = false,
                    onCheckedChange = {},
                    label = "Disabled toggle",
                    enabled = false
                )
            }

            // Text fields
            GallerySection("Text fields") {
                BrutalTextField(
                    value = fieldText,
                    onValueChange = { fieldText = it.take(160) },
                    label = "What should callers hear?",
                    maxLength = 160
                )
                BrutalTextField(
                    value = "",
                    onValueChange = {},
                    label = "Error state (tap button below to shake)",
                    placeholder = "Type a greeting...",
                    maxLength = 160,
                    errorText = "Write a short message first.",
                    shakeTrigger = fieldShake
                )
                BrutalButton(
                    text = "Trigger error shake",
                    onClick = { fieldShake++; otpShake++ },
                    variant = BrutalButtonVariant.Secondary,
                    modifier = Modifier.fillMaxWidth()
                )
            }

            // OTP fields
            GallerySection("OTP fields") {
                OtpField(code = otpCode, onCodeChange = { otpCode = it })
                OtpField(code = "999999", onCodeChange = {}, isError = true, shakeTrigger = otpShake)
                OtpField(code = "123456", onCodeChange = {}, isSuccess = true)
            }

            // Waveform
            GallerySection("Waveform") {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(YappSpacing.Base)
                ) {
                    WaveformBars(playing = waveformPlaying)
                    BrutalChip(
                        label = if (waveformPlaying) "Stop" else "Play",
                        selected = waveformPlaying,
                        onClick = { waveformPlaying = !waveformPlaying }
                    )
                }
            }

            // Doodles
            GallerySection("Doodles") {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    AsteriskDoodle()
                    StarDoodle()
                    SquiggleDoodle()
                    SparkleDoodle()
                    SpeechBubbleDoodle()
                }
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceEvenly,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    PhoneMascotDoodle()
                    OnboardingCharacterDoodle(variant = 0)
                    OnboardingCharacterDoodle(variant = 1)
                }
            }

            // Overlays
            GallerySection("Overlays & Toast") {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(YappSpacing.Sm)
                ) {
                    BrutalButton(
                        text = "Sheet",
                        onClick = { showSheet = true },
                        variant = BrutalButtonVariant.Secondary,
                        modifier = Modifier.weight(1f)
                    )
                    BrutalButton(
                        text = "Dialog",
                        onClick = { showDialog = true },
                        variant = BrutalButtonVariant.Secondary,
                        modifier = Modifier.weight(1f)
                    )
                }
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(YappSpacing.Sm)
                ) {
                    BrutalButton(
                        text = "Success toast",
                        onClick = {
                            toastType = BrutalToastType.Success
                            toastVisible = true
                        },
                        modifier = Modifier.weight(1f)
                    )
                    BrutalButton(
                        text = "Error toast",
                        onClick = {
                            toastType = BrutalToastType.Error
                            toastVisible = true
                        },
                        variant = BrutalButtonVariant.Danger,
                        modifier = Modifier.weight(1f)
                    )
                }
            }

            // Bottom Nav
            GallerySection("Floating nav bar") {
                FloatingNavBar(
                    selectedTab = selectedTab,
                    onTabSelected = { selectedTab = it }
                )
            }

            Spacer(Modifier.height(YappSpacing.Xl))
        }

        BrutalToast(
            visible = toastVisible,
            message = if (toastType == BrutalToastType.Success) "Greeting saved!" else "Something went wrong. Try again.",
            type = toastType,
            onDismiss = { toastVisible = false },
            modifier = Modifier
                .align(Alignment.TopCenter)
                .padding(top = YappSpacing.Base)
        )

        BrutalBottomSheet(
            visible = showSheet,
            onDismiss = { showSheet = false }
        ) {
            Text("Choose SIM", style = YappTextStyles.Headline)
            Spacer(Modifier.height(YappSpacing.Sm))
            Text("Select which SIM to forward when you miss a call.", style = YappTextStyles.Body)
            Spacer(Modifier.height(YappSpacing.Base))
            BrutalButton(
                text = "SIM 1 • Airtel",
                onClick = { showSheet = false },
                modifier = Modifier.fillMaxWidth()
            )
            Spacer(Modifier.height(YappSpacing.Sm))
            BrutalButton(
                text = "Not now",
                onClick = { showSheet = false },
                variant = BrutalButtonVariant.Secondary,
                modifier = Modifier.fillMaxWidth()
            )
        }

        if (showDialog) {
            BrutalDialog(
                title = "Turn off Yapp?",
                body = "Your calls will go back to the operator's messages.",
                confirmText = "Turn off all",
                dismissText = "Keep Yapp on",
                onConfirm = { showDialog = false },
                onDismiss = { showDialog = false }
            )
        }
    }
}

@Composable
private fun GallerySection(
    title: String,
    content: @Composable () -> Unit
) {
    Column(verticalArrangement = Arrangement.spacedBy(YappSpacing.Sm)) {
        Text(text = title, style = YappTextStyles.Headline)
        content()
    }
}

@Preview(showBackground = true)
@Composable
private fun ComponentGalleryPreview() {
    YappTheme {
        ComponentGalleryScreen()
    }
}
