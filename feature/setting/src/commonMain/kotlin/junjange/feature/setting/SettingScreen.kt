package junjange.feature.setting

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowRight
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.ListItem
import androidx.compose.material3.ListItemDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.RectangleShape
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.role
import androidx.compose.ui.semantics.selected
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import junjange.core.designsystem.components.LottoToastHost
import junjange.core.designsystem.components.PressEffect
import junjange.core.designsystem.components.dialog.LottoTwoButtonDialog
import junjange.core.designsystem.components.pressable
import junjange.core.designsystem.components.showToast
import junjange.core.designsystem.theme.LottoShapeTokens
import junjange.core.designsystem.theme.LottoSpacing
import junjange.core.domain.model.ThemeMode
import junjange.core.ui.component.LocalTabBarSpace
import junjange.core.ui.component.LottoLargeTitle
import junjange.core.ui.component.StatusBarFade
import junjange.feature.setting.resources.Res
import junjange.feature.setting.resources.dummy_data_cancel
import junjange.feature.setting.resources.dummy_data_confirm
import junjange.feature.setting.resources.dummy_data_confirm_message
import junjange.feature.setting.resources.dummy_data_confirm_title
import junjange.feature.setting.resources.dummy_data_failed
import junjange.feature.setting.resources.dummy_data_insert
import junjange.feature.setting.resources.dummy_data_inserted
import junjange.feature.setting.resources.privacy_policy
import junjange.feature.setting.resources.review_app
import junjange.feature.setting.resources.setting
import junjange.feature.setting.resources.setting_opens_externally
import junjange.feature.setting.resources.setting_section_developer
import junjange.feature.setting.resources.setting_section_display
import junjange.feature.setting.resources.setting_section_info
import junjange.feature.setting.resources.setting_section_notification
import junjange.feature.setting.resources.theme_mode
import junjange.feature.setting.resources.theme_mode_dark
import junjange.feature.setting.resources.theme_mode_light
import junjange.feature.setting.resources.theme_mode_selected
import junjange.feature.setting.resources.theme_mode_system
import junjange.feature.setting.resources.version_info
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.launch
import org.jetbrains.compose.resources.StringResource
import org.jetbrains.compose.resources.stringResource

/** 개인정보처리방침 주소. App Store/Play 모두 앱 안에 이 링크를 요구한다. 화면 코드에 흩어져 있으면 바뀔 때 찾기 어려워 한곳에 둔다. */
private const val PRIVACY_POLICY_URL = "https://fre2-dom.tistory.com/7"

/**
 * 설정.
 *
 * 예전에는 커스텀 `LottoButtonBar`/`LottoTextBar`를 8dp 간격으로 평평하게 늘어놓았다.
 * 두 컴포넌트의 세로 패딩이 12dp와 8dp로 달라 행 높이가 46dp와 38dp로 어긋났고,
 * 둘 다 48dp 최소 터치 크기에 못 미쳤다. M3 `ListItem`은 56dp를 기본으로 준다.
 *
 * 성격이 다른 항목을 섞어 두면 훑어볼 수가 없어서 두 묶음으로 나눴다.
 * 알림(동작을 바꾸는 것) / 정보(읽거나 앱 밖에서 여는 것).
 *
 * @param notificationSection 알림 스위치 두 줄. 알림 권한 요청이 플랫폼마다 달라 이 모듈이 직접
 *   그리지 못하고 셸이 넣어 준다. 예전에는 이걸 위해 화면을 하나 더 열었다.
 */
