package com.lianword.app.data

import androidx.room.withTransaction
import com.lianword.app.domain.ReviewScheduler
import com.lianword.app.domain.SelfRating
import com.lianword.app.domain.ExamCatalog
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.time.LocalDate
import java.time.ZoneId
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class LianWordRepository @Inject constructor(
    private val database: LianWordDatabase,
    private val dao: LianWordDao,
    private val assetWordbookLoader: AssetWordbookLoader
) {
    suspend fun bootstrap() = withContext(Dispatchers.IO) {
        database.withTransaction {
            if (dao.membershipCount() == 0) {
                val imported = assetWordbookLoader.load()
                dao.insertWords(imported.words)
                dao.insertMemberships(imported.memberships)
            } else if (dao.wordsMissingMnemonic() > 0) {
                // One-time content refresh for users upgrading from the first
                // formal-wordbook build, which stored no mnemonic copy.
                dao.insertWords(assetWordbookLoader.load().words)
            }
        }
    }

    suspend fun hasPlan(): Boolean = withContext(Dispatchers.IO) { dao.plan() != null }

    suspend fun createPlan(examType: String, examDateEpochDay: Long, dailyMinutes: Int, accent: String) =
        withContext(Dispatchers.IO) {
            dao.upsertPlan(
                StudyPlanEntity(
                    examType = examType,
                    wordbookId = ExamCatalog.wordbookIdFor(examType),
                    examDateEpochDay = examDateEpochDay,
                    dailyMinutes = dailyMinutes,
                    accent = accent
                )
            )
        }

    suspend fun dashboard(): DashboardSnapshot = withContext(Dispatchers.IO) {
        val plan = requireNotNull(dao.plan())
        val words = dao.wordsForBook(plan.wordbookId)
        val mastery = dao.masteryForBook(plan.wordbookId)
        val now = System.currentTimeMillis()
        val startOfDay = LocalDate.now().atStartOfDay(ZoneId.systemDefault()).toInstant().toEpochMilli()
        val events = dao.eventsSinceForBook(plan.wordbookId, startOfDay)
        DashboardSnapshot(
            plan = plan,
            totalWords = words.size,
            learnedWords = mastery.size,
            dueReviews = mastery.count { it.nextReviewAt <= now },
            masteredWords = mastery.count { it.meaningScore >= 70 },
            fuzzyWords = mastery.count { it.meaningScore in 30..69 },
            stubbornWords = mastery.count { it.streakWrong >= 2 },
            todayEvents = events.size,
            todayCorrect = events.count { it.correct == true }
        )
    }

    suspend fun dailyPack(): DailyPack = withContext(Dispatchers.IO) {
        val plan = requireNotNull(dao.plan())
        val words = dao.wordsForBook(plan.wordbookId)
        val mastery = dao.masteryForBook(plan.wordbookId).associateBy { it.wordId }
        val now = System.currentTimeMillis()
        val due = words.filter { word -> mastery[word.id]?.nextReviewAt?.let { it <= now } == true }.take(8)
        val newCount = when (plan.dailyMinutes) {
            in 0..15 -> 4
            in 16..30 -> 6
            else -> 8
        }
        val newWords = words.filter { it.id !in mastery }.take(newCount)
        DailyPack(due, newWords)
    }

    suspend fun allWords(): List<WordEntity> = withContext(Dispatchers.IO) { dao.allWords() }

    suspend fun rateWord(wordId: Long, rating: SelfRating) = withContext(Dispatchers.IO) {
        val current = dao.allMastery().firstOrNull { it.wordId == wordId }
        val updated = ReviewScheduler.afterSelfRating(current, rating, System.currentTimeMillis()).copy(wordId = wordId)
        dao.saveLearningResult(
            updated,
            StudyEventEntity(wordId = wordId, eventType = "SELF_${rating.name}", correct = null, responseMs = 0)
        )
    }

    suspend fun answerWord(wordId: Long, correct: Boolean, responseMs: Long, eventType: String) =
        withContext(Dispatchers.IO) {
            val current = dao.allMastery().firstOrNull { it.wordId == wordId }
            val updated = ReviewScheduler.afterAnswer(current, correct, responseMs, System.currentTimeMillis()).copy(wordId = wordId)
            dao.saveLearningResult(
                updated,
                StudyEventEntity(wordId = wordId, eventType = eventType, correct = correct, responseMs = responseMs)
            )
        }
}

