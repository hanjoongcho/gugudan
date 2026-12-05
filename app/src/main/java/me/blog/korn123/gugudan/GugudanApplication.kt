package me.blog.korn123.gugudan

import android.app.Application
import me.blog.korn123.gugudan.data.DefaultHallOfFameNicknameRepository
import me.blog.korn123.gugudan.data.DefaultHallOfFameRepository
import me.blog.korn123.gugudan.data.DefaultTableMasteryRepository
import me.blog.korn123.gugudan.data.DefaultWrongAnswerRepository
import me.blog.korn123.gugudan.data.HallOfFameNicknameRepository
import me.blog.korn123.gugudan.data.HallOfFameRepository
import me.blog.korn123.gugudan.data.TableMasteryRepository
import me.blog.korn123.gugudan.data.WrongAnswerRepository
import me.blog.korn123.gugudan.data.feedback.DefaultFeedbackSettingsRepository
import me.blog.korn123.gugudan.data.feedback.FeedbackPlayer
import me.blog.korn123.gugudan.data.feedback.FeedbackSettingsRepository
import me.blog.korn123.gugudan.data.feedback.SoundHapticFeedbackPlayer
import me.blog.korn123.gugudan.data.local.GugudanDatabase

class GugudanApplication : Application() {
    val wrongAnswerRepository: WrongAnswerRepository by lazy {
        DefaultWrongAnswerRepository(GugudanDatabase.getInstance(this).wrongAnswerDao())
    }

    val tableMasteryRepository: TableMasteryRepository by lazy {
        DefaultTableMasteryRepository(GugudanDatabase.getInstance(this).tableMasteryDao())
    }

    val hallOfFameRepository: HallOfFameRepository by lazy {
        DefaultHallOfFameRepository(GugudanDatabase.getInstance(this).hallOfFameDao())
    }

    val hallOfFameNicknameRepository: HallOfFameNicknameRepository by lazy {
        DefaultHallOfFameNicknameRepository(this)
    }

    val feedbackSettingsRepository: FeedbackSettingsRepository by lazy {
        DefaultFeedbackSettingsRepository(this)
    }

    val feedbackPlayer: FeedbackPlayer by lazy {
        SoundHapticFeedbackPlayer(this)
    }
}