@Composable
fun SettingScreen(
    viewModel: SettingViewModel,
    notificationSection: @Composable () -> Unit,
    onOpenUrl: (String) -> Unit = {},
    onOpenReview: () -> Unit = {},
    versionName: String = "",
    showsDeveloperTools: Boolean = false,
) {
    val snackbarHostState = remember { SnackbarHostState() }
    var isDummyDialogShowing by remember { mutableStateOf(false) }
    var isThemeSheetShowing by remember { mutableStateOf(false) }
    val themeMode by viewModel.themeMode.collectAsState()
    val insertedMessage = stringResource(Res.string.dummy_data_inserted)
    val failedMessage = stringResource(Res.string.dummy_data_failed)

    LaunchedEffect(viewModel.effect) {
        viewModel.effect.collectLatest { effect ->
            when (effect) {
                is SettingEffect.NavigateToPrivacyPolicy -> {
                    onOpenUrl(PRIVACY_POLICY_URL)
                }

                is SettingEffect.NavigateToReview -> {
                    onOpenReview()
                }

                is SettingEffect.DummyDataInserted -> {
                    snackbarHostState.showToast(
                        if (effect.success) insertedMessage else failedMessage,
                        isError = !effect.success,
                    )
                }
            }
        }
    }

    if (isDummyDialogShowing) {
        LottoTwoButtonDialog(
            title = stringResource(Res.string.dummy_data_confirm_title),
            content = stringResource(Res.string.dummy_data_confirm_message),
            confirmText = stringResource(Res.string.dummy_data_confirm),
            cancelText = stringResource(Res.string.dummy_data_cancel),
            onConfirm = {
                isDummyDialogShowing = false
                viewModel.onClickedInsertDummyData()
            },
            onCancel = { isDummyDialogShowing = false },
            destructive = true,
        )
    }

    if (isThemeSheetShowing) {
        ThemeModeSheet(
            current = themeMode,
            onDismiss = { isThemeSheetShowing = false },
            onPick = viewModel::onPickedThemeMode,
        )
    }

    Scaffold(
        contentWindowInsets = WindowInsets(0, 0, 0, 0),
        snackbarHost = {
            LottoToastHost(
                hostState = snackbarHostState,
                modifier = Modifier.padding(bottom = LocalTabBarSpace.current),
            )
        },
    ) { innerPadding ->
        Box(modifier = Modifier.fillMaxSize().padding(innerPadding)) {
            Column(
                modifier =
                    Modifier
                        .fillMaxSize()
                        .verticalScroll(rememberScrollState()),
            ) {
                // 탭 루트라 큰 제목을 쓴다. 목록과 함께 스크롤되어 올라간다.
                LottoLargeTitle(title = stringResource(Res.string.setting))

                SettingSection(title = stringResource(Res.string.setting_section_notification)) {
                    notificationSection()
                }

                SettingSection(title = stringResource(Res.string.setting_section_display)) {
                    ListItem(
                        modifier =
                            Modifier.pressable(
                                onClick = { isThemeSheetShowing = true },
                                effect = PressEffect.Highlight,
                                shape = RectangleShape,
                            ),
                        colors = ListItemDefaults.colors(containerColor = Color.Transparent),
                        headlineContent = { Text(text = stringResource(Res.string.theme_mode)) },
                        // 지금 고른 값을 화살표 앞에 보인다. 눌러야 바꿀 수 있다는 것은 화살표가 알린다.
                        trailingContent = {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Text(
                                    text = stringResource(themeMode.label),
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                )
                                Icon(
                                    imageVector = Icons.AutoMirrored.Filled.KeyboardArrowRight,
                                    contentDescription = null,
                                    tint = MaterialTheme.colorScheme.outline,
                                )
                            }
                        },
                    )
                }

                SettingSection(title = stringResource(Res.string.setting_section_info)) {
                    // 지금 쓰는 앱이 몇 버전인지가 방침보다 먼저 궁금해지는 정보라 위에 둔다.
                    ListItem(
                        colors = ListItemDefaults.colors(containerColor = Color.Transparent),
                        headlineContent = { Text(text = stringResource(Res.string.version_info)) },
                        // 누를 수 없는 항목이라 화살표를 두지 않는다. 값만 오른쪽에 보인다.
                        trailingContent = {
                            Text(
                                text = versionName,
                                style = MaterialTheme.typography.bodyMedium,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                            )
                        },
                    )
                    SettingExternalLinkItem(
                        text = stringResource(Res.string.privacy_policy),
                        onClick = { viewModel.onClickedPrivacyPolicy() },
                    )
                    // 리뷰도 앱 밖으로 나가는 것이라 '정보'와 같은 묶음에 둔다.
                    SettingExternalLinkItem(
                        text = stringResource(Res.string.review_app),
                        onClick = { viewModel.onClickedReview() },
                    )
                }

                // 개발용 도구는 디버그 빌드에서만 보인다(스토어 스크린샷용 예시 데이터).
                if (showsDeveloperTools) {
                    SettingSection(title = stringResource(Res.string.setting_section_developer)) {
                        ListItem(
                            modifier =
                                Modifier.pressable(
                                    onClick = { isDummyDialogShowing = true },
                                    effect = PressEffect.Highlight,
                                    shape = RectangleShape,
                                ),
                            colors = ListItemDefaults.colors(containerColor = Color.Transparent),
                            headlineContent = { Text(text = stringResource(Res.string.dummy_data_insert)) },
                        )
                    }
                }

                Spacer(modifier = Modifier.height(LottoSpacing.xl + LocalTabBarSpace.current))
            }
            StatusBarFade(modifier = Modifier.align(Alignment.TopCenter))
        }
    }
}

/**
 * 설정 묶음 하나. 굵은 묶음 제목 아래 흰 카드에 줄들을 담는다. 묶음 사이의 회색 틈이 경계가 된다.
 *
 * 예전에는 회색 바탕에 줄이 바로 놓이고 묶음 이름이 작은 회색 글씨라, 어디서 묶음이 나뉘는지 잘 보이지 않았다.
 * 홈·내 번호와 같은 '회색 바탕 + 흰 카드'로 맞춘다. 제목 색은 브랜드 초록을 쓰지 않는다. 이 앱에서 초록은
 * '고른 것 / 주요 동작'의 신호다.
 */
