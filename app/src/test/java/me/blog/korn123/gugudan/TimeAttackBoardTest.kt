package me.blog.korn123.gugudan

import me.blog.korn123.gugudan.domain.GugudanEngine
import me.blog.korn123.gugudan.domain.TimeAttackBoardEngine
import me.blog.korn123.gugudan.model.DEFAULT_CHOICE_COUNT
import me.blog.korn123.gugudan.model.EXTENDED_MULTIPLIER_RANGE
import me.blog.korn123.gugudan.model.EXTENDED_TABLE_RANGE
import me.blog.korn123.gugudan.model.GameMode
import me.blog.korn123.gugudan.model.GugudanUiState
import me.blog.korn123.gugudan.model.InputMode
import me.blog.korn123.gugudan.model.MULTIPLIER_RANGE
import me.blog.korn123.gugudan.model.Question
import me.blog.korn123.gugudan.model.Screen
import me.blog.korn123.gugudan.model.TIME_ATTACK_UPCOMING_COUNT
import me.blog.korn123.gugudan.model.shiftTimeAttackQuestion
import me.blog.korn123.gugudan.model.withTimeAttackBoard
import me.blog.korn123.gugudan.model.withTimeAttackQueue
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test
import kotlin.random.Random

/**
 * 60초 타임어택 보기 그리드 모드(2×2·3×3·4×4)의 '열린 보드 유지 · 1칸 교체 + 보드 기반 출제' 규칙을 확인합니다.
 *
 * - 시작: 보드 N칸이 모두 서로 다른 곱이고, 현재 + 미리보기 2문제의 정답이 모두 보드 안의 서로 다른 값입니다.
 * - 한 턴 진행: 정답 카드가 있던 1칸만 바뀌고 나머지 N-1칸은 값·위치가 그대로이며, 새 큐의 3문제 정답도 모두 보드에 있습니다.
 * - 20회 이상 연속 진행해도 보드 중복·정답 누락이 없습니다.
 * - 타임어택 키패드와 다른 게임 모드(단별 연습·랜덤 퀴즈·오답 집중 연습)는 보드를 쓰지 않고 기존 동작을 유지합니다.
 */
class TimeAttackBoardTest {
    private val gridModes = listOf(InputMode.MULTIPLE_CHOICE, InputMode.GRID_3X3, InputMode.GRID_4X4)
    private val basicTables = (2..9).toSet()
    private val extendedTables = EXTENDED_TABLE_RANGE.toSet()

    private fun startState(
        mode: InputMode,
        tables: Set<Int> = basicTables,
        multipliers: IntRange = MULTIPLIER_RANGE,
        seed: Int = 42,
    ): GugudanUiState {
        val board =
            TimeAttackBoardEngine.start(
                choiceCount = mode.choiceCount,
                tables = tables,
                multipliers = multipliers,
                random = Random(seed),
            )
        assertNotNull("${mode} 보드 생성 실패", board)
        return GugudanUiState(
            screen = Screen.Play,
            gameMode = GameMode.TIME_ATTACK,
            inputMode = mode,
        ).withTimeAttackBoard(board!!)
    }

    private fun assertBoardInvariants(
        state: GugudanUiState,
        tables: Set<Int>,
        multipliers: IntRange,
        label: String,
    ) {
        val board = state.boardChoices
        assertEquals("$label 보드 칸 수", state.inputMode.choiceCount, board.size)
        assertEquals("$label 보드 중복: $board", board.size, board.toSet().size)
        assertTrue("$label 보드 모드", state.isTimeAttackBoardRun)

        val questions = listOf(state.currentQuestion) + state.upcomingQuestions
        assertEquals("$label 큐 길이", 1 + TIME_ATTACK_UPCOMING_COUNT, questions.filterNotNull().size)
        val answers = questions.mapNotNull { it?.answer }
        assertEquals("$label 큐 정답은 서로 달라야 함: $answers", answers.size, answers.toSet().size)
        answers.forEach { answer ->
            assertTrue("$label 정답 $answer 이 보드에 없음: $board", answer in board)
        }
        questions.filterNotNull().forEach { question ->
            assertTrue("$label 단 ${question.left}", question.left in tables)
            assertTrue("$label 곱하는 수 ${question.right}", question.right in multipliers)
            assertTrue("$label 문제 정답이 보기에 있음", question.choices.contains(question.answer))
        }
        questions.filterNotNull().zipWithNext().forEach { (previous, next) ->
            assertTrue(
                "$label 연속 같은 (a, b): ${previous.left}×${previous.right}",
                previous.left != next.left || previous.right != next.right,
            )
        }
    }

