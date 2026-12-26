package com.lianword.app.data

import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.Index
import androidx.room.PrimaryKey

@Entity(tableName = "word")
data class WordEntity(
    @PrimaryKey val id: Long,
    val spelling: String,
    val ipaUk: String,
    val ipaUs: String,
    val partOfSpeech: String,
    val meaning: String,
    val splitLogic: String,
    val officialMnemonic: String,
    val roots: String,
    val example: String,
    val translation: String,
    val examLevel: String = "考研核心"
)

@Entity(
    tableName = "wordbook_word",
    primaryKeys = ["wordbookId", "wordId"],
    foreignKeys = [ForeignKey(
        entity = WordEntity::class,
        parentColumns = ["id"],
        childColumns = ["wordId"],
        onDelete = ForeignKey.CASCADE
    )],
    indices = [Index("wordId"), Index(value = ["wordbookId", "orderIndex"])]
)
data class WordbookWordEntity(
    val wordbookId: String,
    val wordId: Long,
    val orderIndex: Int
)

@Entity(tableName = "study_plan")
data class StudyPlanEntity(
    @PrimaryKey val id: Long = 1,
    val examType: String,
    val wordbookId: String,
    val examDateEpochDay: Long,
    val dailyMinutes: Int,
    val accent: String,
    val createdAt: Long = System.currentTimeMillis()
)

@Entity(
    tableName = "word_mastery",
    foreignKeys = [ForeignKey(
        entity = WordEntity::class,
        parentColumns = ["id"],
        childColumns = ["wordId"],
        onDelete = ForeignKey.CASCADE
    )],
    indices = [Index("wordId"), Index("nextReviewAt")]
)
data class WordMasteryEntity(
    @PrimaryKey val wordId: Long,
    val meaningScore: Int = 0,
    val spellingScore: Int = 0,
    val lastSelfRating: String = "UNSEEN",
    val lastResultCorrect: Boolean? = null,
    val averageResponseMs: Long = 0,
    val streakCorrect: Int = 0,
    val streakWrong: Int = 0,
    val reviewCount: Int = 0,
    val lastReviewedAt: Long = 0,
    val nextReviewAt: Long = 0,
    val forgettingRisk: Int = 100
)

@Entity(
    tableName = "study_event",
    indices = [Index("wordId"), Index("occurredAt")]
)
data class StudyEventEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val wordId: Long,
    val eventType: String,
    val correct: Boolean?,
    val responseMs: Long,
    val occurredAt: Long = System.currentTimeMillis()
)

data class DashboardSnapshot(
    val plan: StudyPlanEntity,
    val totalWords: Int,
    val learnedWords: Int,
    val dueReviews: Int,
    val masteredWords: Int,
    val fuzzyWords: Int,
    val stubbornWords: Int,
    val todayEvents: Int,
    val todayCorrect: Int
)

data class DailyPack(
    val reviews: List<WordEntity>,
    val newWords: List<WordEntity>
)
