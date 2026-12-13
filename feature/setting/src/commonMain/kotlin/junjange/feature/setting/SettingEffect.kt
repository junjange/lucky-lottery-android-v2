package junjange.feature.setting

sealed class SettingEffect {
    data object NavigateToPrivacyPolicy : SettingEffect()

    data object NavigateToReview : SettingEffect()

    data class DummyDataInserted(
        val success: Boolean,
    ) : SettingEffect()
}
