package me.blog.korn123.gugudan

import android.content.Context
import android.database.sqlite.SQLiteDatabase
import android.database.sqlite.SQLiteOpenHelper
import androidx.room.Room
import androidx.test.core.app.ApplicationProvider
import kotlinx.coroutines.runBlocking
import me.blog.korn123.gugudan.data.local.GugudanDatabase
import me.blog.korn123.gugudan.data.local.HallOfFameEntryEntity
import me.blog.korn123.gugudan.data.local.SpeedRankingEntryEntity
import me.blog.korn123.gugudan.data.local.TableMasteryEntity
import me.blog.korn123.gugudan.model.GameMode
import me.blog.korn123.gugudan.model.InputMode
import me.blog.korn123.gugudan.model.TableScope
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

/**
 * DB 버전을 올릴 때 기존 오답·단별 정복·명예의 전당 기록이 남는지 확인합니다.
 * 1→2는 단별 정복 테이블, 2→3은 명예의 전당 테이블, 3→4는 최단시간 랭킹 테이블을 더합니다.
 */
@RunWith(RobolectricTestRunner::class)
@Config(sdk = [34])
class GugudanDatabaseMigrationTest {
    private val context: Context = ApplicationProvider.getApplicationContext()
    private val databaseName = "migration-1-2.db"

    @Before
    fun setUp() {
        context.deleteDatabase(databaseName)
    }

    @After
    fun tearDown() {
        context.deleteDatabase(databaseName)
    }

    @Test
    fun migrate1To2_keepsWrongAnswersAndAddsTableMastery() =
        runBlocking {
            val legacyDatabase = LegacyVersionOneHelper(context, databaseName)
            legacyDatabase.writableDatabase.use { db ->
                db.execSQL(
                    "INSERT INTO wrong_answers (`left`, `right`, wrong_count, review_correct_streak, " +
                        "is_active, last_user_answer, last_wrong_at, updated_at) " +
                        "VALUES (7, 8, 3, 1, 1, 54, 1000, 2000)",
                )
            }
            legacyDatabase.close()

            val database =
                Room
                    .databaseBuilder(context, GugudanDatabase::class.java, databaseName)
                    .addMigrations(GugudanDatabase.MIGRATION_1_2, GugudanDatabase.MIGRATION_2_3, GugudanDatabase.MIGRATION_3_4)
                    .allowMainThreadQueries()
                    .build()

            val wrongAnswer = database.wrongAnswerDao().getByProblem(7, 8)
            assertEquals(3, wrongAnswer?.wrongCount)
            assertEquals(54, wrongAnswer?.lastUserAnswer)
            assertEquals(1_000L, wrongAnswer?.lastWrongAt)

            database.tableMasteryDao().upsert(
                TableMasteryEntity(dan = 3, bestAccuracy = 80, bestStars = 2, attemptCount = 1, lastPlayedAt = 5_000L),
            )
            val mastery = database.tableMasteryDao().getByDan(3)
            assertEquals(2, mastery?.bestStars)
            assertEquals(80, mastery?.bestAccuracy)

            database.hallOfFameDao().insert(
                HallOfFameEntryEntity(
                    nickname = "은솔",
                    score = 120,
                    accuracy = 80,
                    maxCombo = 7,
                    achievedAt = 9_000L,
                    tableScope = TableScope.BASIC.name,
                    inputMode = InputMode.MULTIPLE_CHOICE.name,
                ),
            )
            val hallOfFame = database.hallOfFameDao().top(TableScope.BASIC.name, InputMode.MULTIPLE_CHOICE.name, 10)
            assertEquals(1, hallOfFame.size)
            assertEquals("은솔", hallOfFame.single().nickname)

            database.close()
        }

