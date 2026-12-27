package me.blog.korn123.gugudan.ui

import androidx.activity.compose.BackHandler
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.keyframes
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.Backspace
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowRight
import androidx.compose.material.icons.filled.Bolt
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.EmojiEvents
import androidx.compose.material.icons.automirrored.filled.MenuBook
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.Shuffle
import androidx.compose.material.icons.filled.Star
import androidx.compose.material.icons.filled.TableChart
import androidx.compose.material.icons.filled.Timer
import androidx.compose.material.icons.filled.Vibration
import androidx.compose.material.icons.filled.VolumeOff
import androidx.compose.material.icons.filled.VolumeUp
import androidx.compose.material.icons.outlined.Vibration
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SegmentedButton
import androidx.compose.material3.SegmentedButtonDefaults
import androidx.compose.material3.SingleChoiceSegmentedButtonRow
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.Layout
import androidx.compose.ui.layout.boundsInRoot
import androidx.compose.ui.layout.onGloballyPositioned
import androidx.compose.ui.res.pluralStringResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Constraints
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.zIndex
import kotlinx.coroutines.coroutineScope
import kotlinx.coroutines.launch
import me.blog.korn123.gugudan.R
import me.blog.korn123.gugudan.domain.GugudanEngine
import me.blog.korn123.gugudan.domain.SpeedRankingRules
import me.blog.korn123.gugudan.domain.TableMasteryRules
import me.blog.korn123.gugudan.domain.WrongAnswerRules
import me.blog.korn123.gugudan.model.FeedbackState
import me.blog.korn123.gugudan.model.FeedbackSettings
import me.blog.korn123.gugudan.model.GameMode
import me.blog.korn123.gugudan.model.GugudanUiState
import me.blog.korn123.gugudan.model.HallOfFameBoardType
import me.blog.korn123.gugudan.model.HallOfFameEntry
import me.blog.korn123.gugudan.model.InputMode
import me.blog.korn123.gugudan.model.MultiplicationRow
import me.blog.korn123.gugudan.model.Question
import me.blog.korn123.gugudan.model.Screen
import me.blog.korn123.gugudan.model.SpeedRankingEntry
import me.blog.korn123.gugudan.model.TIME_ATTACK_COUNTDOWN_STEP_MILLIS
import me.blog.korn123.gugudan.model.TableScope
import me.blog.korn123.gugudan.model.TableMasteryUpdate
import me.blog.korn123.gugudan.model.WrongAnswerSummary
import me.blog.korn123.gugudan.ui.theme.CorrectGreen
import me.blog.korn123.gugudan.ui.theme.WrongRed
import java.time.Instant
import java.time.ZoneId
import java.time.format.DateTimeFormatter
import java.util.Locale
import kotlin.math.roundToInt

@Composable
fun GugudanApp(
    state: GugudanUiState,
    wrongAnswers: List<WrongAnswerSummary>,
    wrongAnswerCount: Int,
    onSelectGameMode: (GameMode) -> Unit,
    onSelectInputMode: (InputMode) -> Unit,
    onSelectTableScope: (TableScope) -> Unit,
    onToggleSoundFeedback: () -> Unit,
    onToggleVibrationFeedback: () -> Unit,
    onToggleTable: (Int) -> Unit,
    onSelectAllTables: () -> Unit,
    onOpenTable: () -> Unit,
    onOpenWrongAnswers: () -> Unit,
    onOpenHallOfFame: () -> Unit,
    onSelectTableDan: (Int) -> Unit,
    onToggleTableRow: (Int) -> Unit,
    onStartPracticeForDan: (Int) -> Unit,
    onStartGame: () -> Unit,
    onStartReviewPractice: () -> Unit,
    onReleaseWrongAnswer: (Int, Int) -> Unit,
    onClearWrongAnswers: () -> Unit,
    onSelectHallOfFameScope: (TableScope) -> Unit,
    onSelectHallOfFameInputMode: (InputMode) -> Unit,
    onSelectHallOfFameBoardType: (HallOfFameBoardType) -> Unit,
    onUpdateHallOfFameNickname: (String) -> Unit,
    onSubmitHallOfFame: () -> Unit,
    onClearHallOfFame: () -> Unit,
    onSubmitSpeedRanking: () -> Unit,
    onClearSpeedRanking: () -> Unit,
    onOpenSpeedRanking: () -> Unit,
    onSubmitAnswer: (Int) -> Unit,
    onAppendDigit: (Int) -> Unit,
    onBackspaceDigit: () -> Unit,
    onSubmitKeypad: () -> Unit,
    onRetry: () -> Unit,
    onExitReview: () -> Unit,
    onExitToHome: () -> Unit,
) {
    BackHandler(enabled = state.screen != Screen.Home) {
        if (state.isReviewSession && (state.screen == Screen.Play || state.screen == Screen.Result)) {
            onExitReview()
        } else {
            onExitToHome()
        }
    }

    Scaffold(
        containerColor = MaterialTheme.colorScheme.background,
    ) { innerPadding ->
        Box(
            modifier =
                Modifier
                    .fillMaxSize()
                    .padding(innerPadding),
        ) {
            when (state.screen) {
                Screen.Home -> {
                    HomeScreen(
                        state = state,
                        wrongAnswerCount = wrongAnswerCount,
                        onSelectGameMode = onSelectGameMode,
                        onSelectInputMode = onSelectInputMode,
                        onSelectTableScope = onSelectTableScope,
                        onToggleSoundFeedback = onToggleSoundFeedback,
                        onToggleVibrationFeedback = onToggleVibrationFeedback,
                        onToggleTable = onToggleTable,
                        onSelectAllTables = onSelectAllTables,
                        onOpenTable = onOpenTable,
                        onOpenWrongAnswers = onOpenWrongAnswers,
                        onOpenHallOfFame = onOpenHallOfFame,
                        onStartGame = onStartGame,
                    )
                }

                Screen.Table -> {
                    TableScreen(
                        state = state,
                        onSelectTableDan = onSelectTableDan,
                        onToggleTableRow = onToggleTableRow,
                        onStartPracticeForDan = onStartPracticeForDan,
                        onExitToHome = onExitToHome,
                    )
                }

                Screen.WrongAnswers -> {
                    WrongAnswerScreen(
                        wrongAnswers = wrongAnswers,
                        wrongAnswerCount = wrongAnswerCount,
                        onStartReviewPractice = onStartReviewPractice,
                        onReleaseWrongAnswer = onReleaseWrongAnswer,
                        onClearWrongAnswers = onClearWrongAnswers,
                        onExitToHome = onExitToHome,
                    )
                }

                Screen.HallOfFame -> {
                    HallOfFameScreen(
                        state = state,
                        onSelectBoardType = onSelectHallOfFameBoardType,
                        onSelectScope = onSelectHallOfFameScope,
                        onSelectInputMode = onSelectHallOfFameInputMode,
                        onClearHallOfFame = onClearHallOfFame,
                        onClearSpeedRanking = onClearSpeedRanking,
                        onExitToHome = onExitToHome,
                    )
                }

                Screen.Play -> {
                    PlayScreen(
                        state = state,
                        onToggleSoundFeedback = onToggleSoundFeedback,
                        onToggleVibrationFeedback = onToggleVibrationFeedback,
                        onSubmitAnswer = onSubmitAnswer,
                        onAppendDigit = onAppendDigit,
                        onBackspaceDigit = onBackspaceDigit,
                        onSubmitKeypad = onSubmitKeypad,
                        onExitToHome = onExitToHome,
                    )
                }

                Screen.Result -> {
                    ResultScreen(
                        state = state,
                        onRetry = onRetry,
                        onExitReview = onExitReview,
                        onExitToHome = onExitToHome,
                        onUpdateHallOfFameNickname = onUpdateHallOfFameNickname,
                        onSubmitHallOfFame = onSubmitHallOfFame,
                        onOpenHallOfFame = onOpenHallOfFame,
                        onSubmitSpeedRanking = onSubmitSpeedRanking,
                        onOpenSpeedRanking = onOpenSpeedRanking,
                    )
                }
            }
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun HomeScreen(
    state: GugudanUiState,
    wrongAnswerCount: Int,
    onSelectGameMode: (GameMode) -> Unit,
    onSelectInputMode: (InputMode) -> Unit,
    onSelectTableScope: (TableScope) -> Unit,
    onToggleSoundFeedback: () -> Unit,
    onToggleVibrationFeedback: () -> Unit,
    onToggleTable: (Int) -> Unit,
    onSelectAllTables: () -> Unit,
    onOpenTable: () -> Unit,
    onOpenWrongAnswers: () -> Unit,
    onOpenHallOfFame: () -> Unit,
    onStartGame: () -> Unit,
) {
    Column(
        modifier =
            Modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 20.dp, vertical = 24.dp),
        verticalArrangement = Arrangement.spacedBy(20.dp),
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.Top,
        ) {
            Column(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(6.dp),
            ) {
                Text(
                    text = stringResource(R.string.app_name),
                    style = MaterialTheme.typography.headlineLarge,
                    fontWeight = FontWeight.ExtraBold,
                    color = MaterialTheme.colorScheme.primary,
                )
                Text(
                    text = stringResource(R.string.home_subtitle),
                    style = MaterialTheme.typography.bodyLarge,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
            FeedbackToggleButtons(
                settings = state.feedbackSettings,
                onToggleSound = onToggleSoundFeedback,
                onToggleVibration = onToggleVibrationFeedback,
            )
        }

        TableEntryCard(onClick = onOpenTable)

        WrongAnswerEntryCard(
            count = wrongAnswerCount,
            onClick = onOpenWrongAnswers,
        )

        if (state.bestTimeAttackScore > 0) {
            Card(
                shape = RoundedCornerShape(18.dp),
                colors =
                    CardDefaults.cardColors(
                        containerColor = MaterialTheme.colorScheme.secondaryContainer,
                    ),
                modifier = Modifier.fillMaxWidth(),
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 16.dp, vertical = 14.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(12.dp),
                ) {
                    Icon(
                        imageVector = Icons.Default.EmojiEvents,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.secondary,
                        modifier = Modifier.size(28.dp),
                    )
                    Column {
                        Text(
                            text = stringResource(R.string.home_best_score_label),
                            style = MaterialTheme.typography.labelLarge,
                            color = MaterialTheme.colorScheme.onSecondaryContainer,
                        )
                        Text(
                            text = stringResource(R.string.home_best_score_value, state.bestTimeAttackScore),
                            style = MaterialTheme.typography.titleLarge,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.onSecondaryContainer,
                        )
                    }
                }
            }
        }

        HallOfFameEntryCard(onClick = onOpenHallOfFame)

        Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
            Text(
                text = stringResource(R.string.home_table_scope_title),
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold,
            )
            TableScopeSelector(
                selectedScope = state.tableScope,
                onSelectScope = onSelectTableScope,
            )
        }

        Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
            Text(
                text = stringResource(R.string.home_game_mode_title),
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold,
            )
            ModeOptionCard(
                title = stringResource(R.string.home_mode_stage_practice_title),
                description = stringResource(R.string.home_mode_stage_practice_description),
                icon = Icons.Default.Bolt,
                selected = state.gameMode == GameMode.STAGE_PRACTICE,
                onClick = { onSelectGameMode(GameMode.STAGE_PRACTICE) },
            )
            ModeOptionCard(
                title = stringResource(R.string.home_mode_random_title),
                description = stringResource(state.tableScope.randomQuizDescriptionRes()),
                icon = Icons.Default.Shuffle,
                selected = state.gameMode == GameMode.RANDOM_QUIZ,
                onClick = { onSelectGameMode(GameMode.RANDOM_QUIZ) },
            )
            ModeOptionCard(
                title = stringResource(R.string.home_mode_time_attack_title),
                description = stringResource(state.tableScope.timeAttackDescriptionRes()),
                icon = Icons.Default.Timer,
                selected = state.gameMode == GameMode.TIME_ATTACK,
                onClick = { onSelectGameMode(GameMode.TIME_ATTACK) },
            )
        }

        if (state.gameMode == GameMode.STAGE_PRACTICE) {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Text(
                        text = stringResource(R.string.home_table_selection_title),
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold,
                    )
                    TextButton(onClick = onSelectAllTables) {
                        Text(stringResource(R.string.home_select_all_tables))
                    }
                }

                FlowRow(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    state.tableScope.tables.forEach { table ->
                        val selected = state.selectedTables.contains(table)
                        val stars = state.tableMasteries[table]?.bestStars ?: 0
                        val showsStars = state.tableScope.tracksMastery
                        FilterChip(
                            selected = selected,
                            onClick = { onToggleTable(table) },
                            label = {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(4.dp),
                                ) {
                                    Text(
                                        text = stringResource(R.string.table_dan_label, table),
                                        fontWeight = FontWeight.SemiBold,
                                    )
                                    if (showsStars) {
                                        Text(
                                            text = starText(stars),
                                            fontSize = 11.sp,
                                            letterSpacing = 0.5.sp,
                                            color =
                                                if (stars > 0) {
                                                    MaterialTheme.colorScheme.tertiary
                                                } else {
                                                    MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.55f)
                                                },
                                        )
                                    }
                                }
                            },
                            colors =
                                FilterChipDefaults.filterChipColors(
                                    selectedContainerColor = MaterialTheme.colorScheme.primaryContainer,
                                    selectedLabelColor = MaterialTheme.colorScheme.onPrimaryContainer,
                                ),
                        )
                    }
                }

                if (state.tableScope.tracksMastery) {
                    TableMasterySummary(
                        totalStars = state.totalMasteryStars,
                        modifier = Modifier.padding(top = 2.dp),
                    )
                }
            }
        }

        Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
            Text(
                text = stringResource(R.string.home_input_mode_title),
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold,
            )
            InputModeSelector(
                selectedMode = state.inputMode,
                onSelectMode = onSelectInputMode,
            )
        }

        Spacer(modifier = Modifier.height(4.dp))

        Button(
            onClick = onStartGame,
            modifier =
                Modifier
                    .fillMaxWidth()
                    .height(58.dp),
            shape = RoundedCornerShape(18.dp),
        ) {
            Icon(
                imageVector = Icons.Default.PlayArrow,
                contentDescription = null,
                modifier = Modifier.size(24.dp),
            )
            Spacer(modifier = Modifier.width(8.dp))
            Text(
                text = stringResource(R.string.home_start_game),
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold,
            )
        }
    }
}

