package me.blog.korn123.gugudan.data

import android.os.SystemClock
import me.blog.korn123.gugudan.domain.ElapsedTimeSource

/**
 * 부팅 후 흐른 시간(`SystemClock.elapsedRealtime()`)을 쓰는 단조 시계입니다.
 *
 * 사용자가 기기 시간을 바꾸거나 시간대가 바뀌어도 10문제 소요 시간이 튀지 않습니다.
 */
object SystemElapsedTimeSource : ElapsedTimeSource {
    override fun elapsedMillis(): Long = SystemClock.elapsedRealtime()
}
