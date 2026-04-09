package com.android.ajit.childsafety.ui.screens

import android.app.Activity
import androidx.compose.foundation.layout.*
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.android.ajit.childsafety.ads.AdsManager
import kotlinx.coroutines.delay

@Composable
fun SplashScreen(
    adsManager: AdsManager,
    onSplashComplete: () -> Unit
) {
    val activity = LocalContext.current as? Activity

    LaunchedEffect(Unit) {
        delay(1500) // fake loading delay
        
        if (!adsManager.isAppOpenAdLoading && !adsManager.isAdLoading && activity != null) {
             adsManager.showSplashAd(activity) {
                 onSplashComplete()
             }
        } else {
             onSplashComplete()
        }
    }

    Box(
        modifier = Modifier.fillMaxSize(),
        contentAlignment = Alignment.Center
    ) {
        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            Text("Child Safety", style = MaterialTheme.typography.displaySmall, fontWeight = FontWeight.Bold)
            Spacer(modifier = Modifier.height(8.dp))
            Text("Protecting Digital Well-being")
        }
    }
}
