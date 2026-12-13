package junjange.feature.mynumber

import androidx.compose.runtime.Composable
import junjange.core.domain.model.LotteryGetContent
import junjange.core.domain.model.LottoPick
import junjange.core.domain.model.PensionLotteryGetContent
import junjange.core.domain.model.PensionPick
import junjange.core.domain.model.Rank
import junjange.feature.mynumber.resources.Res
import junjange.feature.mynumber.resources.rank_bonus
import junjange.feature.mynumber.resources.rank_fifth
import junjange.feature.mynumber.resources.rank_first
import junjange.feature.mynumber.resources.rank_fourth
import junjange.feature.mynumber.resources.rank_none
import junjange.feature.mynumber.resources.rank_second
import junjange.feature.mynumber.resources.rank_seventh
import junjange.feature.mynumber.resources.rank_sixth
import junjange.feature.mynumber.resources.rank_third
import junjange.feature.mynumber.resources.rank_unannounced
import org.jetbrains.compose.resources.stringResource

sealed interface MyNumberContract {
    enum class PageLoadState {
        Idle,
        Loading,
        Error,
    }

    data class PagedContent<T>(
        val items: List<T> = emptyList(),
        val loadState: PageLoadState = PageLoadState.Loading,
        val endReached: Boolean = false,
        val isRefreshing: Boolean = false,
    )

    data class State(
        val isLoading: Boolean = false,
        val isDeleteLotteryDialogShowing: Boolean = false,
        val lottery: PagedContent<LotteryGetContent> = PagedContent(),
        val pensionLottery: PagedContent<PensionLotteryGetContent> = PagedContent(),
    )

    data class UserRoundId(
        val round: Int,
        val id: Long,
    )

    sealed interface Event {
        data object PickedImage : Event

        data object RefreshLottery : Event

        data object RefreshPensionLottery : Event

        data object LoadMoreLottery : Event

        data object LoadMorePensionLottery : Event

        data class InsertLotteries(
            val lotteries: List<LottoPick>,
        ) : Event

        data class InsertPensionLotteries(
            val pensionLotteries: List<PensionPick>,
        ) : Event

        data class LottoTextOfImage(
            val imagePath: String,
        ) : Event

        data class PensionLottoTextOfImage(
            val imagePath: String,
        ) : Event

        data class ShowDialog(
            val isDialogShowing: Boolean,
        ) : Event

        data class DeleteLottery(
            val userRoundIds: List<UserRoundId>,
        ) : Event

        data class DeletePensionLottery(
            val userRoundIds: List<UserRoundId>,
        ) : Event

        data object DeleteAllLottery : Event

        data object DeleteAllPensionLottery : Event
    }

    sealed interface Effect {
        data object NavigateToGallery : Effect

        data class ShowMessage(
            val message: MyNumberMessage,
        ) : Effect
    }
}

/** 등수 이름. 추첨 전(null)이면 '미발표'. */
@Composable
fun Rank?.title(): String =
    stringResource(
        when (this) {
            Rank.FIRST -> Res.string.rank_first
            Rank.SECOND -> Res.string.rank_second
            Rank.THIRD -> Res.string.rank_third
            Rank.FOURTH -> Res.string.rank_fourth
            Rank.FIFTH -> Res.string.rank_fifth
            Rank.SIXTH -> Res.string.rank_sixth
            Rank.SEVENTH -> Res.string.rank_seventh
            Rank.BONUS -> Res.string.rank_bonus
            Rank.NONE -> Res.string.rank_none
            null -> Res.string.rank_unannounced
        },
    )
