package me.blog.korn123.gugudan.model

/** 학습할 수 있는 단의 범위(2단~9단). */
val TABLE_RANGE: IntRange = 2..9

/** 학습표에 표시하는 곱하는 수의 범위(×1~×9). */
val MULTIPLIER_RANGE: IntRange = 1..9

enum class GameMode {
    STAGE_PRACTICE,
    RANDOM_QUIZ,
    TIME_ATTACK,
}

enum class InputMode {
    MULTIPLE_CHOICE,
    KEYPAD,
}

data class Question(
    val left: Int,
    val right: Int,
    val choices: List<Int>,
) {
    val answer: Int get() = left * right
}

data class AnswerRecord(
    val question: Question,
    val selectedAnswer: Int,
) {
    val isCorrect: Boolean get() = selectedAnswer == question.answer
}

data class MultiplicationRow(
    val dan: Int,
    val multiplier: Int,
) {
    val answer: Int get() = dan * multiplier
    val expression: String get() = "$dan × $multiplier"
}

sealed interface Screen {
    data object Home : Screen

    data object Table : Screen

    data object WrongAnswers : Screen

    data object Play : Screen

    data object Result : Screen
}

data class FeedbackState(
    val selectedAnswer: Int,
    val isCorrect: Boolean,
    val correctAnswer: Int,
)

data class GugudanUiState(
    val screen: Screen = Screen.Home,
    val gameMode: GameMode = GameMode.STAGE_PRACTICE,
    val inputMode: InputMode = InputMode.MULTIPLE_CHOICE,
    val selectedTables: Set<Int> = setOf(2, 3, 4, 5, 6, 7, 8, 9),
    val currentQuestion: Question? = null,
    val questionIndex: Int = 0,
    val totalQuestions: Int = 10,
    val remainingSeconds: Int = 60,
    val score: Int = 0,
    val combo: Int = 0,
    val maxCombo: Int = 0,
    val records: List<AnswerRecord> = emptyList(),
    val keypadInput: String = "",
    val feedback: FeedbackState? = null,
    val bestTimeAttackScore: Int = 0,
    val isNewBestScore: Boolean = false,
    val tableDan: Int = TABLE_RANGE.first,
    val highlightedMultiplier: Int? = null,
    val isReviewSession: Boolean = false,
    val reviewQuestions: List<Question> = emptyList(),
    val tableMasteries: Map<Int, TableMastery> = emptyMap(),
    val lastMasteryResult: TableMasteryUpdate? = null,
    val feedbackSettings: FeedbackSettings = FeedbackSettings(),
) {
    val correctCount: Int get() = records.count { it.isCorrect }
    val wrongRecords: List<AnswerRecord> get() = records.filterNot { it.isCorrect }

    /** 2~9단에서 지금까지 모은 별의 합계입니다. */
    val totalMasteryStars: Int get() = TABLE_RANGE.sumOf { tableMasteries[it]?.bestStars ?: 0 }
}

/**
 * 방금 끝난 게임이 단 한 개를 고른 단별 연습 10문제를 모두 푼 경우 그 단을 돌려줍니다.
 * 단별 별점은 한 단의 정확도에만 매길 수 있으므로, 여러 단을 고른 연습·랜덤 퀴즈·
 * 타임어택·오답 연습은 null입니다.
 */
fun GugudanUiState.completedPracticeDan(): Int? {
    if (gameMode != GameMode.STAGE_PRACTICE || isReviewSession) return null
    val dan = selectedTables.singleOrNull() ?: return null
    if (dan !in TABLE_RANGE) return null
    if (totalQuestions <= 0 || records.size < totalQuestions) return null
    return dan
}

/**
 * 선택한 단만 연습하도록 설정을 바꾸고 바로 첫 문제를 내는 상태로 만듭니다.
 * 답 입력 방식(4지선다/직접 입력)은 학습표에서 고른 그대로 유지합니다.
 */
fun GugudanUiState.startPracticeForDan(
    dan: Int,
    firstQuestion: Question,
    totalQuestions: Int,
): GugudanUiState {
    val target = dan.coerceIn(TABLE_RANGE.first, TABLE_RANGE.last)
    return copy(
        screen = Screen.Play,
        gameMode = GameMode.STAGE_PRACTICE,
        selectedTables = setOf(target),
        tableDan = target,
        highlightedMultiplier = null,
        currentQuestion = firstQuestion,
        questionIndex = 0,
        totalQuestions = totalQuestions,
        remainingSeconds = 60,
        score = 0,
        combo = 0,
        maxCombo = 0,
        records = emptyList(),
        keypadInput = "",
        feedback = null,
        isNewBestScore = false,
        isReviewSession = false,
        reviewQuestions = emptyList(),
        lastMasteryResult = null,
    )
}

/**
 * 활성 오답으로 만든 문제 목록으로 오답 집중 연습을 시작합니다.
 * 답 입력 방식(4지선다/직접 입력)은 홈에서 고른 그대로 유지합니다.
 */
fun GugudanUiState.startReviewSession(questions: List<Question>): GugudanUiState {
    val firstQuestion = questions.firstOrNull() ?: return this
    return copy(
        screen = Screen.Play,
        currentQuestion = firstQuestion,
        questionIndex = 0,
        totalQuestions = questions.size,
        remainingSeconds = 60,
        score = 0,
        combo = 0,
        maxCombo = 0,
        records = emptyList(),
        keypadInput = "",
        feedback = null,
        isNewBestScore = false,
        isReviewSession = true,
        reviewQuestions = questions,
        lastMasteryResult = null,
    )
}
