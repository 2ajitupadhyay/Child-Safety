package com.android.ajit.childsafety

import android.content.Intent
import android.os.Build
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Scaffold
import androidx.compose.ui.Modifier
import com.android.ajit.childsafety.ads.AdsManager
import com.android.ajit.childsafety.ads.RemoteConfigManager
import com.android.ajit.childsafety.data.local.AppDatabase
import com.android.ajit.childsafety.data.repository.PolicyRepository
import com.android.ajit.childsafety.data.repository.UsageRepository
import com.android.ajit.childsafety.service.UsageTrackerService
import com.android.ajit.childsafety.ui.navigation.AppNavigation
import com.android.ajit.childsafety.ui.screens.hasSystemAlertWindowPermission
import com.android.ajit.childsafety.ui.screens.hasUsageStatsPermission
import com.android.ajit.childsafety.ui.theme.ChildSafetyTheme
import com.google.android.gms.ads.MobileAds
import com.google.firebase.FirebaseApp

class MainActivity : ComponentActivity() {
    
    private lateinit var remoteConfigManager: RemoteConfigManager
    private lateinit var adsManager: AdsManager
    private lateinit var usageRepository: UsageRepository
    private lateinit var policyRepository: PolicyRepository

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        
        // Initialize Firebase if present (requires google-services.json)
        try {
            FirebaseApp.initializeApp(this)
        } catch (e: Exception) {
            e.printStackTrace()
        }

        // Initialize AdMob
        MobileAds.initialize(this)

        remoteConfigManager = RemoteConfigManager()
        remoteConfigManager.fetchAndActivate()

        val appDatabase = AppDatabase.getDatabase(this)
        
        adsManager = AdsManager(this, remoteConfigManager)
        usageRepository = UsageRepository(appDatabase.usageDao())
        policyRepository = PolicyRepository(appDatabase.policyDao())

        enableEdgeToEdge()
        setContent {
            ChildSafetyTheme {
                Scaffold(modifier = Modifier.fillMaxSize()) { innerPadding ->
                    Box(modifier = Modifier.padding(innerPadding)) {
                        AppNavigation(
                            usageRepository = usageRepository,
                            policyRepository = policyRepository,
                            adsManager = adsManager,
                            remoteConfigManager = remoteConfigManager
                        )
                    }
                }
            }
        }
    }

    override fun onResume() {
        super.onResume()
        // Try starting the tracker service if permissions are granted
        if (hasUsageStatsPermission(this) && hasSystemAlertWindowPermission(this)) {
            startTrackerService()
        }
    }

    private fun startTrackerService() {
        val intent = Intent(this, UsageTrackerService::class.java)
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            try {
                startForegroundService(intent)
            } catch (e: Exception) {
                // Handle security exception if permissions were just revoked
            }
        } else {
            startService(intent)
        }
    }
}