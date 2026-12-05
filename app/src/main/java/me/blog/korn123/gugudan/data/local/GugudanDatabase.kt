package me.blog.korn123.gugudan.data.local

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import androidx.room.migration.Migration
import androidx.sqlite.db.SupportSQLiteDatabase

@Database(
    entities = [WrongAnswerEntity::class, TableMasteryEntity::class],
    version = 2,
    exportSchema = true,
)
abstract class GugudanDatabase : RoomDatabase() {
    abstract fun wrongAnswerDao(): WrongAnswerDao

    abstract fun tableMasteryDao(): TableMasteryDao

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
                    .addMigrations(MIGRATION_1_2)
                    .build()
                    .also { instance = it }
            }
    }
}
