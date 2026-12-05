package me.blog.korn123.gugudan

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.viewModels
import androidx.compose.runtime.getValue
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import me.blog.korn123.gugudan.ui.GugudanApp
import me.blog.korn123.gugudan.ui.GugudanViewModel
import me.blog.korn123.gugudan.ui.theme.GugudanTheme

class MainActivity : ComponentActivity() {
    private val viewModel: GugudanViewModel by viewModels()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            GugudanTheme {
                val uiState by viewModel.uiState.collectAsStateWithLifecycle()
                val wrongAnswers by viewModel.activeWrongAnswers.collectAsStateWithLifecycle()
                val wrongAnswerCount by viewModel.activeWrongAnswerCount.collectAsStateWithLifecycle()
                GugudanApp(
                    state = uiState,
                    wrongAnswers = wrongAnswers,
                    wrongAnswerCount = wrongAnswerCount,
                    onSelectGameMode = viewModel::selectGameMode,
                    onSelectInputMode = viewModel::selectInputMode,
                    onSelectTableScope = viewModel::selectTableScope,
                    onToggleSoundFeedback = viewModel::toggleSoundFeedback,
                    onToggleVibrationFeedback = viewModel::toggleVibrationFeedback,
                    onToggleTable = viewModel::toggleTable,
                    onSelectAllTables = viewModel::selectAllTables,
                    onOpenTable = viewModel::openTable,
                    onOpenWrongAnswers = viewModel::openWrongAnswers,
                    onOpenHallOfFame = viewModel::openHallOfFame,
                    onSelectTableDan = viewModel::selectTableDan,
                    onToggleTableRow = viewModel::toggleTableRow,
                    onStartPracticeForDan = viewModel::startPracticeForDan,
                    onStartGame = viewModel::startGame,
                    onStartReviewPractice = viewModel::startReviewPractice,
                    onReleaseWrongAnswer = viewModel::releaseWrongAnswer,
                    onClearWrongAnswers = viewModel::clearWrongAnswers,
                    onSelectHallOfFameScope = viewModel::selectHallOfFameScope,
                    onSelectHallOfFameInputMode = viewModel::selectHallOfFameInputMode,
                    onSelectHallOfFameBoardType = viewModel::selectHallOfFameBoardType,
                    onUpdateHallOfFameNickname = viewModel::updateHallOfFameNickname,
                    onSubmitHallOfFame = viewModel::submitHallOfFame,
                    onClearHallOfFame = viewModel::clearHallOfFame,
                    onSubmitSpeedRanking = viewModel::submitSpeedRanking,
                    onClearSpeedRanking = viewModel::clearSpeedRanking,
                    onOpenSpeedRanking = viewModel::openSpeedRanking,
                    onSubmitAnswer = viewModel::submitAnswer,
                    onAppendDigit = viewModel::appendDigit,
                    onBackspaceDigit = viewModel::backspaceDigit,
                    onSubmitKeypad = viewModel::submitKeypad,
                    onRetry = viewModel::retryGame,
                    onExitReview = viewModel::exitReviewToNotebook,
                    onExitToHome = viewModel::exitToHome,
                )
            }
        }
    }
}
