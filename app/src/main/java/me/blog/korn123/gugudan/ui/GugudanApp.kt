package me.blog.korn123.gugudan.ui

import androidx.activity.compose.BackHandler
import androidx.compose.animation.animateColorAsState
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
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
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SegmentedButton
import androidx.compose.material3.SegmentedButtonDefaults
import androidx.compose.material3.SingleChoiceSegmentedButtonRow
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import me.blog.korn123.gugudan.R
import me.blog.korn123.gugudan.domain.GugudanEngine
import me.blog.korn123.gugudan.domain.TableMasteryRules
import me.blog.korn123.gugudan.domain.WrongAnswerRules
import me.blog.korn123.gugudan.model.FeedbackState
import me.blog.korn123.gugudan.model.FeedbackSettings
import me.blog.korn123.gugudan.model.GameMode
import me.blog.korn123.gugudan.model.GugudanUiState
import me.blog.korn123.gugudan.model.InputMode
import me.blog.korn123.gugudan.model.MultiplicationRow
import me.blog.korn123.gugudan.model.Screen
import me.blog.korn123.gugudan.model.TableScope
import me.blog.korn123.gugudan.model.TableMasteryUpdate
import me.blog.korn123.gugudan.model.WrongAnswerSummary
import me.blog.korn123.gugudan.ui.theme.CorrectGreen
import me.blog.korn123.gugudan.ui.theme.WrongRed
import java.time.Instant
import java.time.ZoneId
import java.time.format.DateTimeFormatter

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
    onSelectTableDan: (Int) -> Unit,
    onToggleTableRow: (Int) -> Unit,
    onStartPracticeForDan: (Int) -> Unit,
    onStartGame: () -> Unit,
    onStartReviewPractice: () -> Unit,
    onReleaseWrongAnswer: (Int, Int) -> Unit,
    onClearWrongAnswers: () -> Unit,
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
                    text = "구구단 게임",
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
                            text = "타임어택 최고 점수",
                            style = MaterialTheme.typography.labelLarge,
                            color = MaterialTheme.colorScheme.onSecondaryContainer,
                        )
                        Text(
                            text = "${state.bestTimeAttackScore}점",
                            style = MaterialTheme.typography.titleLarge,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.onSecondaryContainer,
                        )
                    }
                }
            }
        }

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
                text = "게임 모드",
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold,
            )
            ModeOptionCard(
                title = "단별 연습",
                description = "원하는 단만 골라서 10문제 연습",
                icon = Icons.Default.Bolt,
                selected = state.gameMode == GameMode.STAGE_PRACTICE,
                onClick = { onSelectGameMode(GameMode.STAGE_PRACTICE) },
            )
            ModeOptionCard(
                title = "랜덤 퀴즈",
                description = stringResource(state.tableScope.randomQuizDescriptionRes()),
                icon = Icons.Default.Shuffle,
                selected = state.gameMode == GameMode.RANDOM_QUIZ,
                onClick = { onSelectGameMode(GameMode.RANDOM_QUIZ) },
            )
            ModeOptionCard(
                title = "60초 타임어택",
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
                        text = "연습할 단 선택",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold,
                    )
                    TextButton(onClick = onSelectAllTables) {
                        Text("전체 선택")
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
                                        text = "${table}단",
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
                text = "답 입력 방식",
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold,
            )
            SingleChoiceSegmentedButtonRow(modifier = Modifier.fillMaxWidth()) {
                SegmentedButton(
                    selected = state.inputMode == InputMode.MULTIPLE_CHOICE,
                    onClick = { onSelectInputMode(InputMode.MULTIPLE_CHOICE) },
                    shape = SegmentedButtonDefaults.itemShape(index = 0, count = 2),
                ) {
                    Text("4지선다")
                }
                SegmentedButton(
                    selected = state.inputMode == InputMode.KEYPAD,
                    onClick = { onSelectInputMode(InputMode.KEYPAD) },
                    shape = SegmentedButtonDefaults.itemShape(index = 1, count = 2),
                ) {
                    Text("직접 입력")
                }
            }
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
                text = "시작하기",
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
                Text(stringResource(scope.scopeLabelRes()))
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
                    text = "구구단 표",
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
                    text = "오답 노트",
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.onPrimaryContainer,
                )
                Text(
                    text =
                        if (count > 0) {
                            "틀린 문제 ${count}개를 모아 다시 풀어요"
                        } else {
                            "지금은 복습할 오답이 없어요"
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
                        text = "${count}개",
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
    val inputModeLabel = if (state.inputMode == InputMode.MULTIPLE_CHOICE) "4지선다" else "직접 입력"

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
                    contentDescription = "홈으로",
                )
            }
            Text(
                text = "구구단 표",
                style = MaterialTheme.typography.headlineSmall,
                fontWeight = FontWeight.ExtraBold,
                color = MaterialTheme.colorScheme.primary,
                textAlign = TextAlign.Center,
                modifier = Modifier.weight(1f),
            )
            Spacer(modifier = Modifier.size(48.dp))
        }

        Text(
            text = "단을 고르고 식을 탭하면 강조돼요.",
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
            text = "${state.tableDan}단 · $inputModeLabel · 10문제",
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
                text = "이 단 연습하기",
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
                                text = "${dan}단",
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
                    contentDescription = "홈으로",
                )
            }
            Text(
                text = "오답 노트",
                style = MaterialTheme.typography.headlineSmall,
                fontWeight = FontWeight.ExtraBold,
                color = MaterialTheme.colorScheme.primary,
                textAlign = TextAlign.Center,
                modifier = Modifier.weight(1f),
            )
            Spacer(modifier = Modifier.size(48.dp))
        }

        Text(
            text = "틀린 문제를 다시 풀어 맞히면 오답 노트에서 사라져요.",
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
                    text = "전체 비우기",
                    color = WrongRed,
                    fontWeight = FontWeight.SemiBold,
                )
            }
        }

        Spacer(modifier = Modifier.height(8.dp))

        Text(
            text =
                if (wrongAnswerCount > 0) {
                    "${wrongAnswerCount}문제 · 최대 ${WrongAnswerRules.REVIEW_QUESTION_LIMIT}문제 출제"
                } else {
                    "복습할 오답이 없어요"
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
                text = "오답 집중 연습 시작",
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold,
            )
        }
    }

    if (showClearDialog) {
        AlertDialog(
            onDismissRequest = { showClearDialog = false },
            title = { Text("오답 노트를 비울까요?") },
            text = { Text("복습 목록에서만 사라지고 누적 오답 기록은 그대로 남아요.") },
            confirmButton = {
                TextButton(
                    onClick = {
                        showClearDialog = false
                        onClearWrongAnswers()
                    },
                ) {
                    Text("비우기", color = WrongRed, fontWeight = FontWeight.Bold)
                }
            },
            dismissButton = {
                TextButton(onClick = { showClearDialog = false }) {
                    Text("취소")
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
                    text = "복습할 문제",
                    style = MaterialTheme.typography.labelLarge,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
                Text(
                    text =
                        if (wrongAnswerCount > 0) {
                            "${wrongAnswerCount}개"
                        } else {
                            "모두 복습 완료"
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
                text = "복습할 오답이 없어요",
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold,
            )
            Text(
                text = "틀린 문제가 생기면 여기에 차곡차곡 모여요.",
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
                    text =
                        buildString {
                            append("누적 ${wrongAnswer.wrongCount}회 오답")
                            wrongAnswer.lastUserAnswer?.let { append(" · 최근 내 답 $it") }
                        },
                    style = MaterialTheme.typography.bodyMedium,
                    color = WrongRed.copy(alpha = 0.9f),
                    fontWeight = FontWeight.SemiBold,
                )
                if (wrongAnswer.lastWrongAt > 0L) {
                    Text(
                        text = "마지막 오답 ${formatWrongAt(wrongAnswer.lastWrongAt)}",
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
            }
            IconButton(onClick = onRelease) {
                Icon(
                    imageVector = Icons.Default.CheckCircle,
                    contentDescription = "복습 완료로 표시",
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

private fun formatWrongAt(epochMillis: Long): String {
    if (epochMillis <= 0L) return "-"
    val date =
        Instant
            .ofEpochMilli(epochMillis)
            .atZone(ZoneId.systemDefault())
            .toLocalDate()
    return date.format(WRONG_ANSWER_DATE_FORMAT)
}

private val WRONG_ANSWER_DATE_FORMAT: DateTimeFormatter = DateTimeFormatter.ofPattern("M월 d일")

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
                        contentDescription = "홈으로",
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
                horizontalArrangement = Arrangement.spacedBy(10.dp, Alignment.End),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                StatBadge(label = "점수", value = "${state.score}")
                StatBadge(label = "콤보", value = "${state.combo}")
                if (state.gameMode == GameMode.TIME_ATTACK && !state.isReviewSession) {
                    StatBadge(
                        label = "남은 시간",
                        value = "${state.remainingSeconds}초",
                        highlight = state.remainingSeconds <= 10,
                    )
                } else {
                    StatBadge(
                        label = "문제",
                        value = "${state.questionIndex + 1}/${state.totalQuestions}",
                    )
                }
            }

            if (state.isReviewSession) {
                Text(
                    text = "오답 집중 연습 · ${state.questionIndex + 1}번째 문제",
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

        Card(
            shape = RoundedCornerShape(28.dp),
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
            border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
            modifier = Modifier.fillMaxWidth(),
        ) {
            Column(
                modifier =
                    Modifier
                        .fillMaxWidth()
                        .padding(vertical = 36.dp, horizontal = 24.dp),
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

                FeedbackBanner(feedback = state.feedback)
            }
        }

        if (state.inputMode == InputMode.MULTIPLE_CHOICE) {
            MultipleChoiceGrid(
                choices = question.choices,
                feedback = state.feedback,
                onSelect = onSubmitAnswer,
            )
        } else {
            KeypadPanel(
                input = state.keypadInput,
                enabled = state.feedback == null,
                onDigit = onAppendDigit,
                onBackspace = onBackspaceDigit,
                onSubmit = onSubmitKeypad,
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
                            "정답이에요!"
                        } else {
                            "아쉬워요! 정답은 ${feedback.correctAnswer}"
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
private fun MultipleChoiceGrid(
    choices: List<Int>,
    feedback: FeedbackState?,
    onSelect: (Int) -> Unit,
) {
    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
        choices.chunked(2).forEach { rowChoices ->
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(12.dp),
            ) {
                rowChoices.forEach { choice ->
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
                        shape = RoundedCornerShape(20.dp),
                        border = BorderStroke(2.dp, borderColor),
                        colors =
                            ButtonDefaults.outlinedButtonColors(
                                containerColor = containerColor,
                                disabledContainerColor = containerColor,
                                disabledContentColor = MaterialTheme.colorScheme.onSurface,
                            ),
                        modifier =
                            Modifier
                                .weight(1f)
                                .height(84.dp),
                    ) {
                        Text(
                            text = choice.toString(),
                            fontSize = 30.sp,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.onSurface,
                        )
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
) {
    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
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
                    text = input.ifEmpty { "답을 입력하세요" },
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
                    contentDescription = "지우기",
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
                    text = "확인",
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
) {
    val total = state.records.size
    val correct = state.correctCount
    val accuracy = if (total > 0) (correct * 100) / total else 0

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
                    when {
                        state.isReviewSession -> "오답 연습 결과"
                        state.isNewBestScore -> "신기록 달성!"
                        else -> "결과"
                    },
                style = MaterialTheme.typography.headlineLarge,
                fontWeight = FontWeight.ExtraBold,
                color = MaterialTheme.colorScheme.primary,
            )
            Text(
                text =
                    when {
                        state.isReviewSession && accuracy == 100 -> "전부 맞혔어요! 오답 노트가 가벼워졌어요."
                        state.isReviewSession -> "맞힌 문제는 오답 노트에서 해제되고, 틀린 문제는 다시 모여요."
                        total == 0 -> "다음에는 더 빠르게 도전해 보아요!"
                        accuracy == 100 -> "완벽해요! 한 문제도 안 틀렸어요."
                        accuracy >= 80 -> "정말 잘했어요!"
                        else -> "조금만 더 연습하면 금방 늘 거예요!"
                    },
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
                ResultMetric(label = "점수", value = "${state.score}")
                ResultMetric(label = "정답", value = "$correct / $total")
                ResultMetric(label = "정확도", value = "$accuracy%")
                ResultMetric(label = "최대 콤보", value = "${state.maxCombo}")
            }
        }

        state.lastMasteryResult?.let { masteryResult ->
            TableMasteryResultCard(
                update = masteryResult,
                totalStars = state.totalMasteryStars,
            )
        }

        if (state.wrongRecords.isNotEmpty()) {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Text(
                    text = "다시 볼 문제 (${state.wrongRecords.size})",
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
                                text = "내 답: ${record.selectedAnswer}",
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
                    text = if (state.isReviewSession) "오답 노트" else "홈으로",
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
                    text = if (state.isReviewSession) "다시 연습" else "다시 하기",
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
