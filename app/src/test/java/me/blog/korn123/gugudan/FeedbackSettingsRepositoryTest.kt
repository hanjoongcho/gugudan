package me.blog.korn123.gugudan

import android.content.Context
import androidx.test.core.app.ApplicationProvider
import me.blog.korn123.gugudan.data.feedback.DefaultFeedbackSettingsRepository
import me.blog.korn123.gugudan.model.FeedbackSettings
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

/**
 * 소리·진동 설정이 `SharedPreferences`에 저장되어 다시 읽어도 유지되는지 확인합니다.
 * (JVM에서 Robolectric으로 실행)
 */
@RunWith(RobolectricTestRunner::class)
@Config(sdk = [34])
class FeedbackSettingsRepositoryTest {
    private lateinit var context: Context

    @Before
    fun setUp() {
        context = ApplicationProvider.getApplicationContext()
        context
            .getSharedPreferences(DefaultFeedbackSettingsRepository.PREFS_NAME, Context.MODE_PRIVATE)
            .edit()
            .clear()
            .commit()
    }

    @Test
    fun load_defaultsToSoundAndVibrationOn() {
        val settings = DefaultFeedbackSettingsRepository(context).load()

        assertEquals(FeedbackSettings(soundEnabled = true, vibrationEnabled = true), settings)
    }

    @Test
    fun save_soundOffSurvivesNewRepositoryInstance() {
        DefaultFeedbackSettingsRepository(context).save(FeedbackSettings(soundEnabled = false, vibrationEnabled = true))

        val reloaded = DefaultFeedbackSettingsRepository(context).load()

        assertFalse(reloaded.soundEnabled)
        assertTrue(reloaded.vibrationEnabled)
    }

    @Test
    fun save_vibrationOffSurvivesNewRepositoryInstance() {
        DefaultFeedbackSettingsRepository(context).save(FeedbackSettings(soundEnabled = true, vibrationEnabled = false))

        val reloaded = DefaultFeedbackSettingsRepository(context).load()

        assertTrue(reloaded.soundEnabled)
        assertFalse(reloaded.vibrationEnabled)
    }

    @Test
    fun toggles_areStoredIndependentlyAndSurviveReload() {
        val repository = DefaultFeedbackSettingsRepository(context)

        val soundOff = repository.load().toggleSound()
        repository.save(soundOff)
        val vibrationOff = repository.load().toggleVibration()
        repository.save(vibrationOff)

        val reloaded = DefaultFeedbackSettingsRepository(context).load()

        assertEquals(FeedbackSettings(soundEnabled = false, vibrationEnabled = false), reloaded)
        assertTrue(reloaded.isSilent)
    }

    @Test
    fun turningBothOffAndBackOn_restoresEnabledSettings() {
        val repository = DefaultFeedbackSettingsRepository(context)
        repository.save(FeedbackSettings(soundEnabled = false, vibrationEnabled = false))

        repository.save(repository.load().toggleSound().toggleVibration())

        assertEquals(FeedbackSettings(soundEnabled = true, vibrationEnabled = true), DefaultFeedbackSettingsRepository(context).load())
    }
}