    @Test
    fun start_fillsUniqueBoardAndQueueAnswersAreDistinctBoardValues() {
        gridModes.forEach { mode ->
            (1..20).forEach { seed ->
                val state = startState(mode = mode, seed = seed)
                assertBoardInvariants(state, basicTables, MULTIPLIER_RANGE, "${mode.name}#seed$seed")
            }
        }
    }

    @Test
    fun start_extendedScopeAlsoKeepsUniqueBoardAndDistinctQueueAnswers() {
        val multipliers = EXTENDED_MULTIPLIER_RANGE
        gridModes.forEach { mode ->
            (1..10).forEach { seed ->
                val state =
                    startState(
                        mode = mode,
                        tables = extendedTables,
                        multipliers = multipliers,
                        seed = seed,
                    )
                assertBoardInvariants(state, extendedTables, multipliers, "${mode.name}#extended#seed$seed")
                assertTrue(
                    "확장 범위 보드는 모두 10~361: ${state.boardChoices}",
                    state.boardChoices.all { it in 10..361 },
                )
            }
        }
    }

    @Test
    fun advance_replacesOnlyTheCurrentAnswerTileAtTheSamePosition() {
        gridModes.forEach { mode ->
            (1..10).forEach { seed ->
                val random = Random(seed * 31)
                val state = startState(mode = mode, seed = seed)
                val beforeBoard = state.boardChoices
                val current = state.currentQuestion!!
                val upcoming = state.upcomingQuestions

                val step =
                    TimeAttackBoardEngine.advance(
                        board = beforeBoard,
                        current = current,
                        upcoming = upcoming,
                        tables = basicTables,
                        multipliers = MULTIPLIER_RANGE,
                        random = random,
                    )
                assertNotNull("${mode.name}#seed$seed advance 결과", step)
                val result = step ?: error("${mode.name}#seed$seed advance 결과가 null")
                val afterBoard = result.choices

                // 정확히 1칸만 바뀌고 나머지 N-1칸은 값·위치가 그대로여야 합니다.
                val changedIndexes = beforeBoard.indices.filter { beforeBoard[it] != afterBoard[it] }
                assertEquals("${mode.name}#seed$seed 바뀐 칸 수: $changedIndexes", 1, changedIndexes.size)
                assertEquals(
                    "${mode.name}#seed$seed 정답 카드 칸이 바뀌어야 함",
                    beforeBoard.indexOf(current.answer),
                    changedIndexes.single(),
                )
                beforeBoard.indices.filter { it != changedIndexes.single() }.forEach { index ->
                    assertEquals("${mode.name}#seed$seed ${index}번 칸 유지", beforeBoard[index], afterBoard[index])
                }
                assertFalse(
                    "${mode.name}#seed$seed 새 숫자는 기존 보드에 없어야 함: ${afterBoard[changedIndexes.single()]}",
                    afterBoard[changedIndexes.single()] in beforeBoard,
                )
                assertEquals("${mode.name}#seed$seed 보드 중복 없음", afterBoard.size, afterBoard.toSet().size)

                val newQuestion = result.questions.single()
                assertEquals("새 문제 보기 스냅샷은 새 보드", afterBoard, newQuestion.choices)
                assertTrue("새 문제 정답이 새 보드에 있음", newQuestion.answer in afterBoard)
                assertTrue("새 문제 정답은 새로 놓인 숫자 또는 여유 칸에서 선택", newQuestion.answer in afterBoard)

                val advanced = state.shiftTimeAttackQuestion(newQuestion, afterBoard)
                assertBoardInvariants(advanced, basicTables, MULTIPLIER_RANGE, "${mode.name}#seed$seed")
                assertEquals(upcoming[0], advanced.currentQuestion)
                assertEquals(listOf(upcoming[1], newQuestion), advanced.upcomingQuestions)
                assertEquals(1, advanced.questionIndex)
            }
        }
    }

