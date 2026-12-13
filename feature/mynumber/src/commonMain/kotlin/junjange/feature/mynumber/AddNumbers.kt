package junjange.feature.mynumber

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.RectangleShape
import androidx.compose.ui.graphics.painter.Painter
import androidx.compose.ui.unit.dp
import junjange.core.designsystem.components.PressEffect
import junjange.core.designsystem.components.pressable
import junjange.core.designsystem.theme.LottoShapeTokens
import junjange.core.designsystem.theme.LottoSpacing
import junjange.core.designsystem.theme.keepWords
import junjange.core.ui.resources.baseline_edit_24
import junjange.core.ui.resources.ic_chevron_right
import junjange.core.ui.resources.ic_photo
import junjange.core.ui.resources.ic_plus
import junjange.feature.mynumber.resources.Res
import junjange.feature.mynumber.resources.add_numbers
import junjange.feature.mynumber.resources.add_sheet_description
import junjange.feature.mynumber.resources.pick_directly
import junjange.feature.mynumber.resources.pick_directly_description
import junjange.feature.mynumber.resources.pick_from_photo
import junjange.feature.mynumber.resources.pick_from_photo_description
import kotlinx.coroutines.launch
import org.jetbrains.compose.resources.painterResource
import org.jetbrains.compose.resources.stringResource
import junjange.core.ui.resources.Res as UiRes

/** 목록 줄 왼쪽 아이콘 자리. 동그라미·둥근 사각형 모두 같은 크기를 쓴다. */
private val AssetSize = 40.dp

/** 아이콘 자리 안의 아이콘 크기. */
private val AssetIconSize = 22.dp

/** 시트 위쪽 모서리. 아래는 화면 끝에 붙는다. */
private val SheetCorner = 24.dp

/** 아이콘 자리를 채우는 옅은 브랜드 색의 진하기. */
private const val TINT_ALPHA = 0.12f

/**
 * 목록 맨 위의 '번호 담기' 줄.
 *
 * 예전에는 오른쪽 아래 떠 있는 버튼(FAB) 하나에 담기 두 가지와 삭제가 섞여 있었고, 그 버튼이
 * 마지막 카드를 가렸다. 담기는 목록의 첫 줄로, 지우기는 제목 옆 '편집'으로 나눈다.
 */
@Composable
internal fun AddNumbersRow(
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Surface(
        modifier =
            modifier
                .fillMaxWidth()
                .padding(horizontal = LottoSpacing.screenHorizontal, vertical = LottoSpacing.sm)
                .pressable(onClick = onClick, effect = PressEffect.Shrink, shape = LottoShapeTokens.card),
        shape = LottoShapeTokens.card,
        // 이 앱의 surface는 회색 바탕이다. 카드는 다른 회차 카드와 같은 흰 면을 쓴다.
        color = MaterialTheme.colorScheme.surfaceContainerLowest,
    ) {
        ListRow(
            asset = {
                Box(
                    modifier =
                        Modifier
                            .size(AssetSize)
                            .background(MaterialTheme.colorScheme.primary.copy(alpha = TINT_ALPHA), CircleShape),
                    contentAlignment = Alignment.Center,
                ) {
                    Icon(
                        painter = painterResource(UiRes.drawable.ic_plus),
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.primary,
                        modifier = Modifier.size(AssetIconSize),
                    )
                }
            },
            title = stringResource(Res.string.add_numbers),
            titleColor = MaterialTheme.colorScheme.primary,
        )
    }
}