@Composable
private fun SettingSection(
    title: String,
    content: @Composable ColumnScope.() -> Unit,
) {
    Column {
        Text(
            modifier =
                Modifier.padding(
                    // 카드 안 줄 글자와 같은 선에 둔다(카드 여백 + ListItem 안쪽 16).
                    start = LottoSpacing.screenHorizontal + LottoSpacing.base,
                    end = LottoSpacing.screenHorizontal,
                    top = LottoSpacing.lg,
                    bottom = LottoSpacing.sm,
                ),
            text = title,
            style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
            color = MaterialTheme.colorScheme.onSurface,
        )
        Surface(
            modifier = Modifier.fillMaxWidth().padding(horizontal = LottoSpacing.screenHorizontal),
            shape = LottoShapeTokens.card,
            color = MaterialTheme.colorScheme.surfaceContainerLowest,
        ) {
            Column(modifier = Modifier.padding(vertical = LottoSpacing.xs), content = content)
        }
    }
}

/**
 * 눌러서 앱 밖으로 나가는 항목.
 *
 * 화살표는 원래 앱 안에서 다음 화면이 열린다는 뜻이라 새 창 아이콘도 후보였지만, 목록에서
 * 오른쪽 끝의 화살표는 '누를 수 있는 줄'이라는 신호로 더 먼저 읽힌다. 앱 밖으로 나간다는 것은
 * 대체 텍스트로만 알린다.
 */
@Composable
private fun SettingExternalLinkItem(
    text: String,
    onClick: () -> Unit,
) {
    ListItem(
        // 카드가 둥근 모서리를 잘라 주므로 줄은 모서리 없는 면으로 누름을 보인다.
        modifier = Modifier.pressable(onClick = onClick, effect = PressEffect.Highlight, shape = RectangleShape),
        colors = ListItemDefaults.colors(containerColor = Color.Transparent),
        headlineContent = { Text(text = text) },
        trailingContent = {
            Icon(
                imageVector = Icons.AutoMirrored.Filled.KeyboardArrowRight,
                contentDescription = stringResource(Res.string.setting_opens_externally),
                tint = MaterialTheme.colorScheme.outline,
            )
        },
    )
}

/** 화면 테마 이름. 설정 줄과 시트가 같이 쓴다. */
private val ThemeMode.label: StringResource
    get() =
        when (this) {
            ThemeMode.System -> Res.string.theme_mode_system
            ThemeMode.Light -> Res.string.theme_mode_light
            ThemeMode.Dark -> Res.string.theme_mode_dark
        }

private val SheetCorner = 24.dp
private val ThemeOptionHeight = 56.dp

/**
 * 화면 테마를 고르는 시트. 번호 담기 시트와 같은 결(아래에 붙음, 제목, 닫기 버튼 없이 바깥·드래그로 닫음)에
 * 세 줄을 두고, 지금 값에 체크를 단다. 고르면 바로 화면이 바뀌고 시트가 내려간다.
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun ThemeModeSheet(
    current: ThemeMode,
    onDismiss: () -> Unit,
    onPick: (ThemeMode) -> Unit,
) {
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    val scope = rememberCoroutineScope()
    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState,
        shape = RoundedCornerShape(topStart = SheetCorner, topEnd = SheetCorner),
        containerColor = MaterialTheme.colorScheme.surfaceContainerLow,
        dragHandle = null,
        // 시트는 탭 바를 덮으므로 홈 인디케이터·내비게이션 바만 비운다(번호 담기 시트와 같은 이유).
        contentWindowInsets = { WindowInsets.navigationBars },
    ) {
        Column(modifier = Modifier.padding(top = LottoSpacing.xl, bottom = LottoSpacing.sm)) {
            Text(
                modifier = Modifier.padding(horizontal = LottoSpacing.xl),
                text = stringResource(Res.string.theme_mode),
                style = MaterialTheme.typography.titleLarge,
                color = MaterialTheme.colorScheme.onSurface,
            )
            Spacer(modifier = Modifier.height(LottoSpacing.sm))
            ThemeMode.entries.forEach { mode ->
                val selected = mode == current
                Row(
                    modifier =
                        Modifier
                            .fillMaxWidth()
                            .height(ThemeOptionHeight)
                            .pressable(
                                onClick = {
                                    onPick(mode)
                                    scope.launch {
                                        sheetState.hide()
                                        onDismiss()
                                    }
                                },
                                effect = PressEffect.Highlight,
                                shape = RectangleShape,
                            ).semantics {
                                role = Role.RadioButton
                                this.selected = selected
                            }.padding(horizontal = LottoSpacing.xl),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Text(
                        modifier = Modifier.weight(1f),
                        text = stringResource(mode.label),
                        style = MaterialTheme.typography.titleMedium,
                        color = MaterialTheme.colorScheme.onSurface,
                    )
                    if (selected) {
                        Icon(
                            imageVector = Icons.Rounded.Check,
                            contentDescription = stringResource(Res.string.theme_mode_selected),
                            tint = MaterialTheme.colorScheme.primary,
                        )
                    }
                }
            }
        }
    }
}