    @Test
    fun advance_twentyPlusConsecutiveTurnsNeverLoseAnswersOrDuplicateTiles() {
        gridModes.forEach { mode ->
            (1..5).forEach { seed ->
                val random = Random(seed * 101)
                var state = startState(mode = mode, seed = seed)
                assertBoardInvariants(state, basicTables, MULTIPLIER_RANGE, "${mode.name}#seed$seed#start")

                repeat(30) { turn ->
                    val beforeBoard = state.boardChoices
                    val current = state.currentQuestion!!
                    val upcoming = state.upcomingQuestions
                    val step =
                        TimeAttackBoardEngine.advance(
                            board = beforeBoard,
                            current = current,
                            upcoming = upcoming,
                            tables = basicTables,
                            multipliers = MULTIPLIER_RANGE,
                            random = random,
                        )
                    assertNotNull("${mode.name}#seed$seed#$turn advance 결과", step)
                    val result = step ?: error("${mode.name}#seed$seed#$turn advance 결과가 null")
                    val changedIndexes = beforeBoard.indices.filter { beforeBoard[it] != result.choices[it] }
                    assertEquals("${mode.name}#seed$seed#$turn 1칸만 변경", 1, changedIndexes.size)

                    state = state.shiftTimeAttackQuestion(result.questions.single(), result.choices)
                    assertBoardInvariants(
                        state,
                        basicTables,
                        MULTIPLIER_RANGE,
                        "${mode.name}#seed$seed#$turn",
                    )
                    assertEquals(turn + 1, state.questionIndex)
                }
            }
        }
    }

    @Test
    fun advance_onWrongAnswerReplacesTheCorrectAnswerTileNotThePressedTile() {
        val state = startState(mode = InputMode.GRID_3X3, seed = 7)
        val beforeBoard = state.boardChoices
        val current = state.currentQuestion!!
        val wrongTile = beforeBoard.first { it != current.answer }
        val correctIndex = beforeBoard.indexOf(current.answer)
        val wrongIndex = beforeBoard.indexOf(wrongTile)
        assertTrue(correctIndex != wrongIndex)

        // 오답을 눌러도 교체 기준은 누른 칸이 아니라 현재 문제의 정답 카드 칸입니다.
        val step =
            TimeAttackBoardEngine.advance(
                board = beforeBoard,
                current = current,
                upcoming = state.upcomingQuestions,
                tables = basicTables,
                multipliers = MULTIPLIER_RANGE,
                random = Random(7),
            )!!

        assertEquals(beforeBoard[wrongIndex], step.choices[wrongIndex])
        assertTrue(beforeBoard[correctIndex] != step.choices[correctIndex])
    }

    @Test
    fun advance_newQuestionAnswerAvoidsCurrentAndUpcomingAnswers() {
        gridModes.forEach { mode ->
            (1..10).forEach { seed ->
                val state = startState(mode = mode, seed = seed)
                val current = state.currentQuestion!!
                val upcoming = state.upcomingQuestions
                val retainedAnswers = setOf(upcoming[0].answer, upcoming[1].answer)

                val step =
                    TimeAttackBoardEngine.advance(
                        board = state.boardChoices,
                        current = current,
                        upcoming = upcoming,
                        tables = basicTables,
                        multipliers = MULTIPLIER_RANGE,
                        random = Random(seed * 7),
                    )!!

                val newAnswer = step.questions.single().answer
                assertTrue("새 정답이 새 보드에 있음", newAnswer in step.choices)
                assertFalse("새 정답은 남아 있는 현재 정답과 겹치면 안 됨", newAnswer == upcoming[0].answer)
                assertFalse("새 정답은 남아 있는 미리보기 정답과 겹치면 안 됨", newAnswer == upcoming[1].answer)
                assertTrue("남아 있는 정답들은 새 보드에 유지", step.choices.containsAll(retainedAnswers))
            }
        }
    }

