package com.lianword.app.data

import androidx.room.Database
import androidx.room.RoomDatabase

@Database(
    entities = [WordEntity::class, WordbookWordEntity::class, StudyPlanEntity::class, WordMasteryEntity::class, StudyEventEntity::class],
    version = 3,
    exportSchema = true
)
abstract class LianWordDatabase : RoomDatabase() {
    abstract fun dao(): LianWordDao
}
