package me.blog.korn123.gugudan.ui

import android.app.Application
import android.content.Context
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import me.blog.korn123.gugudan.GugudanApplication
import me.blog.korn123.gugudan.data.DefaultHallOfFameNicknameRepository
import me.blog.korn123.gugudan.data.DefaultHallOfFameRepository
import me.blog.korn123.gugudan.data.DefaultSpeedRankingRepository
import me.blog.korn123.gugudan.data.DefaultTableMasteryRepository
import me.blog.korn123.gugudan.data.DefaultWrongAnswerRepository
import me.blog.korn123.gugudan.data.HallOfFameNicknameRepository
import me.blog.korn123.gugudan.data.HallOfFameRepository
import me.blog.korn123.gugudan.data.SpeedRankingRepository
import me.blog.korn123.gugudan.data.SystemElapsedTimeSource
import me.blog.korn123.gugudan.data.TableMasteryRepository
import me.blog.korn123.gugudan.data.WrongAnswerRepository
import me.blog.korn123.gugudan.data.feedback.DefaultFeedbackSettingsRepository
import me.blog.korn123.gugudan.data.feedback.FeedbackPlayer
import me.blog.korn123.gugudan.data.feedback.FeedbackSettingsRepository
import me.blog.korn123.gugudan.data.feedback.SoundHapticFeedbackPlayer
import me.blog.korn123.gugudan.data.local.GugudanDatabase
import me.blog.korn123.gugudan.domain.ElapsedTimeSource
import me.blog.korn123.gugudan.domain.FeedbackRules
import me.blog.korn123.gugudan.domain.GugudanEngine
import me.blog.korn123.gugudan.domain.HallOfFameRules
import me.blog.korn123.gugudan.domain.SpeedRankingRules
import me.blog.korn123.gugudan.domain.SpeedStopwatch
import me.blog.korn123.gugudan.domain.TableMasteryRules
import me.blog.korn123.gugudan.domain.TimeAttackBoardEngine
import me.blog.korn123.gugudan.domain.buildReviewQuestions
import me.blog.korn123.gugudan.model.AnswerRecord
import me.blog.korn123.gugudan.model.FeedbackCue
import me.blog.korn123.gugudan.model.FeedbackState
import me.blog.korn123.gugudan.model.GameMode
import me.blog.korn123.gugudan.model.GugudanUiState
import me.blog.korn123.gugudan.model.HallOfFameBoard
import me.blog.korn123.gugudan.model.HallOfFameBoardType
import me.blog.korn123.gugudan.model.HallOfFameEntry
import me.blog.korn123.gugudan.model.InputMode
import me.blog.korn123.gugudan.model.Screen
import me.blog.korn123.gugudan.model.SpeedRankingBoard
import me.blog.korn123.gugudan.model.SpeedRankingEntry
import me.blog.korn123.gugudan.model.TIME_ATTACK_COUNTDOWN_STEP_MILLIS
import me.blog.korn123.gugudan.model.TIME_ATTACK_UPCOMING_COUNT
import me.blog.korn123.gugudan.model.TableScope
import me.blog.korn123.gugudan.model.TimeAttackBoard
import me.blog.korn123.gugudan.model.WrongAnswerSummary
import me.blog.korn123.gugudan.model.appendKeypadDigit
import me.blog.korn123.gugudan.model.completedPracticeDan
import me.blog.korn123.gugudan.model.keypadAnswerValue
import me.blog.korn123.gugudan.model.nextTimeAttackCountdown
import me.blog.korn123.gugudan.model.removeKeypadDigit
import me.blog.korn123.gugudan.model.shiftTimeAttackQuestion
import me.blog.korn123.gugudan.model.startPracticeForDan
import me.blog.korn123.gugudan.model.startReviewSession
import me.blog.korn123.gugudan.model.withTableScope
import me.blog.korn123.gugudan.model.withTimeAttackBoard
import me.blog.korn123.gugudan.model.withTimeAttackCountdownStart
import me.blog.korn123.gugudan.model.withTimeAttackQueue

