package com.yapp.app.debug

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import com.yapp.app.R
import com.yapp.app.core.designsystem.theme.BagelFatOne
import com.yapp.app.core.designsystem.theme.YappCream

@Composable
fun ComponentGalleryScreen(modifier: Modifier = Modifier) {
    Box(
        modifier = modifier
            .fillMaxSize()
            .background(YappCream),
        contentAlignment = Alignment.Center
    ) {
        Text(
            text = stringResource(R.string.debug_component_gallery_title),
            fontFamily = BagelFatOne
        )
    }
}
