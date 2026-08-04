package com.mmk.paymentintegration.ui.components

import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier

@Composable
expect fun PlatformWebView(
    url: String,
    onUrlChange: (String) -> Unit,
    onError: (String) -> Unit = {},
    modifier: Modifier = Modifier
)