@OptIn(ExperimentalCoroutinesApi::class)
class GugudanViewModel @JvmOverloads constructor(
    application: Application,
    private val wrongAnswerRepository: WrongAnswerRepository = application.defaultWrongAnswerRepository(),
    private val tableMasteryRepository: TableMasteryRepository = application.defaultTableMasteryRepository(),
    private val hallOfFameRepository: HallOfFameRepository = application.defaultHallOfFameRepository(),
    private val hallOfFameNicknameRepository: HallOfFameNicknameRepository = application.defaultHallOfFameNicknameRepository(),
    private val feedbackSettingsRepository: FeedbackSettingsRepository = application.defaultFeedbackSettingsRepository(),
    private val feedbackPlayer: FeedbackPlayer = application.defaultFeedbackPlayer(),
    private val speedRankingRepository: SpeedRankingRepository = application.defaultSpeedRankingRepository(),
    private val elapsedTimeSource: ElapsedTimeSource = application.defaultElapsedTimeSource(),
) : AndroidViewModel(application) {
    private val prefs = application.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)

    private val _uiState =
        MutableStateFlow(
            GugudanUiState(
                bestTimeAttackScore = prefs.getInt(KEY_BEST_TIME_ATTACK, 0),
                feedbackSettings = feedbackSettingsRepository.load(),
                nicknameInput = hallOfFameNicknameRepository.load(),
            ),
        )
    val uiState: StateFlow<GugudanUiState> = _uiState.asStateFlow()

    /** 명예의 전당 화면에서 지금 보고 있는 조합(연습 범위 × 답 입력 방식)입니다. */
    private val hallOfFameBoard =
        MutableStateFlow(HallOfFameBoard(TableScope.BASIC, InputMode.MULTIPLE_CHOICE))

    /** 10문제 소요 시간을 재는 스톱워치입니다. 단조 시계를 주입받아 테스트할 수 있습니다. */
    private val speedStopwatch = SpeedStopwatch(elapsedTimeSource)

    init {
        // 저장된 단별 정복 기록을 화면 상태에 반영합니다(단일 진실 공급원은 _uiState).
        viewModelScope.launch {
            tableMasteryRepository.observeAll().collect { masteries ->
                val byDan = masteries.associateBy { it.dan }
                _uiState.update { state -> state.copy(tableMasteries = byDan) }
            }
        }

        // 화면에서 고른 조합의 명예의 전당 Top 10을 따라갑니다.
        viewModelScope.launch {
            hallOfFameBoard
                .flatMapLatest { board -> hallOfFameRepository.observeTop(board) }
                .collect { entries ->
                    _uiState.update { state -> state.copy(hallOfFameEntries = entries) }
                }
        }

        // 같은 조합의 10문제 최단시간 Top 10도 함께 따라갑니다.
        viewModelScope.launch {
            hallOfFameBoard
                .flatMapLatest { board ->
                    speedRankingRepository.observeTop(
                        SpeedRankingBoard(tableScope = board.tableScope, inputMode = board.inputMode),
                    )
                }
                .collect { entries ->
                    _uiState.update { state -> state.copy(speedRankingEntries = entries) }
                }
        }
    }

    /** 오답 노트에 표시할 활성 오답 목록입니다. */
    val activeWrongAnswers: StateFlow<List<WrongAnswerSummary>> =
        wrongAnswerRepository
            .observeActiveWrongAnswers()
            .stateIn(
                scope = viewModelScope,
                started = SharingStarted.Eagerly,
                initialValue = emptyList(),
            )

    /** 홈 화면 오답 노트 배지에 표시할 복습 대상 개수입니다. */
    val activeWrongAnswerCount: StateFlow<Int> =
        wrongAnswerRepository
            .observeActiveCount()
            .stateIn(
                scope = viewModelScope,
                started = SharingStarted.Eagerly,
                initialValue = 0,
            )

    private var timerJob: Job? = null
    private var advanceJob: Job? = null
    private var elapsedJob: Job? = null
    private var countdownJob: Job? = null

    fun selectGameMode(mode: GameMode) {
        _uiState.update { state ->
            val scopeTables = state.tableScope.tables
            val defaultTables =
                if (mode == GameMode.STAGE_PRACTICE && state.selectedTables.size == scopeTables.count()) {
                    setOf(scopeTables.first)
                } else if (mode != GameMode.STAGE_PRACTICE) {
                    scopeTables.toSet()
                } else {
                    state.selectedTables
                }
            state.copy(gameMode = mode, selectedTables = defaultTables)
        }
    }

    /**
     * 홈에서 연습 범위(2~9단 / 10~19단)를 바꿉니다.
     * 단별 정복 별점은 2~9단 기준 그대로라 확장 범위 연습에는 매기지 않습니다.
     */
    fun selectTableScope(scope: TableScope) {
        _uiState.update { state -> state.withTableScope(scope) }
    }

    fun selectInputMode(mode: InputMode) {
        _uiState.update { it.copy(inputMode = mode) }
    }

    /** 소리 피드백을 켜고 끕니다. 설정은 SharedPreferences에 바로 저장합니다. */
    fun toggleSoundFeedback() {
        val settings = _uiState.value.feedbackSettings.toggleSound()
        _uiState.update { it.copy(feedbackSettings = settings) }
        feedbackSettingsRepository.save(settings)
    }

    /** 진동 피드백을 켜고 끕니다. 설정은 SharedPreferences에 바로 저장합니다. */
    fun toggleVibrationFeedback() {
        val settings = _uiState.value.feedbackSettings.toggleVibration()
        _uiState.update { it.copy(feedbackSettings = settings) }
        feedbackSettingsRepository.save(settings)
    }

    /** 설정과 피드백 장치 상태를 반영해 소리·진동을 냅니다. */
    private fun emitFeedback(cue: FeedbackCue?) {
        val plan = FeedbackRules.plan(cue = cue, settings = _uiState.value.feedbackSettings) ?: return
        feedbackPlayer.play(plan)
    }

    fun toggleTable(table: Int) {
        if (table !in _uiState.value.tableScope.tables) return
        _uiState.update { state ->
            val current = state.selectedTables
            val updated =
                if (current.contains(table)) {
                    if (current.size > 1) current - table else current
                } else {
                    current + table
                }
            state.copy(selectedTables = updated)
        }
    }

    fun selectAllTables() {
        _uiState.update { it.copy(selectedTables = it.tableScope.tables.toSet()) }
    }

    fun openTable() {
        countdownJob?.cancel()
        elapsedJob?.cancel()
        speedStopwatch.reset()
        _uiState.update { state ->
            state.copy(
                screen = Screen.Table,
                highlightedMultiplier = null,
            )
        }
    }

    fun openWrongAnswers() {
        countdownJob?.cancel()
        timerJob?.cancel()
        advanceJob?.cancel()
        elapsedJob?.cancel()
        speedStopwatch.reset()
        _uiState.update { state ->
            state.copy(
                screen = Screen.WrongAnswers,
                feedback = null,
                keypadInput = "",
            )
        }
    }

    /** 홈에서 명예의 전당 화면을 엽니다. 처음에는 60초 타임어택 보드와 홈에서 고른 범위·입력 방식을 보여 줍니다. */
    fun openHallOfFame() {
        openHallOfFameBoard(HallOfFameBoardType.TIME_ATTACK)
    }

    /** 결과 화면에서 10문제 최단시간 보드를 바로 엽니다. */
    fun openSpeedRanking() {
        openHallOfFameBoard(HallOfFameBoardType.SPEED_RANKING)
    }

    private fun openHallOfFameBoard(type: HallOfFameBoardType) {
        countdownJob?.cancel()
        timerJob?.cancel()
        advanceJob?.cancel()
        elapsedJob?.cancel()
        speedStopwatch.reset()
        val board = HallOfFameBoard(tableScope = _uiState.value.tableScope, inputMode = _uiState.value.inputMode)
        hallOfFameBoard.value = board
        _uiState.update { state ->
            state.copy(
                screen = Screen.HallOfFame,
                feedback = null,
                keypadInput = "",
                hallOfFameBoard = board,
                hallOfFameBoardType = type,
            )
        }
    }

    /** 명예의 전당 화면 위쪽에서 60초 타임어택 보드와 10문제 최단시간 보드를 전환합니다. */
    fun selectHallOfFameBoardType(type: HallOfFameBoardType) {
        _uiState.update { state -> state.copy(hallOfFameBoardType = type) }
    }

    /** 명예의 전당 화면에서 연습 범위 필터를 바꿉니다. */
    fun selectHallOfFameScope(scope: TableScope) {
        selectHallOfFameBoard(hallOfFameBoard.value.copy(tableScope = scope))
    }

    /** 명예의 전당 화면에서 답 입력 방식 필터를 바꿉니다. */
    fun selectHallOfFameInputMode(mode: InputMode) {
        selectHallOfFameBoard(hallOfFameBoard.value.copy(inputMode = mode))
    }

    private fun selectHallOfFameBoard(board: HallOfFameBoard) {
        if (board == hallOfFameBoard.value) return
        hallOfFameBoard.value = board
        _uiState.update { state -> state.copy(hallOfFameBoard = board) }
    }

    /** 결과 화면의 닉네임 입력을 반영합니다(최대 길이까지만). */
    fun updateHallOfFameNickname(nickname: String) {
        val limited = nickname.take(HallOfFameRules.NICKNAME_MAX_LENGTH)
        _uiState.update { state -> state.copy(nicknameInput = limited) }
    }

    /**
     * 60초 타임어택 결과를 명예의 전당에 한 번 등록합니다.
     * 등록 뒤에는 최근 닉네임을 SharedPreferences에 남기고, 화면은 순위를 보여 줍니다.
     */
    fun submitHallOfFame() {
        val state = _uiState.value
        if (!state.canRegisterHallOfFame || state.isRegisteringHallOfFame) return
        val nickname = HallOfFameRules.normalizeNickname(state.nicknameInput) ?: return

        _uiState.update { it.copy(isRegisteringHallOfFame = true) }
        viewModelScope.launch {
            val submission =
                hallOfFameRepository.submit(
                    HallOfFameEntry(
                        nickname = nickname,
                        score = state.score,
                        accuracy = state.accuracyPercent,
                        maxCombo = state.maxCombo,
                        achievedAt = System.currentTimeMillis(),
                        tableScope = state.tableScope,
                        inputMode = state.inputMode,
                    ),
                )
            hallOfFameNicknameRepository.save(nickname)
            _uiState.update {
                it.copy(
                    hallOfFameSubmission = submission,
                    nicknameInput = nickname,
                    isRegisteringHallOfFame = false,
                )
            }
        }
    }

    /** 지금 화면에서 고른 조합의 명예의 전당 기록을 모두 지웁니다. */
    fun clearHallOfFame() {
        val board = _uiState.value.hallOfFameBoard
        viewModelScope.launch {
            hallOfFameRepository.clear(board)
        }
    }

    /**
     * 10문제 최단시간 기록을 랭킹에 한 번 등록합니다.
     * 10문제를 모두 맞힌 판만 등록할 수 있고, 등록 뒤에는 최근 닉네임을 SharedPreferences에 남깁니다.
     */
    fun submitSpeedRanking() {
        val state = _uiState.value
        if (!state.canRegisterSpeedRanking || state.isRegisteringSpeedRanking) return
        val nickname = HallOfFameRules.normalizeNickname(state.nicknameInput) ?: return
        if (!SpeedRankingRules.isEligible(correctCount = state.correctCount, totalCount = state.records.size)) return

        _uiState.update { it.copy(isRegisteringSpeedRanking = true) }
        viewModelScope.launch {
            val submission =
                speedRankingRepository.submit(
                    SpeedRankingEntry(
                        nickname = nickname,
                        elapsedMillis = state.elapsedMillis,
                        gameMode = state.gameMode,
                        achievedAt = System.currentTimeMillis(),
                        tableScope = state.tableScope,
                        inputMode = state.inputMode,
                    ),
                )
            hallOfFameNicknameRepository.save(nickname)
            _uiState.update {
                it.copy(
                    speedRankingSubmission = submission,
                    nicknameInput = nickname,
                    isRegisteringSpeedRanking = false,
                )
            }
        }
    }

    /** 지금 화면에서 고른 조합의 10문제 최단시간 기록을 모두 지웁니다. */
    fun clearSpeedRanking() {
        val board = _uiState.value.hallOfFameBoard
        viewModelScope.launch {
            speedRankingRepository.clear(SpeedRankingBoard(tableScope = board.tableScope, inputMode = board.inputMode))
        }
    }

    /**
     * 10문제 소요 시간을 재기 시작하고, 플레이 화면에서 0.1초마다 경과 시간을 갱신합니다.
     * 시간은 첫 문제가 나온 순간부터 마지막 답을 제출한 순간까지 셉니다.
     */
    private fun startSpeedStopwatch() {
        speedStopwatch.start()
        elapsedJob?.cancel()
        _uiState.update { state -> state.copy(elapsedMillis = 0L) }
        elapsedJob =
            viewModelScope.launch {
                while (true) {
                    delay(ELAPSED_UPDATE_INTERVAL_MILLIS)
                    if (!speedStopwatch.isRunning || _uiState.value.screen != Screen.Play) break
                    val elapsed = speedStopwatch.elapsedMillis()
                    _uiState.update { state -> state.copy(elapsedMillis = elapsed) }
                }
            }
    }

    /** 스톱워치를 멈추고 마지막 경과 시간을 화면 상태에 남깁니다. 재고 있지 않았으면 0입니다. */
    private fun stopSpeedStopwatch() {
        speedStopwatch.stop()
        elapsedJob?.cancel()
        elapsedJob = null
        val elapsed = speedStopwatch.elapsedMillis()
        _uiState.update { state ->
            if (state.elapsedMillis == elapsed) state else state.copy(elapsedMillis = elapsed)
        }
    }

    fun selectTableDan(dan: Int) {
        if (dan !in _uiState.value.tableScope.tables) return
        _uiState.update { state ->
            if (state.tableDan == dan) return@update state
            state.copy(
                tableDan = dan,
                highlightedMultiplier = null,
            )
        }
    }

    fun toggleTableRow(multiplier: Int) {
        if (multiplier !in _uiState.value.tableScope.multipliers) return
        _uiState.update { state ->
            state.copy(
                highlightedMultiplier =
                    if (state.highlightedMultiplier == multiplier) null else multiplier,
            )
        }
    }

    /** 학습표에서 고른 단만 대상으로, 현재 답 입력 방식을 유지한 채 단별 연습을 바로 시작합니다. */
    fun startPracticeForDan(dan: Int) {
        countdownJob?.cancel()
        timerJob?.cancel()
        advanceJob?.cancel()

        val scope = _uiState.value.tableScope
        val target = dan.coerceIn(scope.tables.first, scope.tables.last)
        val firstQuestion =
            GugudanEngine.generateQuestion(
                tables = setOf(target),
                multipliers = scope.multipliers,
                choiceCount = _uiState.value.inputMode.questionChoiceCount,
            )
        _uiState.update { state ->
            state.startPracticeForDan(
                dan = target,
                firstQuestion = firstQuestion,
                totalQuestions = GugudanEngine.DEFAULT_QUIZ_COUNT,
            )
        }
        // 단별 연습은 10문제 최단시간 측정 대상입니다.
        startSpeedStopwatch()
    }

    fun startGame() {
        countdownJob?.cancel()
        timerJob?.cancel()
        advanceJob?.cancel()
        elapsedJob?.cancel()

        val current = _uiState.value
        val activeTables =
            if (current.gameMode == GameMode.STAGE_PRACTICE) {
                current.selectedTables
            } else {
                current.tableScope.tables.toSet()
            }

        // 60초 타임어택 보기 그리드 모드(2×2·3×3·4×4)는 '열린 보드 유지 · 1칸 교체' 보드를 따로 만듭니다.
        // 키패드 타임어택과 다른 모드는 기존처럼 문제마다 보기를 새로 섞습니다.
        val board = startTimeAttackBoardIfSupported(current, activeTables)

        // 60초 타임어택은 현재 문제와 다음 미리보기 2문제를 함께 만들고,
        // 다른 모드는 기존처럼 현재 문제 1개만 만듭니다.
        val questions =
            when {
                board != null -> board.questions
                current.gameMode == GameMode.TIME_ATTACK ->
                    GugudanEngine.generateQuestionQueue(
                        count = 1 + TIME_ATTACK_UPCOMING_COUNT,
                        tables = activeTables,
                        multipliers = current.tableScope.multipliers,
                        choiceCount = current.inputMode.questionChoiceCount,
                    )
                else ->
                    listOf(
                        GugudanEngine.generateQuestion(
                            tables = activeTables,
                            multipliers = current.tableScope.multipliers,
                            choiceCount = current.inputMode.questionChoiceCount,
                        ),
                    )
            }
        _uiState.update {
            val reset =
                it.copy(
                    screen = Screen.Play,
                    currentQuestion = questions.first(),
                    upcomingQuestions = emptyList(),
                    boardChoices = emptyList(),
                    questionIndex = 0,
                    totalQuestions = GugudanEngine.DEFAULT_QUIZ_COUNT,
                    remainingSeconds = GugudanEngine.TIME_ATTACK_SECONDS,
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
            val prepared = if (board != null) reset.withTimeAttackBoard(board) else reset.withTimeAttackQueue(questions)
            // 60초 타임어택 본 게임은 문제·보드를 미리 준비해 둔 채 3 → 2 → 1 카운트다운 뒤에 60초 타이머를 시작합니다.
            if (current.gameMode == GameMode.TIME_ATTACK) {
                prepared.withTimeAttackCountdownStart()
            } else {
                prepared
            }
        }

        if (current.gameMode == GameMode.TIME_ATTACK) {
            speedStopwatch.reset()
            startCountdownThenTimer()
        } else {
            startSpeedStopwatch()
        }
    }

    /**
     * 60초 타임어택 시작 전 3 → 2 → 1 카운트다운을 진행하고, 카운트다운이 끝난 뒤에만 60초 타이머를 시작합니다.
     * 카운트다운 중에는 답 입력이 무시되고, 뒤로가기·홈 이탈·재시작 시 이 job을 취소해 타이머가 시작되지 않게 합니다.
     */
    private fun startCountdownThenTimer() {
        countdownJob?.cancel()
        countdownJob =
            viewModelScope.launch {
                while (_uiState.value.countdownValue != null) {
                    delay(TIME_ATTACK_COUNTDOWN_STEP_MILLIS)
                    _uiState.update { state -> state.nextTimeAttackCountdown() }
                }
                val state = _uiState.value
                if (state.screen == Screen.Play && state.isTimeAttackRun && !state.isCountingDown) {
                    startTimer()
                }
            }
    }

    /** 60초 타임어택 보기 그리드 판이면 열린 보드와 첫 문제 큐를, 아니면 `null`을 돌려줍니다. */
    private fun startTimeAttackBoardIfSupported(
        state: GugudanUiState,
        activeTables: Set<Int>,
    ): TimeAttackBoard? {
        if (state.gameMode != GameMode.TIME_ATTACK || !state.inputMode.isChoiceGrid) return null
        return TimeAttackBoardEngine.start(
            choiceCount = state.inputMode.choiceCount,
            tables = activeTables,
            multipliers = state.tableScope.multipliers,
        )
    }

    /** 결과 화면의 '다시 하기'입니다. 오답 연습이었다면 같은 오답으로 다시 시작합니다. */
    fun retryGame() {
        if (_uiState.value.isReviewSession) {
            startReviewPractice()
        } else {
            startGame()
        }
    }

    /**
     * 지금 활성 오답으로 오답 집중 연습을 시작합니다.
     * 복습 대상이 없으면 오답 노트로 돌아갑니다.
     */
    fun startReviewPractice() {
        countdownJob?.cancel()
        timerJob?.cancel()
        advanceJob?.cancel()
        // 오답 집중 연습은 10문제 최단시간 측정 대상이 아니므로 이전 스톱워치를 버립니다.
        elapsedJob?.cancel()
        elapsedJob = null
        speedStopwatch.reset()
        val inputMode = _uiState.value.inputMode
        viewModelScope.launch {
            val activeWrongAnswers = wrongAnswerRepository.getActiveWrongAnswers()
            if (activeWrongAnswers.isEmpty()) {
                _uiState.update { state ->
                    state.copy(
                        screen = Screen.WrongAnswers,
                        isReviewSession = false,
                        reviewQuestions = emptyList(),
                        feedback = null,
                        keypadInput = "",
                    )
                }
                return@launch
            }
            val questions = buildReviewQuestions(activeWrongAnswers, choiceCount = inputMode.questionChoiceCount)
            _uiState.update { state -> state.startReviewSession(questions) }
        }
    }

    /** 오답 노트에서 문제 한 건을 복습 완료로 표시합니다. */
    fun releaseWrongAnswer(
        left: Int,
        right: Int,
    ) {
        viewModelScope.launch {
            wrongAnswerRepository.deactivate(left = left, right = right)
        }
    }

    /** 오답 노트를 모두 비웁니다. 누적 오답 이력은 DB에 남습니다. */
    fun clearWrongAnswers() {
        viewModelScope.launch {
            wrongAnswerRepository.clearActive()
        }
    }

    fun submitAnswer(selected: Int) {
        val state = _uiState.value
        // 60초 타임어택 시작 전 카운트다운 중에는 보기 클릭·직접 입력 제출을 모두 무시합니다.
        if (state.isCountingDown) return
        val question = state.currentQuestion ?: return
        if (state.feedback != null) return

        val isCorrect = selected == question.answer
        val nextCombo = if (isCorrect) state.combo + 1 else 0
        val nextMaxCombo = maxOf(state.maxCombo, nextCombo)
        val earned = if (isCorrect) GugudanEngine.calculatePoints(nextCombo) else 0
        val record = AnswerRecord(question = question, selectedAnswer = selected)

        // 10문제 모드의 마지막 문제를 제출한 순간에 소요 시간을 멈춥니다.
        // 풀이 뒤 피드백 지연과 결과 화면 전환 시간은 기록에 넣지 않습니다.
        val isLastSpeedAnswer = state.isSpeedRun && state.records.size + 1 >= state.totalQuestions
        if (isLastSpeedAnswer) speedStopwatch.stop()
        val elapsedMillis = if (isLastSpeedAnswer) speedStopwatch.elapsedMillis() else state.elapsedMillis

        if (isCorrect && state.isReviewSession) {
            viewModelScope.launch {
                wrongAnswerRepository.recordReviewCorrect(
                    left = question.left,
                    right = question.right,
                )
            }
        } else if (!isCorrect) {
            viewModelScope.launch {
                wrongAnswerRepository.recordWrongAnswer(
                    left = question.left,
                    right = question.right,
                    userAnswer = selected,
                )
            }
        }

        _uiState.update {
            it.copy(
                score = it.score + earned,
                combo = nextCombo,
                maxCombo = nextMaxCombo,
                records = it.records + record,
                keypadInput = "",
                elapsedMillis = elapsedMillis,
                feedback =
                    FeedbackState(
                        selectedAnswer = selected,
                        isCorrect = isCorrect,
                        correctAnswer = question.answer,
                    ),
            )
        }

        emitFeedback(FeedbackRules.answerCue(isCorrect = isCorrect, combo = nextCombo))

        advanceJob?.cancel()
        advanceJob =
            viewModelScope.launch {
                delay(if (isCorrect) 320L else 700L)
                moveToNextQuestion()
            }
    }

    fun appendDigit(digit: Int) {
        if (_uiState.value.feedback != null || _uiState.value.isCountingDown) return
        _uiState.update { it.appendKeypadDigit(digit) }
    }

    fun backspaceDigit() {
        if (_uiState.value.feedback != null || _uiState.value.isCountingDown) return
        _uiState.update { it.removeKeypadDigit() }
    }

    fun submitKeypad() {
        if (_uiState.value.isCountingDown) return
        val value = _uiState.value.keypadAnswerValue() ?: return
        submitAnswer(value)
    }

    fun exitToHome() {
        countdownJob?.cancel()
        countdownJob = null
        timerJob?.cancel()
        advanceJob?.cancel()
        elapsedJob?.cancel()
        elapsedJob = null
        speedStopwatch.reset()
        _uiState.update {
            it.copy(
                screen = Screen.Home,
                feedback = null,
                keypadInput = "",
                highlightedMultiplier = null,
                upcomingQuestions = emptyList(),
                boardChoices = emptyList(),
                countdownValue = null,
                isReviewSession = false,
                reviewQuestions = emptyList(),
                elapsedMillis = 0L,
            )
        }
    }

    /** 오답 연습을 중간에 그만두고 오답 노트로 돌아갑니다. */
    fun exitReviewToNotebook() {
        countdownJob?.cancel()
        countdownJob = null
        timerJob?.cancel()
        advanceJob?.cancel()
        elapsedJob?.cancel()
        elapsedJob = null
        speedStopwatch.reset()
        _uiState.update {
            it.copy(
                screen = Screen.WrongAnswers,
                feedback = null,
                keypadInput = "",
                upcomingQuestions = emptyList(),
                boardChoices = emptyList(),
                countdownValue = null,
                isReviewSession = false,
                reviewQuestions = emptyList(),
                elapsedMillis = 0L,
            )
        }
    }

    private fun startTimer() {
        // 카운트다운이 끝나기 전에는 60초 타이머를 시작하지 않습니다.
        if (_uiState.value.isCountingDown) return
        timerJob =
            viewModelScope.launch {
                while (_uiState.value.remainingSeconds > 0 && _uiState.value.screen == Screen.Play) {
                    delay(1000L)
                    _uiState.update { state ->
                        val next = (state.remainingSeconds - 1).coerceAtLeast(0)
                        state.copy(remainingSeconds = next)
                    }
                    if (_uiState.value.remainingSeconds == 0) {
                        finishGame()
                        break
                    }
                }
            }
    }

    private fun moveToNextQuestion() {
        val state = _uiState.value
        if (state.screen != Screen.Play) return

        if (state.isReviewSession) {
            val nextIndex = state.questionIndex + 1
            if (nextIndex >= state.reviewQuestions.size) {
                finishGame()
                return
            }
            _uiState.update {
                it.copy(
                    currentQuestion = state.reviewQuestions[nextIndex],
                    upcomingQuestions = emptyList(),
                    boardChoices = emptyList(),
                    questionIndex = nextIndex,
                    feedback = null,
                    keypadInput = "",
                )
            }
            return
        }

        val nextIndex = state.questionIndex + 1
        if (state.gameMode != GameMode.TIME_ATTACK && nextIndex >= state.totalQuestions) {
            finishGame()
            return
        }

        val activeTables =
            if (state.gameMode == GameMode.STAGE_PRACTICE) {
                state.selectedTables
            } else {
                state.tableScope.tables.toSet()
            }
        if (state.gameMode == GameMode.TIME_ATTACK) {
            if (state.isTimeAttackBoardRun) {
                advanceTimeAttackBoard(state, activeTables)?.let { return }
            }
            // 미리보기 큐의 마지막 문제(나오는 순서상 바로 앞 문제)와 겹치지 않는 새 문제를 만들어
            // 큐를 FIFO로 한 칸 당깁니다: upcoming[0] → 현재, upcoming[1] → upcoming[0], 새 문제 → 마지막.
            val previousForNew = state.upcomingQuestions.lastOrNull() ?: state.currentQuestion
            val newQuestion =
                GugudanEngine.generateQuestion(
                    tables = activeTables,
                    multipliers = state.tableScope.multipliers,
                    previous = previousForNew,
                    choiceCount = state.inputMode.questionChoiceCount,
                )
            _uiState.update { it.shiftTimeAttackQuestion(newQuestion) }
            return
        }

        val nextQuestion =
            GugudanEngine.generateQuestion(
                tables = activeTables,
                multipliers = state.tableScope.multipliers,
                previous = state.currentQuestion,
                choiceCount = state.inputMode.questionChoiceCount,
            )

        _uiState.update {
            it.copy(
                currentQuestion = nextQuestion,
                upcomingQuestions = emptyList(),
                boardChoices = emptyList(),
                questionIndex = nextIndex,
                feedback = null,
                keypadInput = "",
            )
        }
    }

    /**
     * 60초 타임어택 보기 그리드 판을 한 턴 진행합니다.
     *
     * 보드에서 현재 문제의 정답 카드가 있던 1칸만 새 곱으로 바뀌고, 나머지 칸은 값·위치를 그대로 둡니다.
     * 진행한 경우 `true`를 돌려주고, 보드를 유지할 수 없으면 `false`를 돌려 기존 전체 셔플 폴백에 맡깁니다.
     */
    private fun advanceTimeAttackBoard(
        state: GugudanUiState,
        activeTables: Set<Int>,
    ): Boolean {
        val current = state.currentQuestion ?: return false
        val step =
            TimeAttackBoardEngine.advance(
                board = state.boardChoices,
                current = current,
                upcoming = state.upcomingQuestions,
                tables = activeTables,
                multipliers = state.tableScope.multipliers,
            )
        if (step == null || step.questions.isEmpty()) return false
        _uiState.update { it.shiftTimeAttackQuestion(step.questions.first(), step.choices) }
        return true
    }

    private fun finishGame() {
        countdownJob?.cancel()
        countdownJob = null
        timerJob?.cancel()
        advanceJob?.cancel()
        stopSpeedStopwatch()

        val finishedState = _uiState.value
        val practiceDan = finishedState.completedPracticeDan()
        val practiceAccuracy =
            TableMasteryRules.accuracy(
                correctCount = finishedState.correctCount,
                totalCount = finishedState.records.size,
            )
        val isNewBestScore =
            finishedState.gameMode == GameMode.TIME_ATTACK &&
                !finishedState.isReviewSession &&
                finishedState.score > finishedState.bestTimeAttackScore

        _uiState.update { state ->
            val newBest = if (isNewBestScore) state.score else state.bestTimeAttackScore
            if (isNewBestScore) {
                prefs.edit().putInt(KEY_BEST_TIME_ATTACK, newBest).apply()
            }
            state.copy(
                screen = Screen.Result,
                feedback = null,
                keypadInput = "",
                upcomingQuestions = emptyList(),
                boardChoices = emptyList(),
                countdownValue = null,
                bestTimeAttackScore = newBest,
                isNewBestScore = isNewBestScore,
                lastMasteryResult = null,
            )
        }

        // 단별 연습은 최고 별 갱신 여부를 DB 저장 뒤에 알 수 있으므로, 종료 피드백을 그때 냅니다.
        if (practiceDan == null) {
            emitFeedback(
                FeedbackRules.resultCue(isNewBestScore = isNewBestScore, isNewBestMastery = false),
            )
        }

        if (practiceDan != null) {
            viewModelScope.launch {
                val update =
                    tableMasteryRepository.recordPractice(
                        dan = practiceDan,
                        accuracy = practiceAccuracy,
                    )
                _uiState.update { state -> state.copy(lastMasteryResult = update) }
                emitFeedback(
                    FeedbackRules.resultCue(
                        isNewBestScore = isNewBestScore,
                        isNewBestMastery = update.isNewBest,
                    ),
                )
            }
        }
    }

    override fun onCleared() {
        super.onCleared()
        countdownJob?.cancel()
        timerJob?.cancel()
        advanceJob?.cancel()
        elapsedJob?.cancel()
        feedbackPlayer.release()
    }

    companion object {
        private const val PREFS_NAME = "gugudan_prefs"
        private const val KEY_BEST_TIME_ATTACK = "best_time_attack_score"

        /** 플레이 화면의 소요 시간 표시를 갱신하는 주기(밀리초)입니다. */
        private const val ELAPSED_UPDATE_INTERVAL_MILLIS = 100L
    }
}

