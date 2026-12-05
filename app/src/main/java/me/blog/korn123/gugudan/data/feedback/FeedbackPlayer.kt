package me.blog.korn123.gugudan.data.feedback

import android.content.Context
import android.media.AudioAttributes
import android.media.SoundPool
import android.os.Build
import android.os.VibrationEffect
import android.os.Vibrator
import android.os.VibratorManager
import me.blog.korn123.gugudan.R
import me.blog.korn123.gugudan.model.FeedbackCue
import me.blog.korn123.gugudan.model.FeedbackPlan

/** 피드백 소리·진동을 실제로 재생합니다. */
interface FeedbackPlayer {
    fun play(plan: FeedbackPlan)

    /** 더 이상 쓰지 않을 때 재생 자원을 반납합니다. */
    fun release()
}

/**
 * `res/raw`에 넣은 짧은 합성 WAV를 `SoundPool`로 재생하고, `VibrationEffect`로 진동을 냅니다.
 * 소리·진동 장치가 없거나 재생에 실패해도 게임이 멈추지 않도록 모든 경로를 `runCatching`으로 감쌉니다.
 */
class SoundHapticFeedbackPlayer(context: Context) : FeedbackPlayer {
    private val appContext = context.applicationContext
    private val loadedSamples = mutableSetOf<Int>()

    private val soundPool: SoundPool? =
        runCatching {
            SoundPool
                .Builder()
                .setMaxStreams(MAX_STREAMS)
                .setAudioAttributes(
                    AudioAttributes
                        .Builder()
                        .setUsage(AudioAttributes.USAGE_GAME)
                        .setContentType(AudioAttributes.CONTENT_TYPE_SONIFICATION)
                        .build(),
                ).build()
        }.getOrNull()

    private val vibrator: Vibrator? =
        runCatching {
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
                appContext.getSystemService(VibratorManager::class.java)?.defaultVibrator
            } else {
                @Suppress("DEPRECATION")
                appContext.getSystemService(Vibrator::class.java)
            }
        }.getOrNull()

    private val sampleIds: Map<FeedbackCue, Int>

    init {
        runCatching {
            soundPool?.setOnLoadCompleteListener { _, sampleId, status ->
                if (status == SOUND_LOADED) loadedSamples.add(sampleId)
            }
        }
        sampleIds = loadSamples()
    }

    private fun loadSamples(): Map<FeedbackCue, Int> =
        runCatching {
            val pool = soundPool ?: return emptyMap()
            mapOf(
                FeedbackCue.CORRECT to R.raw.sfx_correct,
                FeedbackCue.WRONG to R.raw.sfx_wrong,
                FeedbackCue.COMBO to R.raw.sfx_combo,
                FeedbackCue.GAME_OVER to R.raw.sfx_game_over,
                FeedbackCue.NEW_RECORD to R.raw.sfx_new_record,
            ).mapValues { (_, resId) -> pool.load(appContext, resId, 1) }
        }.getOrDefault(emptyMap())

    override fun play(plan: FeedbackPlan) {
        if (plan.playSound) playSound(plan.cue)
        if (plan.vibrate) vibrate(plan.cue)
    }

    private fun playSound(cue: FeedbackCue) {
        runCatching {
            val pool = soundPool ?: return
            val sampleId = sampleIds[cue] ?: return
            // 아직 메모리에 올라오지 않은 소리는 재생하지 않습니다(무음).
            if (sampleId !in loadedSamples) return
            pool.play(sampleId, SOUND_VOLUME, SOUND_VOLUME, 1, 0, 1f)
        }
    }

    private fun vibrate(cue: FeedbackCue) {
        runCatching {
            val target = vibrator ?: return
            if (!target.hasVibrator()) return
            val pattern = VIBRATION_PATTERNS[cue] ?: return
            target.vibrate(
                VibrationEffect.createWaveform(pattern.timings, pattern.amplitudes, REPEAT_NONE),
            )
        }
    }

    override fun release() {
        runCatching { soundPool?.release() }
        loadedSamples.clear()
    }

    private data class VibrationPattern(
        val timings: LongArray,
        val amplitudes: IntArray,
    )

    private companion object {
        const val MAX_STREAMS = 2
        const val SOUND_LOADED = 0
        const val SOUND_VOLUME = 1f
        const val REPEAT_NONE = -1

        /** 진동 패턴은 `[쉬는 시간, 진동 시간, ...]`(ms) 순서입니다. */
        val VIBRATION_PATTERNS: Map<FeedbackCue, VibrationPattern> =
            mapOf(
                FeedbackCue.CORRECT to
                    VibrationPattern(
                        timings = longArrayOf(0L, 18L),
                        amplitudes = intArrayOf(0, 120),
                    ),
                FeedbackCue.WRONG to
                    VibrationPattern(
                        timings = longArrayOf(0L, 30L, 60L, 30L),
                        amplitudes = intArrayOf(0, 200, 0, 200),
                    ),
                FeedbackCue.COMBO to
                    VibrationPattern(
                        timings = longArrayOf(0L, 18L, 40L, 18L),
                        amplitudes = intArrayOf(0, 160, 0, 220),
                    ),
                FeedbackCue.GAME_OVER to
                    VibrationPattern(
                        timings = longArrayOf(0L, 120L),
                        amplitudes = intArrayOf(0, 180),
                    ),
                FeedbackCue.NEW_RECORD to
                    VibrationPattern(
                        timings = longArrayOf(0L, 25L, 50L, 25L, 50L, 60L),
                        amplitudes = intArrayOf(0, 180, 0, 220, 0, 255),
                    ),
            )
    }
}
