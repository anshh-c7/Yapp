package com.yapp.app.feature.settings

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawingPadding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.tooling.preview.Preview
import com.yapp.app.R
import com.yapp.app.core.designsystem.components.BrutalCard
import com.yapp.app.core.designsystem.motion.LocalReducedMotion
import com.yapp.app.core.designsystem.motion.staggeredEntrance
import com.yapp.app.core.designsystem.theme.YappColors
import com.yapp.app.core.designsystem.theme.YappSpacing
import com.yapp.app.core.designsystem.theme.YappTextStyles
import com.yapp.app.core.designsystem.theme.YappTheme

@Composable
fun PrivacyScreen(
    onBack: () -> Unit,
    modifier: Modifier = Modifier
) {
    val reducedMotion = LocalReducedMotion.current

    Column(
        modifier = modifier
            .fillMaxSize()
            .background(YappColors.Cream)
            .safeDrawingPadding()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = YappSpacing.ScreenHorizontal, vertical = YappSpacing.Base),
        verticalArrangement = Arrangement.spacedBy(YappSpacing.Base)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(YappSpacing.Sm)
        ) {
            IconButton(
                onClick = onBack,
                modifier = Modifier.defaultMinSize(
                    minWidth = YappSpacing.MinTouchTarget,
                    minHeight = YappSpacing.MinTouchTarget
                )
            ) {
                Icon(
                    imageVector = Icons.AutoMirrored.Rounded.ArrowBack,
                    contentDescription = stringResource(R.string.scenario_back),
                    tint = YappColors.Ink
                )
            }
            Text(text = stringResource(R.string.privacy_title), style = YappTextStyles.Display)
        }

        BrutalCard(
            modifier = Modifier
                .fillMaxWidth()
                .staggeredEntrance(index = 0, reducedMotion = reducedMotion),
            color = YappColors.SoftYellow
        ) {
            Column(
                modifier = Modifier.padding(YappSpacing.Base),
                verticalArrangement = Arrangement.spacedBy(YappSpacing.Xs)
            ) {
                Text(stringResource(R.string.settings_store_title), style = YappTextStyles.Title)
                Text(stringResource(R.string.settings_store_body), style = YappTextStyles.Body)
            }
        }

        BrutalCard(
            modifier = Modifier
                .fillMaxWidth()
                .staggeredEntrance(index = 1, reducedMotion = reducedMotion),
            color = YappColors.Lime
        ) {
            Column(
                modifier = Modifier.padding(YappSpacing.Base),
                verticalArrangement = Arrangement.spacedBy(YappSpacing.Xs)
            ) {
                Text(stringResource(R.string.settings_dont_store_title), style = YappTextStyles.Title)
                Text(stringResource(R.string.settings_dont_store_body), style = YappTextStyles.Body)
            }
        }

        BrutalCard(
            modifier = Modifier
                .fillMaxWidth()
                .staggeredEntrance(index = 2, reducedMotion = reducedMotion),
            color = YappColors.Lavender
        ) {
            Column(
                modifier = Modifier.padding(YappSpacing.Base),
                verticalArrangement = Arrangement.spacedBy(YappSpacing.Xs)
            ) {
                Text(stringResource(R.string.privacy_control_title), style = YappTextStyles.Title)
                Text(stringResource(R.string.privacy_control_body), style = YappTextStyles.Body)
            }
        }
    }
}

@Preview(showBackground = true)
@Composable
private fun PrivacyPreview() {
    YappTheme {
        PrivacyScreen(onBack = {})
    }
}
