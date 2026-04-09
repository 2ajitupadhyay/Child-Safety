package com.android.ajit.childsafety.ui.screens

import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.viewinterop.AndroidView
import com.google.android.gms.ads.AdRequest
import com.google.android.gms.ads.AdSize
import com.google.android.gms.ads.AdView

@Composable
fun BannerAdView(
    modifier: Modifier = Modifier,
    adUnitId: String = "ca-app-pub-3940256099942544/6300978111" // Test Banner ID
) {
    AndroidView(
        modifier = modifier.fillMaxWidth(),
        factory = { context ->
            AdView(context).apply {
                setAdSize(AdSize.BANNER)
                this.adUnitId = adUnitId
                loadAd(AdRequest.Builder().build())
            }
        }
    )
}

@Composable
fun NativeAdViewPlaceholder(
    modifier: Modifier = Modifier,
    adPriority: String
) {
    // A fully compliant Native Ad requires deep custom XML bindings.
    // For this boilerplate, we'll emulate Native Ad via Large Banner Ad size
    // to strictly adhere to Native placement.
    AndroidView(
        modifier = modifier.fillMaxWidth(),
        factory = { context ->
            AdView(context).apply {
                setAdSize(AdSize.MEDIUM_RECTANGLE)
                // Test Native/Medium Rectangle Banner ID
                adUnitId = "ca-app-pub-3940256099942544/6300978111" 
                loadAd(AdRequest.Builder().build())
            }
        }
    )
}
