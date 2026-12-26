package com.lianword.app.data

data class MnemonicCopy(val split: String, val sentence: String)

/** Human-reviewed starter content. Full-book content can later replace these through assets/admin releases. */
object MnemonicDefaults {
    private val reviewed = mapOf(
        "a/an" to MnemonicCopy("一(a/an)", "一人一个，表示同类事物中的“一个”。"),
        "abandon" to MnemonicCopy("一(a) 班(ban) 都(don)", "一个班的人都放弃了比赛。"),
        "abdomen" to MnemonicCopy("阿伯(ab) 肚(dome) 闷(men)", "阿伯腹部发闷，捂着肚子休息。"),
        "abide" to MnemonicCopy("爱(a) 拜(bi) 的(de)", "爱拜佛的人，也得遵守寺庙的规矩。"),
        "ability" to MnemonicCopy("阿(a) 比(bi) 力(li) 提(ty)", "阿比用力提起箱子，证明了自己的能力。"),
        "able" to MnemonicCopy("爱(a) 不(b) 累(le)", "有能力的人爱做事，也不怕累。"),
        "abnormal" to MnemonicCopy("阿伯(ab) 脑(nor) 毛(mal)", "阿伯脑袋上突然长毛，这很反常。"),
        "aboard" to MnemonicCopy("一(a) 船板(board)", "一个人站到船板上，说明他已经上船了。"),
        "about" to MnemonicCopy("阿(a) 伯(bou) 转(t)", "阿伯在周围转了大约一圈。"),
        "abolish" to MnemonicCopy("阿伯(ab) 喊(o) 力士(lish)", "阿伯喊来大力士，废除旧规定。"),
        "candy" to MnemonicCopy("能(can) 第一(dy)", "谁能得到第一名，就奖励一颗糖果。"),
        "playboy" to MnemonicCopy("玩(play) 男孩(boy)", "爱玩的男孩成了大家口中的花花公子。"),
        "anima" to MnemonicCopy("爱(a) 你(ni) 妈(ma)", "爱你的妈妈，因为她给了你生命。")
    )

    fun forWord(spelling: String, ipa: String, meaning: String): MnemonicCopy {
        return reviewed[spelling.lowercase()] ?: MnemonicCopy(
            split = "跟读(${ipa.trim('/')})",
            sentence = "读出 $spelling，把它和“${primaryMeaning(meaning)}”联系起来。"
        )
    }

    private fun primaryMeaning(meaning: String): String =
        meaning.split('；', ';', '，', ',').firstOrNull { it.isNotBlank() }?.trim()?.take(18) ?: meaning.take(18)
}
