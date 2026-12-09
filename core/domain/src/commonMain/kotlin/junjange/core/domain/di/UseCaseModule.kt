package junjange.core.domain.di

import junjange.core.domain.usecase.DeleteAllLotteryUseCase
import junjange.core.domain.usecase.DeleteAllPensionLotteryUseCase
import junjange.core.domain.usecase.DeleteLotteryByRoundAndIdUseCase
import junjange.core.domain.usecase.DeletePensionLotteryByRoundAndIdUseCase
import junjange.core.domain.usecase.GetLotteryRandomUseCase
import junjange.core.domain.usecase.GetLotteryRoundUseCase
import junjange.core.domain.usecase.GetLotteryUseCase
import junjange.core.domain.usecase.GetNotificationUseCase
import junjange.core.domain.usecase.GetPensionLotteryRandomUseCase
import junjange.core.domain.usecase.GetPensionLotteryRoundUseCase
import junjange.core.domain.usecase.GetPensionLotteryUseCase
import junjange.core.domain.usecase.InsertDummyDataUseCase
import junjange.core.domain.usecase.InsertLotteryUseCase
import junjange.core.domain.usecase.InsertPensionLotteryUseCase
import junjange.core.domain.usecase.LoadLotteryRoundsUseCase
import junjange.core.domain.usecase.LoadPensionLotteryRoundsUseCase
import junjange.core.domain.usecase.PatchLotteryNotificationUseCase
import junjange.core.domain.usecase.PatchPensionLotteryNotificationUseCase
import org.koin.dsl.module

val useCaseModule =
    module {
        // Lottery UseCases
        factory { GetLotteryUseCase(get()) }
        factory { GetLotteryRoundUseCase(get()) }
        factory { GetLotteryRandomUseCase(get()) }
        factory { InsertLotteryUseCase(get()) }
        factory { LoadLotteryRoundsUseCase(get()) }
        factory { DeleteLotteryByRoundAndIdUseCase(get()) }
        factory { DeleteAllLotteryUseCase(get()) }

        // Pension Lottery UseCases
        factory { GetPensionLotteryUseCase(get()) }
        factory { GetPensionLotteryRoundUseCase(get()) }
        factory { GetPensionLotteryRandomUseCase(get()) }
        factory { InsertPensionLotteryUseCase(get()) }
        factory { LoadPensionLotteryRoundsUseCase(get()) }
        factory { DeletePensionLotteryByRoundAndIdUseCase(get()) }
        factory { DeleteAllPensionLotteryUseCase(get()) }

        // 개발용(디버그 빌드 설정 화면)
        factory { InsertDummyDataUseCase(get()) }

        // Notification UseCases
        factory { GetNotificationUseCase(get()) }
        factory { PatchLotteryNotificationUseCase(get()) }
        factory { PatchPensionLotteryNotificationUseCase(get()) }
    }
