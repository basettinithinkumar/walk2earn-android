package com.walk2earn.app.ui

import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.viewinterop.AndroidView
import com.google.android.gms.ads.AdRequest
import com.google.android.gms.ads.AdSize
import com.google.android.gms.ads.AdView

@Composable
fun BannerAd(modifier: Modifier = Modifier) {
    AndroidView(
        modifier = modifier.fillMaxWidth(),
        factory = { context ->
            AdView(context).apply {
                // Set the ad size to BANNER
                setAdSize(AdSize.BANNER)
                // Real Production Banner Ad Unit ID
                adUnitId = "ca-app-pub-3119076474077203/4062745222"
                loadAd(AdRequest.Builder().build())
            }
        }
    )
}
