package me.blog.korn123.gugudan.ui

import android.app.Application
import android.content.Context
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import me.blog.korn123.gugudan.domain.GugudanEngine
import me.blog.korn123.gugudan.model.AnswerRecord
import me.blog.korn123.gugudan.model.FeedbackState
import me.blog.korn123.gugudan.model.GameMode
import me.blog.korn123.gugudan.model.GugudanUiState
import me.blog.korn123.gugudan.model.InputMode
import me.blog.korn123.gugudan.model.MULTIPLIER_RANGE
import me.blog.korn123.gugudan.model.Screen
import me.blog.korn123.gugudan.model.TABLE_RANGE
import me.blog.korn123.gugudan.model.startPracticeForDan

class GugudanViewModel(
    application: Application,
) : AndroidViewModel(application) {
    private val prefs = application.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)

    private val _uiState =
        MutableStateFlow(
            GugudanUiState(
                bestTimeAttackScore = prefs.getInt(KEY_BEST_TIME_ATTACK, 0),
            ),
        )
    val uiState: StateFlow<GugudanUiState> = _uiState.asStateFlow()

    private var timerJob: Job? = null
    private var advanceJob: Job? = null

    fun selectGameMode(mode: GameMode) {
        _uiState.update { state ->
            val defaultTables =
                if (mode == GameMode.STAGE_PRACTICE && state.selectedTables.size == 8) {
                    setOf(2)
                } else if (mode != GameMode.STAGE_PRACTICE) {
                    (2..9).toSet()
                } else {
                    state.selectedTables
                }
            state.copy(gameMode = mode, selectedTables = defaultTables)
        }
    }

    fun selectInputMode(mode: InputMode) {
        _uiState.update { it.copy(inputMode = mode) }
    }

    fun toggleTable(table: Int) {
        if (table !in 2..9) return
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
        _uiState.update { it.copy(selectedTables = (2..9).toSet()) }
    }

    fun openTable() {
        _uiState.update { state ->
            state.copy(
                screen = Screen.Table,
                highlightedMultiplier = null,
            )
        }
    }

    fun selectTableDan(dan: Int) {
        if (dan !in TABLE_RANGE) return
        _uiState.update { state ->
            if (state.tableDan == dan) return@update state
            state.copy(
                tableDan = dan,
                highlightedMultiplier = null,
            )
        }
    }

    fun toggleTableRow(multiplier: Int) {
        if (multiplier !in MULTIPLIER_RANGE) return
        _uiState.update { state ->
            state.copy(
                highlightedMultiplier =
                    if (state.highlightedMultiplier == multiplier) null else multiplier,
            )
        }
    }

    /** 학습표에서 고른 단만 대상으로, 현재 답 입력 방식을 유지한 채 단별 연습을 바로 시작합니다. */
    fun startPracticeForDan(dan: Int) {
        timerJob?.cancel()
        advanceJob?.cancel()

        val target = dan.coerceIn(TABLE_RANGE.first, TABLE_RANGE.last)
        val firstQuestion = GugudanEngine.generateQuestion(tables = setOf(target))
        _uiState.update { state ->
            state.startPracticeForDan(
                dan = target,
                firstQuestion = firstQuestion,
                totalQuestions = GugudanEngine.DEFAULT_QUIZ_COUNT,
            )
        }
    }

    fun startGame() {
        timerJob?.cancel()
        advanceJob?.cancel()

        val current = _uiState.value
        val activeTables =
            if (current.gameMode == GameMode.STAGE_PRACTICE) {
                current.selectedTables
            } else {
                (2..9).toSet()
            }

        val firstQuestion = GugudanEngine.generateQuestion(tables = activeTables)
        _uiState.update {
            it.copy(
                screen = Screen.Play,
                currentQuestion = firstQuestion,
                questionIndex = 0,
                totalQuestions = GugudanEngine.DEFAULT_QUIZ_COUNT,
                remainingSeconds = GugudanEngine.TIME_ATTACK_SECONDS,
                score = 0,
                combo = 0,
                maxCombo = 0,
                records = emptyList(),
                keypadInput = "",
                feedback = null,
                isNewBestScore = false,
            )
        }

        if (current.gameMode == GameMode.TIME_ATTACK) {
            startTimer()
        }
    }

    fun submitAnswer(selected: Int) {
        val state = _uiState.value
        val question = state.currentQuestion ?: return
        if (state.feedback != null) return

        val isCorrect = selected == question.answer
        val nextCombo = if (isCorrect) state.combo + 1 else 0
        val nextMaxCombo = maxOf(state.maxCombo, nextCombo)
        val earned = if (isCorrect) GugudanEngine.calculatePoints(nextCombo) else 0
        val record = AnswerRecord(question = question, selectedAnswer = selected)

        _uiState.update {
            it.copy(
                score = it.score + earned,
                combo = nextCombo,
                maxCombo = nextMaxCombo,
                records = it.records + record,
                keypadInput = "",
                feedback =
                    FeedbackState(
                        selectedAnswer = selected,
                        isCorrect = isCorrect,
                        correctAnswer = question.answer,
                    ),
            )
        }

        advanceJob?.cancel()
        advanceJob =
            viewModelScope.launch {
                delay(if (isCorrect) 320L else 700L)
                moveToNextQuestion()
            }
    }

    fun appendDigit(digit: Int) {
        val state = _uiState.value
        if (state.feedback != null) return
        if (state.keypadInput.length >= 2) return
        if (state.keypadInput.isEmpty() && digit == 0) return
        _uiState.update { it.copy(keypadInput = it.keypadInput + digit.toString()) }
    }

    fun backspaceDigit() {
        val state = _uiState.value
        if (state.feedback != null) return
        if (state.keypadInput.isNotEmpty()) {
            _uiState.update { it.copy(keypadInput = it.keypadInput.dropLast(1)) }
        }
    }

    fun submitKeypad() {
        val value = _uiState.value.keypadInput.toIntOrNull() ?: return
        submitAnswer(value)
    }

    fun exitToHome() {
        timerJob?.cancel()
        advanceJob?.cancel()
        _uiState.update {
            it.copy(
                screen = Screen.Home,
                feedback = null,
                keypadInput = "",
                highlightedMultiplier = null,
            )
        }
    }

    private fun startTimer() {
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

        val nextIndex = state.questionIndex + 1
        if (state.gameMode != GameMode.TIME_ATTACK && nextIndex >= state.totalQuestions) {
            finishGame()
            return
        }

        val activeTables =
            if (state.gameMode == GameMode.STAGE_PRACTICE) {
                state.selectedTables
            } else {
                (2..9).toSet()
            }
        val nextQuestion =
            GugudanEngine.generateQuestion(
                tables = activeTables,
                previous = state.currentQuestion,
            )

        _uiState.update {
            it.copy(
                currentQuestion = nextQuestion,
                questionIndex = nextIndex,
                feedback = null,
                keypadInput = "",
            )
        }
    }

    private fun finishGame() {
        timerJob?.cancel()
        advanceJob?.cancel()

        _uiState.update { state ->
            var newBest = state.bestTimeAttackScore
            var isNewBest = false
            if (state.gameMode == GameMode.TIME_ATTACK && state.score > state.bestTimeAttackScore) {
                newBest = state.score
                isNewBest = true
                prefs.edit().putInt(KEY_BEST_TIME_ATTACK, newBest).apply()
            }
            state.copy(
                screen = Screen.Result,
                feedback = null,
                keypadInput = "",
                bestTimeAttackScore = newBest,
                isNewBestScore = isNewBest,
            )
        }
    }

    override fun onCleared() {
        super.onCleared()
        timerJob?.cancel()
        advanceJob?.cancel()
    }

    companion object {
        private const val PREFS_NAME = "gugudan_prefs"
        private const val KEY_BEST_TIME_ATTACK = "best_time_attack_score"
    }
}
