package junjange.core.ui.component

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.WindowInsetsSides
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.only
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.ExperimentalComposeUiApi
import androidx.compose.ui.Modifier
import androidx.compose.ui.backhandler.BackHandler
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.unit.dp
import junjange.core.designsystem.components.LottoButton
import junjange.core.designsystem.components.TopBarAction
import junjange.core.designsystem.components.TopBarNav
import junjange.core.designsystem.components.TopBarScaffold
import junjange.core.designsystem.components.dialog.LottoTwoButtonDialog
import junjange.core.designsystem.theme.LottoShapeTokens
import junjange.core.designsystem.theme.LottoSpacing
import junjange.core.ui.resources.Res
import junjange.core.ui.resources.entry_discard_cancel
import junjange.core.ui.resources.entry_discard_confirm
import junjange.core.ui.resources.entry_discard_message
import junjange.core.ui.resources.entry_discard_title
import org.jetbrains.compose.resources.stringResource

/** 하단 고정 버튼 높이. 화면 폭을 다 쓰는 주 동작이므로 목록 안 버튼보다 크게 둔다. */
private val CtaHeight = 56.dp

/**
 * 번호를 골라 담는 화면의 공통 틀.
 *
 * 예전에는 바텀시트에 입력 칸과 저장 버튼을 함께 넣었는데, 격자를 놓기에는 시트가 좁았다.
 * 시트가 화면을 거의 다 채우고, 그러면 저장 버튼이 스크롤 아래로 밀려 다 고른 뒤에
 * 화면을 내려야 저장할 수 있었다.
 *
 * 동작을 두 곳으로 나눈다. 하단 고정 버튼은 고른 번호를 목록에 **담는** 반복 동작이고,
 * 상단 오른쪽은 담은 것을 모두 **생성**하고 화면을 닫는 마지막 동작이다.
 * 예전에는 담기 버튼이 본문 흐름 안에 있어서 여섯 개를 채우는 순간 나타나며 아래 격자를
 * 밀어냈는데, 두 버튼을 다 화면 고정 자리로 빼면 무엇을 고르든 레이아웃이 움직이지 않는다.
 *
 * 하단 탭 바는 이 화면이 뜬 동안 셸이 내려주므로(Android는 상위 Scaffold,
 * iOS는 SwiftUI `TabView`) 아래에는 이 화면의 두 버튼만 남는다.
 *
 * 하단은 두 버튼이다. 왼쪽은 회색 보조 버튼 '자동', 오른쪽은 초록 주 버튼 '번호 추가'.
 * 보조 동작을 왼쪽에 옅게, 주 동작을 오른쪽에 채워 두는 하단 두 버튼 배치를 따른다.
 *
 * @param addLabel 하단 담기 버튼 문구.
 * @param autoLabel 하단 왼쪽 자동 버튼 문구. 다 고른 뒤에는 '다시 뽑기'가 된다.
 * @param confirmLabel 상단 오른쪽 생성 버튼 문구.
 * @param hasUnsaved 아직 저장하지 않은 번호가 있는지. 있으면 닫기·뒤로 가기에서 먼저 되묻는다.
 */