@Composable
private fun FeedbackToggleButtons(
    settings: FeedbackSettings,
    onToggleSound: () -> Unit,
    onToggleVibration: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Row(
        modifier = modifier,
        horizontalArrangement = Arrangement.spacedBy(2.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        IconButton(onClick = onToggleSound) {
            Icon(
                imageVector =
                    if (settings.soundEnabled) {
                        Icons.Default.VolumeUp
                    } else {
                        Icons.Default.VolumeOff
                    },
                contentDescription =
                    stringResource(
                        if (settings.soundEnabled) {
                            R.string.feedback_sound_on_description
                        } else {
                            R.string.feedback_sound_off_description
                        },
                    ),
                tint =
                    if (settings.soundEnabled) {
                        MaterialTheme.colorScheme.primary
                    } else {
                        MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.55f)
                    },
            )
        }
        IconButton(onClick = onToggleVibration) {
            Icon(
                imageVector =
                    if (settings.vibrationEnabled) {
                        Icons.Default.Vibration
                    } else {
                        Icons.Outlined.Vibration
                    },
                contentDescription =
                    stringResource(
                        if (settings.vibrationEnabled) {
                            R.string.feedback_vibration_on_description
                        } else {
                            R.string.feedback_vibration_off_description
                        },
                    ),
                tint =
                    if (settings.vibrationEnabled) {
                        MaterialTheme.colorScheme.primary
                    } else {
                        MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.55f)
                    },
            )
        }
    }
}

@Composable
private fun TableScopeSelector(
    selectedScope: TableScope,
    onSelectScope: (TableScope) -> Unit,
    modifier: Modifier = Modifier,
) {
    val scopes = TableScope.entries
    SingleChoiceSegmentedButtonRow(modifier = modifier.fillMaxWidth()) {
        scopes.forEachIndexed { index, scope ->
            SegmentedButton(
                selected = scope == selectedScope,
                onClick = { onSelectScope(scope) },
                shape = SegmentedButtonDefaults.itemShape(index = index, count = scopes.size),
            ) {
                Text(
                    text = stringResource(scope.scopeLabelRes()),
                    maxLines = 1,
                    softWrap = false,
                    overflow = TextOverflow.Ellipsis,
                )
            }
        }
    }
}

/** 범위 선택 버튼의 라벨입니다. */
private fun TableScope.scopeLabelRes(): Int =
    when (this) {
        TableScope.BASIC -> R.string.home_table_scope_basic
        TableScope.EXTENDED -> R.string.home_table_scope_extended
    }

/** 범위에 따른 랜덤 퀴즈 설명입니다. */
private fun TableScope.randomQuizDescriptionRes(): Int =
    when (this) {
        TableScope.BASIC -> R.string.home_mode_random_basic_description
        TableScope.EXTENDED -> R.string.home_mode_random_extended_description
    }

/** 범위에 따른 60초 타임어택 설명입니다. */
private fun TableScope.timeAttackDescriptionRes(): Int =
    when (this) {
        TableScope.BASIC -> R.string.home_mode_time_attack_basic_description
        TableScope.EXTENDED -> R.string.home_mode_time_attack_extended_description
    }

@Composable
private fun TableMasterySummary(
    totalStars: Int,
    modifier: Modifier = Modifier,
) {
    val maxStars = TableMasteryRules.MAX_TOTAL_STARS
    Column(
        modifier = modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(6.dp),
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Text(
                text = stringResource(R.string.home_mastery_title),
                style = MaterialTheme.typography.labelLarge,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
            Text(
                text = stringResource(R.string.home_mastery_count, totalStars, maxStars),
                style = MaterialTheme.typography.labelLarge,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.onSurface,
            )
        }
        LinearProgressIndicator(
            progress = { totalStars.toFloat() / maxStars },
            color = MaterialTheme.colorScheme.tertiary,
            trackColor = MaterialTheme.colorScheme.surfaceVariant,
            modifier =
                Modifier
                    .fillMaxWidth()
                    .height(6.dp),
        )
    }
}

@Composable
private fun ModeOptionCard(
    title: String,
    description: String,
    icon: ImageVector,
    selected: Boolean,
    onClick: () -> Unit,
) {
    Card(
        onClick = onClick,
        shape = RoundedCornerShape(18.dp),
        border =
            BorderStroke(
                width = if (selected) 2.dp else 1.dp,
                color =
                    if (selected) {
                        MaterialTheme.colorScheme.primary
                    } else {
                        MaterialTheme.colorScheme.outlineVariant
                    },
            ),
        colors =
            CardDefaults.cardColors(
                containerColor =
                    if (selected) {
                        MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.55f)
                    } else {
                        MaterialTheme.colorScheme.surface
                    },
            ),
        modifier = Modifier.fillMaxWidth(),
    ) {
        Row(
            modifier = Modifier.padding(16.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(14.dp),
        ) {
            Surface(
                shape = RoundedCornerShape(12.dp),
                color =
                    if (selected) {
                        MaterialTheme.colorScheme.primary
                    } else {
                        MaterialTheme.colorScheme.surfaceVariant
                    },
                modifier = Modifier.size(44.dp),
            ) {
                Box(contentAlignment = Alignment.Center) {
                    Icon(
                        imageVector = icon,
                        contentDescription = null,
                        tint =
                            if (selected) {
                                MaterialTheme.colorScheme.onPrimary
                            } else {
                                MaterialTheme.colorScheme.onSurfaceVariant
                            },
                    )
                }
            }
            Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                Text(
                    text = title,
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold,
                )
                Text(
                    text = description,
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
        }
    }
}

@Composable
private fun TableEntryCard(onClick: () -> Unit) {
    Card(
        onClick = onClick,
        shape = RoundedCornerShape(18.dp),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.secondary.copy(alpha = 0.35f)),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.secondaryContainer),
        modifier = Modifier.fillMaxWidth(),
    ) {
        Row(
            modifier = Modifier.padding(16.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(14.dp),
        ) {
            Surface(
                shape = RoundedCornerShape(12.dp),
                color = MaterialTheme.colorScheme.secondary,
                modifier = Modifier.size(44.dp),
            ) {
                Box(contentAlignment = Alignment.Center) {
                    Icon(
                        imageVector = Icons.Default.TableChart,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.onSecondary,
                    )
                }
            }
            Column(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(2.dp),
            ) {
                Text(
                    text = stringResource(R.string.table_title),
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.onSecondaryContainer,
                )
                Text(
                    text = stringResource(R.string.home_table_entry_description),
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSecondaryContainer.copy(alpha = 0.75f),
                )
            }
            Icon(
                imageVector = Icons.AutoMirrored.Filled.KeyboardArrowRight,
                contentDescription = null,
                tint = MaterialTheme.colorScheme.onSecondaryContainer,
            )
        }
    }
}

@Composable
private fun WrongAnswerEntryCard(
    count: Int,
    onClick: () -> Unit,
) {
    Card(
        onClick = onClick,
        shape = RoundedCornerShape(18.dp),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.primary.copy(alpha = 0.35f)),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.primaryContainer),
        modifier = Modifier.fillMaxWidth(),
    ) {
        Row(
            modifier = Modifier.padding(16.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(14.dp),
        ) {
            Surface(
                shape = RoundedCornerShape(12.dp),
                color = MaterialTheme.colorScheme.primary,
                modifier = Modifier.size(44.dp),
            ) {
                Box(contentAlignment = Alignment.Center) {
                    Icon(
                        imageVector = Icons.AutoMirrored.Filled.MenuBook,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.onPrimary,
                    )
                }
            }
            Column(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(2.dp),
            ) {
                Text(
                    text = stringResource(R.string.wrong_notes_title),
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.onPrimaryContainer,
                )
                Text(
                    text =
                        if (count > 0) {
                            pluralStringResource(R.plurals.home_wrong_notes_pending, count, count)
                        } else {
                            stringResource(R.string.home_wrong_notes_empty)
                        },
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onPrimaryContainer.copy(alpha = 0.75f),
                )
            }
            if (count > 0) {
                Surface(
                    shape = RoundedCornerShape(50),
                    color = MaterialTheme.colorScheme.primary,
                ) {
                    Text(
                        text = stringResource(R.string.count_items, count),
                        style = MaterialTheme.typography.labelLarge,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.onPrimary,
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp),
                    )
                }
            } else {
                Icon(
                    imageVector = Icons.AutoMirrored.Filled.KeyboardArrowRight,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.onPrimaryContainer,
                )
            }
        }
    }
}