    @Test
    fun start_isDeterministicForSameSeed() {
        gridModes.forEach { mode ->
            val first = startState(mode = mode, seed = 123)
            val second = startState(mode = mode, seed = 123)
            assertEquals(first.boardChoices, second.boardChoices)
            assertEquals(first.currentQuestion, second.currentQuestion)
            assertEquals(first.upcomingQuestions, second.upcomingQuestions)
        }
    }

    @Test
    fun start_returnsNullWhenUniqueProductsAreNotEnoughForBoardPlusReplacement() {
        // 2단 × 1~4 = {2, 4, 6, 8} 고유 곱 4개 → 2×2 보드 4칸 + 교체용 1개가 모자라 폴백 대상입니다.
        assertNull(
            TimeAttackBoardEngine.start(
                choiceCount = InputMode.MULTIPLE_CHOICE.choiceCount,
                tables = setOf(2),
                multipliers = 1..4,
                random = Random(1),
            ),
        )
        // 고유 곱 5개면 4칸 보드 + 교체용 1개가 있어 보드를 유지합니다.
        assertNotNull(
            TimeAttackBoardEngine.start(
                choiceCount = InputMode.MULTIPLE_CHOICE.choiceCount,
                tables = setOf(2),
                multipliers = 1..5,
                random = Random(1),
            ),
        )
        // 2·3단 × 1~9는 고유 곱 15개 → 4×4(16칸 + 교체용 1개)에는 모자라 폴백, 3×3에는 충분합니다.
        assertNull(
            TimeAttackBoardEngine.start(
                choiceCount = InputMode.GRID_4X4.choiceCount,
                tables = setOf(2, 3),
                multipliers = MULTIPLIER_RANGE,
                random = Random(1),
            ),
        )
        assertNotNull(
            TimeAttackBoardEngine.start(
                choiceCount = InputMode.GRID_3X3.choiceCount,
                tables = setOf(2, 3),
                multipliers = MULTIPLIER_RANGE,
                random = Random(1),
            ),
        )
        // 키패드는 보기 그리드가 아니므로 보드를 만들지 않습니다.
        assertNull(
            TimeAttackBoardEngine.start(
                choiceCount = InputMode.KEYPAD.choiceCount,
                tables = basicTables,
                multipliers = MULTIPLIER_RANGE,
                random = Random(1),
            ),
        )
    }

    @Test
    fun advance_returnsNullWhenBoardIsBrokenOrHasNoReplacementCandidate() {
        val state = startState(mode = InputMode.MULTIPLE_CHOICE, seed = 3)
        val current = state.currentQuestion!!

        // 현재 문제 정답이 보드에 없으면 보드를 유지할 수 없습니다.
        val brokenBoard = state.boardChoices.filterNot { it == current.answer }
        assertNull(
            TimeAttackBoardEngine.advance(
                board = brokenBoard,
                current = current,
                upcoming = state.upcomingQuestions,
                tables = basicTables,
                multipliers = MULTIPLIER_RANGE,
                random = Random(3),
            ),
        )

        // 범위의 고유 곱을 보드가 모두 차지하면 보드에 없는 새 곱이 없어 폴백합니다.
        val allProducts = listOf(2, 4, 6, 8)
        val q2 = Question(left = 2, right = 1, choices = allProducts)
        val q4 = Question(left = 2, right = 2, choices = allProducts)
        val q6 = Question(left = 2, right = 3, choices = allProducts)
        assertNull(
            TimeAttackBoardEngine.advance(
                board = allProducts,
                current = q2,
                upcoming = listOf(q4, q6),
                tables = setOf(2),
                multipliers = 1..4,
                random = Random(3),
            ),
        )
    }

