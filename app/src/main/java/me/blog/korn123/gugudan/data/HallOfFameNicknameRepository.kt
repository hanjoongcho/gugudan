package me.blog.korn123.gugudan.data

import android.content.Context
import me.blog.korn123.gugudan.domain.HallOfFameRules

/** 명예의 전당에 마지막으로 입력한 닉네임을 기억합니다. */
interface HallOfFameNicknameRepository {
    /** 저장된 닉네임입니다. 아직 등록한 적이 없으면 빈 문자열입니다. */
    fun load(): String

    /** 다음 등록 때 미리 채우도록 닉네임을 저장합니다. 비어 있으면 지웁니다. */
    fun save(nickname: String)
}

/**
 * `SharedPreferences`(`gugudan_prefs`)에 최근 닉네임을 저장합니다.
 * 최고 점수·피드백 설정과 같은 파일을 씁니다.
 */
class DefaultHallOfFameNicknameRepository(context: Context) : HallOfFameNicknameRepository {
    private val prefs =
        context.applicationContext.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)

    override fun load(): String = prefs.getString(KEY_NICKNAME, "").orEmpty()

    override fun save(nickname: String) {
        val normalized = HallOfFameRules.normalizeNickname(nickname)
        prefs
            .edit()
            .apply {
                if (normalized == null) {
                    remove(KEY_NICKNAME)
                } else {
                    putString(KEY_NICKNAME, normalized)
                }
            }.apply()
    }

    companion object {
        /** 최고 점수와 같은 설정 파일을 씁니다. */
        const val PREFS_NAME = "gugudan_prefs"
        const val KEY_NICKNAME = "hall_of_fame_nickname"
    }
}
