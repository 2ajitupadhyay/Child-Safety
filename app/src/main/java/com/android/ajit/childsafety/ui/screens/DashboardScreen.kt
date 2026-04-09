package com.android.ajit.childsafety.ui.screens

import android.annotation.SuppressLint
import android.app.Activity
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.lifecycle.compose.LocalLifecycleOwner
import com.android.ajit.childsafety.ads.AdsManager
import com.android.ajit.childsafety.ads.RemoteConfigManager
import com.android.ajit.childsafety.ui.viewmodels.CategoryUsageInfo
import com.android.ajit.childsafety.ui.viewmodels.DashboardViewModel

@SuppressLint("ContextCastToActivity")
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun DashboardScreen(
    viewModel: DashboardViewModel,
    onNavigateToSettings: () -> Unit,
    onNavigateToDetail: (String) -> Unit,
    adsManager: AdsManager,
    remoteConfigManager: RemoteConfigManager
) {
    val uiState by viewModel.uiState.collectAsState()
    val configState by remoteConfigManager.configState.collectAsState()
    val activity = LocalContext.current as? Activity
    val lifecycleOwner = LocalLifecycleOwner.current

    DisposableEffect(lifecycleOwner) {
        val observer = LifecycleEventObserver { _, event ->
            if (event == Lifecycle.Event.ON_RESUME) {
                viewModel.loadData()
            }
        }
        lifecycleOwner.lifecycle.addObserver(observer)
        onDispose {
            lifecycleOwner.lifecycle.removeObserver(observer)
        }
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Parent Dashboard", fontWeight = FontWeight.Bold) },
                actions = {
                    IconButton(onClick = { 
                        activity?.let { adsManager.onButtonClicked(it) }
                        onNavigateToSettings() 
                    }) {
                        Icon(Icons.Default.Settings, contentDescription = "Settings")
                    }
                }
            )
        }
    ) { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
        ) {
            // Top Native Ad section
            if (configState.adsGlobalEnable && configState.nativeEnable) {
                NativeAdViewPlaceholder(adPriority = configState.adPriority)
                Spacer(modifier = Modifier.height(16.dp))
            }
            
            LazyColumn(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxWidth(),
                contentPadding = PaddingValues(16.dp),
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                items(uiState) { info ->
                    CategoryCard(
                        info = info,
                        onViewDetails = { 
                            activity?.let { adsManager.onButtonClicked(it) }
                            onNavigateToDetail(it) 
                        },
                        onManageLimits = { onNavigateToSettings() }
                    )
                }
            }
            
            // Bottom Banner Ad section
            if (configState.adsGlobalEnable && configState.bannerEnable) {
                BannerAdView()
            }
        }
    }
}

@Composable
fun CategoryCard(
    info: CategoryUsageInfo,
    onViewDetails: (String) -> Unit,
    onManageLimits: () -> Unit
) {
    val limit = info.limitMinutes
    val used = info.usedMinutes
    val progress = if (limit != null && limit > 0) (used.toFloat() / limit).coerceIn(0f, 1f) else 0f
    val isOverLimit = limit != null && used >= limit
    val remaining = if (limit != null) maxOf(0L, limit - used) else null

    Card(
        modifier = Modifier.fillMaxWidth(),
        elevation = CardDefaults.cardElevation(defaultElevation = 4.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant)
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    val icon = when (info.category.id) {
                        "social" -> Icons.Default.Settings // Replace with social icon
                        "entertainment" -> Icons.Default.Settings // Replace with entertainment icon 
                        else -> Icons.Default.Settings
                    }
                    Icon(icon, contentDescription = null, tint = MaterialTheme.colorScheme.primary)
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(info.category.name, style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold)
                }
                
                Badge(containerColor = if (isOverLimit) Color.Red else Color(0xFF4CAF50)) {
                    Text(
                        if (isOverLimit) "Limit Reached" else "Active", 
                        modifier = Modifier.padding(4.dp)
                    )
                }
            }
            Spacer(modifier = Modifier.height(16.dp))
            
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Text("Used: $used mins", fontWeight = FontWeight.Medium)
                if (remaining != null) {
                    Text("Remaining: $remaining mins", fontWeight = FontWeight.Medium)
                } else {
                    Text("No Limit Set", color = Color.Gray)
                }
            }
            
            Spacer(modifier = Modifier.height(8.dp))
            LinearProgressIndicator(
                progress = progress,
                modifier = Modifier.fillMaxWidth().height(8.dp),
                color = if (isOverLimit) Color.Red else MaterialTheme.colorScheme.primary
            )
            
            Spacer(modifier = Modifier.height(16.dp))
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.End,
                verticalAlignment = Alignment.CenterVertically
            ) {
                TextButton(onClick = onManageLimits) {
                    Text("Manage Limits")
                }
                Spacer(modifier = Modifier.width(8.dp))
                Button(onClick = { onViewDetails(info.category.id) }) {
                    Text("View Details")
                }
            }
        }
    }
}