@OptIn(ExperimentalMaterial3Api::class, ExperimentalComposeUiApi::class)
@Composable
internal fun NumberEntryScaffold(
    title: String,
    addLabel: String,
    addEnabled: Boolean,
    autoLabel: String,
    autoEnabled: Boolean,
    confirmLabel: String,
    confirmEnabled: Boolean,
    hasUnsaved: Boolean,
    onClose: () -> Unit,
    onAdd: () -> Unit,
    onAuto: () -> Unit,
    onConfirm: () -> Unit,
    content: @Composable ColumnScope.() -> Unit,
) {
    var isDiscardDialogShowing by remember { mutableStateOf(false) }

    // 담은 것이 있는데 그냥 닫으면 아무 말 없이 사라진다. 저장은 '생성'을 눌러야 일어나므로
    // 닫기와 저장의 결과가 정반대인데, 그 차이를 알려주지 않으면 실수를 되돌릴 방법이 없다.
    fun requestClose() {
        if (hasUnsaved) isDiscardDialogShowing = true else onClose()
    }

    // 이 화면이 떠 있는 동안에는 시스템 뒤로 가기도 닫기와 같게 다룬다. 이 핸들러가 상위
    // 화면의 것보다 안쪽에 있으므로 여기서 먼저 소비된다.
    // iOS에서는 활성 핸들러가 있으면 왼쪽 엣지 스와이프가 여기로 들어온다.
    // CMP 1.10의 BackHandler는 NavigationEventHandler로 옮기라고 deprecated다. 그런데 그 API가 Android에서
    // 뒤로 가기를 받으려면 activity 1.12 이상이 필요하고, 지금은 1.10.1이다. 바꾸면 Android 뒤로 가기가
    // 이 핸들러에 오지 않을 수 있어 activity를 올릴 때 함께 옮긴다.
    @Suppress("DEPRECATION")
    BackHandler { requestClose() }

    if (isDiscardDialogShowing) {
        LottoTwoButtonDialog(
            title = stringResource(Res.string.entry_discard_title),
            content = stringResource(Res.string.entry_discard_message),
            confirmText = stringResource(Res.string.entry_discard_confirm),
            cancelText = stringResource(Res.string.entry_discard_cancel),
            onConfirm = {
                isDiscardDialogShowing = false
                onClose()
            },
            onCancel = { isDiscardDialogShowing = false },
            destructive = true,
        )
    }

    // 상단 바는 OS 것이다(iOS 시스템 내비게이션 바, Android Material 3). 닫기는 왼쪽, 생성은 오른쪽.
    TopBarScaffold(
        title = title,
        nav = TopBarNav.Close,
        onNav = { requestClose() },
        action = TopBarAction(label = confirmLabel, enabled = confirmEnabled, onClick = onConfirm),
    ) { top ->
        Scaffold(
            // 하단은 아래 Surface가 시스템 영역을 비운다.
            contentWindowInsets = WindowInsets(0, 0, 0, 0),
            bottomBar = {
                Surface(color = MaterialTheme.colorScheme.surface) {
                    Row(
                        modifier =
                            Modifier
                                .fillMaxWidth()
                                .windowInsetsPadding(WindowInsets.safeDrawing.only(WindowInsetsSides.Bottom))
                                .padding(
                                    horizontal = LottoSpacing.screenHorizontal,
                                    vertical = LottoSpacing.md,
                                ),
                        horizontalArrangement = Arrangement.spacedBy(LottoSpacing.sm),
                    ) {
                        LottoButton(
                            modifier = Modifier.weight(1f).height(CtaHeight),
                            onClick = onAuto,
                            enabled = autoEnabled,
                            shape = LottoShapeTokens.button,
                            colors =
                                ButtonDefaults.buttonColors(
                                    containerColor = MaterialTheme.colorScheme.surfaceContainerHigh,
                                    contentColor = MaterialTheme.colorScheme.onSurface,
                                ),
                        ) {
                            Text(text = autoLabel, style = MaterialTheme.typography.titleMedium)
                        }
                        LottoButton(
                            modifier = Modifier.weight(1f).height(CtaHeight),
                            onClick = onAdd,
                            enabled = addEnabled,
                            shape = LottoShapeTokens.button,
                        ) {
                            Text(text = addLabel, style = MaterialTheme.typography.titleMedium)
                        }
                    }
                }
            },
        ) { innerPadding ->
            Column(
                modifier =
                    Modifier
                        .fillMaxSize()
                        .padding(innerPadding)
                        .verticalScroll(rememberScrollState())
                        // 스크롤 안쪽에 둬야 iOS에서 내용이 바 밑으로 지나간다.
                        .padding(top = top)
                        .padding(horizontal = LottoSpacing.screenHorizontal),
                content = content,
            )
        }
    }
}

/**
 * 번호를 누를 때의 촉각 피드백.
 *
 * 격자를 눌러도 키보드처럼 아무 반응이 없으면 눌린 것인지 화면을 봐야 확인된다.
 * `VirtualKey`는 Android에서 키보드 탭, iOS에서 가벼운 임팩트로 매핑되어 두 OS 모두
 * 자기 플랫폼의 기본 감촉을 낸다.
 */
@Composable
internal fun rememberNumberTapFeedback(): (Boolean) -> Unit {
    val haptics = LocalHapticFeedback.current
    return remember(haptics) {
        { isGameComplete ->
            haptics.performHapticFeedback(
                if (isGameComplete) HapticFeedbackType.Confirm else HapticFeedbackType.VirtualKey,
            )
        }
    }
}
