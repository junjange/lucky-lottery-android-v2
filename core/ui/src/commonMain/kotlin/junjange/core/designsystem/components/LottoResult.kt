package junjange.core.designsystem.components

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Warning
import androidx.compose.material3.ButtonColors
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.painter.Painter
import androidx.compose.ui.graphics.vector.rememberVectorPainter
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import junjange.core.designsystem.theme.LottoShapeTokens
import junjange.core.designsystem.theme.LottoSpacing
import junjange.core.designsystem.theme.keepWords
import junjange.core.ui.resources.Res
import junjange.core.ui.resources.error_network_description
import junjange.core.ui.resources.error_network_title
import junjange.core.ui.resources.error_retry_button
import org.jetbrains.compose.resources.stringResource

/** 그림 자리. 흰 둥근 면 안에 아이콘 하나를 둔다. */
private val FigureSize = 84.dp
private val FigureIconSize = 40.dp
private val FigureShape = RoundedCornerShape(28.dp)

/** 버튼 높이와 최소 폭. 글자가 길어지면 늘어난다. */
private val ResultButtonHeight = 48.dp
private val ResultButtonMinWidth = 140.dp

/**
 * 비었거나 불러오지 못한 화면. 그림 → 제목 → 설명 → 버튼 순서로 가운데에 쌓는다.
 *
 * 예전에는 빈 화면과 오류 화면이 따로 있었고 둘 다 가운데 글자만 있었다. 무엇을 하면 되는지가
 * 글로만 적혀 있어 다음 동작을 찾아야 했다. 버튼을 함께 두어 그 자리에서 바로 할 수 있게 한다.
 *
 * @param figureTint 그림 아이콘 색. 빈 화면은 브랜드 색, 오류는 회색처럼 상황에 맞춘다.
 * @param buttonColors 버튼 색. 이 화면에서 할 일은 버튼 하나라 기본은 주 버튼(브랜드 초록)이다.
 */
@Composable
fun LottoResult(
    figure: Painter,
    title: String,
    description: String,
    modifier: Modifier = Modifier,
    figureTint: Color = MaterialTheme.colorScheme.primary,
    buttonText: String? = null,
    onButtonClick: () -> Unit = {},
    buttonColors: ButtonColors = lottoButtonColors(),
) {
    // 스크롤할 수 있게 둔다. 당겨서 새로고침이 이 화면에서도 걸리고, 글자를 키워도 버튼이 화면 밖으로 잘리지 않는다.
    // 내용이 짧으면 화면 높이만큼 늘려 가운데에 둔다.
    BoxWithConstraints(modifier = modifier.fillMaxSize()) {
        val viewportHeight = maxHeight
        Column(
            modifier =
                Modifier
                    .fillMaxWidth()
                    .verticalScroll(rememberScrollState())
                    .heightIn(min = viewportHeight)
                    .padding(horizontal = LottoSpacing.screenHorizontal, vertical = LottoSpacing.xl),
            verticalArrangement = Arrangement.Center,
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            Box(
                modifier = Modifier.size(FigureSize).background(MaterialTheme.colorScheme.surfaceContainerLowest, FigureShape),
                contentAlignment = Alignment.Center,
            ) {
                Icon(painter = figure, contentDescription = null, tint = figureTint, modifier = Modifier.size(FigureIconSize))
            }
            Spacer(modifier = Modifier.height(LottoSpacing.lg))
            Text(
                text = title.keepWords(),
                style = MaterialTheme.typography.titleLarge,
                color = MaterialTheme.colorScheme.onSurface,
                textAlign = TextAlign.Center,
            )
            Spacer(modifier = Modifier.height(LottoSpacing.sm))
            Text(
                text = description.keepWords(),
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                textAlign = TextAlign.Center,
            )
            buttonText?.let {
                Spacer(modifier = Modifier.height(LottoSpacing.xl))
                LottoButton(
                    modifier = Modifier.height(ResultButtonHeight).widthIn(min = ResultButtonMinWidth),
                    onClick = onButtonClick,
                    shape = LottoShapeTokens.button,
                    colors = buttonColors,
                ) {
                    Text(text = it, style = MaterialTheme.typography.titleSmall)
                }
            }
        }
    }
}

/**
 * 당첨번호나 내 번호를 불러오지 못했을 때. 홈과 내 번호가 같은 문구와 모양을 쓴다.
 * 예전에는 내 번호 쪽 문구가 코드에 따로 적혀 있어 끝에 마침표가 붙는 등 홈과 달랐다.
 */
@Composable
fun ErrorRetryScreen(
    onRetry: () -> Unit,
    modifier: Modifier = Modifier,
) {
    LottoResult(
        modifier = modifier,
        figure = rememberVectorPainter(Icons.Rounded.Warning),
        figureTint = MaterialTheme.colorScheme.outline,
        title = stringResource(Res.string.error_network_title),
        description = stringResource(Res.string.error_network_description),
        buttonText = stringResource(Res.string.error_retry_button),
        onButtonClick = onRetry,
    )
}
