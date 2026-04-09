package com.android.ajit.childsafety.ads

import android.app.Activity
import android.content.Context
import android.util.Log
import com.google.android.gms.ads.AdError
import com.google.android.gms.ads.AdRequest
import com.google.android.gms.ads.FullScreenContentCallback
import com.google.android.gms.ads.LoadAdError
import com.google.android.gms.ads.interstitial.InterstitialAd
import com.google.android.gms.ads.interstitial.InterstitialAdLoadCallback
import com.google.android.gms.ads.appopen.AppOpenAd

class AdsManager(
    private val context: Context,
    private val remoteConfigManager: RemoteConfigManager
) {
    private var clickCounter = 0
    private var admobInterstitialAd: InterstitialAd? = null
    var isAdLoading = false
    private var appOpenAd: AppOpenAd? = null
    var isAppOpenAdLoading = false

    // Using Google's test ad unit ID for App Open and Interstitials
    private val ADMOB_INTERSTITIAL_ID = "ca-app-pub-3940256099942544/1033173712"
    private val ADMOB_APP_OPEN_ID = "ca-app-pub-3940256099942544/9257395921"
    
    // Mock Facebook placement id for fallback logic
    private val FB_INTERSTITIAL_ID = "YOUR_PLACEMENT_ID"

    init {
        // Preload ads
        loadAdmobInterstitial()
        loadAppOpenAd()
    }

    private fun loadAppOpenAd() {
        val config = remoteConfigManager.configState.value
        if (!config.adsGlobalEnable) return

        if (appOpenAd != null || isAppOpenAdLoading) return
        isAppOpenAdLoading = true

        val request = AdRequest.Builder().build()
        AppOpenAd.load(
            context,
            ADMOB_APP_OPEN_ID,
            request,
            AppOpenAd.APP_OPEN_AD_ORIENTATION_PORTRAIT,
            object : AppOpenAd.AppOpenAdLoadCallback() {
                override fun onAdLoaded(ad: AppOpenAd) {
                    appOpenAd = ad
                    isAppOpenAdLoading = false
                }

                override fun onAdFailedToLoad(error: LoadAdError) {
                    appOpenAd = null
                    isAppOpenAdLoading = false
                }
            }
        )
    }

    fun showAppOpenAd(activity: Activity, onAdDismissed: () -> Unit) {
        if (appOpenAd != null) {
            appOpenAd?.fullScreenContentCallback = object : FullScreenContentCallback() {
                override fun onAdDismissedFullScreenContent() {
                    appOpenAd = null
                    loadAppOpenAd()
                    onAdDismissed()
                }

                override fun onAdFailedToShowFullScreenContent(error: AdError) {
                    appOpenAd = null
                    onAdDismissed()
                }
            }
            appOpenAd?.show(activity)
        } else {
            onAdDismissed()
            loadAppOpenAd()
        }
    }

    fun showSplashAd(activity: Activity, onAdDismissed: () -> Unit) {
        val config = remoteConfigManager.configState.value
        if (!config.adsGlobalEnable) {
            onAdDismissed()
            return
        }

        if (config.splashAdType == "app_open") {
            showAppOpenAd(activity, onAdDismissed)
        } else {
            showInterstitial(activity, onAdDismissed)
        }
    }

    private fun loadAdmobInterstitial() {
        val config = remoteConfigManager.configState.value
        if (!config.adsGlobalEnable || !config.homeInterstitialEnable) return

        if (admobInterstitialAd != null || isAdLoading) return
        isAdLoading = true

        val request = AdRequest.Builder().build()
        InterstitialAd.load(
            context,
            ADMOB_INTERSTITIAL_ID,
            request,
            object : InterstitialAdLoadCallback() {
                override fun onAdLoaded(ad: InterstitialAd) {
                    admobInterstitialAd = ad
                    isAdLoading = false
                }

                override fun onAdFailedToLoad(error: LoadAdError) {
                    admobInterstitialAd = null
                    isAdLoading = false
                    if (config.adPriority == "admob_first") {
                        // Fallback to Facebook Ads
                        loadFacebookInterstitial()
                    }
                }
            }
        )
    }

    private fun loadFacebookInterstitial() {
        val config = remoteConfigManager.configState.value
        if (!config.adsGlobalEnable || !config.homeInterstitialEnable) return
        // Implement Facebook Interstitial Ad load logic here as fallback
        Log.d("AdsManager", "Loaded Facebook Interstitial Ad (Fallback)")
    }

    fun onButtonClicked(activity: Activity) {
        val config = remoteConfigManager.configState.value
        if (!config.adsGlobalEnable || !config.homeInterstitialEnable) return

        clickCounter++
        if (clickCounter >= config.homeInterstitialCounter) {
            showInterstitial(activity) {
                clickCounter = 0
            }
        }
    }

    fun showInterstitial(activity: Activity, onAdDismissed: () -> Unit) {
        if (admobInterstitialAd != null) {
            admobInterstitialAd?.fullScreenContentCallback = object : FullScreenContentCallback() {
                override fun onAdDismissedFullScreenContent() {
                    admobInterstitialAd = null
                    loadAdmobInterstitial()
                    onAdDismissed()
                }

                override fun onAdFailedToShowFullScreenContent(error: AdError) {
                    admobInterstitialAd = null
                    onAdDismissed()
                }
            }
            admobInterstitialAd?.show(activity)
        } else {
            Log.d("AdsManager", "Showing Facebook Ad instead")
            onAdDismissed()
            loadAdmobInterstitial()
        }
    }
}
