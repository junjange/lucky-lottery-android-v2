package junjange.feature.home

import androidx.compose.runtime.Composable

/**
 * QR 스캔 → (전면광고) → 스캔된 URL 열기 플로우의 런처.
 * 플랫폼이 지원하지 않으면 null을 반환한다.
 * Android는 Activity 기반 플로우(LottoNavHost → MainActivity)를 사용하므로 null.
 *
 * 스캔을 취소하면 아무것도 하지 않는다(광고도 띄우지 않는다). 복권 QR이 아니면 광고 없이 안내만 한다.
 */
@Composable
expect fun rememberQrScanAndOpen(): (() -> Unit)?
