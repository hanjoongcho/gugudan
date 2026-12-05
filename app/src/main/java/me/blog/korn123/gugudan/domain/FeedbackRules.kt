package me.blog.korn123.gugudan.domain

import me.blog.korn123.gugudan.model.FeedbackCue
import me.blog.korn123.gugudan.model.FeedbackPlan
import me.blog.korn123.gugudan.model.FeedbackSettings

/**
 * 소리·진동 피드백 규칙입니다.
 *
 * - 정답은 [FeedbackCue.CORRECT], 오답은 [FeedbackCue.WRONG]입니다.
 * - 정답으로 [COMBO_MILESTONE_STEP]콤보에 도달하면 [FeedbackCue.COMBO]로 바뀝니다.
 * - 게임이 끝나면 [FeedbackCue.GAME_OVER], 최고 점수나 최고 별을 갱신했다면 [FeedbackCue.NEW_RECORD]입니다.
 * - 소리·진동 설정이 꺼져 있으면 [plan]이 null을 돌려주어 아무것도 재생하지 않습니다.
 */
object FeedbackRules {
    /** 콤보 달성 피드백을 내는 콤보 간격입니다(5콤보, 10콤보, ...). */
    const val COMBO_MILESTONE_STEP = 5

    /** 콤보가 달성 마일스톤(5의 배수)에 닿았는지 확인합니다. */
    fun comboMilestoneReached(combo: Int): Boolean =
        combo > 0 && combo % COMBO_MILESTONE_STEP == 0

    /** 한 문제를 채점한 직후 낼 피드백입니다. */
    fun answerCue(
        isCorrect: Boolean,
        combo: Int,
    ): FeedbackCue =
        when {
            !isCorrect -> FeedbackCue.WRONG
            comboMilestoneReached(combo) -> FeedbackCue.COMBO
            else -> FeedbackCue.CORRECT
        }

    /** 게임이 끝난 직후 낼 피드백입니다. 신기록이 게임 종료보다 우선합니다. */
    fun resultCue(
        isNewBestScore: Boolean,
        isNewBestMastery: Boolean,
    ): FeedbackCue = if (isNewBestScore || isNewBestMastery) FeedbackCue.NEW_RECORD else FeedbackCue.GAME_OVER

    /**
     * 설정을 반영해 실제로 낼 소리·진동을 정합니다.
     * 낼 것이 없으면 null입니다.
     */
    fun plan(
        cue: FeedbackCue?,
        settings: FeedbackSettings,
    ): FeedbackPlan? {
        if (cue == null || settings.isSilent) return null
        return FeedbackPlan(
            cue = cue,
            playSound = settings.soundEnabled,
            vibrate = settings.vibrationEnabled,
        )
    }
}
