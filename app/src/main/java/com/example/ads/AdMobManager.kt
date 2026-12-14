package com.example.ads

import android.app.Activity
import android.content.Context
import android.util.Log
import com.google.android.gms.ads.AdError
import com.google.android.gms.ads.AdRequest
import com.google.android.gms.ads.FullScreenContentCallback
import com.google.android.gms.ads.LoadAdError
import com.google.android.gms.ads.MobileAds
import com.google.android.gms.ads.interstitial.InterstitialAd
import com.google.android.gms.ads.interstitial.InterstitialAdLoadCallback
import com.google.android.gms.ads.rewarded.RewardedAd
import com.google.android.gms.ads.rewarded.RewardedAdLoadCallback
import com.google.android.gms.ads.rewardedinterstitial.RewardedInterstitialAd
import com.google.android.gms.ads.rewardedinterstitial.RewardedInterstitialAdLoadCallback
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

object AdMobManager {
    private const val TAG = "AdMobManager"

    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.IO)

    @Volatile
    private var initializationStarted = false

    private var interstitialAd: InterstitialAd? = null
    private var rewardedAd: RewardedAd? = null
    private var rewardedInterstitialAd: RewardedInterstitialAd? = null

    private var isLoadingInterstitial = false
    private var isLoadingRewarded = false
    private var isLoadingRewardedInterstitial = false

    private val _isSdkInitialized = MutableStateFlow(false)
    val isSdkInitialized: StateFlow<Boolean> = _isSdkInitialized.asStateFlow()

    private val _isInterstitialReady = MutableStateFlow(false)
    val isInterstitialReady: StateFlow<Boolean> = _isInterstitialReady.asStateFlow()

    private val _isRewardedReady = MutableStateFlow(false)
    val isRewardedReady: StateFlow<Boolean> = _isRewardedReady.asStateFlow()

    private val _isRewardedInterstitialReady = MutableStateFlow(false)
    val isRewardedInterstitialReady: StateFlow<Boolean> = _isRewardedInterstitialReady.asStateFlow()

    fun initialize(context: Context) {
        if (initializationStarted) return
        initializationStarted = true
        val appContext = context.applicationContext

        scope.launch {
            runCatching {
                MobileAds.initialize(appContext) {
                    _isSdkInitialized.value = true
                    scope.launch(Dispatchers.Main) {
                        preloadAll(appContext)
                    }
                }
            }.onFailure { throwable ->
                Log.w(TAG, "AdMob initialization warning: ${throwable.message}")
            }
        }
    }

    fun preloadAll(context: Context) {
        val appContext = context.applicationContext
        loadInterstitial(appContext)
        loadRewarded(appContext)
        loadRewardedInterstitial(appContext)
    }

    fun loadInterstitial(context: Context) {
        if (!_isSdkInitialized.value || interstitialAd != null || isLoadingInterstitial) return
        isLoadingInterstitial = true
        val appContext = context.applicationContext

        runCatching {
            InterstitialAd.load(
                appContext,
                AdMobConfig.INTERSTITIAL_AD_UNIT_ID,
                AdRequest.Builder().build(),
                object : InterstitialAdLoadCallback() {
                    override fun onAdLoaded(ad: InterstitialAd) {
                        isLoadingInterstitial = false
                        interstitialAd = ad
                        _isInterstitialReady.value = true
                    }

                    override fun onAdFailedToLoad(error: LoadAdError) {
                        isLoadingInterstitial = false
                        interstitialAd = null
                        _isInterstitialReady.value = false
                        Log.w(TAG, "Interstitial failed to load: ${error.message}")
                    }
                }
            )
        }.onFailure {
            isLoadingInterstitial = false
            Log.w(TAG, "Interstitial load exception: ${it.message}")
        }
    }

    fun showInterstitialIfReady(
        activity: Activity,
        onFinished: () -> Unit = {}
    ) {
        val ad = interstitialAd
        if (ad == null) {
            loadInterstitial(activity)
            onFinished()
            return
        }

        ad.fullScreenContentCallback = object : FullScreenContentCallback() {
            override fun onAdDismissedFullScreenContent() {
                interstitialAd = null
                _isInterstitialReady.value = false
                loadInterstitial(activity)
                onFinished()
            }

            override fun onAdFailedToShowFullScreenContent(error: AdError) {
                interstitialAd = null
                _isInterstitialReady.value = false
                loadInterstitial(activity)
                onFinished()
            }

            override fun onAdShowedFullScreenContent() {
                interstitialAd = null
                _isInterstitialReady.value = false
            }
        }
        ad.show(activity)
    }

    fun loadRewarded(context: Context) {
        if (!_isSdkInitialized.value || rewardedAd != null || isLoadingRewarded) return
        isLoadingRewarded = true
        val appContext = context.applicationContext

        runCatching {
            RewardedAd.load(
                appContext,
                AdMobConfig.REWARDED_AD_UNIT_ID,
                AdRequest.Builder().build(),
                object : RewardedAdLoadCallback() {
                    override fun onAdLoaded(ad: RewardedAd) {
                        isLoadingRewarded = false
                        rewardedAd = ad
                        _isRewardedReady.value = true
                    }

                    override fun onAdFailedToLoad(error: LoadAdError) {
                        isLoadingRewarded = false
                        rewardedAd = null
                        _isRewardedReady.value = false
                        Log.w(TAG, "Rewarded ad failed to load: ${error.message}")
                    }
                }
            )
        }.onFailure {
            isLoadingRewarded = false
            Log.w(TAG, "Rewarded load exception: ${it.message}")
        }
    }

    fun showRewardedAd(
        activity: Activity,
        onRewardEarned: () -> Unit,
        onUnavailable: () -> Unit
    ) {
        val ad = rewardedAd
        if (ad == null) {
            loadRewarded(activity)
            onUnavailable()
            return
        }

        var earned = false
        ad.fullScreenContentCallback = object : FullScreenContentCallback() {
            override fun onAdDismissedFullScreenContent() {
                rewardedAd = null
                _isRewardedReady.value = false
                loadRewarded(activity)
                if (earned) {
                    onRewardEarned()
                }
            }

            override fun onAdFailedToShowFullScreenContent(error: AdError) {
                rewardedAd = null
                _isRewardedReady.value = false
                loadRewarded(activity)
                onUnavailable()
            }

            override fun onAdShowedFullScreenContent() {
                rewardedAd = null
                _isRewardedReady.value = false
            }
        }
        ad.show(activity) {
            earned = true
        }
    }

    fun loadRewardedInterstitial(context: Context) {
        if (!_isSdkInitialized.value || rewardedInterstitialAd != null || isLoadingRewardedInterstitial) return
        isLoadingRewardedInterstitial = true
        val appContext = context.applicationContext

        runCatching {
            RewardedInterstitialAd.load(
                appContext,
                AdMobConfig.REWARDED_INTERSTITIAL_AD_UNIT_ID,
                AdRequest.Builder().build(),
                object : RewardedInterstitialAdLoadCallback() {
                    override fun onAdLoaded(ad: RewardedInterstitialAd) {
                        isLoadingRewardedInterstitial = false
                        rewardedInterstitialAd = ad
                        _isRewardedInterstitialReady.value = true
                    }

                    override fun onAdFailedToLoad(error: LoadAdError) {
                        isLoadingRewardedInterstitial = false
                        rewardedInterstitialAd = null
                        _isRewardedInterstitialReady.value = false
                        Log.w(TAG, "Rewarded interstitial failed to load: ${error.message}")
                    }
                }
            )
        }.onFailure {
            isLoadingRewardedInterstitial = false
            Log.w(TAG, "Rewarded interstitial load exception: ${it.message}")
        }
    }

    fun showRewardedInterstitialAd(
        activity: Activity,
        onRewardEarned: () -> Unit,
        onUnavailable: () -> Unit
    ) {
        val ad = rewardedInterstitialAd
        if (ad == null) {
            loadRewardedInterstitial(activity)
            onUnavailable()
            return
        }

        var earned = false
        ad.fullScreenContentCallback = object : FullScreenContentCallback() {
            override fun onAdDismissedFullScreenContent() {
                rewardedInterstitialAd = null
                _isRewardedInterstitialReady.value = false
                loadRewardedInterstitial(activity)
                if (earned) {
                    onRewardEarned()
                }
            }

            override fun onAdFailedToShowFullScreenContent(error: AdError) {
                rewardedInterstitialAd = null
                _isRewardedInterstitialReady.value = false
                loadRewardedInterstitial(activity)
                onUnavailable()
            }

            override fun onAdShowedFullScreenContent() {
                rewardedInterstitialAd = null
                _isRewardedInterstitialReady.value = false
            }
        }
        ad.show(activity) {
            earned = true
        }
    }
}
