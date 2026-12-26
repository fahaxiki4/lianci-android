package com.lianword.app.di

import android.content.Context
import androidx.room.Room
import androidx.room.migration.Migration
import androidx.sqlite.db.SupportSQLiteDatabase
import com.lianword.app.data.LianWordDao
import com.lianword.app.data.LianWordDatabase
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.android.qualifiers.ApplicationContext
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
object AppModule {
    private val migration1To2 = object : Migration(1, 2) {
        override fun migrate(db: SupportSQLiteDatabase) {
            db.execSQL(
                "ALTER TABLE study_plan ADD COLUMN wordbookId TEXT NOT NULL " +
                    "DEFAULT 'postgraduate_shared'"
            )
            db.execSQL(
                "UPDATE study_plan SET wordbookId = CASE " +
                    "WHEN examType = '四级' THEN 'cet4' " +
                    "WHEN examType = '六级' THEN 'cet6' " +
                    "ELSE 'postgraduate_shared' END"
            )
        }
    }

    private val migration2To3 = object : Migration(2, 3) {
        override fun migrate(db: SupportSQLiteDatabase) {
            db.execSQL(
                "CREATE TABLE IF NOT EXISTS wordbook_word (" +
                    "wordbookId TEXT NOT NULL, wordId INTEGER NOT NULL, orderIndex INTEGER NOT NULL, " +
                    "PRIMARY KEY(wordbookId, wordId), " +
                    "FOREIGN KEY(wordId) REFERENCES word(id) ON UPDATE NO ACTION ON DELETE CASCADE)"
            )
            db.execSQL("CREATE INDEX IF NOT EXISTS index_wordbook_word_wordId ON wordbook_word(wordId)")
            db.execSQL("CREATE INDEX IF NOT EXISTS index_wordbook_word_wordbookId_orderIndex ON wordbook_word(wordbookId, orderIndex)")
        }
    }

    @Provides
    @Singleton
    fun provideDatabase(@ApplicationContext context: Context): LianWordDatabase =
        Room.databaseBuilder(context, LianWordDatabase::class.java, "lianword.db")
            .addMigrations(migration1To2, migration2To3)
            .build()

    @Provides
    fun provideDao(database: LianWordDatabase): LianWordDao = database.dao()
}
