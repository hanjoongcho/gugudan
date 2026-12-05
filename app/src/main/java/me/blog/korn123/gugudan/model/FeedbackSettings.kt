package me.blog.korn123.gugudan.model

/** 정답·오답·콤보·게임 종료 때 재생하는 피드백 종류입니다. */
enum class FeedbackCue {
    CORRECT,
    WRONG,
    COMBO,
    GAME_OVER,
    NEW_RECORD,
}

/**
 * 소리·진동 피드백 설정입니다.
 * 홈·플레이 화면의 토글로 바꾸고 `SharedPreferences`에 저장해 재실행 후에도 유지합니다.
 */
data class FeedbackSettings(
    val soundEnabled: Boolean = true,
    val vibrationEnabled: Boolean = true,
) {
    /** 소리와 진동이 모두 꺼져 있으면 아무 피드백도 내지 않습니다. */
    val isSilent: Boolean get() = !soundEnabled && !vibrationEnabled

    fun toggleSound(): FeedbackSettings = copy(soundEnabled = !soundEnabled)

    fun toggleVibration(): FeedbackSettings = copy(vibrationEnabled = !vibrationEnabled)
}

/** 한 번의 피드백에서 실제로 낼 소리·진동입니다. */
data class FeedbackPlan(
    val cue: FeedbackCue,
    val playSound: Boolean,
    val vibrate: Boolean,
)
