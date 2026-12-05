package me.blog.korn123.gugudan.data.feedback

import android.content.Context
import me.blog.korn123.gugudan.model.FeedbackSettings

/** 소리·진동 설정을 읽고 저장합니다. */
interface FeedbackSettingsRepository {
    fun load(): FeedbackSettings

    fun save(settings: FeedbackSettings)
}

/**
 * `SharedPreferences`(`gugudan_prefs`)에 소리·진동 설정을 저장합니다.
 * 키가 없으면(처음 실행) 둘 다 켜진 상태로 시작합니다.
 */
class DefaultFeedbackSettingsRepository(context: Context) : FeedbackSettingsRepository {
    private val prefs =
        context.applicationContext.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)

    override fun load(): FeedbackSettings =
        FeedbackSettings(
            soundEnabled = prefs.getBoolean(KEY_SOUND_ENABLED, true),
            vibrationEnabled = prefs.getBoolean(KEY_VIBRATION_ENABLED, true),
        )

    override fun save(settings: FeedbackSettings) {
        prefs
            .edit()
            .putBoolean(KEY_SOUND_ENABLED, settings.soundEnabled)
            .putBoolean(KEY_VIBRATION_ENABLED, settings.vibrationEnabled)
            .apply()
    }

    companion object {
        /** 최고 점수와 같은 설정 파일을 씁니다. */
        const val PREFS_NAME = "gugudan_prefs"
        const val KEY_SOUND_ENABLED = "feedback_sound_enabled"
        const val KEY_VIBRATION_ENABLED = "feedback_vibration_enabled"
    }
}