@Composable
private fun HallOfFameEntryCard(
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Card(
        onClick = onClick,
        shape = RoundedCornerShape(18.dp),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.tertiary.copy(alpha = 0.45f)),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.tertiary.copy(alpha = 0.14f)),
        modifier = modifier.fillMaxWidth(),
    ) {
        Row(
            modifier = Modifier.padding(16.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(14.dp),
        ) {
            Surface(
                shape = RoundedCornerShape(12.dp),
                color = MaterialTheme.colorScheme.tertiary,
                modifier = Modifier.size(44.dp),
            ) {
                Box(contentAlignment = Alignment.Center) {
                    Icon(
                        imageVector = Icons.Default.Star,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.onSecondary,
                    )
                }
            }
            Column(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(2.dp),
            ) {
                Text(
                    text = stringResource(R.string.hall_of_fame_title),
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.onSurface,
                )
                Text(
                    text = stringResource(R.string.hall_of_fame_home_description),
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
            Icon(
                imageVector = Icons.AutoMirrored.Filled.KeyboardArrowRight,
                contentDescription = null,
                tint = MaterialTheme.colorScheme.onSurfaceVariant,
            )
        }
    }
}

@Composable
private fun InputModeSelector(
    selectedMode: InputMode,
    onSelectMode: (InputMode) -> Unit,
    modifier: Modifier = Modifier,
    compact: Boolean = false,
) {
    val modes = InputMode.entries
    Column(
        modifier = modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(if (compact) 6.dp else 10.dp),
    ) {
        modes.chunked(2).forEach { rowModes ->
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(if (compact) 8.dp else 12.dp),
            ) {
                rowModes.forEach { mode ->
                    InputModeButton(
                        mode = mode,
                        selected = mode == selectedMode,
                        onClick = { onSelectMode(mode) },
                        compact = compact,
                        modifier = Modifier.weight(1f),
                    )
                }
            }
        }
    }
}

@Composable
private fun InputModeButton(
    mode: InputMode,
    selected: Boolean,
    onClick: () -> Unit,
    compact: Boolean,
    modifier: Modifier = Modifier,
) {
    val containerColor =
        if (selected) {
            MaterialTheme.colorScheme.primary
        } else {
            MaterialTheme.colorScheme.surface
        }
    val contentColor =
        if (selected) {
            MaterialTheme.colorScheme.onPrimary
        } else {
            MaterialTheme.colorScheme.onSurface
        }
    Surface(
        selected = selected,
        onClick = onClick,
        shape = RoundedCornerShape(if (compact) 10.dp else 14.dp),
        color = containerColor,
        contentColor = contentColor,
        border =
            if (selected) {
                null
            } else {
                BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
            },
        modifier =
            modifier
                .height(if (compact) 40.dp else 60.dp),
    ) {
        Row(
            modifier =
                Modifier
                    .fillMaxSize()
                    .padding(horizontal = if (compact) 8.dp else 12.dp),
            horizontalArrangement = Arrangement.Center,
            verticalAlignment = Alignment.CenterVertically,
        ) {
            if (mode.isChoiceGrid) {
                GridModeIcon(
                    gridSize = mode.columns,
                    color = contentColor,
                    modifier = Modifier.size(if (compact) 14.dp else 20.dp),
                )
                Spacer(modifier = Modifier.width(if (compact) 6.dp else 8.dp))
            }
            Text(
                text = stringResource(mode.labelRes()),
                color = contentColor,
                fontSize = if (compact) 13.sp else 15.sp,
                fontWeight = if (selected) FontWeight.Bold else FontWeight.SemiBold,
                maxLines = 1,
                softWrap = false,
                overflow = TextOverflow.Ellipsis,
            )
        }
    }
}

/** 보기 그리드 방식(2×2·3×3·4×4)을 나타내는 둥근 정사각 미니 격자 아이콘입니다. */
@Composable
private fun GridModeIcon(
    gridSize: Int,
    color: Color,
    modifier: Modifier = Modifier,
) {
    Canvas(modifier = modifier) {
        val cells = gridSize.coerceAtLeast(2)
        val total = size.minDimension
        val gap = total * if (cells >= 4) 0.08f else 0.11f
        val cell = (total - gap * (cells - 1)) / cells
        val corner = cell * 0.22f
        val inset = (total - (cell * cells + gap * (cells - 1))) / 2f
        for (row in 0 until cells) {
            for (column in 0 until cells) {
                drawRoundRect(
                    color = color,
                    topLeft =
                        Offset(
                            x = inset + column * (cell + gap),
                            y = inset + row * (cell + gap),
                        ),
                    size = Size(cell, cell),
                    cornerRadius = CornerRadius(corner, corner),
                )
            }
        }
    }
}

/** 답 입력 방식 버튼·요약의 라벨입니다. */
private fun InputMode.labelRes(): Int =
    when (this) {
        InputMode.MULTIPLE_CHOICE -> R.string.input_mode_multiple_choice
        InputMode.GRID_3X3 -> R.string.input_mode_grid_3x3
        InputMode.GRID_4X4 -> R.string.input_mode_grid_4x4
        InputMode.KEYPAD -> R.string.input_mode_keypad
    }

@Composable
private fun HallOfFameScreen(
    state: GugudanUiState,
    onSelectBoardType: (HallOfFameBoardType) -> Unit,
    onSelectScope: (TableScope) -> Unit,
    onSelectInputMode: (InputMode) -> Unit,
    onClearHallOfFame: () -> Unit,
    onClearSpeedRanking: () -> Unit,
    onExitToHome: () -> Unit,
) {
    var showClearDialog by remember { mutableStateOf(false) }
    val boardType = state.hallOfFameBoardType
    val entries = state.hallOfFameEntries
    val speedEntries = state.speedRankingEntries
    val isSpeedBoard = boardType == HallOfFameBoardType.SPEED_RANKING

    Column(
        modifier =
            Modifier
                .fillMaxSize()
                .padding(horizontal = 20.dp, vertical = 12.dp),
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            IconButton(onClick = onExitToHome) {
                Icon(
                    imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                    contentDescription = stringResource(R.string.action_back_to_home),
                )
            }
            Text(
                text = stringResource(R.string.hall_of_fame_title),
                style = MaterialTheme.typography.headlineSmall,
                fontWeight = FontWeight.ExtraBold,
                color = MaterialTheme.colorScheme.primary,
                textAlign = TextAlign.Center,
                modifier = Modifier.weight(1f),
            )
            Spacer(modifier = Modifier.size(48.dp))
        }

        Text(
            text = stringResource(R.string.hall_of_fame_description),
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            modifier = Modifier.padding(start = 4.dp, top = 2.dp),
        )

        Spacer(modifier = Modifier.height(14.dp))

        HallOfFameBoardTypeSelector(
            selectedType = boardType,
            onSelectType = onSelectBoardType,
        )

        Spacer(modifier = Modifier.height(10.dp))

        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
            TableScopeSelector(
                selectedScope = state.hallOfFameBoard.tableScope,
                onSelectScope = onSelectScope,
            )
            InputModeSelector(
                selectedMode = state.hallOfFameBoard.inputMode,
                onSelectMode = onSelectInputMode,
                compact = true,
            )
        }

        Spacer(modifier = Modifier.height(14.dp))

        val showsEmptyBoard = if (isSpeedBoard) speedEntries.isEmpty() else entries.isEmpty()

        if (showsEmptyBoard) {
            Box(
                modifier =
                    Modifier
                        .weight(1f)
                        .fillMaxWidth(),
                contentAlignment = Alignment.Center,
            ) {
                EmptyHallOfFameCard(isSpeedBoard = isSpeedBoard)
            }
        } else {
            Column(
                modifier =
                    Modifier
                        .weight(1f)
                        .verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                if (isSpeedBoard) {
                    speedEntries.forEachIndexed { index, entry ->
                        SpeedRankingRow(rank = index + 1, entry = entry)
                    }
                } else {
                    entries.forEachIndexed { index, entry ->
                        HallOfFameRow(rank = index + 1, entry = entry)
                    }
                }
                Spacer(modifier = Modifier.height(4.dp))
            }
        }

        Spacer(modifier = Modifier.height(8.dp))

        TextButton(
            onClick = { showClearDialog = true },
            enabled = !showsEmptyBoard,
            modifier = Modifier.align(Alignment.End),
        ) {
            Text(
                text = stringResource(R.string.hall_of_fame_clear_all),
                color = if (!showsEmptyBoard) WrongRed else MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.5f),
                fontWeight = FontWeight.SemiBold,
            )
        }
    }

    if (showClearDialog) {
        AlertDialog(
            onDismissRequest = { showClearDialog = false },
            title = {
                Text(
                    stringResource(
                        if (isSpeedBoard) {
                            R.string.speed_ranking_clear_dialog_title
                        } else {
                            R.string.hall_of_fame_clear_dialog_title
                        },
                    ),
                )
            },
            text = {
                Text(
                    stringResource(
                        if (isSpeedBoard) {
                            R.string.speed_ranking_clear_dialog_message
                        } else {
                            R.string.hall_of_fame_clear_dialog_message
                        },
                    ),
                )
            },
            confirmButton = {
                TextButton(
                    onClick = {
                        showClearDialog = false
                        if (isSpeedBoard) onClearSpeedRanking() else onClearHallOfFame()
                    },
                ) {
                    Text(
                        text = stringResource(R.string.hall_of_fame_clear_confirm),
                        color = WrongRed,
                        fontWeight = FontWeight.Bold,
                    )
                }
            },
            dismissButton = {
                TextButton(onClick = { showClearDialog = false }) {
                    Text(stringResource(R.string.action_cancel))
                }
            },
        )
    }
}

/** 명예의 전당 화면에서 60초 타임어택 보드와 10문제 최단시간 보드를 전환합니다. */
@Composable
private fun HallOfFameBoardTypeSelector(
    selectedType: HallOfFameBoardType,
    onSelectType: (HallOfFameBoardType) -> Unit,
    modifier: Modifier = Modifier,
) {
    val types = HallOfFameBoardType.entries
    SingleChoiceSegmentedButtonRow(modifier = modifier.fillMaxWidth()) {
        types.forEachIndexed { index, type ->
            SegmentedButton(
                selected = type == selectedType,
                onClick = { onSelectType(type) },
                shape = SegmentedButtonDefaults.itemShape(index = index, count = types.size),
            ) {
                Text(
                    text =
                        stringResource(
                            when (type) {
                                HallOfFameBoardType.TIME_ATTACK -> R.string.hall_of_fame_board_time_attack
                                HallOfFameBoardType.SPEED_RANKING -> R.string.hall_of_fame_board_speed_ranking
                            },
                        ),
                    maxLines = 1,
                    softWrap = false,
                    overflow = TextOverflow.Ellipsis,
                )
            }
        }
    }
}

