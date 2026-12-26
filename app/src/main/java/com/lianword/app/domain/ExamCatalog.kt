package com.lianword.app.domain

object ExamCatalog {
    const val CET4_WORDS = "cet4"
    const val CET6_WORDS = "cet6"
    const val POSTGRADUATE_SHARED_WORDS = "postgraduate_shared"

    fun wordbookIdFor(examType: String): String = when (examType) {
        "四级" -> CET4_WORDS
        "六级" -> CET6_WORDS
        "考研英语一", "考研英语二" -> POSTGRADUATE_SHARED_WORDS
        else -> POSTGRADUATE_SHARED_WORDS
    }

    fun wordbookName(wordbookId: String): String = when (wordbookId) {
        CET4_WORDS -> "大学英语四级词库"
        CET6_WORDS -> "大学英语六级词库"
        POSTGRADUATE_SHARED_WORDS -> "考研英语共享词库"
        else -> "英语词库"
    }
}