private object SeedWords {
    val all = listOf(
        word(1, "candy", "/ˈkændi/", "n.", "糖果", "can + dy", "能（can）拿第一（dy），奖励一颗糖果。", "", "The child bought a bag of candy.", "孩子买了一袋糖果。"),
        word(2, "ambulance", "/ˈæmbjələns/", "n.", "救护车", "am + bu + lance", "俺不能死！快叫救护车。", "ambul=行走", "An ambulance arrived within minutes.", "救护车几分钟内就到了。"),
        word(3, "ambition", "/æmˈbɪʃn/", "n.", "雄心；抱负", "俺 + 必胜", "俺必胜，因为我有远大的抱负。", "ambi=周围", "Her ambition is to become a doctor.", "她的志向是成为一名医生。"),
        word(4, "economy", "/ɪˈkɒnəmi/", "n.", "经济；节约", "依靠农民", "经济要发展，也要依靠每一个劳动者。", "eco=家；nom=管理", "The economy is growing steadily.", "经济正在稳定增长。"),
        word(5, "pest", "/pest/", "n.", "害虫；讨厌的人", "拍死它", "看到害虫，啪一下拍死它。", "", "Farmers try to control crop pests.", "农民努力控制作物害虫。"),
        word(6, "ponderous", "/ˈpɒndərəs/", "adj.", "笨重的；冗长的", "胖得要死", "这个箱子胖得要死，实在太笨重。", "pond=重量", "He lifted the ponderous box.", "他抬起了那个笨重的箱子。"),
        word(7, "innocent", "/ˈɪnəsnt/", "adj.", "无辜的；天真的", "一弄就死", "别碰证据，一弄就死，无辜也说不清。", "in=不 + noc=伤害", "The court found him innocent.", "法庭判定他无罪。"),
        word(8, "pregnant", "/ˈpreɡnənt/", "adj.", "怀孕的；意味深长的", "扑来个男的", "扑来个男的以后，她发现自己怀孕了。", "", "She is six months pregnant.", "她怀孕六个月了。"),
        word(9, "candidate", "/ˈkændɪdət/", "n.", "候选人；应试者", "看你的能力", "看你的能力，决定你能否成为候选人。", "cand=白；坦诚", "Each candidate gave a short speech.", "每位候选人都作了简短演讲。"),
        word(10, "hesitate", "/ˈhezɪteɪt/", "v.", "犹豫", "害怕事态", "因为害怕事态变糟，他一直犹豫。", "hesit=迟疑", "Do not hesitate to ask for help.", "需要帮助时不要犹豫。"),
        word(11, "nutrition", "/njuˈtrɪʃn/", "n.", "营养", "牛吹神", "牛奶不靠吹，它真的很有营养。", "nutri=滋养", "Good nutrition is vital for health.", "良好营养对健康至关重要。"),
        word(12, "schedule", "/ˈʃedjuːl/", "n./v.", "日程；安排", "谁急又累", "日程没安排好，谁急谁又累。", "", "The meeting is ahead of schedule.", "会议比计划提前。"),
        word(13, "strategy", "/ˈstrætədʒi/", "n.", "策略", "使拽他急", "有了好策略，不用使劲拽他着急。", "strateg=军队领导", "We need a long-term strategy.", "我们需要一项长期策略。"),
        word(14, "phenomenon", "/fəˈnɒmɪnən/", "n.", "现象", "非农民弄", "这不是农民弄的，而是一种自然现象。", "phen=显示", "Global warming is a complex phenomenon.", "全球变暖是一种复杂现象。"),
        word(15, "context", "/ˈkɒntekst/", "n.", "上下文；背景", "看文本", "想理解含义，就要看文本的上下文。", "con=共同 + text=编织", "Words gain meaning from context.", "单词从语境中获得含义。"),
        word(16, "vocabulary", "/vəˈkæbjələri/", "n.", "词汇；词汇量", "我看表哥来", "我看表哥来背词汇，词汇量果然提高了。", "voc=声音；词", "Reading expands your vocabulary.", "阅读能扩大你的词汇量。")
    )

    private fun word(
        id: Long, spelling: String, ipa: String, pos: String, meaning: String,
        split: String, mnemonic: String, roots: String, example: String, translation: String
    ) = WordEntity(id, spelling, ipa, ipa, pos, meaning, split, mnemonic, roots, example, translation)
}