@Composable
private fun EmptyHallOfFameCard(
    isSpeedBoard: Boolean,
    modifier: Modifier = Modifier,
) {
    Card(
        shape = RoundedCornerShape(18.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
        modifier = modifier.fillMaxWidth(),
    ) {
        Column(
            modifier =
                Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 20.dp, vertical = 28.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            Icon(
                imageVector = Icons.Default.Star,
                contentDescription = null,
                tint = MaterialTheme.colorScheme.tertiary,
                modifier = Modifier.size(40.dp),
            )
            Text(
                text =
                    stringResource(
                        if (isSpeedBoard) {
                            R.string.speed_ranking_empty_title
                        } else {
                            R.string.hall_of_fame_empty_title
                        },
                    ),
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold,
            )
            Text(
                text =
                    stringResource(
                        if (isSpeedBoard) {
                            R.string.speed_ranking_empty_description
                        } else {
                            R.string.hall_of_fame_empty_description
                        },
                    ),
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                textAlign = TextAlign.Center,
            )
        }
    }
}

/** 10문제 최단시간 랭킹의 한 줄입니다. 순위·닉네임·모드·달성일·소요 시간을 보여 줍니다. */
@Composable
private fun SpeedRankingRow(
    rank: Int,
    entry: SpeedRankingEntry,
    modifier: Modifier = Modifier,
) {
    Card(
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
        modifier = modifier.fillMaxWidth(),
    ) {
        Row(
            modifier =
                Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 14.dp, vertical = 12.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            Surface(
                shape = CircleShape,
                color =
                    if (rank <= 3) {
                        MaterialTheme.colorScheme.tertiary
                    } else {
                        MaterialTheme.colorScheme.surfaceVariant
                    },
                modifier = Modifier.size(36.dp),
            ) {
                Box(contentAlignment = Alignment.Center) {
                    Text(
                        text = rank.toString(),
                        style = MaterialTheme.typography.titleSmall,
                        fontWeight = FontWeight.ExtraBold,
                        color =
                            if (rank <= 3) {
                                MaterialTheme.colorScheme.onSecondary
                            } else {
                                MaterialTheme.colorScheme.onSurfaceVariant
                            },
                    )
                }
            }
            Column(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(2.dp),
            ) {
                Text(
                    text = entry.nickname,
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold,
                )
                Text(
                    text = stringResource(R.string.speed_ranking_entry_detail, stringResource(entry.gameMode.speedRankingModeLabelRes())),
                    style = MaterialTheme.typography.labelMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
                Text(
                    text = formatLocaleDate(entry.achievedAt),
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
            Text(
                text = stringResource(R.string.speed_time_value, SpeedRankingRules.formatSeconds(entry.elapsedMillis)),
                style = MaterialTheme.typography.titleLarge,
                fontWeight = FontWeight.ExtraBold,
                color = MaterialTheme.colorScheme.primary,
            )
        }
    }
}

private fun GameMode.speedRankingModeLabelRes(): Int =
    when (this) {
        GameMode.STAGE_PRACTICE -> R.string.home_mode_stage_practice_title
        GameMode.RANDOM_QUIZ -> R.string.home_mode_random_title
        GameMode.TIME_ATTACK -> R.string.home_mode_time_attack_title
    }


@Composable
private fun HallOfFameRow(
    rank: Int,
    entry: HallOfFameEntry,
    modifier: Modifier = Modifier,
) {
    Card(
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
        modifier = modifier.fillMaxWidth(),
    ) {
        Row(
            modifier =
                Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 14.dp, vertical = 12.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            Surface(
                shape = CircleShape,
                color =
                    if (rank <= 3) {
                        MaterialTheme.colorScheme.tertiary
                    } else {
                        MaterialTheme.colorScheme.surfaceVariant
                    },
                modifier = Modifier.size(36.dp),
            ) {
                Box(contentAlignment = Alignment.Center) {
                    Text(
                        text = rank.toString(),
                        style = MaterialTheme.typography.titleSmall,
                        fontWeight = FontWeight.ExtraBold,
                        color =
                            if (rank <= 3) {
                                MaterialTheme.colorScheme.onSecondary
                            } else {
                                MaterialTheme.colorScheme.onSurfaceVariant
                            },
                    )
                }
            }
            Column(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(2.dp),
            ) {
                Text(
                    text = entry.nickname,
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold,
                )
                Text(
                    text = stringResource(R.string.hall_of_fame_entry_detail, entry.accuracy, entry.maxCombo),
                    style = MaterialTheme.typography.labelMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
                Text(
                    text = formatLocaleDate(entry.achievedAt),
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
            Text(
                text = stringResource(R.string.hall_of_fame_score_value, entry.score),
                style = MaterialTheme.typography.titleLarge,
                fontWeight = FontWeight.ExtraBold,
                color = MaterialTheme.colorScheme.primary,
            )
        }
    }
}

/**
 * 결과 화면에서 이번 타임어택 점수를 명예의 전당에 남기는 카드입니다.
 * 등록 전에는 닉네임 입력 폼을, 등록 뒤에는 순위 안내와 명예의 전당 이동 버튼을 보여 줍니다.
 */
@Composable
private fun HallOfFameResultCard(
    state: GugudanUiState,
    onUpdateNickname: (String) -> Unit,
    onSubmit: () -> Unit,
    onOpenHallOfFame: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val submission = state.hallOfFameSubmission

    Card(
        shape = RoundedCornerShape(20.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.tertiary.copy(alpha = 0.45f)),
        modifier = modifier.fillMaxWidth(),
    ) {
        Column(
            modifier =
                Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 18.dp, vertical = 16.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp),
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(12.dp),
            ) {
                Icon(
                    imageVector = Icons.Default.Star,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.tertiary,
                    modifier = Modifier.size(28.dp),
                )
                Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                    Text(
                        text = stringResource(R.string.hall_of_fame_register_title),
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold,
                    )
                    Text(
                        text = stringResource(R.string.hall_of_fame_register_description),
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
            }

            if (submission == null) {
                OutlinedTextField(
                    value = state.nicknameInput,
                    onValueChange = onUpdateNickname,
                    label = { Text(stringResource(R.string.hall_of_fame_nickname_label)) },
                    placeholder = { Text(stringResource(R.string.hall_of_fame_nickname_placeholder)) },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth(),
                )
                Button(
                    onClick = onSubmit,
                    enabled = state.nicknameInput.isNotBlank() && !state.isRegisteringHallOfFame,
                    shape = RoundedCornerShape(16.dp),
                    modifier =
                        Modifier
                            .fillMaxWidth()
                            .height(48.dp),
                ) {
                    Text(
                        text = stringResource(R.string.hall_of_fame_register_action),
                        fontWeight = FontWeight.Bold,
                    )
                }
            } else {
                Text(
                    text =
                        if (submission.rank != null) {
                            stringResource(
                                R.string.hall_of_fame_registered_rank,
                                submission.entry.nickname,
                                submission.rank,
                            )
                        } else {
                            stringResource(R.string.hall_of_fame_registered_outside, submission.entry.score)
                        },
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold,
                    color = if (submission.isTopTen) CorrectGreen else MaterialTheme.colorScheme.onSurfaceVariant,
                )
                OutlinedButton(
                    onClick = onOpenHallOfFame,
                    shape = RoundedCornerShape(16.dp),
                    modifier =
                        Modifier
                            .fillMaxWidth()
                            .height(48.dp),
                ) {
                    Text(
                        text = stringResource(R.string.hall_of_fame_view_action),
                        fontWeight = FontWeight.Bold,
                    )
                }
            }
        }
    }
}

/**
 * 결과 화면에서 이번 10문제 소요 시간을 보여 주고, 10문제를 모두 맞혔을 때만 최단시간 랭킹 등록을 허용하는 카드입니다.
 * 오답이 섞인 판은 소요 시간만 보여 주고 등록 조건을 안내합니다.
 */
@Composable
private fun SpeedRankingResultCard(
    state: GugudanUiState,
    onUpdateNickname: (String) -> Unit,
    onSubmit: () -> Unit,
    onOpenSpeedRanking: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val submission = state.speedRankingSubmission
    val isPerfect = state.isPerfectSpeedRun
    val elapsedText = SpeedRankingRules.formatSeconds(state.elapsedMillis)

    Card(
        shape = RoundedCornerShape(20.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.secondary.copy(alpha = 0.45f)),
        modifier = modifier.fillMaxWidth(),
    ) {
        Column(
            modifier =
                Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 18.dp, vertical = 16.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp),
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(12.dp),
            ) {
                Icon(
                    imageVector = Icons.Default.Timer,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.secondary,
                    modifier = Modifier.size(28.dp),
                )
                Column(
                    modifier = Modifier.weight(1f),
                    verticalArrangement = Arrangement.spacedBy(2.dp),
                ) {
                    Text(
                        text = stringResource(R.string.speed_result_title),
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold,
                    )
                    Text(
                        text =
                            stringResource(
                                if (isPerfect) {
                                    R.string.speed_result_perfect_description
                                } else {
                                    R.string.speed_result_imperfect_description
                                },
                            ),
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
            }

            Surface(
                shape = RoundedCornerShape(16.dp),
                color = MaterialTheme.colorScheme.secondaryContainer,
                modifier = Modifier.fillMaxWidth(),
            ) {
                Row(
                    modifier =
                        Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 16.dp, vertical = 12.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween,
                ) {
                    Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                        Text(
                            text = stringResource(R.string.speed_result_run_label),
                            style = MaterialTheme.typography.labelLarge,
                            color = MaterialTheme.colorScheme.onSecondaryContainer,
                        )
                        Text(
                            text = stringResource(state.gameMode.speedRankingModeLabelRes()),
                            style = MaterialTheme.typography.labelMedium,
                            color = MaterialTheme.colorScheme.onSecondaryContainer,
                        )
                    }
                    Text(
                        text = stringResource(R.string.speed_time_value, elapsedText),
                        style = MaterialTheme.typography.headlineSmall,
                        fontWeight = FontWeight.ExtraBold,
                        color = MaterialTheme.colorScheme.onSecondaryContainer,
                    )
                }
            }

            if (isPerfect) {
                if (submission == null) {
                    OutlinedTextField(
                        value = state.nicknameInput,
                        onValueChange = onUpdateNickname,
                        label = { Text(stringResource(R.string.hall_of_fame_nickname_label)) },
                        placeholder = { Text(stringResource(R.string.hall_of_fame_nickname_placeholder)) },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth(),
                    )
                    Button(
                        onClick = onSubmit,
                        enabled = state.nicknameInput.isNotBlank() && !state.isRegisteringSpeedRanking,
                        shape = RoundedCornerShape(16.dp),
                        modifier =
                            Modifier
                                .fillMaxWidth()
                                .height(48.dp),
                    ) {
                        Text(
                            text = stringResource(R.string.speed_result_register_action),
                            fontWeight = FontWeight.Bold,
                        )
                    }
                } else {
                    if (submission.isNewRecord) {
                        Surface(
                            shape = RoundedCornerShape(12.dp),
                            color = CorrectGreen.copy(alpha = 0.14f),
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(6.dp),
                            ) {
                                Icon(
                                    imageVector = Icons.Default.EmojiEvents,
                                    contentDescription = null,
                                    tint = CorrectGreen,
                                    modifier = Modifier.size(20.dp),
                                )
                                Text(
                                    text = stringResource(R.string.speed_result_new_record),
                                    style = MaterialTheme.typography.titleSmall,
                                    fontWeight = FontWeight.ExtraBold,
                                    color = CorrectGreen,
                                )
                            }
                        }
                    }
                    Text(
                        text =
                            if (submission.rank != null) {
                                stringResource(
                                    R.string.speed_registered_rank,
                                    submission.entry.nickname,
                                    submission.rank,
                                )
                            } else {
                                stringResource(R.string.speed_registered_outside, elapsedText)
                            },
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold,
                        color = if (submission.isTopTen) CorrectGreen else MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                    OutlinedButton(
                        onClick = onOpenSpeedRanking,
                        shape = RoundedCornerShape(16.dp),
                        modifier =
                            Modifier
                                .fillMaxWidth()
                                .height(48.dp),
                    ) {
                        Text(
                            text = stringResource(R.string.hall_of_fame_view_action),
                            fontWeight = FontWeight.Bold,
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun TableScreen(
    state: GugudanUiState,
    onSelectTableDan: (Int) -> Unit,
    onToggleTableRow: (Int) -> Unit,
    onStartPracticeForDan: (Int) -> Unit,
    onExitToHome: () -> Unit,
) {
    val rows =
        remember(state.tableDan, state.tableScope) {
            GugudanEngine.multiplicationRows(state.tableDan, state.tableScope.multipliers)
        }
    val inputModeLabel = stringResource(state.inputMode.labelRes())

    Column(
        modifier =
            Modifier
                .fillMaxSize()
                .padding(horizontal = 20.dp, vertical = 12.dp),
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            IconButton(onClick = onExitToHome) {
                Icon(
                    imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                    contentDescription = stringResource(R.string.action_back_to_home),
                )
            }
            Text(
                text = stringResource(R.string.table_title),
                style = MaterialTheme.typography.headlineSmall,
                fontWeight = FontWeight.ExtraBold,
                color = MaterialTheme.colorScheme.primary,
                textAlign = TextAlign.Center,
                modifier = Modifier.weight(1f),
            )
            Spacer(modifier = Modifier.size(48.dp))
        }

        Text(
            text = stringResource(R.string.table_description),
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            modifier = Modifier.padding(start = 4.dp, top = 2.dp),
        )

        Spacer(modifier = Modifier.height(12.dp))

        DanSelector(
            tables = state.tableScope.tables,
            selectedDan = state.tableDan,
            onSelect = onSelectTableDan,
        )

        Spacer(modifier = Modifier.height(14.dp))

        Column(
            modifier =
                Modifier
                    .weight(1f)
                    .verticalScroll(rememberScrollState()),
            verticalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            rows.forEach { row ->
                MultiplicationRowCard(
                    row = row,
                    highlighted = state.highlightedMultiplier == row.multiplier,
                    onClick = { onToggleTableRow(row.multiplier) },
                )
            }
            Spacer(modifier = Modifier.height(4.dp))
        }

        Spacer(modifier = Modifier.height(12.dp))

        Text(
            text =
                stringResource(
                    R.string.table_summary,
                    state.tableDan,
                    inputModeLabel,
                    GugudanEngine.DEFAULT_QUIZ_COUNT,
                ),
            style = MaterialTheme.typography.labelLarge,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            textAlign = TextAlign.Center,
            modifier = Modifier.fillMaxWidth(),
        )

        Spacer(modifier = Modifier.height(6.dp))

        Button(
            onClick = { onStartPracticeForDan(state.tableDan) },
            shape = RoundedCornerShape(18.dp),
            modifier =
                Modifier
                    .fillMaxWidth()
                    .height(58.dp),
        ) {
            Icon(
                imageVector = Icons.Default.PlayArrow,
                contentDescription = null,
                modifier = Modifier.size(24.dp),
            )
            Spacer(modifier = Modifier.width(8.dp))
            Text(
                text = stringResource(R.string.table_start_practice),
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold,
            )
        }
    }
}

@Composable
private fun DanSelector(
    tables: IntRange,
    selectedDan: Int,
    onSelect: (Int) -> Unit,
) {
    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
        tables.chunked(4).forEach { rowDans ->
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                rowDans.forEach { dan ->
                    val selected = dan == selectedDan
                    FilterChip(
                        selected = selected,
                        onClick = { onSelect(dan) },
                        label = {
                            Text(
                                text = stringResource(R.string.table_dan_label, dan),
                                fontWeight = if (selected) FontWeight.ExtraBold else FontWeight.SemiBold,
                                textAlign = TextAlign.Center,
                                modifier = Modifier.fillMaxWidth(),
                            )
                        },
                        colors =
                            FilterChipDefaults.filterChipColors(
                                selectedContainerColor = MaterialTheme.colorScheme.primary,
                                selectedLabelColor = MaterialTheme.colorScheme.onPrimary,
                            ),
                        border =
                            FilterChipDefaults.filterChipBorder(
                                enabled = true,
                                selected = selected,
                                borderColor = MaterialTheme.colorScheme.outlineVariant,
                                selectedBorderColor = MaterialTheme.colorScheme.primary,
                            ),
                        modifier =
                            Modifier
                                .weight(1f)
                                .height(44.dp),
                    )
                }
            }
        }
    }
}

@Composable
private fun MultiplicationRowCard(
    row: MultiplicationRow,
    highlighted: Boolean,
    onClick: () -> Unit,
) {
    Card(
        onClick = onClick,
        shape = RoundedCornerShape(16.dp),
        border =
            BorderStroke(
                width = if (highlighted) 2.dp else 1.dp,
                color =
                    if (highlighted) {
                        MaterialTheme.colorScheme.primary
                    } else {
                        MaterialTheme.colorScheme.outlineVariant
                    },
            ),
        colors =
            CardDefaults.cardColors(
                containerColor =
                    if (highlighted) {
                        MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.6f)
                    } else {
                        MaterialTheme.colorScheme.surface
                    },
            ),
        modifier = Modifier.fillMaxWidth(),
    ) {
        Row(
            modifier =
                Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 18.dp, vertical = 14.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            Text(
                text = row.expression,
                style = MaterialTheme.typography.titleMedium,
                fontWeight = if (highlighted) FontWeight.ExtraBold else FontWeight.Bold,
                color =
                    if (highlighted) {
                        MaterialTheme.colorScheme.onPrimaryContainer
                    } else {
                        MaterialTheme.colorScheme.onSurface
                    },
            )
            Text(
                text = "=",
                style = MaterialTheme.typography.titleMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
            Spacer(modifier = Modifier.weight(1f))
            Text(
                text = row.answer.toString(),
                fontSize = if (highlighted) 26.sp else 22.sp,
                fontWeight = FontWeight.ExtraBold,
                color =
                    if (highlighted) {
                        MaterialTheme.colorScheme.primary
                    } else {
                        MaterialTheme.colorScheme.onSurface
                    },
            )
        }
    }
}

@Composable
private fun WrongAnswerScreen(
    wrongAnswers: List<WrongAnswerSummary>,
    wrongAnswerCount: Int,
    onStartReviewPractice: () -> Unit,
    onReleaseWrongAnswer: (Int, Int) -> Unit,
    onClearWrongAnswers: () -> Unit,
    onExitToHome: () -> Unit,
) {
    var showClearDialog by remember { mutableStateOf(false) }

    Column(
        modifier =
            Modifier
                .fillMaxSize()
                .padding(horizontal = 20.dp, vertical = 12.dp),
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            IconButton(onClick = onExitToHome) {
                Icon(
                    imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                    contentDescription = stringResource(R.string.action_back_to_home),
                )
            }
            Text(
                text = stringResource(R.string.wrong_notes_title),
                style = MaterialTheme.typography.headlineSmall,
                fontWeight = FontWeight.ExtraBold,
                color = MaterialTheme.colorScheme.primary,
                textAlign = TextAlign.Center,
                modifier = Modifier.weight(1f),
            )
            Spacer(modifier = Modifier.size(48.dp))
        }

        Text(
            text = stringResource(R.string.wrong_notes_description),
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            modifier = Modifier.padding(start = 4.dp, top = 2.dp),
        )

        Spacer(modifier = Modifier.height(14.dp))

        WrongAnswerSummaryCard(wrongAnswerCount = wrongAnswerCount)

        Spacer(modifier = Modifier.height(14.dp))

        if (wrongAnswers.isEmpty()) {
            Box(
                modifier =
                    Modifier
                        .weight(1f)
                        .fillMaxWidth(),
                contentAlignment = Alignment.Center,
            ) {
                EmptyWrongAnswerCard()
            }
        } else {
            Column(
                modifier =
                    Modifier
                        .weight(1f)
                        .verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                wrongAnswers.forEach { wrongAnswer ->
                    WrongAnswerCard(
                        wrongAnswer = wrongAnswer,
                        onRelease = { onReleaseWrongAnswer(wrongAnswer.left, wrongAnswer.right) },
                    )
                }
                Spacer(modifier = Modifier.height(4.dp))
            }

            TextButton(
                onClick = { showClearDialog = true },
                modifier = Modifier.align(Alignment.End),
            ) {
                Text(
                    text = stringResource(R.string.wrong_notes_clear_all),
                    color = WrongRed,
                    fontWeight = FontWeight.SemiBold,
                )
            }
        }

        Spacer(modifier = Modifier.height(8.dp))

        Text(
            text =
                if (wrongAnswerCount > 0) {
                    pluralStringResource(
                        R.plurals.wrong_notes_review_summary,
                        wrongAnswerCount,
                        wrongAnswerCount,
                        WrongAnswerRules.REVIEW_QUESTION_LIMIT,
                    )
                } else {
                    stringResource(R.string.wrong_notes_none)
                },
            style = MaterialTheme.typography.labelLarge,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            textAlign = TextAlign.Center,
            modifier = Modifier.fillMaxWidth(),
        )

        Spacer(modifier = Modifier.height(6.dp))

        Button(
            onClick = onStartReviewPractice,
            enabled = wrongAnswerCount > 0,
            shape = RoundedCornerShape(18.dp),
            modifier =
                Modifier
                    .fillMaxWidth()
                    .height(58.dp),
        ) {
            Icon(
                imageVector = Icons.Default.PlayArrow,
                contentDescription = null,
                modifier = Modifier.size(24.dp),
            )
            Spacer(modifier = Modifier.width(8.dp))
            Text(
                text = stringResource(R.string.wrong_notes_start_review),
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold,
            )
        }
    }

    if (showClearDialog) {
        AlertDialog(
            onDismissRequest = { showClearDialog = false },
            title = { Text(stringResource(R.string.wrong_notes_clear_dialog_title)) },
            text = { Text(stringResource(R.string.wrong_notes_clear_dialog_message)) },
            confirmButton = {
                TextButton(
                    onClick = {
                        showClearDialog = false
                        onClearWrongAnswers()
                    },
                ) {
                    Text(
                        text = stringResource(R.string.wrong_notes_clear_confirm),
                        color = WrongRed,
                        fontWeight = FontWeight.Bold,
                    )
                }
            },
            dismissButton = {
                TextButton(onClick = { showClearDialog = false }) {
                    Text(stringResource(R.string.action_cancel))
                }
            },
        )
    }
}

@Composable
private fun WrongAnswerSummaryCard(wrongAnswerCount: Int) {
    Card(
        shape = RoundedCornerShape(18.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
        modifier = Modifier.fillMaxWidth(),
    ) {
        Row(
            modifier =
                Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 18.dp, vertical = 16.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(14.dp),
        ) {
            Surface(
                shape = RoundedCornerShape(12.dp),
                color = WrongRed.copy(alpha = 0.12f),
                modifier = Modifier.size(44.dp),
            ) {
                Box(contentAlignment = Alignment.Center) {
                    Icon(
                        imageVector = Icons.AutoMirrored.Filled.MenuBook,
                        contentDescription = null,
                        tint = WrongRed,
                    )
                }
            }
            Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                Text(
                    text = stringResource(R.string.wrong_notes_summary_label),
                    style = MaterialTheme.typography.labelLarge,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
                Text(
                    text =
                        if (wrongAnswerCount > 0) {
                            stringResource(R.string.count_items, wrongAnswerCount)
                        } else {
                            stringResource(R.string.wrong_notes_summary_all_cleared)
                        },
                    style = MaterialTheme.typography.titleLarge,
                    fontWeight = FontWeight.ExtraBold,
                    color = if (wrongAnswerCount > 0) WrongRed else CorrectGreen,
                )
            }
        }
    }
}

@Composable
private fun EmptyWrongAnswerCard(modifier: Modifier = Modifier) {
    Card(
        shape = RoundedCornerShape(18.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
        modifier = modifier.fillMaxWidth(),
    ) {
        Column(
            modifier =
                Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 20.dp, vertical = 28.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            Icon(
                imageVector = Icons.Default.CheckCircle,
                contentDescription = null,
                tint = CorrectGreen,
                modifier = Modifier.size(40.dp),
            )
            Text(
                text = stringResource(R.string.wrong_notes_none),
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold,
            )
            Text(
                text = stringResource(R.string.wrong_notes_empty_description),
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                textAlign = TextAlign.Center,
            )
        }
    }
}

@Composable
private fun WrongAnswerCard(
    wrongAnswer: WrongAnswerSummary,
    onRelease: () -> Unit,
) {
    Card(
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
        modifier = Modifier.fillMaxWidth(),
    ) {
        Row(
            modifier =
                Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 12.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            Column(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(3.dp),
            ) {
                Text(
                    text = "${wrongAnswer.expression} = ${wrongAnswer.answer}",
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold,
                )
                Text(
                    text = wrongAnswerCountText(wrongAnswer),
                    style = MaterialTheme.typography.bodyMedium,
                    color = WrongRed.copy(alpha = 0.9f),
                    fontWeight = FontWeight.SemiBold,
                )
                if (wrongAnswer.lastWrongAt > 0L) {
                    Text(
                        text =
                            stringResource(
                                R.string.wrong_answer_last_missed_at,
                                formatWrongAt(wrongAnswer.lastWrongAt),
                            ),
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
            }
            IconButton(onClick = onRelease) {
                Icon(
                    imageVector = Icons.Default.CheckCircle,
                    contentDescription = stringResource(R.string.wrong_answer_mark_reviewed),
                    tint = CorrectGreen.copy(alpha = 0.85f),
                )
            }
        }
    }
}

@Composable
private fun TableMasteryResultCard(
    update: TableMasteryUpdate,
    totalStars: Int,
    modifier: Modifier = Modifier,
) {
    Card(
        shape = RoundedCornerShape(20.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.tertiary.copy(alpha = 0.45f)),
        modifier = modifier.fillMaxWidth(),
    ) {
        Column(
            modifier =
                Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 18.dp, vertical = 16.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp),
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(12.dp),
            ) {
                Text(
                    text = starText(update.mastery.bestStars),
                    fontSize = 26.sp,
                    letterSpacing = 2.sp,
                    color = MaterialTheme.colorScheme.tertiary,
                )
                Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                    Text(
                        text = stringResource(R.string.result_mastery_title, update.mastery.dan),
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold,
                    )
                    Text(
                        text =
                            stringResource(
                                R.string.result_mastery_accuracy,
                                update.accuracy,
                                update.mastery.bestAccuracy,
                            ),
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
            }
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                if (update.isNewBest) {
                    Surface(
                        shape = RoundedCornerShape(50),
                        color = MaterialTheme.colorScheme.primaryContainer,
                    ) {
                        Text(
                            text = stringResource(R.string.result_mastery_new_best),
                            style = MaterialTheme.typography.labelLarge,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.onPrimaryContainer,
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp),
                        )
                    }
                }
                Text(
                    text = stringResource(R.string.result_mastery_total, totalStars, TableMasteryRules.MAX_TOTAL_STARS),
                    style = MaterialTheme.typography.labelLarge,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
        }
    }
}

/** 획득한 별을 `★★☆` 처럼 채운 별과 빈 별로 보여 줍니다. */
private fun starText(
    stars: Int,
    maxStars: Int = 3,
): String {
    val filled = stars.coerceIn(0, maxStars)
    return "★".repeat(filled) + "☆".repeat(maxStars - filled)
}

/** 오답 카드의 `누적 N회 오답 · 최근 내 답 M` 문구를 로케일에 맞게 만듭니다. */
@Composable
private fun wrongAnswerCountText(wrongAnswer: WrongAnswerSummary): String {
    val wrongCountText =
        pluralStringResource(
            R.plurals.wrong_answer_wrong_count,
            wrongAnswer.wrongCount,
            wrongAnswer.wrongCount,
        )
    val lastUserAnswer = wrongAnswer.lastUserAnswer ?: return wrongCountText
    val lastUserAnswerText = stringResource(R.string.wrong_answer_last_user_answer, lastUserAnswer)
    return "$wrongCountText · $lastUserAnswerText"
}

/**
 * 날짜를 기기 로케일에 맞춰 `12월 5일`(한국어) / `Dec 5`(영어)처럼 보여 줍니다.
 * 패턴은 로케일별 최적 스켈레톤(`MMMd`)을 씁니다.
 */
private fun formatLocaleDate(epochMillis: Long): String {
    if (epochMillis <= 0L) return "-"
    val locale = Locale.getDefault()
    val date =
        Instant
            .ofEpochMilli(epochMillis)
            .atZone(ZoneId.systemDefault())
            .toLocalDate()
    val pattern = android.text.format.DateFormat.getBestDateTimePattern(locale, "MMMd")
    return date.format(DateTimeFormatter.ofPattern(pattern, locale))
}

private fun formatWrongAt(epochMillis: Long): String = formatLocaleDate(epochMillis)

@Composable
private fun PlayScreen(
    state: GugudanUiState,
    onToggleSoundFeedback: () -> Unit,
    onToggleVibrationFeedback: () -> Unit,
    onSubmitAnswer: (Int) -> Unit,
    onAppendDigit: (Int) -> Unit,
    onBackspaceDigit: () -> Unit,
    onSubmitKeypad: () -> Unit,
    onExitToHome: () -> Unit,
) {
    val question = state.currentQuestion ?: return
    val inputMode = state.inputMode
    val choiceRows = if (inputMode.isChoiceGrid) inputMode.rows else 0
    // 카운트다운 배지를 문제 카드와 보기(또는 키패드) 사이 빈 공간 가운데에 띄우기 위한 화면 좌표입니다.
    var pageTopPx by remember { mutableStateOf(0f) }
    var cardBottomPx by remember { mutableStateOf(0f) }
    var choicesTopPx by remember { mutableStateOf(0f) }

    Box(
        modifier =
            Modifier
                .fillMaxSize()
                .onGloballyPositioned { coordinates -> pageTopPx = coordinates.boundsInRoot().top },
    ) {
        Column(
            modifier =
                Modifier
                    .fillMaxSize()
                    .padding(horizontal = 20.dp, vertical = 16.dp),
            verticalArrangement = Arrangement.SpaceBetween,
        ) {
        Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                IconButton(onClick = onExitToHome) {
                    Icon(
                        imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                        contentDescription = stringResource(R.string.action_back_to_home),
                    )
                }

                FeedbackToggleButtons(
                    settings = state.feedbackSettings,
                    onToggleSound = onToggleSoundFeedback,
                    onToggleVibration = onToggleVibrationFeedback,
                )
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                AnswerCountBadge(
                    correctCount = state.correctCount,
                    wrongCount = state.wrongRecords.size,
                )
                Row(
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    StatBadge(label = stringResource(R.string.play_stat_score), value = "${state.score}")
                    StatBadge(label = stringResource(R.string.play_stat_combo), value = "${state.combo}")
                    if (state.gameMode == GameMode.TIME_ATTACK && !state.isReviewSession) {
                        StatBadge(
                            label = stringResource(R.string.play_stat_time_left),
                            value = stringResource(R.string.play_stat_seconds, state.remainingSeconds),
                            highlight = state.remainingSeconds <= 10,
                        )
                    } else {
                        StatBadge(
                            label = stringResource(R.string.play_stat_question),
                            value = "${state.questionIndex + 1}/${state.totalQuestions}",
                        )
                    }
                }
            }

            if (state.isSpeedRun) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.End,
                ) {
                    StatBadge(
                        label = stringResource(R.string.play_stat_elapsed),
                        value = stringResource(R.string.speed_time_value, SpeedRankingRules.formatSeconds(state.elapsedMillis)),
                    )
                }
            }

            if (state.isReviewSession) {
                Text(
                    text = stringResource(R.string.play_review_progress, state.questionIndex + 1),
                    style = MaterialTheme.typography.labelLarge,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.primary,
                )
            }

            if (state.gameMode == GameMode.TIME_ATTACK && !state.isReviewSession) {
                LinearProgressIndicator(
                    progress = { state.remainingSeconds / 60f },
                    modifier =
                        Modifier
                            .fillMaxWidth()
                            .height(8.dp),
                )
            } else {
                LinearProgressIndicator(
                    progress = { (state.questionIndex + 1).toFloat() / state.totalQuestions },
                    modifier =
                        Modifier
                            .fillMaxWidth()
                            .height(8.dp),
                )
            }
        }

        val cardModifier =
            Modifier
                .fillMaxWidth()
                .onGloballyPositioned { coordinates -> cardBottomPx = coordinates.boundsInRoot().bottom }
        if (state.isTimeAttackRun) {
            TimeAttackQuestionCardStack(
                question = question,
                upcoming = state.upcomingQuestions,
                feedback = state.feedback,
                choiceRows = choiceRows,
                modifier = cardModifier,
            )
        } else {
            QuestionCard(
                question = question,
                feedback = state.feedback,
                verticalPadding = questionCardVerticalPadding(choiceRows),
                modifier = cardModifier,
            )
        }

        val choicesModifier =
            Modifier
                .fillMaxWidth()
                .onGloballyPositioned { coordinates -> choicesTopPx = coordinates.boundsInRoot().top }
        if (inputMode.isChoiceGrid) {
            // 60초 타임어택 보기 그리드 모드는 유지되는 열린 보드를 그대로 보여 주고(교체된 1칸만 숫자가 바뀜),
            // 다른 모드는 기존처럼 문제마다 새로 섞은 보기를 보여 줍니다.
            ChoiceGrid(
                choices = if (state.isTimeAttackBoardRun) state.boardChoices else question.choices,
                columns = inputMode.columns,
                feedback = state.feedback,
                onSelect = onSubmitAnswer,
                modifier = choicesModifier,
            )
        } else {
            KeypadPanel(
                input = state.keypadInput,
                enabled = state.feedback == null,
                onDigit = onAppendDigit,
                onBackspace = onBackspaceDigit,
                onSubmit = onSubmitKeypad,
                modifier = choicesModifier,
            )
        }
        }

        // 60초 타임어택 시작 전 3 → 2 → 1 카운트다운은 문제 카드와 보기를 가리지 않도록
        // 두 영역 사이 빈 공간 가운데에 작은 배지로만 띄웁니다.
        val countdown = state.countdownValue
        if (countdown != null && cardBottomPx > 0f && choicesTopPx > 0f) {
            val gapCenterY = ((cardBottomPx + choicesTopPx) / 2f - pageTopPx).coerceAtLeast(0f)
            TimeAttackCountdownBadge(
                count = countdown,
                modifier =
                    Modifier
                        .align(Alignment.TopCenter)
                        .offset {
                            IntOffset(
                                x = 0,
                                y = (gapCenterY - CountdownBadgeSize.toPx() / 2f).roundToInt(),
                            )
                        },
            )
        }
    }
}

/** 60초 타임어택 시작 전 카운트다운 배지의 지름입니다. */
private val CountdownBadgeSize = 52.dp

/**
 * 60초 타임어택 시작 전 3 → 2 → 1 카운트다운 배지입니다.
 * 문제 카드와 보기(또는 키패드) 사이 빈 공간 가운데에 작은 반투명 원으로 떠서
 * 문제·보기 판독을 가리지 않고, 포인터 처리가 없어 터치 입력도 가로채지 않습니다.
 */
@Composable
private fun TimeAttackCountdownBadge(
    count: Int,
    modifier: Modifier = Modifier,
) {
    val badgeScale = remember { Animatable(0.7f) }
    val badgeAlpha = remember { Animatable(0f) }
    val countdownLabel = stringResource(R.string.play_time_attack_countdown)
    LaunchedEffect(count) {
        badgeScale.snapTo(0.7f)
        badgeAlpha.snapTo(0f)
        coroutineScope {
            launch { badgeScale.animateTo(1f, tween(durationMillis = 220, easing = FastOutSlowInEasing)) }
            launch {
                val stepMillis = TIME_ATTACK_COUNTDOWN_STEP_MILLIS.toInt()
                badgeAlpha.animateTo(
                    targetValue = 0f,
                    animationSpec =
                        keyframes {
                            durationMillis = stepMillis
                            0f at 0
                            1f at 140
                            1f at (stepMillis - 160)
                            0f at stepMillis
                        },
                )
            }
        }
    }
    Box(
        modifier =
            modifier
                .size(CountdownBadgeSize)
                .graphicsLayer {
                    scaleX = badgeScale.value
                    scaleY = badgeScale.value
                    alpha = badgeAlpha.value
                }
                .background(
                    color = MaterialTheme.colorScheme.primary.copy(alpha = 0.9f),
                    shape = CircleShape,
                ),
        contentAlignment = Alignment.Center,
    ) {
        Text(
            text = count.toString(),
            color = MaterialTheme.colorScheme.onPrimary,
            fontSize = 26.sp,
            fontWeight = FontWeight.ExtraBold,
            modifier = Modifier.semantics { contentDescription = "$countdownLabel $count" },
        )
    }
}

@Composable
private fun QuestionCard(
    question: Question,
    feedback: FeedbackState?,
    verticalPadding: Dp,
    modifier: Modifier = Modifier,
) {
    Card(
        shape = RoundedCornerShape(28.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
        modifier = modifier.fillMaxWidth(),
    ) {
        Column(
            modifier =
                Modifier
                    .fillMaxWidth()
                    .padding(vertical = verticalPadding, horizontal = 24.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            Text(
                text = "${question.left} × ${question.right} = ?",
                fontSize = if (question.left > 9 || question.right > 9) 40.sp else 48.sp,
                fontWeight = FontWeight.ExtraBold,
                color = MaterialTheme.colorScheme.onSurface,
                textAlign = TextAlign.Center,
            )

            FeedbackBanner(feedback = feedback)
        }
    }
}

/** 단별 연습·랜덤 퀴즈·오답 집중 연습에서 쓰는 기존 문제 카드의 세로 패딩입니다. */
private fun questionCardVerticalPadding(choiceRows: Int): Dp =
    when {
        choiceRows >= 4 -> 20.dp
        choiceRows == 3 -> 28.dp
        else -> 36.dp
    }

/** 60초 타임어택 문제 카드의 세로 패딩입니다. 아래 미리보기 스택 2장(노출 합 60dp)이 들어가도록 조금 줄입니다. */
private fun timeAttackQuestionCardVerticalPadding(choiceRows: Int): Dp =
    when {
        choiceRows >= 4 -> 12.dp
        choiceRows == 3 -> 16.dp
        else -> 20.dp
    }

/** 타임어택 미리보기 카드가 현재 카드 아래로 노출되는 높이입니다. */
private val UpcomingPeekHeight = 30.dp

/** 미리보기 카드 자체 높이입니다. 위쪽은 앞 카드에 가려져 [UpcomingOverlap]만큼은 보이지 않습니다. */
private val UpcomingCardHeight = 52.dp

/** 앞 카드에 가려지는 겹침 offset입니다(카드 높이 52dp - 노출 30dp = 22dp). */
private val UpcomingOverlap = UpcomingCardHeight - UpcomingPeekHeight

/** 미리보기 1번째 카드의 좌우 축소 여백입니다. */
private val UpcomingFirstInset = 14.dp

/** 미리보기 2번째 카드의 좌우 축소 여백입니다(1번째보다 더 좁게). */
private val UpcomingSecondInset = 28.dp

/** 노출 영역(아래 30dp) 안에서 미리보기 식이 바닥에 닿지 않도록 두는 여백입니다. */
private val UpcomingTextBottomPadding = 4.dp

/**
 * 60초 타임어택 전용 '겹친 카드 스택(A안)'입니다.
 *
 * 현재 문제 카드를 맨 위(zIndex 2)에 두고, 그 아래에 다음 1번째 카드(좌우 14dp 축소, zIndex 1)와
 * 다음 2번째 카드(좌우 28dp 축소, zIndex 0)를 앞 카드 밑단에 22dp씩 겹쳐 노출 30dp씩 계단식으로 보여 줍니다.
 * 스택 전체 높이 = 현재 카드 높이 + 노출 30dp × 미리보기 수(최대 2)입니다.
 */
@Composable
private fun TimeAttackQuestionCardStack(
    question: Question,
    upcoming: List<Question>,
    feedback: FeedbackState?,
    choiceRows: Int,
    modifier: Modifier = Modifier,
) {
    if (upcoming.isEmpty()) {
        QuestionCard(
            question = question,
            feedback = feedback,
            verticalPadding = timeAttackQuestionCardVerticalPadding(choiceRows),
            modifier = modifier,
        )
        return
    }

    Layout(
        modifier = modifier.fillMaxWidth(),
        content = {
            QuestionCard(
                question = question,
                feedback = feedback,
                verticalPadding = timeAttackQuestionCardVerticalPadding(choiceRows),
                modifier = Modifier.zIndex(2f),
            )
            upcoming.getOrNull(0)?.let { next ->
                UpcomingQuestionCard(
                    question = next,
                    depth = 0,
                    modifier = Modifier.zIndex(1f),
                )
            }
            upcoming.getOrNull(1)?.let { next ->
                UpcomingQuestionCard(
                    question = next,
                    depth = 1,
                    modifier = Modifier.zIndex(0f),
                )
            }
        },
    ) { measurables, constraints ->
        val width = constraints.maxWidth
        val currentCard = measurables.first().measure(Constraints(minWidth = width, maxWidth = width))
        val previewCards =
            measurables.drop(1).mapIndexed { index, measurable ->
                val inset = if (index == 0) UpcomingFirstInset else UpcomingSecondInset
                val previewWidth = (width - inset.roundToPx() * 2).coerceAtLeast(0)
                measurable.measure(Constraints(minWidth = previewWidth, maxWidth = previewWidth))
            }

        val overlap = UpcomingOverlap.roundToPx()
        var bottom = currentCard.height
        val placedPreviews =
            previewCards.mapIndexed { index, preview ->
                val inset = if (index == 0) UpcomingFirstInset else UpcomingSecondInset
                val top = bottom - overlap
                bottom = top + preview.height
                Triple(top, inset.roundToPx(), preview)
            }
        val totalHeight = maxOf(currentCard.height, bottom)

        layout(width, totalHeight) {
            currentCard.placeRelative(x = 0, y = 0)
            placedPreviews.forEach { (top, left, preview) ->
                preview.placeRelative(x = left, y = top)
            }
        }
    }
}

/**
 * 타임어택 카드 스택에서 현재 문제 카드 아래에 겹쳐 보이는 다음 문제 카드입니다.
 * 카드 위쪽 [UpcomingOverlap]은 앞 카드에 가려지고 아래쪽 [UpcomingPeekHeight]만 보이므로,
 * 식(`9 × 5 =`)은 노출되는 아래 영역 안에 놓습니다.
 * [depth] 0(다음 1번째)은 조금 진한 surfaceVariant, 1(다음 2번째)은 더 옅은 톤과 테두리로 표현합니다.
 */
@Composable
private fun UpcomingQuestionCard(
    question: Question,
    depth: Int,
    modifier: Modifier = Modifier,
) {
    val containerColor =
        if (depth == 0) {
            MaterialTheme.colorScheme.surfaceVariant
        } else {
            MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.55f)
        }
    val borderColor =
        if (depth == 0) {
            MaterialTheme.colorScheme.outlineVariant
        } else {
            MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.55f)
        }
    val textColor =
        if (depth == 0) {
            MaterialTheme.colorScheme.onSurfaceVariant
        } else {
            MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.65f)
        }

    Card(
        shape = RoundedCornerShape(24.dp),
        colors = CardDefaults.cardColors(containerColor = containerColor),
        border = BorderStroke(1.dp, borderColor),
        modifier =
            modifier
                .fillMaxWidth()
                .height(UpcomingCardHeight),
    ) {
        Box(
            modifier =
                Modifier
                    .fillMaxSize()
                    .padding(bottom = UpcomingTextBottomPadding),
            contentAlignment = Alignment.BottomCenter,
        ) {
            Text(
                text = "${question.left} × ${question.right} =",
                fontSize = 17.sp,
                fontWeight = FontWeight.Bold,
                color = textColor,
                maxLines = 1,
            )
        }
    }
}

@Composable
private fun StatBadge(
    label: String,
    value: String,
    highlight: Boolean = false,
) {
    Surface(
        shape = RoundedCornerShape(12.dp),
        color =
            if (highlight) {
                WrongRed.copy(alpha = 0.14f)
            } else {
                MaterialTheme.colorScheme.surfaceVariant
            },
    ) {
        Column(
            modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            Text(
                text = label,
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
            Text(
                text = value,
                style = MaterialTheme.typography.titleSmall,
                fontWeight = FontWeight.Bold,
                color = if (highlight) WrongRed else MaterialTheme.colorScheme.onSurface,
            )
        }
    }
}

/**
 * 플레이 화면 상단 왼쪽에 보여 주는 정답(O)·오답(X) 개수 배지입니다.
 * [StatBadge]와 같은 둥근 표면 톤에 한 줄로 줄여, 좁은 화면에서도 오른쪽 통계 배지 3개와 나란히 들어갑니다.
 */
@Composable
private fun AnswerCountBadge(
    correctCount: Int,
    wrongCount: Int,
    modifier: Modifier = Modifier,
) {
    val description = stringResource(R.string.play_stat_answer_counts, correctCount, wrongCount)
    Surface(
        shape = RoundedCornerShape(12.dp),
        color = MaterialTheme.colorScheme.surfaceVariant,
        modifier =
            modifier.clearAndSetSemantics {
                contentDescription = description
            },
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 10.dp, vertical = 8.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(4.dp),
        ) {
            AnswerCountMark(
                mark = stringResource(R.string.play_stat_correct_mark),
                count = correctCount,
                color = CorrectGreen,
            )
            Box(
                modifier =
                    Modifier
                        .padding(horizontal = 4.dp)
                        .width(1.dp)
                        .height(14.dp)
                        .background(MaterialTheme.colorScheme.outlineVariant),
            )
            AnswerCountMark(
                mark = stringResource(R.string.play_stat_wrong_mark),
                count = wrongCount,
                color = WrongRed,
            )
        }
    }
}

@Composable
private fun AnswerCountMark(
    mark: String,
    count: Int,
    color: Color,
    modifier: Modifier = Modifier,
) {
    Row(
        modifier = modifier,
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(4.dp),
    ) {
        Text(
            text = mark,
            style = MaterialTheme.typography.titleSmall,
            fontWeight = FontWeight.ExtraBold,
            color = color,
            maxLines = 1,
            softWrap = false,
        )
        Text(
            text = "$count",
            style = MaterialTheme.typography.titleSmall,
            fontWeight = FontWeight.Bold,
            color = MaterialTheme.colorScheme.onSurface,
            maxLines = 1,
            softWrap = false,
        )
    }
}

@Composable
private fun FeedbackBanner(feedback: FeedbackState?) {
    Box(
        modifier = Modifier.height(30.dp),
        contentAlignment = Alignment.Center,
    ) {
        if (feedback != null) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(6.dp),
            ) {
                Icon(
                    imageVector = if (feedback.isCorrect) Icons.Default.CheckCircle else Icons.Default.Close,
                    contentDescription = null,
                    tint = if (feedback.isCorrect) CorrectGreen else WrongRed,
                    modifier = Modifier.size(20.dp),
                )
                Text(
                    text =
                        if (feedback.isCorrect) {
                            stringResource(R.string.play_feedback_correct)
                        } else {
                            stringResource(R.string.play_feedback_wrong, feedback.correctAnswer)
                        },
                    style = MaterialTheme.typography.titleSmall,
                    fontWeight = FontWeight.Bold,
                    color = if (feedback.isCorrect) CorrectGreen else WrongRed,
                )
            }
        }
    }
}

@Composable
private fun ChoiceGrid(
    choices: List<Int>,
    columns: Int,
    feedback: FeedbackState?,
    onSelect: (Int) -> Unit,
    modifier: Modifier = Modifier,
) {
    val safeColumns = columns.coerceAtLeast(1)
    val rowCount = (choices.size + safeColumns - 1) / safeColumns
    val itemHeight =
        when {
            rowCount >= 4 -> 52.dp
            rowCount == 3 -> 64.dp
            else -> 84.dp
        }
    val spacing =
        when {
            rowCount >= 4 -> 8.dp
            rowCount == 3 -> 10.dp
            else -> 12.dp
        }
    val longestChoice = choices.maxOrNull() ?: 0
    val choiceFontSize =
        when {
            rowCount >= 4 -> if (longestChoice >= 100) 18.sp else 20.sp
            rowCount == 3 -> 24.sp
            else -> 30.sp
        }
    val buttonShape = if (rowCount >= 4) RoundedCornerShape(14.dp) else RoundedCornerShape(20.dp)

    Column(modifier = modifier, verticalArrangement = Arrangement.spacedBy(spacing)) {
        choices.chunked(safeColumns).forEachIndexed { rowIndex, rowChoices ->
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(spacing),
            ) {
                rowChoices.forEachIndexed { columnIndex, choice ->
                    // RowScope의 weight는 key 밖에서 계산해 두고, 칸 위치를 key로 고정해 보드가 바뀌어도
                    // 전체가 다시 그려지지 않고 바뀐 1칸만 숫자가 바뀌게 합니다.
                    val tileModifier = Modifier.weight(1f).height(itemHeight)
                    key(rowIndex * safeColumns + columnIndex) {
                        val targetColor =
                            when {
                                feedback == null -> MaterialTheme.colorScheme.surface
                                choice == feedback.correctAnswer -> CorrectGreen.copy(alpha = 0.2f)
                                choice == feedback.selectedAnswer && !feedback.isCorrect -> WrongRed.copy(alpha = 0.2f)
                                else -> MaterialTheme.colorScheme.surface
                            }
                        val borderColor =
                            when {
                                feedback == null -> MaterialTheme.colorScheme.outlineVariant
                                choice == feedback.correctAnswer -> CorrectGreen
                                choice == feedback.selectedAnswer && !feedback.isCorrect -> WrongRed
                                else -> MaterialTheme.colorScheme.outlineVariant
                            }
                        val containerColor by animateColorAsState(targetValue = targetColor, label = "choiceColor")

                        OutlinedButton(
                            onClick = { onSelect(choice) },
                            enabled = feedback == null,
                            shape = buttonShape,
                            border = BorderStroke(2.dp, borderColor),
                            colors =
                                ButtonDefaults.outlinedButtonColors(
                                    containerColor = containerColor,
                                    disabledContainerColor = containerColor,
                                    disabledContentColor = MaterialTheme.colorScheme.onSurface,
                                ),
                            contentPadding = PaddingValues(horizontal = 4.dp, vertical = 0.dp),
                            modifier = tileModifier,
                        ) {
                            Text(
                                text = choice.toString(),
                                fontSize = choiceFontSize,
                                fontWeight = FontWeight.Bold,
                                color = MaterialTheme.colorScheme.onSurface,
                                maxLines = 1,
                            )
                        }
                    }
                }
                if (rowChoices.size < safeColumns) {
                    repeat(safeColumns - rowChoices.size) {
                        Spacer(modifier = Modifier.weight(1f))
                    }
                }
            }
        }
    }
}

@Composable
private fun KeypadPanel(
    input: String,
    enabled: Boolean,
    onDigit: (Int) -> Unit,
    onBackspace: () -> Unit,
    onSubmit: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Column(modifier = modifier, verticalArrangement = Arrangement.spacedBy(10.dp)) {
        Surface(
            shape = RoundedCornerShape(16.dp),
            color = MaterialTheme.colorScheme.surfaceVariant,
            modifier =
                Modifier
                    .fillMaxWidth()
                    .height(56.dp),
        ) {
            Box(contentAlignment = Alignment.Center) {
                Text(
                    text = input.ifEmpty { stringResource(R.string.play_keypad_placeholder) },
                    fontSize = if (input.isEmpty()) 18.sp else 28.sp,
                    fontWeight = if (input.isEmpty()) FontWeight.Medium else FontWeight.Bold,
                    color =
                        if (input.isEmpty()) {
                            MaterialTheme.colorScheme.onSurfaceVariant
                        } else {
                            MaterialTheme.colorScheme.onSurface
                        },
                )
            }
        }

        val rows =
            listOf(
                listOf(1, 2, 3),
                listOf(4, 5, 6),
                listOf(7, 8, 9),
            )
        rows.forEach { row ->
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp),
            ) {
                row.forEach { digit ->
                    OutlinedButton(
                        onClick = { onDigit(digit) },
                        enabled = enabled,
                        shape = RoundedCornerShape(16.dp),
                        modifier =
                            Modifier
                                .weight(1f)
                                .height(56.dp),
                    ) {
                        Text(
                            text = digit.toString(),
                            fontSize = 22.sp,
                            fontWeight = FontWeight.Bold,
                        )
                    }
                }
            }
        }

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(10.dp),
        ) {
            OutlinedButton(
                onClick = onBackspace,
                enabled = enabled && input.isNotEmpty(),
                shape = RoundedCornerShape(16.dp),
                modifier =
                    Modifier
                        .weight(1f)
                        .height(56.dp),
            ) {
                Icon(
                    imageVector = Icons.AutoMirrored.Filled.Backspace,
                    contentDescription = stringResource(R.string.play_keypad_delete),
                )
            }

            OutlinedButton(
                onClick = { onDigit(0) },
                enabled = enabled,
                shape = RoundedCornerShape(16.dp),
                modifier =
                    Modifier
                        .weight(1f)
                        .height(56.dp),
            ) {
                Text(
                    text = "0",
                    fontSize = 22.sp,
                    fontWeight = FontWeight.Bold,
                )
            }

            Button(
                onClick = onSubmit,
                enabled = enabled && input.isNotEmpty(),
                shape = RoundedCornerShape(16.dp),
                modifier =
                    Modifier
                        .weight(1f)
                        .height(56.dp),
            ) {
                Text(
                    text = stringResource(R.string.play_keypad_submit),
                    fontSize = 18.sp,
                    fontWeight = FontWeight.Bold,
                )
            }
        }
    }
}