/**
 * 담는 방법을 고르는 시트. 화면 아래에 붙어 올라오고 위에 제목과 설명, 그 아래 고를 줄이 놓인다.
 * 닫기 버튼은 두지 않는다. 어두운 바깥을 누르거나 아래로 밀어 닫는다.
 *
 * 두 OS가 같은 시트를 쓴다. 시트는 창 전체를 덮는 레이어에 떠서 iOS SwiftUI 탭 바까지 함께 어두워진다.
 *
 * 줄을 고르면 시트가 내려가는 애니메이션이 끝난 뒤에 동작을 실행한다. 바로 실행하면
 * 다음 화면(번호 고르기/사진 선택기)이 내려가는 시트와 겹쳐 올라와 두 겹이 함께 움직인다.
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
internal fun AddNumbersSheet(
    title: String,
    onDismiss: () -> Unit,
    onPickDirectly: () -> Unit,
    onPickFromPhoto: () -> Unit,
) {
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    val scope = rememberCoroutineScope()

    fun select(action: () -> Unit) {
        scope.launch {
            sheetState.hide()
            onDismiss()
            action()
        }
    }

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState,
        shape = RoundedCornerShape(topStart = SheetCorner, topEnd = SheetCorner),
        // surface는 회색 바탕이라 시트는 흰 면(다크 모드에서는 바탕보다 한 단 밝은 면)을 쓴다.
        containerColor = MaterialTheme.colorScheme.surfaceContainerLow,
        dragHandle = null,
        // 기본값(safeDrawing)은 iOS 탭 화면에서 탭 바 높이까지 담고 있어 시트 아래가 크게 비었다.
        // 시트는 탭 바를 덮으므로 홈 인디케이터·내비게이션 바만 비운다.
        contentWindowInsets = { WindowInsets.navigationBars },
    ) {
        // 하단 안전 영역은 위 contentWindowInsets가 비운다. 여기서 또 비우면 두 번 빈다.
        // 줄마다 위아래 여백(12)이 있어 마지막 줄 아래는 조금만 더 둔다.
        Column(modifier = Modifier.padding(top = LottoSpacing.xl, bottom = LottoSpacing.sm)) {
            Column(modifier = Modifier.padding(horizontal = LottoSpacing.xl)) {
                Text(
                    text = title,
                    style = MaterialTheme.typography.titleLarge,
                    color = MaterialTheme.colorScheme.onSurface,
                )
                Spacer(modifier = Modifier.height(LottoSpacing.xs))
                Text(
                    text = stringResource(Res.string.add_sheet_description).keepWords(),
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
            Spacer(modifier = Modifier.height(LottoSpacing.base))
            SheetOption(
                icon = painterResource(UiRes.drawable.baseline_edit_24),
                title = stringResource(Res.string.pick_directly),
                description = stringResource(Res.string.pick_directly_description),
                onClick = { select(onPickDirectly) },
            )
            SheetOption(
                icon = painterResource(UiRes.drawable.ic_photo),
                title = stringResource(Res.string.pick_from_photo),
                description = stringResource(Res.string.pick_from_photo_description),
                onClick = { select(onPickFromPhoto) },
            )
        }
    }
}

/** 시트 안의 한 줄. 눌러도 바로 다른 화면이 뜨므로 누름 효과는 옅은 면 하나로 충분하다. */
@Composable
private fun SheetOption(
    icon: Painter,
    title: String,
    description: String,
    onClick: () -> Unit,
) {
    ListRow(
        modifier = Modifier.pressable(onClick = onClick, effect = PressEffect.Highlight, shape = RectangleShape),
        horizontalPadding = LottoSpacing.xl,
        asset = {
            Box(
                modifier =
                    Modifier
                        .size(AssetSize)
                        .background(MaterialTheme.colorScheme.surfaceContainerHigh, LottoShapeTokens.button),
                contentAlignment = Alignment.Center,
            ) {
                Icon(
                    painter = icon,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.size(AssetIconSize),
                )
            }
        },
        title = title,
        description = description,
    )
}

/** 왼쪽 아이콘 자리 + 제목(과 설명) + 오른쪽 화살표. */
@Composable
private fun ListRow(
    asset: @Composable () -> Unit,
    title: String,
    modifier: Modifier = Modifier,
    description: String? = null,
    titleColor: androidx.compose.ui.graphics.Color = MaterialTheme.colorScheme.onSurface,
    horizontalPadding: androidx.compose.ui.unit.Dp = LottoSpacing.lg,
) {
    Row(
        modifier = modifier.fillMaxWidth().padding(horizontal = horizontalPadding, vertical = LottoSpacing.md),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(LottoSpacing.md),
    ) {
        asset()
        Column(modifier = Modifier.weight(1f)) {
            Text(text = title, style = MaterialTheme.typography.titleMedium, color = titleColor)
            description?.let {
                Text(
                    text = it,
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
        }
        Icon(
            painter = painterResource(UiRes.drawable.ic_chevron_right),
            contentDescription = null,
            tint = MaterialTheme.colorScheme.outline,
            modifier = Modifier.size(20.dp),
        )
    }
}