    @Test
    fun migrate2To3_keepsWrongAnswersAndTableMasteryAndAddsHallOfFame() =
        runBlocking {
            val legacyDatabase = LegacyVersionTwoHelper(context, databaseName)
            legacyDatabase.writableDatabase.use { db ->
                db.execSQL(
                    "INSERT INTO wrong_answers (`left`, `right`, wrong_count, review_correct_streak, " +
                        "is_active, last_user_answer, last_wrong_at, updated_at) " +
                        "VALUES (6, 7, 2, 0, 1, 41, 1500, 1600)",
                )
                db.execSQL(
                    "INSERT INTO table_mastery (dan, best_accuracy, best_stars, attempt_count, last_played_at) " +
                        "VALUES (4, 90, 2, 3, 1700)",
                )
            }
            legacyDatabase.close()

            val database =
                Room
                    .databaseBuilder(context, GugudanDatabase::class.java, databaseName)
                    .addMigrations(GugudanDatabase.MIGRATION_1_2, GugudanDatabase.MIGRATION_2_3, GugudanDatabase.MIGRATION_3_4)
                    .allowMainThreadQueries()
                    .build()

            val wrongAnswer = database.wrongAnswerDao().getByProblem(6, 7)
            assertEquals(2, wrongAnswer?.wrongCount)
            assertEquals(41, wrongAnswer?.lastUserAnswer)

            val mastery = database.tableMasteryDao().getByDan(4)
            assertEquals(90, mastery?.bestAccuracy)
            assertEquals(2, mastery?.bestStars)
            assertEquals(3, mastery?.attemptCount)

            database.hallOfFameDao().insertAndTrim(
                HallOfFameEntryEntity(
                    nickname = "은빈",
                    score = 200,
                    accuracy = 100,
                    maxCombo = 12,
                    achievedAt = 8_000L,
                    tableScope = TableScope.EXTENDED.name,
                    inputMode = InputMode.KEYPAD.name,
                ),
                limit = 10,
            )
            val hallOfFame = database.hallOfFameDao().top(TableScope.EXTENDED.name, InputMode.KEYPAD.name, 10)
            assertEquals(1, hallOfFame.size)
            assertEquals(200, hallOfFame.single().score)

            database.close()
        }

    @Test
    fun migrate3To4_keepsAllRecordsAndAddsSpeedRanking() =
        runBlocking {
            val legacyDatabase = LegacyVersionThreeHelper(context, databaseName)
            legacyDatabase.writableDatabase.use { db ->
                db.execSQL(
                    "INSERT INTO wrong_answers (`left`, `right`, wrong_count, review_correct_streak, " +
                        "is_active, last_user_answer, last_wrong_at, updated_at) " +
                        "VALUES (8, 9, 4, 2, 1, 63, 2100, 2200)",
                )
                db.execSQL(
                    "INSERT INTO table_mastery (dan, best_accuracy, best_stars, attempt_count, last_played_at) " +
                        "VALUES (6, 100, 3, 5, 2300)",
                )
                db.execSQL(
                    "INSERT INTO hall_of_fame_entries (nickname, score, accuracy, max_combo, achieved_at, table_scope, input_mode) " +
                        "VALUES ('은솔', 150, 90, 9, 2400, 'BASIC', 'MULTIPLE_CHOICE')",
                )
            }
            legacyDatabase.close()

            val database =
                Room
                    .databaseBuilder(context, GugudanDatabase::class.java, databaseName)
                    .addMigrations(GugudanDatabase.MIGRATION_1_2, GugudanDatabase.MIGRATION_2_3, GugudanDatabase.MIGRATION_3_4)
                    .allowMainThreadQueries()
                    .build()

            val wrongAnswer = database.wrongAnswerDao().getByProblem(8, 9)
            assertEquals(4, wrongAnswer?.wrongCount)
            assertEquals(63, wrongAnswer?.lastUserAnswer)

            val mastery = database.tableMasteryDao().getByDan(6)
            assertEquals(100, mastery?.bestAccuracy)
            assertEquals(3, mastery?.bestStars)

            val hallOfFame = database.hallOfFameDao().top(TableScope.BASIC.name, InputMode.MULTIPLE_CHOICE.name, 10)
            assertEquals(1, hallOfFame.size)
            assertEquals(150, hallOfFame.single().score)

            database.speedRankingDao().insertAndTrim(
                SpeedRankingEntryEntity(
                    nickname = "은빈",
                    elapsedMillis = 11_500L,
                    gameMode = GameMode.STAGE_PRACTICE.name,
                    achievedAt = 10_000L,
                    tableScope = TableScope.EXTENDED.name,
                    inputMode = InputMode.KEYPAD.name,
                ),
                limit = 10,
            )
            val speedRanking = database.speedRankingDao().top(TableScope.EXTENDED.name, InputMode.KEYPAD.name, 10)
            assertEquals(1, speedRanking.size)
            assertEquals(11_500L, speedRanking.single().elapsedMillis)
            assertEquals(GameMode.STAGE_PRACTICE.name, speedRanking.single().gameMode)

            database.close()
        }
}