@Composable
private fun ResultScreen(
    state: GugudanUiState,
    onRetry: () -> Unit,
    onExitReview: () -> Unit,
    onExitToHome: () -> Unit,
    onUpdateHallOfFameNickname: (String) -> Unit,
    onSubmitHallOfFame: () -> Unit,
    onOpenHallOfFame: () -> Unit,
    onSubmitSpeedRanking: () -> Unit,
    onOpenSpeedRanking: () -> Unit,
) {
    val total = state.records.size
    val correct = state.correctCount
    val accuracy = state.accuracyPercent

    Column(
        modifier =
            Modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 20.dp, vertical = 24.dp),
        verticalArrangement = Arrangement.spacedBy(20.dp),
    ) {
        Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
            Text(
                text =
                    stringResource(
                        when {
                            state.isReviewSession -> R.string.result_title_review
                            state.isNewBestScore -> R.string.result_title_new_record
                            else -> R.string.result_title
                        },
                    ),
                style = MaterialTheme.typography.headlineLarge,
                fontWeight = FontWeight.ExtraBold,
                color = MaterialTheme.colorScheme.primary,
            )
            Text(
                text =
                    stringResource(
                        when {
                            state.isReviewSession && accuracy == 100 -> R.string.result_message_review_perfect
                            state.isReviewSession -> R.string.result_message_review
                            total == 0 -> R.string.result_message_time_attack_empty
                            accuracy == 100 -> R.string.result_message_perfect
                            accuracy >= 80 -> R.string.result_message_great
                            else -> R.string.result_message_keep_going
                        },
                    ),
                style = MaterialTheme.typography.bodyLarge,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
        }

        Card(
            shape = RoundedCornerShape(22.dp),
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
            border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
            modifier = Modifier.fillMaxWidth(),
        ) {
            Row(
                modifier =
                    Modifier
                        .fillMaxWidth()
                        .padding(vertical = 20.dp, horizontal = 12.dp),
                horizontalArrangement = Arrangement.SpaceEvenly,
            ) {
                ResultMetric(
                    label = stringResource(R.string.play_stat_score),
                    value = "${state.score}",
                )
                ResultMetric(
                    label = stringResource(R.string.result_metric_correct),
                    value = stringResource(R.string.result_metric_correct_value, correct, total),
                )
                ResultMetric(
                    label = stringResource(R.string.result_metric_accuracy),
                    value = stringResource(R.string.result_metric_accuracy_value, accuracy),
                )
                ResultMetric(
                    label = stringResource(R.string.result_metric_max_combo),
                    value = "${state.maxCombo}",
                )
            }
        }

        state.lastMasteryResult?.let { masteryResult ->
            TableMasteryResultCard(
                update = masteryResult,
                totalStars = state.totalMasteryStars,
            )
        }

        if (state.canRegisterHallOfFame || (state.gameMode == GameMode.TIME_ATTACK && state.hallOfFameSubmission != null)) {
            HallOfFameResultCard(
                state = state,
                onUpdateNickname = onUpdateHallOfFameNickname,
                onSubmit = onSubmitHallOfFame,
                onOpenHallOfFame = onOpenHallOfFame,
            )
        }

        if (state.isSpeedRun) {
            SpeedRankingResultCard(
                state = state,
                onUpdateNickname = onUpdateHallOfFameNickname,
                onSubmit = onSubmitSpeedRanking,
                onOpenSpeedRanking = onOpenSpeedRanking,
            )
        }

        if (state.wrongRecords.isNotEmpty()) {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Text(
                    text = stringResource(R.string.result_wrong_list_title, state.wrongRecords.size),
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold,
                )
                state.wrongRecords.forEach { record ->
                    Card(
                        shape = RoundedCornerShape(16.dp),
                        colors =
                            CardDefaults.cardColors(
                                containerColor = WrongRed.copy(alpha = 0.08f),
                            ),
                        modifier = Modifier.fillMaxWidth(),
                    ) {
                        Row(
                            modifier =
                                Modifier
                                    .fillMaxWidth()
                                    .padding(horizontal = 16.dp, vertical = 14.dp),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            Text(
                                text = "${record.question.left} × ${record.question.right} = ${record.question.answer}",
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.Bold,
                            )
                            Text(
                                text = stringResource(R.string.result_your_answer, record.selectedAnswer),
                                style = MaterialTheme.typography.bodyMedium,
                                color = WrongRed,
                                fontWeight = FontWeight.SemiBold,
                            )
                        }
                    }
                }
            }
        }

        Spacer(modifier = Modifier.weight(1f, fill = false))

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            OutlinedButton(
                onClick = if (state.isReviewSession) onExitReview else onExitToHome,
                shape = RoundedCornerShape(16.dp),
                modifier =
                    Modifier
                        .weight(1f)
                        .height(54.dp),
            ) {
                Text(
                    text =
                        stringResource(
                            if (state.isReviewSession) {
                                R.string.wrong_notes_title
                            } else {
                                R.string.action_back_to_home
                            },
                        ),
                    fontWeight = FontWeight.Bold,
                )
            }
            Button(
                onClick = onRetry,
                shape = RoundedCornerShape(16.dp),
                modifier =
                    Modifier
                        .weight(1f)
                        .height(54.dp),
            ) {
                Icon(
                    imageVector = Icons.Default.Refresh,
                    contentDescription = null,
                    modifier = Modifier.size(20.dp),
                )
                Spacer(modifier = Modifier.width(6.dp))
                Text(
                    text =
                        stringResource(
                            if (state.isReviewSession) R.string.result_retry_review else R.string.result_retry,
                        ),
                    fontWeight = FontWeight.Bold,
                )
            }
        }
    }
}

@Composable
private fun ResultMetric(
    label: String,
    value: String,
) {
    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(4.dp),
    ) {
        Text(
            text = label,
            style = MaterialTheme.typography.labelMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
        Text(
            text = value,
            style = MaterialTheme.typography.titleLarge,
            fontWeight = FontWeight.ExtraBold,
            color = Color.Unspecified,
        )
    }
}
