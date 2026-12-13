package junjange.feature.mynumber

import androidx.compose.runtime.Composable

/**
 * 복권 용지 사진을 선택해 파일 경로로 돌려주는 런처.
 * 두 플랫폼 모두 사진을 고른 뒤 번호 부분만 자르게 한다(용지의 다른 글자가 섞이지 않게).
 * Android: 갤러리 + canhub cropper, iOS: PHPicker + TOCropViewController(PhotoPickerBridge.swift).
 */
@Composable
expect fun rememberLotteryImagePicker(onImagePicked: (imagePath: String) -> Unit): () -> Unit