/** 마이그레이션 테스트용으로 버전 1의 `wrong_answers` 스키마만 만드는 도우미입니다. */
private class LegacyVersionOneHelper(
    context: Context,
    name: String,
) : SQLiteOpenHelper(context, name, null, 1) {
    override fun onCreate(db: SQLiteDatabase) {
        db.execSQL(
            "CREATE TABLE IF NOT EXISTS `wrong_answers` (" +
                "`left` INTEGER NOT NULL, " +
                "`right` INTEGER NOT NULL, " +
                "`wrong_count` INTEGER NOT NULL, " +
                "`review_correct_streak` INTEGER NOT NULL, " +
                "`is_active` INTEGER NOT NULL, " +
                "`last_user_answer` INTEGER, " +
                "`last_wrong_at` INTEGER NOT NULL, " +
                "`updated_at` INTEGER NOT NULL, " +
                "PRIMARY KEY(`left`, `right`))",
        )
    }

    override fun onUpgrade(
        db: SQLiteDatabase,
        oldVersion: Int,
        newVersion: Int,
    ) = Unit
}

/** 마이그레이션 테스트용으로 버전 2(`wrong_answers` + `table_mastery`) 스키마를 만드는 도우미입니다. */
private class LegacyVersionTwoHelper(
    context: Context,
    name: String,
) : SQLiteOpenHelper(context, name, null, 2) {
    override fun onCreate(db: SQLiteDatabase) {
        db.execSQL(
            "CREATE TABLE IF NOT EXISTS `wrong_answers` (" +
                "`left` INTEGER NOT NULL, " +
                "`right` INTEGER NOT NULL, " +
                "`wrong_count` INTEGER NOT NULL, " +
                "`review_correct_streak` INTEGER NOT NULL, " +
                "`is_active` INTEGER NOT NULL, " +
                "`last_user_answer` INTEGER, " +
                "`last_wrong_at` INTEGER NOT NULL, " +
                "`updated_at` INTEGER NOT NULL, " +
                "PRIMARY KEY(`left`, `right`))",
        )
        db.execSQL(
            "CREATE TABLE IF NOT EXISTS `table_mastery` (" +
                "`dan` INTEGER NOT NULL, " +
                "`best_accuracy` INTEGER NOT NULL, " +
                "`best_stars` INTEGER NOT NULL, " +
                "`attempt_count` INTEGER NOT NULL, " +
                "`last_played_at` INTEGER NOT NULL, " +
                "PRIMARY KEY(`dan`))",
        )
    }

    override fun onUpgrade(
        db: SQLiteDatabase,
        oldVersion: Int,
        newVersion: Int,
    ) = Unit
}

/** 마이그레이션 테스트용으로 버전 3(`wrong_answers` + `table_mastery` + `hall_of_fame_entries`) 스키마를 만드는 도우미입니다. */
private class LegacyVersionThreeHelper(
    context: Context,
    name: String,
) : SQLiteOpenHelper(context, name, null, 3) {
    override fun onCreate(db: SQLiteDatabase) {
        db.execSQL(
            "CREATE TABLE IF NOT EXISTS `wrong_answers` (" +
                "`left` INTEGER NOT NULL, " +
                "`right` INTEGER NOT NULL, " +
                "`wrong_count` INTEGER NOT NULL, " +
                "`review_correct_streak` INTEGER NOT NULL, " +
                "`is_active` INTEGER NOT NULL, " +
                "`last_user_answer` INTEGER, " +
                "`last_wrong_at` INTEGER NOT NULL, " +
                "`updated_at` INTEGER NOT NULL, " +
                "PRIMARY KEY(`left`, `right`))",
        )
        db.execSQL(
            "CREATE TABLE IF NOT EXISTS `table_mastery` (" +
                "`dan` INTEGER NOT NULL, " +
                "`best_accuracy` INTEGER NOT NULL, " +
                "`best_stars` INTEGER NOT NULL, " +
                "`attempt_count` INTEGER NOT NULL, " +
                "`last_played_at` INTEGER NOT NULL, " +
                "PRIMARY KEY(`dan`))",
        )
        db.execSQL(
            "CREATE TABLE IF NOT EXISTS `hall_of_fame_entries` (" +
                "`id` INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL, " +
                "`nickname` TEXT NOT NULL, " +
                "`score` INTEGER NOT NULL, " +
                "`accuracy` INTEGER NOT NULL, " +
                "`max_combo` INTEGER NOT NULL, " +
                "`achieved_at` INTEGER NOT NULL, " +
                "`table_scope` TEXT NOT NULL, " +
                "`input_mode` TEXT NOT NULL)",
        )
    }

    override fun onUpgrade(
        db: SQLiteDatabase,
        oldVersion: Int,
        newVersion: Int,
    ) = Unit
}
