package junjange.core.data.di

import junjange.core.data.repository.DevDataRepositoryImpl
import junjange.core.data.repository.LotteryRepositoryImpl
import junjange.core.data.repository.PensionLotteryRepositoryImpl
import junjange.core.data.repository.ThemeRepositoryImpl
import junjange.core.data.repository.UserRepositoryImpl
import junjange.core.domain.repository.DevDataRepository
import junjange.core.domain.repository.LotteryRepository
import junjange.core.domain.repository.PensionLotteryRepository
import junjange.core.domain.repository.ThemeRepository
import junjange.core.domain.repository.UserRepository
import junjange.core.domain.usecase.InsertDummyDataUseCase
import org.koin.dsl.module

val repositoryModule =
    module {
        single<UserRepository> { UserRepositoryImpl(get()) }
        single<LotteryRepository> { LotteryRepositoryImpl(get(), get()) }
        single<PensionLotteryRepository> { PensionLotteryRepositoryImpl(get(), get()) }
        single<ThemeRepository> { ThemeRepositoryImpl(get()) }
    }

/** 설정의 개발용 메뉴(더미 번호 넣기)에만 쓴다. 디버그 빌드에서만 등록한다. */
val devDataModule =
    module {
        single<DevDataRepository> { DevDataRepositoryImpl(get(), get(), get()) }
        factory { InsertDummyDataUseCase(get()) }
    }