    @Test
    fun keypadAndNonTimeAttackModes_keepLegacyBehaviorWithoutBoard() {
        val board =
            TimeAttackBoardEngine.start(
                choiceCount = InputMode.GRID_4X4.choiceCount,
                tables = basicTables,
                multipliers = MULTIPLIER_RANGE,
                random = Random(42),
            )!!

        // 타임어택 키패드: 보드를 켜지 않습니다.
        val keypad =
            GugudanUiState(
                screen = Screen.Play,
                gameMode = GameMode.TIME_ATTACK,
                inputMode = InputMode.KEYPAD,
            ).withTimeAttackBoard(board)
        assertTrue(keypad.boardChoices.isEmpty())
        assertFalse(keypad.isTimeAttackBoardRun)
        assertNull(keypad.currentQuestion)

        // 단별 연습·랜덤 퀴즈: 게임 모드가 타임어택이 아니면 보드를 켜지 않습니다.
        listOf(GameMode.STAGE_PRACTICE, GameMode.RANDOM_QUIZ).forEach { mode ->
            val state =
                GugudanUiState(
                    screen = Screen.Play,
                    gameMode = mode,
                    inputMode = InputMode.GRID_3X3,
                ).withTimeAttackBoard(board)
            assertTrue("$mode", state.boardChoices.isEmpty())
            assertFalse("$mode", state.isTimeAttackBoardRun)
        }

        // 타임어택이어도 오답 집중 연습이면 보드를 켜지 않습니다.
        val review =
            GugudanUiState(
                screen = Screen.Play,
                gameMode = GameMode.TIME_ATTACK,
                inputMode = InputMode.MULTIPLE_CHOICE,
                isReviewSession = true,
            ).withTimeAttackBoard(board)
        assertTrue(review.boardChoices.isEmpty())
        assertFalse(review.isTimeAttackBoardRun)

        // 키패드 타임어택은 기존 generateQuestionQueue(문제마다 보기 4개)를 그대로 씁니다.
        val questions =
            GugudanEngine.generateQuestionQueue(
                count = 1 + TIME_ATTACK_UPCOMING_COUNT,
                tables = basicTables,
                choiceCount = InputMode.KEYPAD.questionChoiceCount,
                random = Random(5),
            )
        val keypadStarted =
            GugudanUiState(screen = Screen.Play, gameMode = GameMode.TIME_ATTACK, inputMode = InputMode.KEYPAD)
                .withTimeAttackQueue(questions)
        assertTrue(keypadStarted.boardChoices.isEmpty())
        assertFalse(keypadStarted.isTimeAttackBoardRun)
        assertEquals(questions[0], keypadStarted.currentQuestion)
        assertEquals(questions.drop(1), keypadStarted.upcomingQuestions)
        questions.forEach { question -> assertEquals(DEFAULT_CHOICE_COUNT, question.choices.size) }

        // 기존 전체 셔플 경로(withTimeAttackQueue·기본 shift)는 보드를 비워 둡니다.
        val legacyShift =
            keypadStarted.shiftTimeAttackQuestion(
                GugudanEngine.generateQuestion(tables = basicTables, random = Random(6)),
            )
        assertTrue(legacyShift.boardChoices.isEmpty())
        assertEquals(questions[1], legacyShift.currentQuestion)
        assertEquals(2, legacyShift.upcomingQuestions.size)
        assertEquals(1, legacyShift.questionIndex)
    }

    @Test
    fun withTimeAttackBoard_clearsBoardWhenInputModeIsNotChoiceGridEvenOnTimeAttack() {
        val board =
            TimeAttackBoardEngine.start(
                choiceCount = InputMode.MULTIPLE_CHOICE.choiceCount,
                tables = basicTables,
                multipliers = MULTIPLIER_RANGE,
                random = Random(9),
            )!!
        val state =
            GugudanUiState(screen = Screen.Play, gameMode = GameMode.TIME_ATTACK, inputMode = InputMode.KEYPAD)
                .withTimeAttackBoard(board)
        assertTrue(state.boardChoices.isEmpty())
        assertFalse(state.isTimeAttackBoardRun)
        assertNull(state.currentQuestion)
        assertTrue(state.upcomingQuestions.isEmpty())
    }
}
