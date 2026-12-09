package junjange.feature.mynumber

import junjange.core.domain.model.LotteryGetContent
import junjange.core.domain.model.PensionLotteryGetContent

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
            val lotteries: List<List<String>>,
        ) : Event

        data class InsertPensionLotteries(
            val pensionLotteries: List<List<String>>,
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

fun String?.toRankTitle(): String =
    when (this) {
        "FIRST" -> "1등"
        "SECOND" -> "2등"
        "THIRD" -> "3등"
        "FOURTH" -> "4등"
        "FIFTH" -> "5등"
        "SIXTH" -> "6등"
        "SEVENTH" -> "7등"
        "BONUS" -> "보너스"
        "NONE" -> "낙첨"
        else -> "미발표"
    }
