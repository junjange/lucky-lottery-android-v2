package com.junjange.lotto3

import android.content.ActivityNotFoundException
import android.content.Intent
import android.content.pm.ActivityInfo
import android.net.Uri
import android.os.Bundle
import android.widget.Toast
import androidx.activity.compose.setContent
import androidx.activity.result.ActivityResultLauncher
import androidx.activity.result.contract.ActivityResultContracts
import androidx.core.splashscreen.SplashScreen.Companion.installSplashScreen
import com.google.android.gms.ads.AdError
import com.google.android.gms.ads.AdRequest
import com.google.android.gms.ads.FullScreenContentCallback
import com.google.android.gms.ads.LoadAdError
import com.google.android.gms.ads.interstitial.InterstitialAd
import com.google.android.gms.ads.interstitial.InterstitialAdLoadCallback
import com.google.zxing.integration.android.IntentIntegrator
import junjange.core.designsystem.theme.LottoTheme
import junjange.core.ui.base.BaseActivity
import junjange.core.ui.platform.StoreScreenshotMode
import junjange.feature.home.lotteryQrUrlOrNull
import junjange.shared.navigation.LotteryNavHost

class MainActivity : BaseActivity() {
    private val scanLauncher: ActivityResultLauncher<Intent> =
        registerForActivityResult(ActivityResultContracts.StartActivityForResult()) { result ->
            onScanResult(result.resultCode, result.data)
        }

    private var mInterstitialAd: InterstitialAd? = null

    override fun onCreate(savedInstanceState: Bundle?) {
        // 시스템 스플래시를 설치하고 바로 넘어간다. 기다릴 로딩이 없다(당첨번호는 홈의 스켈레톤이 받는다).
        installSplashScreen()
        lockPortraitOnPhones()
        super.onCreate(savedInstanceState)
        // 스토어 스크린샷용(디버그 빌드만): adb shell am start ... --ez store_screenshots true
        if (BuildConfig.DEBUG && intent.getBooleanExtra("store_screenshots", false)) {
            StoreScreenshotMode.enabled = true
        }
        setupInterstitialAd()

        setContent {
            LottoTheme {
                LotteryNavHost(
                    onLaunchQrScanner = ::initiateScan,
                    showsDeveloperTools = BuildConfig.DEBUG && !StoreScreenshotMode.enabled,
                )
            }
        }
    }

    /**
     * 휴대폰에서만 세로로 고정한다. 매니페스트에 방향을 적으면 태블릿 / 폴더블에서도 묶이고(Android 16부터는 OS가
     * 무시한다), Play가 큰 화면 제한으로 경고한다. 가장 짧은 변이 600dp 이상인 기기는 돌려 쓸 수 있게 둔다.
     */
    private fun lockPortraitOnPhones() {
        if (resources.configuration.smallestScreenWidthDp < LARGE_SCREEN_MIN_WIDTH_DP) {
            requestedOrientation = ActivityInfo.SCREEN_ORIENTATION_PORTRAIT
        }
    }

    private fun initiateScan() {
        val integrator = IntentIntegrator(this)
        integrator.setDesiredBarcodeFormats(IntentIntegrator.QR_CODE)
        integrator.setPrompt(getString(R.string.qr_scanner_hint))
        integrator.setCameraId(0)
        integrator.setBeepEnabled(true)
        integrator.setBarcodeImageEnabled(false)
        // 열 때의 방향으로 묶는다. 휴대폰은 앱이 세로라 세로로 열리고, 큰 화면은 지금 방향 그대로 쓴다.
        // 매니페스트에 방향을 적지 않아도 휴대폰에서 스캔 중에 화면이 돌지 않는다.
        integrator.setOrientationLocked(true)
        scanLauncher.launch(integrator.createScanIntent())
    }

    private fun onScanResult(
        resultCode: Int,
        data: Intent?,
    ) {
        // 스캔을 취소해도 parseActivityResult는 null이 아니라 contents만 null인 결과를 준다.
        // 예전에는 이때도 전면광고를 띄웠다(사용자가 기대하지 않은 광고 노출).
        val contents = IntentIntegrator.parseActivityResult(resultCode, data)?.contents ?: return
        val url = lotteryQrUrlOrNull(contents)
        if (url == null) {
            Toast.makeText(this, R.string.qr_not_lottery, Toast.LENGTH_SHORT).show()
            return
        }
        showInterstitialThen { openUrl(url) }
    }

    /**
     * 전면광고를 띄우고, 닫히거나 띄우지 못하면 [next]를 한다. 광고가 준비되지 않았으면 바로 [next].
     * 예전에는 광고가 없거나 표시에 실패하면 스캔 결과를 버려서 아무 일도 일어나지 않았다.
     */
    private fun showInterstitialThen(next: () -> Unit) {
        val ad = mInterstitialAd
        if (ad == null) {
            next()
            return
        }
        mInterstitialAd = null
        ad.fullScreenContentCallback =
            object : FullScreenContentCallback() {
                override fun onAdDismissedFullScreenContent() {
                    setupInterstitialAd()
                    next()
                }

                override fun onAdFailedToShowFullScreenContent(adError: AdError) {
                    setupInterstitialAd()
                    next()
                }
            }
        ad.show(this)
    }

    private fun openUrl(url: String) {
        try {
            startActivity(Intent(Intent.ACTION_VIEW, Uri.parse(url)))
        } catch (e: ActivityNotFoundException) {
            // 브라우저가 하나도 없는 기기
            Toast.makeText(this, R.string.qr_no_browser, Toast.LENGTH_SHORT).show()
        }
    }

    private fun setupInterstitialAd() {
        val adRequest = AdRequest.Builder().build()

        val adUnitId =
            if (BuildConfig.DEBUG) {
                "ca-app-pub-3940256099942544/1033173712"
            } else {
                BuildConfig.FULL_SCREEN_AD_UNIT_ID
            }

        InterstitialAd.load(
            this,
            adUnitId,
            adRequest,
            object : InterstitialAdLoadCallback() {
                override fun onAdFailedToLoad(adError: LoadAdError) {
                    mInterstitialAd = null
                }

                override fun onAdLoaded(interstitialAd: InterstitialAd) {
                    mInterstitialAd = interstitialAd
                }
            },
        )
    }

    private companion object {
        const val LARGE_SCREEN_MIN_WIDTH_DP = 600
    }
}
