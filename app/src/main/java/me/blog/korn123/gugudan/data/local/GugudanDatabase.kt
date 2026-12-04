package me.blog.korn123.gugudan.data.local

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase

@Database(
    entities = [WrongAnswerEntity::class],
    version = 1,
    exportSchema = true,
)
abstract class GugudanDatabase : RoomDatabase() {
    abstract fun wrongAnswerDao(): WrongAnswerDao

    companion object {
        private const val DATABASE_NAME = "gugudan.db"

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
                    .build()
                    .also { instance = it }
            }
    }
}
