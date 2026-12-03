package me.blog.korn123.gugudan.model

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

sealed interface Screen {
    data object Home : Screen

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
) {
    val correctCount: Int get() = records.count { it.isCorrect }
    val wrongRecords: List<AnswerRecord> get() = records.filterNot { it.isCorrect }
}
