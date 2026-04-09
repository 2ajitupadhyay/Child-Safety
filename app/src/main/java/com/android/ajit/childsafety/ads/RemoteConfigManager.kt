package com.android.ajit.childsafety.ads

import com.google.firebase.ktx.Firebase
import com.google.firebase.remoteconfig.FirebaseRemoteConfig
import com.google.firebase.remoteconfig.ktx.remoteConfig
import com.google.firebase.remoteconfig.ktx.remoteConfigSettings
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow

data class AppRemoteConfig(
    val adsGlobalEnable: Boolean = true,
    val splashAdType: String = "interstitial",
    val homeInterstitialEnable: Boolean = true,
    val homeInterstitialCounter: Int = 3,
    val bannerEnable: Boolean = true,
    val nativeEnable: Boolean = true,
    val adPriority: String = "admob_first"
)

class RemoteConfigManager {

    private val remoteConfig: FirebaseRemoteConfig = Firebase.remoteConfig
    private val _configState = MutableStateFlow(AppRemoteConfig())
    val configState: StateFlow<AppRemoteConfig> = _configState.asStateFlow()

    init {
        val configSettings = remoteConfigSettings {
            minimumFetchIntervalInSeconds = 3600
        }
        remoteConfig.setConfigSettingsAsync(configSettings)
        
        remoteConfig.setDefaultsAsync(mapOf(
            "ads_global_enable" to true,
            "splash_ad_type" to "interstitial",
            "home_interstitial_enable" to true,
            "home_interstitial_counter" to 3,
            "banner_enable" to true,
            "native_enable" to true,
            "ad_priority" to "admob_first"
        ))
    }

    fun fetchAndActivate() {
        remoteConfig.fetchAndActivate().addOnCompleteListener { task ->
            if (task.isSuccessful) {
                updateState()
            } else {
                updateState() // Use defaults or previously cached values
            }
        }
    }

    private fun updateState() {
        _configState.value = AppRemoteConfig(
            adsGlobalEnable = remoteConfig.getBoolean("ads_global_enable"),
            splashAdType = remoteConfig.getString("splash_ad_type"),
            homeInterstitialEnable = remoteConfig.getBoolean("home_interstitial_enable"),
            homeInterstitialCounter = remoteConfig.getLong("home_interstitial_counter").toInt(),
            bannerEnable = remoteConfig.getBoolean("banner_enable"),
            nativeEnable = remoteConfig.getBoolean("native_enable"),
            adPriority = remoteConfig.getString("ad_priority")
        )
    }
}
