package me.blog.korn123.gugudan.model

/** 기본 학습 범위의 단(2단~9단). 단별 정복 별점도 이 범위만 대상으로 합니다. */
val TABLE_RANGE: IntRange = 2..9

/** 확장 도전 범위의 단(10단~19단). */
val EXTENDED_TABLE_RANGE: IntRange = 10..19

/** 기본 학습 범위에서 곱하는 수의 범위(×1~×9). */
val MULTIPLIER_RANGE: IntRange = 1..9

/** 확장 도전 범위에서 곱하는 수의 범위(×1~×19). */
val EXTENDED_MULTIPLIER_RANGE: IntRange = 1..19

/** 기본·확장 범위를 합친 전체 단의 범위(2단~19단). */
val ALL_TABLE_RANGE: IntRange = TABLE_RANGE.first..EXTENDED_TABLE_RANGE.last

/** 이 앱의 문제에서 나올 수 있는 가장 큰 정답(`19 × 19 = 361`)입니다. */
val MAX_TABLE_ANSWER: Int = EXTENDED_TABLE_RANGE.last * EXTENDED_MULTIPLIER_RANGE.last

/** 직접 입력 키패드로 입력할 수 있는 최대 자릿수(`361` 대응). */
const val KEYPAD_MAX_DIGITS: Int = 3

/** 보기 그리드 방식이 아닐 때(키패드) 문제에 만들어 두는 기본 보기 수입니다. */
const val DEFAULT_CHOICE_COUNT: Int = 4

/** 10문제 모드(단별 연습·랜덤 퀴즈)의 문제 수입니다. 최단시간 기록도 이 문제 수를 모두 맞혀야 인정됩니다. */
const val QUIZ_QUESTION_COUNT: Int = 10

/** 60초 타임어택에서 현재 문제 아래에 미리 보여 주는 다음 문제 수입니다. */
const val TIME_ATTACK_UPCOMING_COUNT: Int = 2

/** 60초 타임어택 시작 전 카운트다운의 시작 숫자입니다(3 → 2 → 1). */
const val TIME_ATTACK_COUNTDOWN_START: Int = 3

/** 60초 타임어택 카운트다운 숫자 하나가 화면에 머무는 시간(밀리초)입니다. */
const val TIME_ATTACK_COUNTDOWN_STEP_MILLIS: Long = 800L

enum class GameMode {
    STAGE_PRACTICE,
    RANDOM_QUIZ,
    TIME_ATTACK,
}

enum class InputMode(
    /** 문제마다 보여 주는 보기 수입니다. 키패드는 보기 없이 직접 입력하므로 0입니다. */
    val choiceCount: Int,
    /** 보기 그리드의 열 수입니다. 키패드는 0입니다. */
    val columns: Int,
) {
    /** 2×2 그리드(4지선다). Room에 저장된 기존 이름 `MULTIPLE_CHOICE`를 그대로 유지합니다. */
    MULTIPLE_CHOICE(choiceCount = 4, columns = 2),

    /** 3×3 그리드(9칸: 정답 1개 + 중복 없는 오답 8개). */
    GRID_3X3(choiceCount = 9, columns = 3),

    /** 4×4 그리드(16칸: 정답 1개 + 중복 없는 오답 15개). */
    GRID_4X4(choiceCount = 16, columns = 4),

    /** 직접 입력 숫자 키패드. */
    KEYPAD(choiceCount = 0, columns = 0),
    ;

    /** 보기 그리드로 답을 고르는 방식인지 여부입니다. */
    val isChoiceGrid: Boolean get() = choiceCount > 0

    /** 보기 그리드의 행 수입니다(키패드는 0). */
    val rows: Int get() = if (columns > 0) choiceCount / columns else 0

    /**
     * 문제를 만들 때 채워 둘 보기 수입니다.
     * 키패드는 보기를 보여 주지 않지만, 오답 복습 기록 등에 남길 기본 보기 4개를 만들어 둡니다.
     */
    val questionChoiceCount: Int get() = if (isChoiceGrid) choiceCount else DEFAULT_CHOICE_COUNT
}

