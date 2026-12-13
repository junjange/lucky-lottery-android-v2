package junjange.feature.notification.di

import junjange.feature.notification.NotificationViewModel
import org.koin.dsl.module

val notificationViewModelModule =
    module {
        factory {
            NotificationViewModel(
                getNotificationUseCase = get(),
                patchLotteryNotificationUseCase = get(),
                patchPensionLotteryNotificationUseCase = get(),
            )
        }
    }