private fun Application.defaultWrongAnswerRepository(): WrongAnswerRepository =
    (this as? GugudanApplication)?.wrongAnswerRepository
        ?: DefaultWrongAnswerRepository(GugudanDatabase.getInstance(this).wrongAnswerDao())

private fun Application.defaultTableMasteryRepository(): TableMasteryRepository =
    (this as? GugudanApplication)?.tableMasteryRepository
        ?: DefaultTableMasteryRepository(GugudanDatabase.getInstance(this).tableMasteryDao())

private fun Application.defaultHallOfFameRepository(): HallOfFameRepository =
    (this as? GugudanApplication)?.hallOfFameRepository
        ?: DefaultHallOfFameRepository(GugudanDatabase.getInstance(this).hallOfFameDao())

private fun Application.defaultHallOfFameNicknameRepository(): HallOfFameNicknameRepository =
    (this as? GugudanApplication)?.hallOfFameNicknameRepository
        ?: DefaultHallOfFameNicknameRepository(this)

private fun Application.defaultFeedbackSettingsRepository(): FeedbackSettingsRepository =
    (this as? GugudanApplication)?.feedbackSettingsRepository
        ?: DefaultFeedbackSettingsRepository(this)

private fun Application.defaultFeedbackPlayer(): FeedbackPlayer =
    (this as? GugudanApplication)?.feedbackPlayer
        ?: SoundHapticFeedbackPlayer(this)

private fun Application.defaultSpeedRankingRepository(): SpeedRankingRepository =
    (this as? GugudanApplication)?.speedRankingRepository
        ?: DefaultSpeedRankingRepository(GugudanDatabase.getInstance(this).speedRankingDao())

private fun Application.defaultElapsedTimeSource(): ElapsedTimeSource =
    (this as? GugudanApplication)?.elapsedTimeSource ?: SystemElapsedTimeSource
