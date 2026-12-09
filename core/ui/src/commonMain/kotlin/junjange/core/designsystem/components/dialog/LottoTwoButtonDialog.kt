package junjange.core.designsystem.components.dialog

import androidx.compose.runtime.Composable

/**
 * 확인/취소 두 갈래 알림 창. 화면에 들어오면 뜨고, 빠지면 닫힌다.
 *
 * 알림 창은 OS 것을 쓴다(템플릿 docs/DESIGN.md 1장 '이동과 틀'). iOS는 UIAlertController,
 * Android는 Material 3 AlertDialog다. 예전에는 Compose로 그린 자체 대화상자를 두 OS에 똑같이 띄워서
 * iOS에서 시스템 알림 창과 모양과 버튼 순서가 달랐다.
 *
 * @param destructive 되돌릴 수 없는 동작(삭제, 나가기)이면 true. iOS는 확인 버튼을 빨간 글자로,
 *   Android는 error 색으로 그린다. 두 OS가 이런 동작에 쓰는 표시다.
 */
@Composable
fun LottoTwoButtonDialog(
    title: String,
    content: String,
    confirmText: String,
    cancelText: String,
    onConfirm: () -> Unit,
    onCancel: () -> Unit,
    destructive: Boolean = false,
) {
    PlatformAlertDialog(
        title = title,
        message = content,
        confirmText = confirmText,
        cancelText = cancelText,
        destructive = destructive,
        onConfirm = onConfirm,
        onCancel = onCancel,
    )
}

@Composable
internal expect fun PlatformAlertDialog(
    title: String,
    message: String,
    confirmText: String,
    cancelText: String,
    destructive: Boolean,
    onConfirm: () -> Unit,
    onCancel: () -> Unit,
)
