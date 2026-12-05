package me.blog.korn123.gugudan

import android.content.Context
import android.database.sqlite.SQLiteDatabase
import android.database.sqlite.SQLiteOpenHelper
import androidx.room.Room
import androidx.test.core.app.ApplicationProvider
import kotlinx.coroutines.runBlocking
import me.blog.korn123.gugudan.data.local.GugudanDatabase
import me.blog.korn123.gugudan.data.local.TableMasteryEntity
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

/**
 * 버전 1(오답 노트만 있던 DB)에서 버전 2로 올릴 때 기존 오답이 남고
 * 단별 정복 테이블이 새로 생기는지 확인합니다.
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
                    .addMigrations(GugudanDatabase.MIGRATION_1_2)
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
