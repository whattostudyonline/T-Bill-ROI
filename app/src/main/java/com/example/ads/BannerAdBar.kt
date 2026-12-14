package com.example.ads

import android.view.ViewGroup
import android.widget.FrameLayout
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalInspectionMode
import androidx.compose.ui.unit.dp
import androidx.compose.ui.viewinterop.AndroidView
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.google.android.gms.ads.AdListener
import com.google.android.gms.ads.AdRequest
import com.google.android.gms.ads.AdSize
import com.google.android.gms.ads.AdView
import com.google.android.gms.ads.LoadAdError

@Composable
fun BannerAdBar(
    modifier: Modifier = Modifier
) {
    val isInspection = LocalInspectionMode.current
    val isSdkInitialized by AdMobManager.isSdkInitialized.collectAsStateWithLifecycle()

    Box(
        modifier = modifier
            .fillMaxWidth()
            .background(MaterialTheme.colorScheme.surface)
    ) {
        HorizontalDivider(
            color = MaterialTheme.colorScheme.outlineVariant,
            thickness = 1.dp,
            modifier = Modifier.align(Alignment.TopCenter)
        )

        if (isInspection) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .heightIn(min = 52.dp)
                    .padding(vertical = 8.dp),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = "AdMob Adaptive Banner",
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        } else if (isSdkInitialized) {
            BoxWithConstraints(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(top = 1.dp),
                contentAlignment = Alignment.Center
            ) {
                val widthDp = maxWidth.value.toInt().coerceAtLeast(320)
                var adLoaded by remember { mutableStateOf(false) }
                var activeAdView by remember { mutableStateOf<AdView?>(null) }
                var lastConfiguredWidth by remember { mutableIntStateOf(0) }

                DisposableEffect(Unit) {
                    onDispose {
                        activeAdView?.pause()
                        activeAdView?.destroy()
                        activeAdView = null
                    }
                }

                AndroidView(
                    factory = { ctx ->
                        FrameLayout(ctx).apply {
                            layoutParams = ViewGroup.LayoutParams(
                                ViewGroup.LayoutParams.MATCH_PARENT,
                                ViewGroup.LayoutParams.WRAP_CONTENT
                            )
                        }
                    },
                    update = { container ->
                        if (lastConfiguredWidth != widthDp) {
                            lastConfiguredWidth = widthDp
                            runCatching {
                                activeAdView?.let { old ->
                                    container.removeView(old)
                                    old.pause()
                                    old.destroy()
                                }
                                val newAdView = AdView(container.context).apply {
                                    adUnitId = AdMobConfig.BANNER_AD_UNIT_ID
                                    layoutParams = FrameLayout.LayoutParams(
                                        FrameLayout.LayoutParams.MATCH_PARENT,
                                        FrameLayout.LayoutParams.WRAP_CONTENT
                                    )
                                    val adaptiveSize = AdSize.getCurrentOrientationAnchoredAdaptiveBannerAdSize(
                                        container.context,
                                        widthDp
                                    )
                                    setAdSize(adaptiveSize)
                                    adListener = object : AdListener() {
                                        override fun onAdLoaded() {
                                            adLoaded = true
                                        }

                                        override fun onAdFailedToLoad(error: LoadAdError) {
                                            adLoaded = false
                                        }
                                    }
                                    loadAd(AdRequest.Builder().build())
                                }
                                activeAdView = newAdView
                                container.addView(newAdView)
                            }
                        }
                    },
                    modifier = Modifier
                        .fillMaxWidth()
                        .heightIn(min = if (adLoaded) 50.dp else 0.dp)
                )
            }
        }
    }
}