/**
 * 홈에서 고르는 단의 범위입니다.
 *
 * 기본 범위는 2~9단을 ×1~×9까지, 확장 범위는 10~19단을 ×1~×19까지 연습합니다.
 * 단별 정복 별점(`table_mastery`)은 기본 범위에만 매기므로 DB 스키마는 그대로입니다.
 */
enum class TableScope(
    val tables: IntRange,
    val multipliers: IntRange,
) {
    BASIC(TABLE_RANGE, MULTIPLIER_RANGE),
    EXTENDED(EXTENDED_TABLE_RANGE, EXTENDED_MULTIPLIER_RANGE),
    ;

    /** 이 범위에서 나올 수 있는 가장 큰 정답입니다. */
    val maxAnswer: Int get() = tables.last * multipliers.last

    /** 단별 정복 별점을 매기는 범위인지 여부입니다(2~9단만 해당). */
    val tracksMastery: Boolean get() = this == BASIC

    companion object {
        /** 그 단이 속한 범위를 돌려줍니다(2~9단은 기본, 10~19단은 확장). */
        fun ofTable(dan: Int): TableScope = if (dan in EXTENDED_TABLE_RANGE) EXTENDED else BASIC
    }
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

/**
 * 60초 타임어택 보기 그리드 모드(2×2·3×3·4×4)에서 유지되는 열린 보드와 문제 큐입니다.
 *
 * [choices]는 보드에 열린 서로 다른 곱(정답값) 목록이고, [questions]는 현재 문제 + 미리보기 문제들입니다.
 * 시작할 때는 보드 1개 + 문제 3개(현재 + 미리보기 2개)를, 한 턴 진행할 때는 새 보드 1개 + 새 문제 1개를 담습니다.
 */
data class TimeAttackBoard(
    val choices: List<Int>,
    val questions: List<Question>,
)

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

    data object HallOfFame : Screen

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
    val tableScope: TableScope = TableScope.BASIC,
    val selectedTables: Set<Int> = setOf(2, 3, 4, 5, 6, 7, 8, 9),
    val currentQuestion: Question? = null,

    /**
     * 60초 타임어택에서 현재 문제 다음에 나올 문제 미리보기 큐입니다(길이 [TIME_ATTACK_UPCOMING_COUNT]).
     * 답을 제출해 다음 문제로 넘어가면 `upcomingQuestions[0]`이 현재 문제가 되고, 큐 뒤에 새 문제가 채워집니다.
     * 타임어택 외 모드(단별 연습·랜덤 퀴즈·오답 집중 연습)에서는 항상 빈 목록입니다.
     */
    val upcomingQuestions: List<Question> = emptyList(),

    /**
     * 60초 타임어택 보기 그리드 모드에서 유지되는 열린 보드입니다(서로 다른 곱 [InputMode.choiceCount]개).
     * 이 모드가 아니면(타임어택 키패드·단별 연습·랜덤 퀴즈·오답 집중 연습) 항상 빈 목록입니다.
     */
    val boardChoices: List<Int> = emptyList(),
    val questionIndex: Int = 0,
    val totalQuestions: Int = 10,
    val remainingSeconds: Int = 60,

    /**
     * 60초 타임어택 본 게임을 시작하기 전 카운트다운 숫자입니다(3 → 2 → 1).
     * 타임어택을 시작하면 [TIME_ATTACK_COUNTDOWN_START]로 시작해 [TIME_ATTACK_COUNTDOWN_STEP_MILLIS]마다 하나씩 내려가고,
     * 1 다음에는 null로 해제되어 그때 60초 타이머가 시작됩니다. 다른 모드·오답 집중 연습에서는 항상 null입니다.
     */
    val countdownValue: Int? = null,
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
    val hallOfFameBoard: HallOfFameBoard = HallOfFameBoard(TableScope.BASIC, InputMode.MULTIPLE_CHOICE),
    val hallOfFameEntries: List<HallOfFameEntry> = emptyList(),
    val hallOfFameBoardType: HallOfFameBoardType = HallOfFameBoardType.TIME_ATTACK,
    val nicknameInput: String = "",
    val hallOfFameSubmission: HallOfFameSubmission? = null,
    val isRegisteringHallOfFame: Boolean = false,
    val speedRankingEntries: List<SpeedRankingEntry> = emptyList(),
    val speedRankingSubmission: SpeedRankingSubmission? = null,
    val isRegisteringSpeedRanking: Boolean = false,
    val elapsedMillis: Long = 0L,
) {
    val correctCount: Int get() = records.count { it.isCorrect }
    val wrongRecords: List<AnswerRecord> get() = records.filterNot { it.isCorrect }

    /**
     * 지금 판이 10문제 최단시간을 재는 대상인지 여부입니다.
     * 단별 연습·랜덤 퀴즈만 해당하고, 60초 타임어택과 오답 집중 연습은 아닙니다.
     */
    val isSpeedRun: Boolean
        get() = !isReviewSession && (gameMode == GameMode.STAGE_PRACTICE || gameMode == GameMode.RANDOM_QUIZ)

    /** 60초 타임어택 본 플레이인지 여부입니다(오답 집중 연습은 제외). 다음 문제 미리보기 스택은 이 상태에서만 보입니다. */
    val isTimeAttackRun: Boolean
        get() = gameMode == GameMode.TIME_ATTACK && !isReviewSession

    /** 60초 타임어택 시작 전 3 → 2 → 1 카운트다운이 진행 중인지 여부입니다. 이 동안에는 답 입력을 받지 않습니다. */
    val isCountingDown: Boolean get() = countdownValue != null

    /**
     * 60초 타임어택 보기 그리드 모드(2×2·3×3·4×4) '열린 보드 유지 · 1칸 교체'가 켜진 판인지 여부입니다.
     * 타임어택 키패드와 다른 게임 모드는 보드를 유지하지 않습니다.
     */
    val isTimeAttackBoardRun: Boolean
        get() = isTimeAttackRun && inputMode.isChoiceGrid && boardChoices.isNotEmpty()

    /** 이번 판을 10문제 모두 맞혔는지(10/10 만점) 여부입니다. 최단시간 등록 조건이기도 합니다. */
    val isPerfectSpeedRun: Boolean
        get() = isSpeedRun && totalQuestions == QUIZ_QUESTION_COUNT && records.size == totalQuestions && correctCount == totalQuestions

    /** 지금 화면에서 이번 10문제 기록을 최단시간 랭킹에 등록할 수 있는 상태인지 여부입니다. */
    val canRegisterSpeedRanking: Boolean
        get() = screen == Screen.Result && isPerfectSpeedRun && speedRankingSubmission == null

    /** 이번 판의 정확도(%)입니다. 푼 문제가 없으면 0입니다. */
    val accuracyPercent: Int get() = if (records.isEmpty()) 0 else (correctCount.toLong() * 100 / records.size).toInt()

    /** 결과 화면에서 명예의 전당 등록 입력 폼을 보여 줄 수 있는 상태인지 여부입니다. */
    val canRegisterHallOfFame: Boolean get() = screen == Screen.Result && gameMode == GameMode.TIME_ATTACK && !isReviewSession && score > 0 && hallOfFameSubmission == null

    /** 2~9단에서 지금까지 모은 별의 합계입니다. */
    val totalMasteryStars: Int get() = TABLE_RANGE.sumOf { tableMasteries[it]?.bestStars ?: 0 }

    /** 지금 고른 범위에서 별점(단별 정복)을 매기는지 여부입니다. */
    val tracksTableMastery: Boolean get() = tableScope.tracksMastery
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
 * 답 입력 방식(2×2·3×3·4×4·키패드)은 학습표에서 고른 그대로 유지합니다.
 */
fun GugudanUiState.startPracticeForDan(
    dan: Int,
    firstQuestion: Question,
    totalQuestions: Int,
): GugudanUiState {
    val target = dan.coerceIn(tableScope.tables.first, tableScope.tables.last)
    return copy(
        screen = Screen.Play,
        gameMode = GameMode.STAGE_PRACTICE,
        selectedTables = setOf(target),
        tableDan = target,
        highlightedMultiplier = null,
        currentQuestion = firstQuestion,
        upcomingQuestions = emptyList(),
        boardChoices = emptyList(),
        questionIndex = 0,
        totalQuestions = totalQuestions,
        remainingSeconds = 60,
        countdownValue = null,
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
        hallOfFameSubmission = null,
        isRegisteringHallOfFame = false,
        speedRankingSubmission = null,
        isRegisteringSpeedRanking = false,
        elapsedMillis = 0L,
    )
}

/**
 * 활성 오답으로 만든 문제 목록으로 오답 집중 연습을 시작합니다.
 * 답 입력 방식(2×2·3×3·4×4·키패드)은 홈에서 고른 그대로 유지합니다.
 */
fun GugudanUiState.startReviewSession(questions: List<Question>): GugudanUiState {
    val firstQuestion = questions.firstOrNull() ?: return this
    return copy(
        screen = Screen.Play,
        currentQuestion = firstQuestion,
        upcomingQuestions = emptyList(),
        boardChoices = emptyList(),
        questionIndex = 0,
        totalQuestions = questions.size,
        remainingSeconds = 60,
        countdownValue = null,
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
        hallOfFameSubmission = null,
        isRegisteringHallOfFame = false,
        speedRankingSubmission = null,
        isRegisteringSpeedRanking = false,
        elapsedMillis = 0L,
    )
}

/**
 * 60초 타임어택 본 게임을 시작할 때 카운트다운을 [TIME_ATTACK_COUNTDOWN_START]로 켭니다.
 * 문제 큐·보드는 이미 준비된 상태 그대로 두어 카운트다운 중에도 문제 카드와 보기를 미리 볼 수 있게 합니다.
 * 타임어택 본 게임이 아니면(단별 연습·랜덤 퀴즈·오답 집중 연습) 카운트다운 없이 null로 둡니다.
 */
fun GugudanUiState.withTimeAttackCountdownStart(): GugudanUiState =
    copy(countdownValue = if (isTimeAttackRun) TIME_ATTACK_COUNTDOWN_START else null)

/** 카운트다운 숫자를 하나 내립니다. 1 다음에는 null로 해제되어 카운트다운이 끝납니다. */
fun GugudanUiState.nextTimeAttackCountdown(): GugudanUiState {
    val current = countdownValue ?: return this
    return copy(countdownValue = if (current <= 1) null else current - 1)
}

/** 진행 중인 카운트다운을 취소하고 해제합니다(뒤로가기·홈 이탈·재시작·화면 종료). */
fun GugudanUiState.clearTimeAttackCountdown(): GugudanUiState =
    if (countdownValue == null) this else copy(countdownValue = null)

/**
 * 60초 타임어택을 시작할 때 만든 문제 시퀀스([questions]: 현재 문제 1개 + 다음 문제들)로
 * 현재 문제와 미리보기 큐(최대 [TIME_ATTACK_UPCOMING_COUNT]개)를 나눠 화면 상태에 넣습니다.
 *
 * 타임어택이 아닌 모드(단별 연습·랜덤 퀴즈·오답 집중 연습)에서는 미리보기 큐를 비워 둡니다.
 */
fun GugudanUiState.withTimeAttackQueue(questions: List<Question>): GugudanUiState {
    val current = questions.firstOrNull()
    if (!isTimeAttackRun || current == null) return copy(upcomingQuestions = emptyList(), boardChoices = emptyList())
    return copy(
        boardChoices = emptyList(),
        currentQuestion = current,
        upcomingQuestions = questions.drop(1).take(TIME_ATTACK_UPCOMING_COUNT),
    )
}

/**
 * 60초 타임어택 보기 그리드 모드에서 유지할 열린 보드([board])와 문제 큐를 화면 상태에 넣습니다.
 *
 * 타임어택 보기 그리드 판이 아니거나 보드·문제가 비어 있으면 보드를 비워 기존(문제마다 보기를 새로 섞는) 방식으로 둡니다.
 */
fun GugudanUiState.withTimeAttackBoard(board: TimeAttackBoard): GugudanUiState {
    if (!isTimeAttackRun || !inputMode.isChoiceGrid || board.choices.isEmpty() || board.questions.isEmpty()) {
        return copy(boardChoices = emptyList())
    }
    return copy(
        boardChoices = board.choices,
        currentQuestion = board.questions.first(),
        upcomingQuestions = board.questions.drop(1).take(TIME_ATTACK_UPCOMING_COUNT),
    )
}

/**
 * 60초 타임어택에서 답을 제출해 다음 문제로 넘어갈 때 미리보기 큐를 FIFO로 한 칸 당깁니다.
 *
 * `upcomingQuestions[0]`이 현재 문제가 되고, `upcomingQuestions[1]`이 `upcomingQuestions[0]`으로 당겨지며,
 * 새로 만든 [newQuestion]이 큐 마지막에 채워집니다. 미리보기 큐가 비어 있으면 [newQuestion]을 바로 현재 문제로
 * 쓰고, 타임어택 외 모드에서는 미리보기 큐를 비워 둡니다.
 */
fun GugudanUiState.shiftTimeAttackQuestion(
    newQuestion: Question,
    boardChoices: List<Int> = emptyList(),
): GugudanUiState {
    val base =
        copy(
            questionIndex = questionIndex + 1,
            feedback = null,
            keypadInput = "",
        )
    if (!isTimeAttackRun) {
        return base.copy(currentQuestion = newQuestion, upcomingQuestions = emptyList(), boardChoices = emptyList())
    }

    val nextCurrent = upcomingQuestions.firstOrNull()
    val nextUpcoming: List<Question> =
        if (nextCurrent == null) {
            emptyList()
        } else {
            (upcomingQuestions.drop(1) + newQuestion).take(TIME_ATTACK_UPCOMING_COUNT)
        }
    return base.copy(
        currentQuestion = nextCurrent ?: newQuestion,
        upcomingQuestions = nextUpcoming,
        boardChoices = boardChoices,
    )
}

/**
 * 홈에서 단의 범위(2~9단 / 10~19단)를 바꿉니다.
 *
 * 범위를 바꾸면 그 범위의 모든 단을 선택한 상태로 시작하고, 학습표에서 보던 단이
 * 새 범위에 없으면 그 범위의 첫 단으로 옮깁니다.
 */
fun GugudanUiState.withTableScope(scope: TableScope): GugudanUiState {
    if (scope == tableScope) return this
    val tables = scope.tables
    return copy(
        tableScope = scope,
        selectedTables = tables.toSet(),
        tableDan = if (tableDan in tables) tableDan else tables.first,
        highlightedMultiplier = null,
    )
}

/** 직접 입력 키패드에 숫자 한 자리를 덧붙입니다. 최대 [KEYPAD_MAX_DIGITS]자리까지 받습니다. 카운트다운 중에는 무시합니다. */
fun GugudanUiState.appendKeypadDigit(digit: Int): GugudanUiState {
    if (isCountingDown) return this
    if (digit !in 0..9) return this
    if (keypadInput.length >= KEYPAD_MAX_DIGITS) return this
    if (keypadInput.isEmpty() && digit == 0) return this
    return copy(keypadInput = keypadInput + digit.toString())
}

/** 직접 입력 키패드에서 마지막 한 자리를 지웁니다. */
fun GugudanUiState.removeKeypadDigit(): GugudanUiState =
    if (keypadInput.isEmpty()) this else copy(keypadInput = keypadInput.dropLast(1))

/** 지금 입력한 키패드 숫자를 정답 후보 값으로 읽습니다(비어 있으면 null). */
fun GugudanUiState.keypadAnswerValue(): Int? = keypadInput.toIntOrNull()
