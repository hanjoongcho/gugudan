package me.blog.korn123.gugudan

import android.content.Context
import androidx.test.core.app.ApplicationProvider
import me.blog.korn123.gugudan.data.DefaultHallOfFameNicknameRepository
import org.junit.Assert.assertEquals
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

/**
 * 명예의 전당에 마지막으로 입력한 닉네임이 `SharedPreferences`에 저장되어
 * 다음 등록 때 미리 채워지는지 확인합니다. (JVM에서 Robolectric으로 실행)
 */
@RunWith(RobolectricTestRunner::class)
@Config(sdk = [34])
class HallOfFameNicknameRepositoryTest {
    private lateinit var context: Context

    @Before
    fun setUp() {
        context = ApplicationProvider.getApplicationContext()
        context
            .getSharedPreferences(DefaultHallOfFameNicknameRepository.PREFS_NAME, Context.MODE_PRIVATE)
            .edit()
            .clear()
            .commit()
    }

    @Test
    fun load_isEmptyBeforeAnyNicknameIsSaved() {
        assertEquals("", DefaultHallOfFameNicknameRepository(context).load())
    }

    @Test
    fun save_isReadBackByNewRepositoryInstance() {
        DefaultHallOfFameNicknameRepository(context).save("은솔")

        assertEquals("은솔", DefaultHallOfFameNicknameRepository(context).load())
    }

    @Test
    fun save_normalizesWhitespaceAndLength() {
        DefaultHallOfFameNicknameRepository(context).save("  은솔   콩이  ")

        assertEquals("은솔 콩이", DefaultHallOfFameNicknameRepository(context).load())
    }

    @Test
    fun save_blankClearsStoredNickname() {
        val repository = DefaultHallOfFameNicknameRepository(context)
        repository.save("은빈")

        repository.save("   ")

        assertEquals("", DefaultHallOfFameNicknameRepository(context).load())
    }
}
