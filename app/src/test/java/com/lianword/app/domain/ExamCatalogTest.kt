package com.lianword.app.domain

import org.junit.Assert.assertEquals
import org.junit.Test

class ExamCatalogTest {
    @Test
    fun `postgraduate English one and two share the same wordbook`() {
        assertEquals(
            ExamCatalog.wordbookIdFor("考研英语一"),
            ExamCatalog.wordbookIdFor("考研英语二")
        )
        assertEquals(
            ExamCatalog.POSTGRADUATE_SHARED_WORDS,
            ExamCatalog.wordbookIdFor("考研英语一")
        )
    }

    @Test
    fun `cet wordbooks remain separate`() {
        assertEquals(ExamCatalog.CET4_WORDS, ExamCatalog.wordbookIdFor("四级"))
        assertEquals(ExamCatalog.CET6_WORDS, ExamCatalog.wordbookIdFor("六级"))
    }
}
