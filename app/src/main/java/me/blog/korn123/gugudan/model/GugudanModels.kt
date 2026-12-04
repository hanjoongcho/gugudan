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
) {
    val correctCount: Int get() = records.count { it.isCorrect }
    val wrongRecords: List<AnswerRecord> get() = records.filterNot { it.isCorrect }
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
    )
}
