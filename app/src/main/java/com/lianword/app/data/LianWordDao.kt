package com.lianword.app.data

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Transaction
import androidx.room.Upsert

@Dao
interface LianWordDao {
    @Query("SELECT COUNT(*) FROM word")
    suspend fun wordCount(): Int

    @Query("SELECT * FROM word ORDER BY id")
    suspend fun allWords(): List<WordEntity>

    @Query("SELECT COUNT(*) FROM wordbook_word")
    suspend fun membershipCount(): Int

    @Query("SELECT COUNT(*) FROM word WHERE examLevel = '正式词库' AND splitLogic = ''")
    suspend fun wordsMissingMnemonic(): Int

    @Query("SELECT word.* FROM word INNER JOIN wordbook_word ON word.id = wordbook_word.wordId WHERE wordbook_word.wordbookId = :wordbookId ORDER BY wordbook_word.orderIndex")
    suspend fun wordsForBook(wordbookId: String): List<WordEntity>

    @Query("SELECT word_mastery.* FROM word_mastery INNER JOIN wordbook_word ON word_mastery.wordId = wordbook_word.wordId WHERE wordbook_word.wordbookId = :wordbookId")
    suspend fun masteryForBook(wordbookId: String): List<WordMasteryEntity>

    @Query("SELECT * FROM study_plan WHERE id = 1")
    suspend fun plan(): StudyPlanEntity?

    @Query("SELECT * FROM word_mastery")
    suspend fun allMastery(): List<WordMasteryEntity>

    @Query("SELECT * FROM study_event WHERE occurredAt >= :from ORDER BY occurredAt DESC")
    suspend fun eventsSince(from: Long): List<StudyEventEntity>

    @Query("SELECT study_event.* FROM study_event INNER JOIN wordbook_word ON study_event.wordId = wordbook_word.wordId WHERE wordbook_word.wordbookId = :wordbookId AND study_event.occurredAt >= :from ORDER BY study_event.occurredAt DESC")
    suspend fun eventsSinceForBook(wordbookId: String, from: Long): List<StudyEventEntity>

    @Upsert
    suspend fun insertWords(words: List<WordEntity>)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertMemberships(memberships: List<WordbookWordEntity>)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertPlan(plan: StudyPlanEntity)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertMastery(mastery: WordMasteryEntity)

    @Insert
    suspend fun insertEvent(event: StudyEventEntity)

    @Transaction
    suspend fun saveLearningResult(mastery: WordMasteryEntity, event: StudyEventEntity) {
        upsertMastery(mastery)
        insertEvent(event)
    }
}
