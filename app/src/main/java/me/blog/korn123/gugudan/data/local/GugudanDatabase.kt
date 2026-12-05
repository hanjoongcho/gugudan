package me.blog.korn123.gugudan.data.local

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import androidx.room.migration.Migration
import androidx.sqlite.db.SupportSQLiteDatabase

@Database(
    entities = [
        WrongAnswerEntity::class,
        TableMasteryEntity::class,
        HallOfFameEntryEntity::class,
        SpeedRankingEntryEntity::class,
    ],
    version = 4,
    exportSchema = true,
)
abstract class GugudanDatabase : RoomDatabase() {
    abstract fun wrongAnswerDao(): WrongAnswerDao

    abstract fun tableMasteryDao(): TableMasteryDao

    abstract fun hallOfFameDao(): HallOfFameDao

    abstract fun speedRankingDao(): SpeedRankingDao

    companion object {
        private const val DATABASE_NAME = "gugudan.db"

        /**
         * 버전 1(오답 노트만 있던 DB)에 단별 정복 기록 테이블을 더합니다.
         * 기존 `wrong_answers` 행은 그대로 남습니다.
         */
        val MIGRATION_1_2: Migration =
            object : Migration(1, 2) {
                override fun migrate(db: SupportSQLiteDatabase) {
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
            }

        /**
         * 버전 2에 로컬 명예의 전당 테이블을 더합니다.
         * 기존 `wrong_answers`·`table_mastery` 행은 그대로 남습니다.
         */
        val MIGRATION_2_3: Migration =
            object : Migration(2, 3) {
                override fun migrate(db: SupportSQLiteDatabase) {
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
            }

        /**
         * 버전 3에 10문제 최단시간 랭킹 테이블을 더합니다.
         * 기존 `wrong_answers`·`table_mastery`·`hall_of_fame_entries` 행은 그대로 남습니다.
         */
        val MIGRATION_3_4: Migration =
            object : Migration(3, 4) {
                override fun migrate(db: SupportSQLiteDatabase) {
                    db.execSQL(
                        "CREATE TABLE IF NOT EXISTS `speed_ranking_entries` (" +
                            "`id` INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL, " +
                            "`nickname` TEXT NOT NULL, " +
                            "`elapsed_ms` INTEGER NOT NULL, " +
                            "`game_mode` TEXT NOT NULL, " +
                            "`achieved_at` INTEGER NOT NULL, " +
                            "`table_scope` TEXT NOT NULL, " +
                            "`input_mode` TEXT NOT NULL)",
                    )
                }
            }

        @Volatile
        private var instance: GugudanDatabase? = null

        fun getInstance(context: Context): GugudanDatabase =
            instance ?: synchronized(this) {
                instance ?: Room
                    .databaseBuilder(
                        context.applicationContext,
                        GugudanDatabase::class.java,
                        DATABASE_NAME,
                    )
                    .addMigrations(MIGRATION_1_2, MIGRATION_2_3, MIGRATION_3_4)
                    .build()
                    .also { instance = it }
            }
    }
}
