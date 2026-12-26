package com.lianword.app.data

import android.content.Context
import dagger.hilt.android.qualifiers.ApplicationContext
import org.json.JSONObject
import javax.inject.Inject
import javax.inject.Singleton

data class ImportedWordbooks(
    val words: List<WordEntity>,
    val memberships: List<WordbookWordEntity>
)

@Singleton
class AssetWordbookLoader @Inject constructor(
    @ApplicationContext private val context: Context
) {
    fun load(): ImportedWordbooks {
        val raw = context.assets.open("wordbooks.json").bufferedReader(Charsets.UTF_8).use { it.readText() }
        val root = JSONObject(raw)
        val wordsJson = root.getJSONArray("words")
        val words = ArrayList<WordEntity>(wordsJson.length())
        for (index in 0 until wordsJson.length()) {
            val item = wordsJson.getJSONObject(index)
            val mnemonic = MnemonicDefaults.forWord(
                spelling = item.getString("spelling"),
                ipa = item.getString("ipaUs"),
                meaning = item.getString("meaning")
            )
            words += WordEntity(
                id = item.getLong("id"),
                spelling = item.getString("spelling"),
                ipaUk = item.getString("ipaUk"),
                ipaUs = item.getString("ipaUs"),
                partOfSpeech = item.optString("partOfSpeech"),
                meaning = item.getString("meaning"),
                splitLogic = mnemonic.split,
                officialMnemonic = mnemonic.sentence,
                roots = "",
                example = "",
                translation = "",
                examLevel = "正式词库"
            )
        }

        val booksJson = root.getJSONArray("books")
        val memberships = ArrayList<WordbookWordEntity>()
        for (bookIndex in 0 until booksJson.length()) {
            val book = booksJson.getJSONObject(bookIndex)
            val bookId = book.getString("id")
            val entries = book.getJSONArray("entries")
            for (entryIndex in 0 until entries.length()) {
                val entry = entries.getJSONObject(entryIndex)
                memberships += WordbookWordEntity(
                    wordbookId = bookId,
                    wordId = entry.getLong("wordId"),
                    orderIndex = entry.getInt("order")
                )
            }
        }
        return ImportedWordbooks(words, memberships)
    }
}
