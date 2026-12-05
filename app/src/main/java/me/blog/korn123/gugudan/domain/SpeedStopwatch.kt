package me.blog.korn123.gugudan.domain

/**
 * 10문제 모드의 경과 시간을 재기 위한 단조 시계입니다.
 *
 * 기기 시계를 그대로 쓰면 사용자가 시간을 바꾸거나 시간대가 바뀔 때 경과 시간이 튀므로,
 * 부팅 후 흐른 시간처럼 뒤로 가지 않는 시계를 씁니다. 인터페이스로 빼 두어 테스트에서는
 * 가짜 시계를 주입합니다.
 */
fun interface ElapsedTimeSource {
    /** 기준 시점에서 지금까지 흐른 시간(밀리초)입니다. 뒤로 가지 않습니다. */
    fun elapsedMillis(): Long
}

/**
 * 한 판의 소요 시간을 재는 스톱워치입니다.
 *
 * [start]로 재기 시작하고 [stop]으로 멈춥니다. 멈춘 뒤에는 [elapsedMillis]가 더 늘지 않습니다.
 * 시작하지 않았거나 두 번 멈춰도 예외 없이 마지막 값을 돌려줍니다.
 */
class SpeedStopwatch(
    private val timeSource: ElapsedTimeSource,
) {
    private var startedAt: Long? = null
    private var stoppedAt: Long? = null

    /** 지금 재고 있는 중인지 여부입니다. */
    val isRunning: Boolean get() = startedAt != null && stoppedAt == null

    /** 지금 시점부터 다시 잽니다. 이전에 잰 값은 버립니다. */
    fun start() {
        startedAt = timeSource.elapsedMillis()
        stoppedAt = null
    }

    /** 재기를 멈추고 그 시각을 기억합니다. 이미 멈춰거나 시작 전이면 아무 일도 하지 않습니다. */
    fun stop() {
        if (!isRunning) return
        stoppedAt = timeSource.elapsedMillis()
    }

    /** 잰 값을 버려 시작 전 상태로 돌립니다. */
    fun reset() {
        startedAt = null
        stoppedAt = null
    }

    /** 시작한 뒤 흐른 시간(밀리초)입니다. 시작 전이면 0입니다. */
    fun elapsedMillis(): Long {
        val start = startedAt ?: return 0L
        val end = stoppedAt ?: timeSource.elapsedMillis()
        return (end - start).coerceAtLeast(0L)
    }
}
